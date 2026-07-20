package QLTV.Controller;

import QLTV.DTO.BorrowDetailDTO;
import QLTV.DTO.BorrowRecordDTO;
import QLTV.Constant.BorrowStatusEnum;
import QLTV.Service.BorrowRecordService;
import QLTV.view.FrmBorrowDetail;
import QLTV.view.FrmBorrowRecord;
import QLTV.view.FrmCreateBorrow;
import javax.swing.*;
import java.time.LocalDate;
import java.util.List;

public class BorrowRecordController {

    private FrmBorrowRecord view;
    private BorrowRecordService borrowService;

    private int currentPage = 1;
    private final int rowsPerPage = 10;
    private int totalPages = 1;
    private String currentKeyword = "";
    private String currentStatusFilter = "Tất cả";

    private static final int COL_BORROW_ID = 1;
    private static final int COL_MEMBER_NAME = 3;
    private static final int COL_DUE_DATE = 6;
    private static final int COL_STATUS = 9;

    private int currentLoggedInUserId;

    public BorrowRecordController(FrmBorrowRecord view, int currentLoggedInUserId) {
        this.view = view;
        this.currentLoggedInUserId = currentLoggedInUserId;
        this.borrowService = new BorrowRecordService();

        initEvents();
        loadTableData();
    }

    private void initEvents() {
        view.getBtnTim().addActionListener(e -> {
            currentKeyword = view.getKeyword();
            currentStatusFilter = view.getStatusFilter();
            currentPage = 1;
            loadTableData();
        });

        view.getBtnReset().addActionListener(e -> {
            view.resetKeyword();
            view.resetStatusFilter();
            view.getBtnTim().doClick();
        });

        view.getBtnTrangTruoc().addActionListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                loadTableData();
            }
        });

        view.getBtnTrangSau().addActionListener(e -> {
            if (currentPage < totalPages) {
                currentPage++;
                loadTableData();
            }
        });

        view.getBtnTaoPhieu().addActionListener(e -> handleShowCreateDialog());
        view.getBtnNhanTra().addActionListener(e -> handleReturnBook());
        view.getBtnChiTiet().addActionListener(e -> handleShowDetail());
    }

    private void loadTableData() {
        try {
            totalPages = borrowService.getTotalPages(currentKeyword, currentStatusFilter, rowsPerPage);
            if (totalPages == 0) {
                totalPages = 1;
            }
            if (currentPage > totalPages) {
                currentPage = totalPages;
            }

            view.updatePaginationLabel(currentPage, totalPages);

            List<BorrowRecordDTO> borrowRecords = borrowService.getBorrowRecordsByPage(
                    currentKeyword, currentStatusFilter, currentPage, rowsPerPage);

            view.showTableData(borrowRecords, currentPage, rowsPerPage);
        } catch (Exception ex) {
            view.showErrorMessage("Lỗi tải dữ liệu: " + ex.getMessage());
        }
    }

    private void handleShowCreateDialog() {
        java.awt.Frame parentFrame = (java.awt.Frame) SwingUtilities.getWindowAncestor(view);
        FrmCreateBorrow createView = new FrmCreateBorrow(parentFrame);
        new CreateBorrowController(createView, this.currentLoggedInUserId, () -> loadTableData());
        createView.setVisible(true);
    }

    private void handleReturnBook() {
        int selectedRow = view.getSelectedRow();
        if (selectedRow < 0) {
            view.showErrorMessage("Vui lòng chọn 1 Phiếu đang mượn!");
            return;
        }

        String currentStatus = view.getSelectedValueAt(COL_STATUS);
        if (currentStatus.equalsIgnoreCase(BorrowStatusEnum.RETURNED.getDescription())) {
            view.showErrorMessage("Phiếu này đã được trả sách hoàn tất!");
            return;
        }

        String borrowId = view.getSelectedValueAt(COL_BORROW_ID);
        LocalDate dueDate = LocalDate.parse(view.getSelectedValueAt(COL_DUE_DATE));
        LocalDate today = LocalDate.now();
        double penaltyFee = borrowService.calculatePenalty(dueDate, today);

        String notificationMsg = "Bạn có xác nhận nhận trả phiếu " + borrowId + " không?\n";
        if (penaltyFee > 0) {
            notificationMsg += "CẢNH BÁO: Khách trả trễ hạn.\nTiền phạt dự kiến: " + String.format("%,.0f VNĐ", penaltyFee);
        } else {
            notificationMsg += "Khách trả đúng hạn. Tiền phạt: 0 VNĐ.";
        }

        if (view.showConfirmDialog(notificationMsg, "Xác nhận Nhận trả") == JOptionPane.YES_OPTION) {
            try {
                borrowService.returnBook(borrowId, today, penaltyFee);
                view.showMessage("Trả sách thành công!");
                loadTableData();
            } catch (Exception ex) {
                view.showErrorMessage("Lỗi: " + ex.getMessage());
            }
        }
    }

    private void handleShowDetail() {
        int selectedRow = view.getSelectedRow();
        if (selectedRow < 0) {
            view.showErrorMessage("Vui lòng chọn 1 Phiếu mượn trên bảng để xem chi tiết!");
            return;
        }

        String borrowId = view.getSelectedValueAt(COL_BORROW_ID);
        String memberName = view.getSelectedValueAt(COL_MEMBER_NAME);

        List<BorrowDetailDTO> borrowDetails = borrowService.getBorrowDetails(borrowId);
        if (borrowDetails == null || borrowDetails.isEmpty()) {
            view.showErrorMessage("Không tìm thấy dữ liệu chi tiết!");
            return;
        }

        java.awt.Frame parentFrame = (java.awt.Frame) SwingUtilities.getWindowAncestor(view);
        new FrmBorrowDetail(parentFrame, borrowId, memberName, borrowDetails).setVisible(true);
    }
}
