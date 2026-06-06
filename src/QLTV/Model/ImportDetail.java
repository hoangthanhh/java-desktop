package QLTV.Model;

public class ImportDetail {

    private String receiptId;    //ma_pn
    private String bookId;      // masach
    private int quantity;       // soluong

    public ImportDetail() {
    }

    public ImportDetail(String receiptId, String bookId, int quantity) {
        this.receiptId = receiptId;
        this.bookId = bookId;
        this.quantity = quantity;
    }

    public String getReceiptId() {
        return receiptId;
    }

    public void setReceiptId(String receiptId) {
        this.receiptId = receiptId;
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
