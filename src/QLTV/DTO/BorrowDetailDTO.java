package QLTV.DTO;

public class BorrowDetailDTO {
    private String borrowId;
    private String bookId;
    private int quantity;
    private String bookTitle;
    private String bookImage;

    public BorrowDetailDTO(String borrowId, String bookId, int quantity, String bookTitle, String bookImage) {
        this.borrowId = borrowId;
        this.bookId = bookId;
        this.quantity = quantity;
        this.bookTitle = bookTitle;
        this.bookImage = bookImage;
    }

    public String getBorrowId() { return borrowId; }
    public String getBookId() { return bookId; }
    public int getQuantity() { return quantity; }
    public String getBookTitle() { return bookTitle; }
    public String getBookImage() { return bookImage; }
}