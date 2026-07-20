
package QLTV.DTO;

public class ImportDetailDTO {

    private String bookId;
    private String bookTitle;
    private int quantity;

    public ImportDetailDTO(String bookId, String bookTitle, int quantity) {
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.quantity = quantity;
    }

    public String getBookId() {
        return bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public int getQuantity() {
        return quantity;
    }
}
