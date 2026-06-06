package QLTV.Controller;

import QLTV.Model.Book;
import QLTV.Model.ImportDetail;
import QLTV.Model.ImportReceipt;
import QLTV.Service.ImportReceiptService;
import QLTV.Service.BookService;
import QLTV.Util.DataValidator;
import QLTV.view.FrmCreateImport;
import QLTV.view.FrmSelectBook;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CreateImportController {

    private FrmCreateImport view;
    private ImportReceiptService importService;
    private BookService bookService;

    private int currentLoggedInUserId;
    private Runnable onSuccessCallback;
    private Map<String, Book> pendingNewBooks;

    public CreateImportController(FrmCreateImport view, int currentLoggedInUserId, Runnable onSuccessCallback) {
        this.view = view;
        this.currentLoggedInUserId = currentLoggedInUserId;
        this.importService = new ImportReceiptService();
        this.bookService = new BookService();
        this.onSuccessCallback = onSuccessCallback;
        this.pendingNewBooks = new HashMap<>();

        initEvents();
        loadInitialData();
    }

    private void loadInitialData() {
        try {
            String newMaPn = importService.generateReceiptId();
            view.setMaPn(newMaPn);
        } catch (Exception e) {
            view.showErrorMessage(e.getMessage());
        }
    }

    private void initEvents() {
        // 1. CLICK BẢNG: FILL FORM 
        view.getTblCart().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int selectedRow = view.getTblCart().getSelectedRow();
                if (selectedRow >= 0) {
                    String maSach = view.getTblCart().getValueAt(selectedRow, 0).toString();
                    String tenSach = view.getTblCart().getValueAt(selectedRow, 1).toString();
                    String tacGia = view.getTblCart().getValueAt(selectedRow, 2).toString();
                    String soLuong = view.getTblCart().getValueAt(selectedRow, 3).toString();
                    String loai = view.getTblCart().getValueAt(selectedRow, 4).toString();

                    view.getTxtSoLuongNhap().setText(soLuong);

                    if (loai.equalsIgnoreCase("Mới")) {
                        view.getRadSachMoi().setSelected(true);
                        view.toggleInputFields(true);
                        view.getTxtMaSachMoi().setText(maSach);
                        view.getTxtTenSachMoi().setText(tenSach);
                        view.getTxtTacGia().setText(tacGia);

                        Book b = pendingNewBooks.get(maSach);
                        if (b != null) {
                            view.getTxtTheLoai().setText(b.getCategory());
                            view.getTxtNamXb().setText(b.getPublishYear() == 0 ? "" : String.valueOf(b.getPublishYear()));
                            view.getTxtAnhSach().setText(b.getBookImage());
                        }
                    } else {
                        view.getRadSachCu().setSelected(true);
                        view.toggleInputFields(false);
                        view.setSachSanCoInfo(tenSach + " - " + maSach);
                    }
                }
            }
        });

        // CHỌN SÁCH CÓ SẴN
        view.getBtnChonSach().addActionListener(e -> {
            java.awt.Frame parentFrame = (java.awt.Frame) SwingUtilities.getWindowAncestor(view);
            FrmSelectBook dialogView = new FrmSelectBook(parentFrame, true);
            new SelectBookController(dialogView);
            dialogView.setVisible(true);

            if (dialogView.isSelected()) {
                String maSach = dialogView.getSelectedMaSach();
                String tenSach = dialogView.getSelectedTenSach();
                view.setSachSanCoInfo(tenSach + " - " + maSach);
            }
        });

        // NÚT CHỌN ẢNH SÁCH MỚI
        view.getBtnChonAnh().addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new FileNameExtensionFilter("Hình ảnh", "jpg", "png"));
            if (fileChooser.showOpenDialog(view) == JFileChooser.APPROVE_OPTION) {
                view.getTxtAnhSach().setText(fileChooser.getSelectedFile().getAbsolutePath());
            }
        });

        // 2. NÚT THÊM VÀO GIỎ (phiếu)
        view.getBtnAddCart().addActionListener(e -> {
            boolean isNewBook = view.isNewBookMode();
            String maSach = "", tenSach = "", tacGia = "", loai = "";
            int soLuong = 0;

            String soLuongStr = view.getSoLuongNhap();
            if (!DataValidator.isInteger(soLuongStr)) {
                view.showWarningMessage("Số lượng nhập phải là một số nguyên hợp lệ!");
                return;
            }
            soLuong = Integer.parseInt(soLuongStr);

            if (isNewBook) {
                maSach = view.getMaSachMoi();
                tenSach = view.getTenSachMoi();
                tacGia = view.getTacGia();
                String namXbStr = view.getNamXb();
                loai = "Mới";

                try {
                    importService.validateNewBookForImport(maSach, tenSach, tacGia, namXbStr, soLuong);

                    String theLoai = view.getTheLoai();
                    String anhAbsolute = view.getAnhSach();
                    int namXb = DataValidator.isEmpty(namXbStr) ? 0 : Integer.parseInt(namXbStr);

                    Book newB = new Book(maSach, tenSach, tacGia, namXb, theLoai, 0, anhAbsolute, 1);
                    pendingNewBooks.put(maSach, newB);

                } catch (Exception ex) {
                    view.showWarningMessage(ex.getMessage());
                    return;
                }
            } else {
                String selectedCode = view.getSelectedBookCode();
                if (selectedCode == null || selectedCode.isEmpty()) {
                    view.showWarningMessage("Vui lòng click nút chọn để chọn sách từ hệ thống!");
                    return;
                }

                maSach = selectedCode;
                tenSach = view.getSelectedBookName();
                loai = "Sẵn có";

                try {
                    importService.validateExistingBookForImport(soLuong);
                    List<Book> listBooks = bookService.getBooksByPage(maSach, 1, 1);
                    tacGia = !listBooks.isEmpty() ? listBooks.get(0).getAuthor() : "Không rõ";
                } catch (Exception ex) {
                    view.showWarningMessage(ex.getMessage());
                    return;
                }
            }

            DefaultTableModel cartModel = (DefaultTableModel) view.getTblCart().getModel();
            boolean exists = false;
            for (int i = 0; i < cartModel.getRowCount(); i++) {
                if (cartModel.getValueAt(i, 0).toString().equalsIgnoreCase(maSach)) {
                    int oldSl = Integer.parseInt(cartModel.getValueAt(i, 3).toString());
                    cartModel.setValueAt(oldSl + soLuong, i, 3);
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                cartModel.addRow(new Object[]{maSach, tenSach, tacGia, soLuong, loai});
            }

            view.getTxtSoLuongNhap().setText("1");
        });

        // 3. NÚT CẬP NHẬT DÒNG ĐANG CHỌN
        view.getBtnEditCart().addActionListener(e -> {
            int selectedRow = view.getSelectedCartRow();

            if (selectedRow == -1) {
                view.showWarningMessage("Vui lòng click chọn một dòng trong giỏ hàng để cập nhật!");
                return;
            }

            boolean isNewBook = view.isNewBookMode();
            String maSach = "", tenSach = "", tacGia = "", loai = "";
            int soLuong = 0;

            String soLuongStr = view.getSoLuongNhap();
            if (!DataValidator.isInteger(soLuongStr)) {
                view.showWarningMessage("Số lượng nhập phải là số nguyên hợp lệ!");
                return;
            }
            soLuong = Integer.parseInt(soLuongStr);

            String oldMaSach = view.getTblCart().getValueAt(selectedRow, 0).toString();
            String oldLoai = view.getTblCart().getValueAt(selectedRow, 4).toString();

            if (isNewBook) {
                maSach = view.getMaSachMoi();
                tenSach = view.getTenSachMoi();
                tacGia = view.getTacGia();
                String namXbStr = view.getNamXb();
                loai = "Mới";

                try {
                    importService.validateNewBookForImport(maSach, tenSach, tacGia, namXbStr, soLuong);

                    String theLoai = view.getTheLoai();
                    String anhAbsolute = view.getAnhSach();
                    int namXb = DataValidator.isEmpty(namXbStr) ? 0 : Integer.parseInt(namXbStr);

                    if (oldLoai.equalsIgnoreCase("Mới") && !oldMaSach.equalsIgnoreCase(maSach)) {
                        pendingNewBooks.remove(oldMaSach);
                    }

                    Book newB = new Book(maSach, tenSach, tacGia, namXb, theLoai, 0, anhAbsolute, 1);
                    pendingNewBooks.put(maSach, newB);
                } catch (Exception ex) {
                    view.showWarningMessage(ex.getMessage());
                    return;
                }
            } else {
                String selectedCode = view.getSelectedBookCode();
                if (selectedCode == null || selectedCode.isEmpty()) {
                    view.showWarningMessage("Vui lòng click nút chọn để chọn sách từ hệ thống!");
                    return;
                }

                maSach = selectedCode;
                tenSach = view.getSelectedBookName();
                loai = "Sẵn có";

                try {
                    importService.validateExistingBookForImport(soLuong);
                    List<Book> listBooks = bookService.getBooksByPage(maSach, 1, 1);
                    tacGia = !listBooks.isEmpty() ? listBooks.get(0).getAuthor() : "Không rõ";
                } catch (Exception ex) {
                    view.showWarningMessage(ex.getMessage());
                    return;
                }

                if (oldLoai.equalsIgnoreCase("Mới")) {
                    pendingNewBooks.remove(oldMaSach);
                }
            }

            DefaultTableModel cartModel = (DefaultTableModel) view.getTblCart().getModel();

            for (int i = 0; i < cartModel.getRowCount(); i++) {
                if (i != selectedRow && cartModel.getValueAt(i, 0).toString().equalsIgnoreCase(maSach)) {
                    view.showWarningMessage("Mã sách bạn vừa sửa đã tồn tại ở một dòng khác! Vui lòng xóa bớt và cộng dồn số lượng.");
                    return;
                }
            }

            cartModel.setValueAt(maSach, selectedRow, 0);
            cartModel.setValueAt(tenSach, selectedRow, 1);
            cartModel.setValueAt(tacGia, selectedRow, 2);
            cartModel.setValueAt(soLuong, selectedRow, 3);
            cartModel.setValueAt(loai, selectedRow, 4);

            view.clearCartSelection();
        });

        // 4. XÓA DÒNG KHỎI GIỎ HÀNG
        view.getBtnRemoveCart().addActionListener(e -> {
            int selectedRow = view.getSelectedCartRow();
            if (selectedRow == -1) {
                view.showWarningMessage("Vui lòng chọn dòng sách cần xóa khỏi phiếu!");
                return;
            }

            String maSachXoa = view.getTblCart().getValueAt(selectedRow, 0).toString();
            String loai = view.getTblCart().getValueAt(selectedRow, 4).toString();

            if (loai.equalsIgnoreCase("Mới")) {
                pendingNewBooks.remove(maSachXoa);
            }

            view.removeRowInCart(selectedRow);
        });

        // NÚT LƯU PHIẾU NHẬP
        view.getBtnSubmit().addActionListener(e -> {
            try {
                String maPn = view.getMaPn();

                ImportReceipt record = new ImportReceipt(maPn, LocalDate.now(), this.currentLoggedInUserId);

                List<ImportDetail> details = new ArrayList<>();
                List<Book> newBooksToInsert = new ArrayList<>();
                DefaultTableModel cartModel = (DefaultTableModel) view.getTblCart().getModel();

                for (int i = 0; i < cartModel.getRowCount(); i++) {
                    String maSach = cartModel.getValueAt(i, 0).toString();
                    int soLuong = Integer.parseInt(cartModel.getValueAt(i, 3).toString());
                    String loai = cartModel.getValueAt(i, 4).toString();

                    details.add(new ImportDetail(maPn, maSach, soLuong));

                    if (loai.equalsIgnoreCase("Mới") && pendingNewBooks.containsKey(maSach)) {
                        newBooksToInsert.add(pendingNewBooks.get(maSach));
                    }
                }

                importService.createImportReceipt(record, details, newBooksToInsert);

                view.showMessage("Lưu phiếu nhập kho thành công!");
                view.dispose();

                if (onSuccessCallback != null) {
                    onSuccessCallback.run();
                }

            } catch (Exception ex) {
                view.showErrorMessage(ex.getMessage());
            }
        });
    }
}
