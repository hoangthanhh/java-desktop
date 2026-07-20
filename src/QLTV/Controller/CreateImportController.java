package QLTV.Controller;

import QLTV.Constant.BookStatusEnum;
import QLTV.DTO.ImportCartItemDTO;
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
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CreateImportController {

    private FrmCreateImport view;
    private ImportReceiptService importService;
    private BookService bookService;

    private int currentLoggedInUserId;
    private Runnable onSuccessCallback;
    private Map<String, Book> pendingNewBooks;

    private static final String TYPE_NEW = "Mới";
    private static final String TYPE_EXISTING = "Sẵn có";
    private static final String AUTHOR_UNKNOWN = "Không rõ";
    private static final String DEFAULT_QUANTITY = "1";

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
            String newReceiptId = importService.generateReceiptId();
            view.setMaPn(newReceiptId);
        } catch (Exception e) {
            view.showErrorMessage(e.getMessage());
        }
    }

    private void initEvents() {
        view.getTblCart().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int selectedRow = view.getTblCart().getSelectedRow();
                if (selectedRow >= 0) {
                    List<ImportCartItemDTO> cartData = view.getCartData();
                    ImportCartItemDTO item = cartData.get(selectedRow);

                    view.getTxtSoLuongNhap().setText(String.valueOf(item.getQuantity()));

                    if (item.getType().equalsIgnoreCase(TYPE_NEW)) {
                        view.getRadSachMoi().setSelected(true);
                        view.toggleInputFields(true);
                        view.getTxtMaSachMoi().setText(item.getBookId());
                        view.getTxtTenSachMoi().setText(item.getBookTitle());
                        view.getTxtTacGia().setText(item.getAuthor());

                        Book b = pendingNewBooks.get(item.getBookId());
                        if (b != null) {
                            view.getTxtTheLoai().setText(b.getCategory());
                            view.getTxtNamXb().setText(b.getPublishYear() == 0 ? "" : String.valueOf(b.getPublishYear()));
                            view.getTxtAnhSach().setText(b.getBookImage());
                        }
                    } else {
                        view.getRadSachCu().setSelected(true);
                        view.toggleInputFields(false);
                        view.setSachSanCoInfo(item.getBookTitle() + " - " + item.getBookId());
                    }
                }
            }
        });

        view.getBtnChonSach().addActionListener(e -> {
            java.awt.Frame parentFrame = (java.awt.Frame) SwingUtilities.getWindowAncestor(view);
            FrmSelectBook dialogView = new FrmSelectBook(parentFrame, true);
            new SelectBookController(dialogView);
            dialogView.setVisible(true);

            if (dialogView.isSelected()) {
                view.setSachSanCoInfo(dialogView.getSelectedTenSach() + " - " + dialogView.getSelectedMaSach());
            }
        });

        view.getBtnChonAnh().addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new FileNameExtensionFilter("Hình ảnh", "jpg", "png"));
            if (fileChooser.showOpenDialog(view) == JFileChooser.APPROVE_OPTION) {
                view.getTxtAnhSach().setText(fileChooser.getSelectedFile().getAbsolutePath());
            }
        });

        view.getBtnAddCart().addActionListener(e -> handleAddCart());
        view.getBtnEditCart().addActionListener(e -> handleEditCart());

        view.getBtnRemoveCart().addActionListener(e -> {
            int selectedRow = view.getSelectedCartRow();
            if (selectedRow == -1) {
                view.showWarningMessage("Vui lòng chọn dòng sách cần xóa khỏi phiếu!");
                return;
            }

            ImportCartItemDTO itemToRemove = view.getCartData().get(selectedRow);
            if (itemToRemove.getType().equalsIgnoreCase(TYPE_NEW)) {
                pendingNewBooks.remove(itemToRemove.getBookId());
            }
            view.removeRowInCart(selectedRow);
        });

        view.getBtnSubmit().addActionListener(e -> handleSubmit());
    }

    private void handleAddCart() {
        boolean isNewBook = view.isNewBookMode();
        String bookId, title, author, type;
        int quantity;

        String qtyStr = view.getSoLuongNhap();
        if (!DataValidator.isInteger(qtyStr)) {
            view.showWarningMessage("Số lượng nhập phải là một số nguyên hợp lệ!");
            return;
        }
        quantity = Integer.parseInt(qtyStr);

        if (isNewBook) {
            bookId = view.getMaSachMoi();
            title = view.getTenSachMoi();
            author = view.getTacGia();
            String yearStr = view.getNamXb();
            type = TYPE_NEW;

            try {
                importService.validateNewBookForImport(bookId, title, author, yearStr, quantity);
                int publishYear = DataValidator.isEmpty(yearStr) ? 0 : Integer.parseInt(yearStr);

                Book newBook = new Book(bookId, title, author, publishYear, view.getTheLoai(), 0, view.getAnhSach(), BookStatusEnum.ACTIVE);
                pendingNewBooks.put(bookId, newBook);
            } catch (Exception ex) {
                view.showWarningMessage(ex.getMessage());
                return;
            }
        } else {
            bookId = view.getSelectedBookCode();
            if (bookId == null || bookId.isEmpty()) {
                view.showWarningMessage("Vui lòng click nút chọn để chọn sách từ hệ thống!");
                return;
            }
            title = view.getSelectedBookName();
            type = TYPE_EXISTING;

            try {
                importService.validateExistingBookForImport(quantity);
                Book book = bookService.getBookById(bookId);
                author = (book != null) ? book.getAuthor() : AUTHOR_UNKNOWN;
            } catch (Exception ex) {
                view.showWarningMessage(ex.getMessage());
                return;
            }
        }

        List<ImportCartItemDTO> cartData = view.getCartData();

        // Dùng Stream kiểm tra xem sách đã có trong giỏ chưa
        boolean exists = cartData.stream().anyMatch(item -> item.getBookId().equalsIgnoreCase(bookId));

        if (exists) {
            for (int i = 0; i < cartData.size(); i++) {
                if (cartData.get(i).getBookId().equalsIgnoreCase(bookId)) {
                    int updatedQty = cartData.get(i).getQuantity() + quantity;
                    view.updateCartItem(i, new ImportCartItemDTO(bookId, title, author, updatedQty, type));
                    break;
                }
            }
        } else {
            view.addCartItem(new ImportCartItemDTO(bookId, title, author, quantity, type));
        }

        view.getTxtSoLuongNhap().setText(DEFAULT_QUANTITY);
    }

    private void handleEditCart() {
        int selectedRow = view.getSelectedCartRow();
        if (selectedRow == -1) {
            view.showWarningMessage("Vui lòng click chọn một dòng trong giỏ hàng để cập nhật!");
            return;
        }

        boolean isNewBook = view.isNewBookMode();
        String bookId, title, author, type;
        int quantity;

        String qtyStr = view.getSoLuongNhap();
        if (!DataValidator.isInteger(qtyStr)) {
            view.showWarningMessage("Số lượng nhập phải là số nguyên hợp lệ!");
            return;
        }
        quantity = Integer.parseInt(qtyStr);

        List<ImportCartItemDTO> cartData = view.getCartData();
        ImportCartItemDTO oldItem = cartData.get(selectedRow);

        if (isNewBook) {
            bookId = view.getMaSachMoi();
            title = view.getTenSachMoi();
            author = view.getTacGia();
            String yearStr = view.getNamXb();
            type = TYPE_NEW;

            try {
                importService.validateNewBookForImport(bookId, title, author, yearStr, quantity);
                int publishYear = DataValidator.isEmpty(yearStr) ? 0 : Integer.parseInt(yearStr);

                if (oldItem.getType().equalsIgnoreCase(TYPE_NEW) && !oldItem.getBookId().equalsIgnoreCase(bookId)) {
                    pendingNewBooks.remove(oldItem.getBookId());
                }

                pendingNewBooks.put(bookId, new Book(bookId, title, author, publishYear, view.getTheLoai(), 0, view.getAnhSach(), BookStatusEnum.ACTIVE));
            } catch (Exception ex) {
                view.showWarningMessage(ex.getMessage());
                return;
            }
        } else {
            bookId = view.getSelectedBookCode();
            if (bookId == null || bookId.isEmpty()) {
                view.showWarningMessage("Vui lòng click nút chọn để chọn sách từ hệ thống!");
                return;
            }
            title = view.getSelectedBookName();
            type = TYPE_EXISTING;

            try {
                importService.validateExistingBookForImport(quantity);
                Book book = bookService.getBookById(bookId);
                author = (book != null) ? book.getAuthor() : AUTHOR_UNKNOWN;
            } catch (Exception ex) {
                view.showWarningMessage(ex.getMessage());
                return;
            }

            if (oldItem.getType().equalsIgnoreCase(TYPE_NEW)) {
                pendingNewBooks.remove(oldItem.getBookId());
            }
        }

        boolean isDuplicate = cartData.stream()
                .filter(item -> item.getBookId().equalsIgnoreCase(bookId))
                .anyMatch(item -> cartData.indexOf(item) != selectedRow);

        if (isDuplicate) {
            view.showWarningMessage("Mã sách bạn vừa sửa đã tồn tại ở một dòng khác! Vui lòng xóa bớt và cộng dồn số lượng.");
            return;
        }

        view.updateCartItem(selectedRow, new ImportCartItemDTO(bookId, title, author, quantity, type));
        view.clearCartSelection();
    }

    private void handleSubmit() {
        try {
            String receiptId = view.getMaPn();
            ImportReceipt record = new ImportReceipt(receiptId, LocalDate.now(), this.currentLoggedInUserId);

            List<ImportCartItemDTO> cartData = view.getCartData();

            // Map từ CartDTO sang Detail Model
            List<ImportDetail> details = cartData.stream()
                    .map(item -> new ImportDetail(receiptId, item.getBookId(), item.getQuantity()))
                    .collect(Collectors.toList());

            // Lọc ra các sách mới cần thêm vào database
            List<Book> newBooksToInsert = cartData.stream()
                    .filter(item -> item.getType().equalsIgnoreCase(TYPE_NEW) && pendingNewBooks.containsKey(item.getBookId()))
                    .map(item -> pendingNewBooks.get(item.getBookId()))
                    .collect(Collectors.toList());

            importService.createImportReceipt(record, details, newBooksToInsert);

            view.showMessage("Lưu phiếu nhập kho thành công!");
            view.dispose();

            if (onSuccessCallback != null) {
                onSuccessCallback.run();
            }
        } catch (Exception ex) {
            view.showErrorMessage(ex.getMessage());
        }
    }
}
