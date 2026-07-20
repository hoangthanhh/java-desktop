package QLTV.DAO;

import QLTV.Model.BorrowDetail;
import QLTV.Model.BorrowRecord;
import QLTV.Constant.BorrowStatusEnum;
import QLTV.DB.DBConnection;
import QLTV.DTO.BorrowDetailDTO;
import QLTV.DTO.BorrowRecordDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BorrowRecordDAO {

    public List<BorrowRecordDTO> selectByPage(String keyword, String statusFilter, int pageNumber, int rowsPerPage) {
        List<BorrowRecordDTO> list = new ArrayList<>();
        int offset = (pageNumber - 1) * rowsPerPage;

        StringBuilder sql = new StringBuilder("""
                SELECT DISTINCT b.borrow_id, b.member_id, m.full_name, m.phone, b.account_id, 
                                b.borrow_date, b.due_date, b.return_date, b.fine, b.status 
                FROM borrow b 
                JOIN member m ON b.member_id = m.member_id 
                JOIN borrow_detail bd ON b.borrow_id = bd.borrow_id 
                JOIN book bk ON bd.book_id = bk.book_id 
                WHERE b.status != 0 
                """);

        if (statusFilter.equalsIgnoreCase(BorrowStatusEnum.BORROWING.getDescription())) {
            sql.append(" AND b.status = ").append(BorrowStatusEnum.BORROWING.getValue()).append(" ");
        } else if (statusFilter.equalsIgnoreCase(BorrowStatusEnum.RETURNED.getDescription())) {
            sql.append(" AND b.status = ").append(BorrowStatusEnum.RETURNED.getValue()).append(" ");
        }

        sql.append(" AND (b.borrow_id LIKE ? OR b.member_id LIKE ? OR m.full_name LIKE ? OR m.phone LIKE ? OR bk.title LIKE ? OR bk.book_id LIKE ?) ");
        sql.append(" ORDER BY b.borrow_date DESC, b.borrow_id DESC LIMIT ?, ?");

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            String pattern = "%" + keyword + "%";
            for (int i = 1; i <= 6; i++) {
                ps.setString(i, pattern);
            }
            ps.setInt(7, offset);
            ps.setInt(8, rowsPerPage);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate borrowDate = rs.getObject("borrow_date", LocalDate.class);
                    LocalDate dueDate = rs.getObject("due_date", LocalDate.class);
                    LocalDate returnDate = rs.getObject("return_date", LocalDate.class);

                    list.add(new BorrowRecordDTO(
                            rs.getString("borrow_id"),
                            rs.getString("member_id"),
                            rs.getString("full_name"),
                            rs.getString("phone"),
                            borrowDate,
                            dueDate,
                            returnDate,
                            rs.getDouble("fine"),
                            BorrowStatusEnum.fromValue(rs.getInt("status"))
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public int getTotalRows(String keyword, String statusFilter) {
        int total = 0;
        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(DISTINCT b.borrow_id) 
                FROM borrow b 
                JOIN member m ON b.member_id = m.member_id 
                JOIN borrow_detail bd ON b.borrow_id = bd.borrow_id 
                JOIN book bk ON bd.book_id = bk.book_id 
                WHERE b.status != 0 
                """);

        if (statusFilter.equalsIgnoreCase(BorrowStatusEnum.BORROWING.getDescription())) {
            sql.append(" AND b.status = ").append(BorrowStatusEnum.BORROWING.getValue()).append(" ");
        } else if (statusFilter.equalsIgnoreCase(BorrowStatusEnum.RETURNED.getDescription())) {
            sql.append(" AND b.status = ").append(BorrowStatusEnum.RETURNED.getValue()).append(" ");
        }

        sql.append(" AND (b.borrow_id LIKE ? OR m.full_name LIKE ? OR m.phone LIKE ? OR bk.title LIKE ? OR bk.book_id LIKE ?)");

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            String pattern = "%" + keyword + "%";
            for (int i = 1; i <= 5; i++) {
                ps.setString(i, pattern);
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

    public List<BorrowDetailDTO> getBorrowDetails(String borrowId) {
        List<BorrowDetailDTO> list = new ArrayList<>();
        String sql = """
                     SELECT bd.book_id, bk.title, bk.book_image, bd.quantity 
                     FROM borrow_detail bd 
                     JOIN book bk ON bd.book_id = bk.book_id 
                     WHERE bd.borrow_id = ?
                     """;
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, borrowId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new BorrowDetailDTO(
                            borrowId,
                            rs.getString("book_id"),
                            rs.getInt("quantity"),
                            rs.getString("title"),
                            rs.getString("book_image")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean createBorrowTransaction(BorrowRecord record, List<BorrowDetail> details) throws Exception {
        Connection con = null;
        PreparedStatement psRecord = null, psDetail = null, psUpdateBook = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            String sqlRecord = """
                               INSERT INTO borrow (borrow_id, member_id, account_id, borrow_date, due_date, fine, status) 
                               VALUES (?, ?, ?, ?, ?, 0, ?)
                               """;
            psRecord = con.prepareStatement(sqlRecord);
            psRecord.setString(1, record.getBorrowId());
            psRecord.setString(2, record.getMemberId());
            psRecord.setInt(3, record.getAccountId());
            psRecord.setObject(4, record.getBorrowDate());
            psRecord.setObject(5, record.getDueDate());
            psRecord.setInt(6, record.getStatus().getValue());
            psRecord.executeUpdate();

            String sqlDetail = "INSERT INTO borrow_detail (borrow_id, book_id, quantity) VALUES (?, ?, ?)";
            String sqlUpdateBook = "UPDATE book SET quantity = quantity - ? WHERE book_id = ?";
            psDetail = con.prepareStatement(sqlDetail);
            psUpdateBook = con.prepareStatement(sqlUpdateBook);

            for (BorrowDetail detail : details) {
                psDetail.setString(1, record.getBorrowId());
                psDetail.setString(2, detail.getBookId());
                psDetail.setInt(3, detail.getQuantity());
                psDetail.addBatch();

                psUpdateBook.setInt(1, detail.getQuantity());
                psUpdateBook.setString(2, detail.getBookId());
                psUpdateBook.addBatch();
            }
            psDetail.executeBatch();
            psUpdateBook.executeBatch();

            con.commit();
            return true;
        } catch (Exception e) {
            if (con != null) {
                con.rollback();
            }
            throw e;
        } finally {
            if (psRecord != null) {
                psRecord.close();
            }
            if (psDetail != null) {
                psDetail.close();
            }
            if (psUpdateBook != null) {
                psUpdateBook.close();
            }
            if (con != null) {
                con.setAutoCommit(true);
                con.close();
            }
        }
    }

    public boolean returnBookTransaction(String borrowId, LocalDate returnDate, double fine) throws Exception {
        Connection con = null;
        PreparedStatement psUpdateRecord = null, psGetDetails = null, psReturnBook = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            String sqlUpdate = "UPDATE borrow SET return_date = ?, fine = ?, status = ? WHERE borrow_id = ?";
            psUpdateRecord = con.prepareStatement(sqlUpdate);
            psUpdateRecord.setObject(1, returnDate);
            psUpdateRecord.setDouble(2, fine);
            // Vẫn dùng Enum trực tiếp gọi getValue() khi trả sách (Update SQL)
            psUpdateRecord.setInt(3, BorrowStatusEnum.RETURNED.getValue());
            psUpdateRecord.setString(4, borrowId);
            psUpdateRecord.executeUpdate();

            String sqlGet = "SELECT book_id, quantity FROM borrow_detail WHERE borrow_id = ?";
            psGetDetails = con.prepareStatement(sqlGet);
            psGetDetails.setString(1, borrowId);
            ResultSet rs = psGetDetails.executeQuery();

            String sqlReturn = "UPDATE book SET quantity = quantity + ? WHERE book_id = ?";
            psReturnBook = con.prepareStatement(sqlReturn);

            while (rs.next()) {
                psReturnBook.setInt(1, rs.getInt("quantity"));
                psReturnBook.setString(2, rs.getString("book_id"));
                psReturnBook.addBatch();
            }
            psReturnBook.executeBatch();

            con.commit();
            return true;
        } catch (Exception e) {
            if (con != null) {
                con.rollback();
            }
            throw e;
        } finally {
            if (psUpdateRecord != null) {
                psUpdateRecord.close();
            }
            if (psGetDetails != null) {
                psGetDetails.close();
            }
            if (psReturnBook != null) {
                psReturnBook.close();
            }
            if (con != null) {
                con.setAutoCommit(true);
                con.close();
            }
        }
    }

    public int getNextBorrowNumber() {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(borrow_id, 3) AS UNSIGNED)), 0) + 1 FROM borrow";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }
}
