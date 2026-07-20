package QLTV.DAO;

import QLTV.Model.Book;
import QLTV.Constant.BookStatusEnum;
import QLTV.DB.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    public List<Book> selectByPage(String keyword, int pageNumber, int rowsPerPage) {
        List<Book> list = new ArrayList<>();
        int offset = (pageNumber - 1) * rowsPerPage;

        String sql = """
                     SELECT * FROM book 
                     WHERE (book_id LIKE ? OR title LIKE ? OR author LIKE ? OR category LIKE ?)
                     ORDER BY book_id ASC LIMIT ?, ?
                     """;

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            String searchPattern = "%" + keyword + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            ps.setString(3, searchPattern);
            ps.setString(4, searchPattern);
            ps.setInt(5, offset);
            ps.setInt(6, rowsPerPage);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToBook(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Book> getAllForCombo() {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT book_id, title FROM book WHERE status = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, BookStatusEnum.ACTIVE.getValue()); // Dùng Enum

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Book b = new Book();
                    b.setBookCode(rs.getString("book_id"));
                    b.setTitle(rs.getString("title"));
                    list.add(b);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public int getTotalRows(String keyword) {
        int total = 0;

        String sql = """
                     SELECT COUNT(*) FROM book 
                     WHERE (book_id LIKE ? OR title LIKE ? OR author LIKE ? OR category LIKE ?)
                     """;
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            String searchPattern = "%" + keyword + "%";
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, searchPattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    total = rs.getInt(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return total;
    }

    public boolean insert(Book book) {
        String sql = "INSERT INTO book (book_id, title, author, publish_year, category, quantity, book_image, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, book.getBookCode());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());
            ps.setInt(4, book.getPublishYear());
            ps.setString(5, book.getCategory());
            ps.setInt(6, book.getQuantity());
            ps.setString(7, book.getBookImage());
            ps.setInt(8, book.getStatus().getValue());

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Book book) {
        String sql = "UPDATE book SET title=?, author=?, publish_year=?, category=?, quantity=?, book_image=?, status=? "
                + "WHERE book_id=?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setInt(3, book.getPublishYear());
            ps.setString(4, book.getCategory());
            ps.setInt(5, book.getQuantity());
            ps.setString(6, book.getBookImage());
            ps.setInt(7, book.getStatus().getValue());
            ps.setString(8, book.getBookCode());

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(String bookId) {
        String sql = "UPDATE book SET status = ? WHERE book_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, BookStatusEnum.INACTIVE.getValue()); // Dùng Enum
            ps.setString(2, bookId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Book selectById(String bookId) {
        String sql = "SELECT * FROM book WHERE book_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBook(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean isBookCurrentlyBorrowed(String bookId) {
        String sql = "SELECT COUNT(ct.book_id) FROM borrow_detail ct "
                + "JOIN `borrow` b ON ct.borrow_id = b.borrow_id "
                + "WHERE ct.book_id = ? AND b.status = ?";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, bookId);
            ps.setInt(2, BookStatusEnum.ACTIVE.getValue());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Book> selectActiveByPage(String keyword, int pageNumber, int rowsPerPage) {
        List<Book> list = new ArrayList<>();
        int offset = (pageNumber - 1) * rowsPerPage;
        String sql = """
                     SELECT * FROM book 
                     WHERE status = ? AND 
                     (book_id LIKE ? OR title LIKE ? OR author LIKE ? OR category LIKE ?) 
                     ORDER BY book_id ASC LIMIT ?, ?
                     """;
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, BookStatusEnum.ACTIVE.getValue()); // Chỉ lấy sách Hoạt động
            String searchPattern = "%" + keyword + "%";
            ps.setString(2, searchPattern);
            ps.setString(3, searchPattern);
            ps.setString(4, searchPattern);
            ps.setString(5, searchPattern);
            ps.setInt(6, offset);
            ps.setInt(7, rowsPerPage);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToBook(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public int getTotalActiveRows(String keyword) {
        int total = 0;
        String sql = """
                     SELECT COUNT(*) FROM book 
                     WHERE status = ? AND 
                     (book_id LIKE ? OR title LIKE ? OR author LIKE ? OR category LIKE ?)
                     """;
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, BookStatusEnum.ACTIVE.getValue());
            String searchPattern = "%" + keyword + "%";
            for (int i = 2; i <= 5; i++) {
                ps.setString(i, searchPattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    total = rs.getInt(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return total;
    }

    public boolean isDuplicateId(String bookId) {
        String sql = "SELECT book_id FROM book WHERE book_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private Book mapResultSetToBook(ResultSet rs) throws SQLException {
        return new Book(
                rs.getString("book_id"), 
                rs.getString("title"), 
                rs.getString("author"),
                rs.getInt("publish_year"), 
                rs.getString("category"), 
                rs.getInt("quantity"),
                rs.getString("book_image"), 
                BookStatusEnum.fromValue(rs.getInt("status")) 
        );
    }
}
