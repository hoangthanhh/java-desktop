package QLTV.DAO;

import QLTV.Model.Member;
import QLTV.Model.MemberStatus; // Import Enum
import QLTV.DB.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    public List<Member> selectByPage(String keyword, int pageNumber, int rowsPerPage) {
        List<Member> list = new ArrayList<>();
        int offset = (pageNumber - 1) * rowsPerPage;

        String sql = """
                     SELECT * FROM member 
                     WHERE (member_id LIKE ? OR full_name LIKE ? OR phone LIKE ? OR address LIKE ?) 
                     ORDER BY member_id ASC LIMIT ?, ?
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
                    list.add(mapResultSetToMember(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Member> getAllForCombo() {
        List<Member> list = new ArrayList<>();
        String sql = """
                     SELECT member_id, full_name 
                     FROM member 
                     WHERE status = ?
                     """;
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, MemberStatus.ACTIVE.getValue());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Member m = new Member();
                    m.setMemberId(rs.getString("member_id"));
                    m.setFullName(rs.getString("full_name"));
                    list.add(m);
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
                     SELECT COUNT(*) FROM member 
                     WHERE (member_id LIKE ? OR full_name LIKE ? OR phone LIKE ? OR address LIKE ?)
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

    public boolean insert(Member member) {
        String sql = """
                     INSERT INTO member (member_id, full_name, gender, age, address, phone, status) 
                     VALUES (?, ?, ?, ?, ?, ?, ?)
                     """;
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, member.getMemberId());
            ps.setString(2, member.getFullName());
            ps.setString(3, member.getGender());
            ps.setInt(4, member.getAge());
            ps.setString(5, member.getAddress());
            ps.setString(6, member.getPhone());
            ps.setInt(7, member.getStatus());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Member member) {
        String sql = """
                     UPDATE member 
                     SET full_name=?, gender=?, age=?, address=?, phone=?, status=? 
                     WHERE member_id=?
                     """;
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, member.getFullName());
            ps.setString(2, member.getGender());
            ps.setInt(3, member.getAge());
            ps.setString(4, member.getAddress());
            ps.setString(5, member.getPhone());
            ps.setInt(6, member.getStatus());
            ps.setString(7, member.getMemberId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(String memberId) {
        String sql = """
                     UPDATE member 
                     SET status = ? 
                     WHERE member_id = ?
                     """;
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, MemberStatus.INACTIVE.getValue()); // Dùng Enum để khóa
            ps.setString(2, memberId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Member selectById(String memberId) {
        String sql = """
                     SELECT * FROM member 
                     WHERE member_id = ?
                     """;
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMember(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean isMemberCurrentlyBorrowed(String memberId) {
        String sql = """
                     SELECT COUNT(b.member_id) FROM borrow b 
                     WHERE b.member_id = ? AND b.status = ?
                     """;
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, memberId);
            ps.setInt(2, MemberStatus.ACTIVE.getValue());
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

    public List<Member> selectActiveByPage(String keyword, int pageNumber, int rowsPerPage) {
        List<Member> list = new ArrayList<>();
        int offset = (pageNumber - 1) * rowsPerPage;
        String sql = """
                     SELECT * FROM member 
                     WHERE status = ? AND 
                     (member_id LIKE ? OR full_name LIKE ? OR phone LIKE ? OR address LIKE ?) 
                     ORDER BY member_id ASC LIMIT ?, ?
                     """;
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, MemberStatus.ACTIVE.getValue()); // Chỉ lấy Hội viên hoạt động
            String searchPattern = "%" + keyword + "%";
            ps.setString(2, searchPattern);
            ps.setString(3, searchPattern);
            ps.setString(4, searchPattern);
            ps.setString(5, searchPattern);
            ps.setInt(6, offset);
            ps.setInt(7, rowsPerPage);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToMember(rs));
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
                     SELECT COUNT(*) FROM member 
                     WHERE status = ? AND 
                     (member_id LIKE ? OR full_name LIKE ? OR phone LIKE ? OR address LIKE ?)
                     """;
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, MemberStatus.ACTIVE.getValue());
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

    public boolean isDuplicateId(String memberId) {
        String sql = """
                     SELECT member_id FROM member 
                     WHERE member_id = ?
                     """;
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isDuplicateSdt(String phone, String memberId) {
        String sql = """
                     SELECT member_id FROM member 
                     WHERE phone = ? AND member_id != ?
                     """;
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, phone);
            ps.setString(2, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private Member mapResultSetToMember(ResultSet rs) throws SQLException {
        return new Member(
                rs.getString("member_id"),
                rs.getString("full_name"),
                rs.getString("gender"),
                rs.getInt("age"),
                rs.getString("address"),
                rs.getString("phone"),
                rs.getInt("status")
        );
    }
}
