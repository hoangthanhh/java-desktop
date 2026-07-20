package QLTV.Controller;

import QLTV.DTO.BorrowCartItemDTO;
import QLTV.Service.BorrowRecordService;
import QLTV.view.FrmCreateBorrow;
import QLTV.view.FrmSelectBook;
import QLTV.view.FrmSelectMember;
import javax.swing.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

public class CreateBorrowController {

    private FrmCreateBorrow view;
    private BorrowRecordService borrowService;
    private int currentLoggedInUserId;
    private Runnable onSuccessCallback;

    public CreateBorrowController(FrmCreateBorrow view, int currentLoggedInUserId, Runnable onSuccessCallback) {
        this.view = view;
        this.currentLoggedInUserId = currentLoggedInUserId;
        this.borrowService = new BorrowRecordService();
        this.onSuccessCallback = onSuccessCallback;

        initEvents();
        loadInitialData();
    }

    private void loadInitialData() {
        try {
            String newBorrowCode = borrowService.generateNewBorrowId();
            view.setMaLm(newBorrowCode);
        } catch (Exception e) {
            view.showErrorMessage(e.getMessage());
        }

        LocalDate targetDate = LocalDate.now().plusDays(7);
        java.util.Date defaultDate = java.sql.Date.valueOf(targetDate);
        view.setReturnDate(defaultDate);
    }

    private void initEvents() {
        java.awt.Frame parentFrame = (java.awt.Frame) SwingUtilities.getWindowAncestor(view);

        view.getBtnChonHV().addActionListener(e -> {
            FrmSelectMember dialogView = new FrmSelectMember(parentFrame, true);
            new SelectMemberController(dialogView);
            dialogView.setVisible(true);

            if (dialogView.isSelected()) {
                String memberCode = dialogView.getSelectedMaHv();
                String fullName = dialogView.getSelectedTenHv();
                view.setHoiVienInfo(fullName + " - " + memberCode);
            }
        });

        view.getBtnChonSach().addActionListener(e -> {
            FrmSelectBook dialogView = new FrmSelectBook(parentFrame, true);
            new SelectBookController(dialogView);
            dialogView.setVisible(true);

            if (dialogView.isSelected()) {
                String bookCode = dialogView.getSelectedMaSach();
                String title = dialogView.getSelectedTenSach();
                view.setSachInfo(title + " - " + bookCode);
            }
        });

        view.getTblCart().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = view.getSelectedCartRow();
                if (row >= 0) {
                    view.fillCartRowToForm(row);
                }
            }
        });

        view.getBtnAddCart().addActionListener(e -> handleAddCart());
        view.getBtnEditCart().addActionListener(e -> handleEditCart());
        view.getBtnRemoveCart().addActionListener(e -> {
            int row = view.getSelectedCartRow();
            if (row == -1) {
                view.showErrorMessage("Vui lòng chọn dòng sách cần xóa khỏi phiếu!");
                return;
            }
            view.removeRowInCart(row);
        });

        view.getBtnSubmit().addActionListener(e -> handleSubmit());
    }

    private void handleAddCart() {
        String bookCode = view.getSelectedBookCode();
        if (bookCode == null) {
            view.showErrorMessage("Phiếu mượn phải có ít nhất 1 cuốn sách!");
            return;
        }

        String title = view.getSelectedBookName();
        int totalRequire = view.getSelectedQuantity();

        List<BorrowCartItemDTO> cartData = view.getCartData();
        int currentInCart = 0;
        int rowExists = -1;

        for (int i = 0; i < cartData.size(); i++) {
            if (cartData.get(i).getBookId().equalsIgnoreCase(bookCode)) {
                currentInCart = cartData.get(i).getQuantity();
                rowExists = i;
                break;
            }
        }

        try {
            borrowService.validateBorrowQuantity(bookCode, currentInCart, totalRequire);
            if (rowExists != -1) {
                view.updateCartItem(rowExists, new BorrowCartItemDTO(bookCode, title, currentInCart + totalRequire));
            } else {
                view.addCartItem(new BorrowCartItemDTO(bookCode, title, totalRequire));
            }
        } catch (Exception ex) {
            view.showErrorMessage(ex.getMessage());
        }
    }

    private void handleEditCart() {
        int row = view.getSelectedCartRow();
        if (row < 0) {
            view.showErrorMessage("Vui lòng click chọn 1 dòng trong phiếu để sửa!");
            return;
        }
        String bookCode = view.getSelectedBookCode();
        String title = view.getSelectedBookName();
        int totalRequire = view.getSelectedQuantity();

        List<BorrowCartItemDTO> cartData = view.getCartData();
        // Stream API để kiểm tra sách trùng lặp
        boolean isDuplicate = cartData.stream()
                .filter(item -> item.getBookId().equalsIgnoreCase(bookCode))
                .anyMatch(item -> cartData.indexOf(item) != row);

        if (isDuplicate) {
            view.showErrorMessage("Sách này đã tồn tại ở dòng khác! Vui lòng xóa bớt hoặc dùng chức năng Thêm để cộng dồn.");
            return;
        }

        try {
            borrowService.validateBorrowQuantity(bookCode, 0, totalRequire);
            view.updateCartItem(row, new BorrowCartItemDTO(bookCode, title, totalRequire));
            view.clearCartSelection();
        } catch (Exception ex) {
            view.showErrorMessage(ex.getMessage());
        }
    }

    private void handleSubmit() {
        try {
            String borrowId = view.getMaPhieu();
            String memberId = view.getMaHoiVienSelected();
            List<BorrowCartItemDTO> cartData = view.getCartData();

            java.util.Date utilDate = view.getReturnDateInput();
            if (utilDate == null) {
                throw new Exception("Vui lòng chọn ngày trả trên lịch!");
            }
            LocalDate localDueDate = utilDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            borrowService.createBorrowRecord(borrowId, memberId, this.currentLoggedInUserId, localDueDate, cartData);

            view.showMessage("Tạo phiếu mượn thành công!");
            view.dispose();

            if (onSuccessCallback != null) {
                onSuccessCallback.run();
            }
        } catch (Exception ex) {
            view.showErrorMessage(ex.getMessage());
        }
    }
}
