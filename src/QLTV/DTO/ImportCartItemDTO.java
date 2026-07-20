
package QLTV.DTO;

/**
 *
 * @author AS
 */
public class ImportCartItemDTO {
    private String bookId;
    private String bookTitle;
    private String author;
    private int quantity;
    private String type; 

    public ImportCartItemDTO(String bookId, String bookTitle, String author, int quantity, String type) {
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.author = author;
        this.quantity = quantity;
        this.type = type;
    }
    public String getBookId() { return bookId; }
    public String getBookTitle() { return bookTitle; }
    public String getAuthor() { return author; }
    public int getQuantity() { return quantity; }
    public String getType() { return type; }
}
