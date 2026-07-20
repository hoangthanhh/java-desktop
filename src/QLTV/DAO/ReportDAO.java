package QLTV.DAO;

import QLTV.DB.DBConnection;
import QLTV.DTO.TopBookDTO;
import QLTV.Constant.BorrowStatusEnum;
import QLTV.DTO.TopMemberDTO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    // 1. Tổng số lượng sách được mượn trong tháng
    public int getTotalBooksBorrowed(int month, int year) {
        int total = 0;
        String sql = """
                     SELECT COALESCE(SUM(bd.quantity), 0) 
                     FROM borrow_detail bd 
                     JOIN borrow b ON bd.borrow_id = b.borrow_id 
                     WHERE MONTH(b.borrow_date) = ? AND YEAR(b.borrow_date) = ?
                     """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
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

    // 2. Tổng số lượt mượn sách trong tháng
    public int getTotalBorrows(int month, int year) {
        int total = 0;
        String sql = """
                     SELECT COUNT(*) FROM borrow 
                     WHERE MONTH(borrow_date) = ? AND YEAR(borrow_date) = ?
                     """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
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

    // 3. Số lượt mượn đang trễ hẹn trả sách 
    public int getLateReturnsCount(int month, int year) {
        int total = 0;
        String sql = """
                     SELECT COUNT(*) FROM borrow 
                     WHERE MONTH(borrow_date) = ? AND YEAR(borrow_date) = ? 
                     AND status = ? AND due_date < CURDATE()
                     """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            ps.setInt(3, BorrowStatusEnum.BORROWING.getValue()); 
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

    // 4. Top 10 sách được mượn nhiều nhất tháng
    public List<TopBookDTO> getTopBorrowedBooks(int month, int year) {
        List<TopBookDTO> list = new ArrayList<>();
        String sql = """
                     SELECT bk.book_id, bk.title, SUM(bd.quantity) AS total_qty 
                     FROM borrow_detail bd 
                     JOIN borrow b ON bd.borrow_id = b.borrow_id 
                     JOIN book bk ON bd.book_id = bk.book_id 
                     WHERE MONTH(b.borrow_date) = ? AND YEAR(b.borrow_date) = ? 
                     GROUP BY bk.book_id, bk.title 
                     ORDER BY total_qty DESC LIMIT 10
                     """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new TopBookDTO(
                            rs.getString("book_id"),
                            rs.getString("title"),
                            rs.getInt("total_qty")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // 5. Top 10 hội viên mượn nhiều nhất tháng
    public List<TopMemberDTO> getTopMembers(int month, int year) {
        List<TopMemberDTO> list = new ArrayList<>();
        String sql = """
                     SELECT m.member_id, m.full_name, COUNT(b.borrow_id) AS total_borrows 
                     FROM borrow b 
                     JOIN member m ON b.member_id = m.member_id 
                     WHERE MONTH(b.borrow_date) = ? AND YEAR(b.borrow_date) = ? 
                     GROUP BY m.member_id, m.full_name 
                     ORDER BY total_borrows DESC LIMIT 10
                     """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new TopMemberDTO(
                            rs.getString("member_id"),
                            rs.getString("full_name"),
                            rs.getInt("total_borrows")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}