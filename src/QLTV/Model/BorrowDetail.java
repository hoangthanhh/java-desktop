package QLTV.Model;

public class BorrowDetail {

    private String borrowId;        // ma_lm
    private String bookId;          // masach
    private int quantity;           // soluong

    public BorrowDetail() {
    }

    public BorrowDetail(String borrowId, String bookId, int quantity) {
        this.borrowId = borrowId;
        this.bookId = bookId;
        this.quantity = quantity;
    }

    public String getBorrowId() {
        return borrowId;
    }

    public void setBorrowId(String borrowId) {
        this.borrowId = borrowId;
    }

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
