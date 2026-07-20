/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package QLTV.DTO;

/**
 *
 * @author AS
 */
public class BorrowCartItemDTO {

    private String bookId;
    private String bookTitle;
    private int quantity;

    public BorrowCartItemDTO(String bookId, String bookTitle, int quantity) {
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
