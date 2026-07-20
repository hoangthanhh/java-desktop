package QLTV.Service;

import QLTV.DAO.BookDAO;
import QLTV.Model.Book;
import QLTV.Constant.BookStatusEnum;
import QLTV.Util.DataValidator;
import QLTV.Util.ImageUtil;

import java.io.File;
import java.util.List;

public class BookService {

    private BookDAO bookDAO;

    public BookService() {
        this.bookDAO = new BookDAO();
    }

    public List<Book> getBooksByPage(String keyword, int pageNumber, int rowsPerPage) {
        return bookDAO.selectByPage(keyword, pageNumber, rowsPerPage);
    }

    public Book getBookById(String bookId) {
        return bookDAO.selectById(bookId);
    }

    public List<Book> getAllForCombo() {
        return bookDAO.getAllForCombo();
    }

    public int getTotalPages(String keyword, int rowsPerPage) {
        int totalRows = bookDAO.getTotalRows(keyword);
        return (int) Math.ceil((double) totalRows / rowsPerPage);
    }

    public List<Book> getActiveBooksByPage(String keyword, int pageNumber, int rowsPerPage) {
        return bookDAO.selectActiveByPage(keyword, pageNumber, rowsPerPage);
    }

    public int getTotalActivePages(String keyword, int rowsPerPage) {
        int totalRows = bookDAO.getTotalActiveRows(keyword);
        return (int) Math.ceil((double) totalRows / rowsPerPage);
    }

    public void addBook(Book book) throws Exception {
        validateBookData(book);

        if (bookDAO.isDuplicateId(book.getBookCode())) {
            throw new Exception("Mã sách đã tồn tại trong hệ thống!");
        }

        if (book.getStatus() == BookStatusEnum.INACTIVE) {
            throw new Exception("Chỉ được thêm mới sách ở trạng thái Active!");
        }

        // Xử lý ảnh
        String currentPath = book.getBookImage();
        if (currentPath != null && !currentPath.isEmpty()) {
            String newPath = ImageUtil.saveImage(new File(currentPath));
            book.setBookImage(newPath != null ? newPath : "");
        }

        if (!bookDAO.insert(book)) {
            throw new Exception("Lỗi cơ sở dữ liệu khi thêm sách!");
        }
    }

    public void updateBook(Book book) throws Exception {
        validateBookData(book);

        if (book.getStatus() == BookStatusEnum.INACTIVE) {
            if (bookDAO.isBookCurrentlyBorrowed(book.getBookCode())) {
                throw new Exception("Không thể ngừng sử dụng sách này vì đang có độc giả mượn chưa trả!");
            }
        }

        String currentPath = book.getBookImage();

        if (currentPath != null && !currentPath.isEmpty()) {
            File file = new File(currentPath);
            if (file.exists()) {
                String newPath = ImageUtil.saveImage(file);
                book.setBookImage(newPath);
            }
        }

        if (!bookDAO.update(book)) {
            throw new Exception("Lỗi cơ sở dữ liệu khi cập nhật sách!");
        }
    }

    public void deleteBook(String bookId) throws Exception {
        Book targetBook = bookDAO.selectById(bookId);

        if (targetBook != null) {
            if (targetBook.getStatus() == BookStatusEnum.INACTIVE) {
                throw new Exception("Đầu sách này đã bị ngừng sử dụng từ trước!");
            }
        }

        if (bookDAO.isBookCurrentlyBorrowed(bookId)) {
            throw new Exception("Không thể ngừng sử dụng sách này vì đang có độc giả mượn chưa trả!");
        }

        if (!bookDAO.delete(bookId)) {
            throw new Exception("Lỗi khi chuyển trạng thái sách!");
        }
    }

    private void validateBookData(Book book) throws Exception {

        if (DataValidator.isEmpty(book.getBookCode())
                || DataValidator.isEmpty(book.getTitle())
                || DataValidator.isEmpty(book.getAuthor())) {
            throw new Exception("Vui lòng nhập đầy đủ thông tin bắt buộc!");
        }

        if (!DataValidator.isValidCode(book.getBookCode())) {
            throw new Exception("Mã sách chỉ được chứa chữ và số!");
        }
        
        if (!DataValidator.isValidName(book.getAuthor())) {
            throw new Exception("Định dạng tên tác giả không hợp lệ!");
        }
        
        if (!DataValidator.isValidName(book.getTitle())) {
            throw new Exception("Định dạng tên sách không hợp lệ!");
        }

        if (book.getPublishYear() != 0) {
            if (!DataValidator.isValidPublicationYear(String.valueOf(book.getPublishYear()))) {
                throw new Exception("Năm xuất bản phải từ 1900 đến hiện tại!");
            }
        }

        if (book.getQuantity() < 0) {
            throw new Exception("Số lượng sách không được là số âm!");
        }
    }
}
