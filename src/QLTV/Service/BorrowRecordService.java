package QLTV.Service;

import QLTV.DAO.BookDAO;
import QLTV.DAO.BorrowRecordDAO;
import QLTV.Model.Book;
import QLTV.Model.BorrowDetail;
import QLTV.Model.BorrowRecord;
import QLTV.Util.DataValidator;
import QLTV.Util.FineUtil;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BorrowRecordService {
    private static final int MAX_BORROW_PER_BOOK = 2;

    private BorrowRecordDAO borrowDAO;

    public BorrowRecordService() {
        this.borrowDAO = new BorrowRecordDAO();
    }

    public List<Object[]> getBorrowRecordsByPage(String keyword, String statusFilter, int pageNumber, int rowsPerPage) {
        return borrowDAO.selectByPage(keyword, statusFilter, pageNumber, rowsPerPage);
    }

    public int getTotalPages(String keyword,String statusFilter,int rowsPerPage) {
        int totalRows = borrowDAO.getTotalRows(keyword, statusFilter);
        return (int) Math.ceil((double) totalRows / rowsPerPage);
    }

    public List<Object[]> getBorrowDetails(String borrowId) {
        return borrowDAO.getBorrowDetails(borrowId);
    }

    public String generateNewBorrowId() throws Exception{
        int stt = borrowDAO.getNextBorrowNumber();

        if (stt <= 0) {
            throw new Exception("Không thể tạo mã phiếu mượn!");
        }

        return "BR" + stt;
    }

    public void validateBorrowQuantity(String bookId,int currentInCart,int newQuantity) throws Exception {
        int totalRequired = currentInCart + newQuantity;
        if (totalRequired > MAX_BORROW_PER_BOOK) {
            throw new Exception("Tổng số lượng cho đầu sách này vượt quá quy định (tối đa " + MAX_BORROW_PER_BOOK + " quyển)!");
        }

        BookDAO bookDAO = new BookDAO();
        
        // dùng findById
        List<Book> books = bookDAO.selectByPage(bookId, 1, 1);
        if (books.isEmpty()) {
            throw new Exception("Không tìm thấy thông tin sách!");
        }

        int currentStock = books.get(0).getQuantity();
        if (currentStock < totalRequired) {
            throw new Exception("Sách trong kho không đủ! (Chỉ còn " + currentStock + " quyển)");
        }
    }

    public double calculatePenalty(LocalDate dueDate, LocalDate today) {
        return FineUtil.calculateFine(dueDate, today);
    }

    public void createBorrowRecord(String borrowId, String memberId, int accountId, LocalDate dueDate, List<Object[]> cartData) throws Exception {

        if (DataValidator.isEmpty(borrowId)) {
            throw new Exception("Mã lượt mượn không được để trống!");
        }
        if (DataValidator.isEmpty(memberId)) {
            throw new Exception("Vui lòng chọn hội viên!");
        }
        if (cartData == null || cartData.isEmpty()) {
            throw new Exception("Phiếu mượn phải có ít nhất 1 cuốn sách!");
        }
        if (dueDate == null) {
            throw new Exception("Ngày trả không hợp lệ!");
        }
        if (!DataValidator.isValidReturnDate(LocalDate.now(), dueDate)) {
            throw new Exception("Hạn trả phải lớn hơn hoặc bằng ngày mượn!");
        }

        BorrowRecord record = new BorrowRecord();
        record.setBorrowId(borrowId);
        record.setMemberId(memberId);
        record.setAccountId(accountId);
        record.setBorrowDate(LocalDate.now());
        record.setDueDate(dueDate); 

        List<BorrowDetail> details = new ArrayList<>();
        for (Object[] row : cartData) {
            details.add(new BorrowDetail(borrowId, row[0].toString(), Integer.parseInt(row[2].toString())));
        }

        if (!borrowDAO.createBorrowTransaction(record, details)) {
            throw new Exception("Có lỗi hệ thống khi tạo phiếu mượn!");
        }
    }

    public void returnBook(String borrowId, LocalDate returnDate, double fine) throws Exception {
        if (!borrowDAO.returnBookTransaction(borrowId, returnDate, fine)) {
            throw new Exception("Có lỗi hệ thống khi nhận trả sách!");
        }
    }
}