package QLTV.Controller;

import QLTV.Model.Book;
import QLTV.Service.BookService;
import QLTV.Util.DataValidator;
import QLTV.view.FrmBook;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.List;

public class BookController {

    private FrmBook view;
    private BookService bookService;

    private int currentPage = 1;
    private final int rowsPerPage = 10;
    private int totalPages = 1;
    private String currentKeyword = "";

    public BookController(FrmBook view) {
        this.view = view;
        this.bookService = new BookService();

        initEvents();
        loadTableData();
    }

    private void initEvents() {
        view.getBtnThem().addActionListener(e -> handleAdd());
        view.getBtnSua().addActionListener(e -> handleUpdate());
        view.getBtnXoa().addActionListener(e -> handleDelete());
        view.getBtnReset().addActionListener(e -> handleReset());

        view.getBtnTim().addActionListener(e -> handleSearch());
        view.getBtnTrangTruoc().addActionListener(e -> handlePrevPage());
        view.getBtnTrangSau().addActionListener(e -> handleNextPage());

        view.getBtnChonAnh().addActionListener(e -> handleChooseImage());
        view.getBtnChiTiet().addActionListener(e -> handleShowDetail());

        view.addTableMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    int row = view.getSelectedRow();
                    if (row >= 0) view.fillForm(row);
                }
            }
        });
    }

    private void loadTableData() {
        try {
            totalPages = bookService.getTotalPages(currentKeyword, rowsPerPage);
            if (totalPages == 0) totalPages = 1;
            if (currentPage > totalPages) currentPage = totalPages;

            view.updatePaginationLabel(currentPage, totalPages);

            List<Book> listBook = bookService.getBooksByPage(currentKeyword, currentPage, rowsPerPage);

            view.showTableData(listBook, currentPage, rowsPerPage);

        } catch (Exception ex) {
            view.showErrorMessage("Lỗi tải dữ liệu: " + ex.getMessage());
        }
    }

    private Book getBookFromForm() throws Exception {
        Book book = new Book();
        book.setBookCode(view.getMaSach());
        book.setTitle(view.getTenSach());
        book.setAuthor(view.getTacGia());
        book.setCategory(view.getTheLoai());
        book.setBookImage(view.getAnhSach());
        book.setStatus(view.getTrangThai()); // Lấy trạng thái từ UI

        String publishYearStr = view.getNamXB();
        if (!DataValidator.isEmpty(publishYearStr)) {
            if (!DataValidator.isInteger(publishYearStr)) throw new Exception("Năm xuất bản phải là số nguyên!");
            book.setPublishYear(Integer.parseInt(publishYearStr));
        } else {
            book.setPublishYear(0); 
        }

        String quantityStr = view.getSoLuong();
        if (!DataValidator.isEmpty(quantityStr)) {
            if (!DataValidator.isInteger(quantityStr)) throw new Exception("Số lượng nhập kho phải là số!");
            book.setQuantity(Integer.parseInt(quantityStr));
        } else {
            book.setQuantity(-1); 
        }

        return book;
    }

    private void handleAdd() {
        try {
            Book book = getBookFromForm();
            bookService.addBook(book); 
            
            view.showMessage("Thêm sách thành công!");
            handleReset();
            loadTableData();
        } catch (Exception ex) {
            view.showErrorMessage(ex.getMessage());
        }
    }

    private void handleUpdate() {
        String selectedMaSach = view.getSelectedMaSach();
        if (selectedMaSach == null) {
            view.showErrorMessage("Vui lòng chọn một cuốn sách dưới bảng để cập nhật!");
            return;
        }
        try {
            Book book = getBookFromForm();
            book.setBookCode(selectedMaSach);
            
            bookService.updateBook(book); 
            
            view.showMessage("Cập nhật sách thành công!");
            handleReset();
            loadTableData();
        } catch (Exception ex) {
            view.showErrorMessage(ex.getMessage());
        }
    }

    private void handleDelete() {
        String selectedMaSach = view.getSelectedMaSach();
        if (selectedMaSach == null) {
            view.showErrorMessage("Vui lòng chọn sách để thao tác!");
            return;
        }
        
        int confirm = view.showConfirmDialog("Xác nhận ngừng sử dụng sách này?", "Xác nhận");
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                bookService.deleteBook(selectedMaSach);
                view.showMessage("Đã chuyển sách sang trạng thái Ngừng sử dụng!");
                handleReset();
                loadTableData();
            } catch (Exception ex) {
                // Exception "Đã ngừng sử dụng từ trước" sẽ được hứng tại đây
                view.showErrorMessage(ex.getMessage());
            }
        }
    }

    private void handleReset() {
        view.clearForm();
    }

    private void handleChooseImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Chọn ảnh bìa sách");
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Hình ảnh (JPG, JPEG, PNG)", "jpg", "jpeg", "png");
        fileChooser.setFileFilter(filter);

        int result = fileChooser.showOpenDialog(view);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            if (selectedFile == null) {
                view.showErrorMessage("Chưa chọn file!");
                return;
            }

            String name = selectedFile.getName().toLowerCase();
            if (!name.endsWith(".jpg") && !name.endsWith(".jpeg") && !name.endsWith(".png")) {
                view.showErrorMessage("Chỉ được chọn file JPG hoặc PNG!");
                return;
            }

            view.setAnhSach(selectedFile.getAbsolutePath());
        }
    }

    private void handleShowDetail() {
        String selectedMaSach = view.getSelectedMaSach();
        if (selectedMaSach == null) {
            view.showErrorMessage("Vui lòng chọn một cuốn sách trong bảng để xem chi tiết!");
            return;
        }
        try {
            Book currentBook = getBookFromForm();
            java.awt.Frame parentFrame = (java.awt.Frame) SwingUtilities.getWindowAncestor(view);
            QLTV.view.FrmBookDetail detailDialog = new QLTV.view.FrmBookDetail(parentFrame, currentBook);
            detailDialog.setVisible(true);
        } catch (Exception ex) {
            view.showErrorMessage(ex.getMessage());
        }
    }

    private void handleSearch() {
        currentKeyword = view.getKeyword();
        currentPage = 1;
        loadTableData();
    }

    private void handlePrevPage() {
        if (currentPage > 1) {
            currentPage--;
            loadTableData();
        }
    }

    private void handleNextPage() {
        if (currentPage < totalPages) {
            currentPage++;
            loadTableData();
        }
    }
}