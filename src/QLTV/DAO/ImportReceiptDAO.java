package QLTV.DAO;

import QLTV.Model.Book;
import QLTV.Constant.BookStatusEnum;
import QLTV.Model.ImportDetail;
import QLTV.Model.ImportReceipt;
import QLTV.DB.DBConnection;
import QLTV.DTO.ImportDetailDTO;
import QLTV.DTO.ImportReceiptDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ImportReceiptDAO {

    public List<ImportReceiptDTO> selectByPage(String keyword, int pageNumber, int rowsPerPage) {
        List<ImportReceiptDTO> list = new ArrayList<>();
        int offset = (pageNumber - 1) * rowsPerPage;

        String sql = """
                     SELECT ir.receipt_id, ir.import_date, ir.account_id, a.full_name, COALESCE(SUM(id.quantity), 0) AS total_qty 
                     FROM import_receipt ir 
                     JOIN account a ON ir.account_id = a.account_id 
                     JOIN import_detail id ON ir.receipt_id = id.receipt_id 
                     WHERE ir.receipt_id LIKE ? OR a.full_name LIKE ? 
                     GROUP BY ir.receipt_id, ir.import_date, ir.account_id, a.full_name 
                     ORDER BY ir.import_date DESC, ir.receipt_id DESC LIMIT ?, ?
                     """;

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setInt(3, offset);
            ps.setInt(4, rowsPerPage);

            // Truyền thẳng ResultSet vào DTO
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ImportReceiptDTO(
                            rs.getString("receipt_id"),
                            rs.getObject("import_date", LocalDate.class),
                            rs.getInt("account_id"),
                            rs.getString("full_name"),
                            rs.getInt("total_qty")
                    ));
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
                     SELECT COUNT(DISTINCT ir.receipt_id) 
                     FROM import_receipt ir 
                     JOIN account a ON ir.account_id = a.account_id 
                     WHERE ir.receipt_id LIKE ? OR a.full_name LIKE ?
                     """;
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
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

    public boolean isDuplicateId(String receiptId) {
        String sql = "SELECT receipt_id FROM import_receipt WHERE receipt_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, receiptId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<ImportDetailDTO> getDetailsByReceiptId(String receiptId) {
        List<ImportDetailDTO> details = new ArrayList<>();
        String sql = """
                     SELECT id.book_id, b.title, id.quantity 
                     FROM import_detail id 
                     JOIN book b ON id.book_id = b.book_id 
                     WHERE id.receipt_id = ?
                     """;

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, receiptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    details.add(new ImportDetailDTO(
                            rs.getString("book_id"),
                            rs.getString("title"),
                            rs.getInt("quantity")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return details;
    }

    public boolean createImportTransaction(ImportReceipt receipt, List<ImportDetail> details, List<Book> newBooks) throws Exception {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            if (newBooks != null && !newBooks.isEmpty()) {
                String sqlNewBook = """
                                    INSERT INTO book (book_id, title, author, publish_year, category, quantity, book_image, status) 
                                    VALUES (?, ?, ?, ?, ?, 0, ?, ?)
                                    """;
                try (PreparedStatement psNewBook = con.prepareStatement(sqlNewBook)) {
                    for (Book b : newBooks) {
                        psNewBook.setString(1, b.getBookCode());
                        psNewBook.setString(2, b.getTitle());
                        psNewBook.setString(3, b.getAuthor());
                        psNewBook.setInt(4, b.getPublishYear());
                        psNewBook.setString(5, b.getCategory());
                        psNewBook.setString(6, b.getBookImage());
                        psNewBook.setInt(7, BookStatusEnum.ACTIVE.getValue());
                        psNewBook.addBatch();
                    }
                    psNewBook.executeBatch();
                }
            }

            String sqlReceipt = "INSERT INTO import_receipt (receipt_id, import_date, account_id) VALUES (?, ?, ?)";
            try (PreparedStatement psReceipt = con.prepareStatement(sqlReceipt)) {
                psReceipt.setString(1, receipt.getReceiptId());
                psReceipt.setObject(2, receipt.getImportDate());
                psReceipt.setInt(3, receipt.getAccountId());
                psReceipt.executeUpdate();
            }

            String sqlDetail = "INSERT INTO import_detail (receipt_id, book_id, quantity) VALUES (?, ?, ?)";
            String sqlUpdateBook = "UPDATE book SET quantity = quantity + ? WHERE book_id = ?";

            try (PreparedStatement psDetail = con.prepareStatement(sqlDetail); PreparedStatement psUpdateBook = con.prepareStatement(sqlUpdateBook)) {
                for (ImportDetail d : details) {
                    psDetail.setString(1, receipt.getReceiptId());
                    psDetail.setString(2, d.getBookId());
                    psDetail.setInt(3, d.getQuantity());
                    psDetail.addBatch();

                    psUpdateBook.setInt(1, d.getQuantity());
                    psUpdateBook.setString(2, d.getBookId());
                    psUpdateBook.addBatch();
                }
                psDetail.executeBatch();
                psUpdateBook.executeBatch();
            }

            con.commit();
            return true;
        } catch (Exception e) {
            if (con != null) {
                con.rollback();
            }
            throw e;
        } finally {
            if (con != null) {
                con.setAutoCommit(true);
                con.close();
            }
        }
    }

    public int getNextReceiptNumber() {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(receipt_id,3) AS UNSIGNED)), 0) + 1 FROM import_receipt";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : -1;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }
}
