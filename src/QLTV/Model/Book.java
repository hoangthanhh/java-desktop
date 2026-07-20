package QLTV.Model;

import QLTV.Constant.BookStatusEnum;

public class Book {

    private String bookCode;          // masach
    private String title;           // tensach
    private String author;          // tacgia
    private int publishYear;        // namxb
    private String category;        // the loai
    private int quantity;           // soluong
    private String bookImage;       // anh
    private BookStatusEnum status;             // trangthai

    public Book() {
    }

    public Book(String bookCode, String title, String author, int publishYear, String category, int quantity, String bookImage, BookStatusEnum status) {
        this.bookCode = bookCode;
        this.title = title;
        this.author = author;
        this.publishYear = publishYear;
        this.category = category;
        this.quantity = quantity;
        this.bookImage = bookImage;
        this.status = status;
    }

    public String getBookCode() {
        return bookCode;
    }

    public void setBookCode(String bookCode) {
        this.bookCode = bookCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getPublishYear() {
        return publishYear;
    }

    public void setPublishYear(int publishYear) {
        this.publishYear = publishYear;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getBookImage() {
        return bookImage;
    }

    public void setBookImage(String bookImage) {
        this.bookImage = bookImage;
    }

    public BookStatusEnum getStatus() {
        return status;
    }

    public void setStatus(BookStatusEnum status) {
        this.status = status;
    }
}
