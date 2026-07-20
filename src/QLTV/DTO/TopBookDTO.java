package QLTV.DTO;

public class TopBookDTO {
    private String bookId;
    private String bookTitle;
    private int totalBorrows;

    public TopBookDTO(String bookId, String bookTitle, int totalBorrows) {
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.totalBorrows = totalBorrows;
    }

    public String getBookId() { return bookId; }
    public String getBookTitle() { return bookTitle; }
    public int getTotalBorrows() { return totalBorrows; }
}