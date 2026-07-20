package QLTV.DAO;

import QLTV.Model.Account;
import QLTV.Constant.AccountStatusEnum;
import QLTV.Constant.RoleEnum; // Import RoleEnum
import QLTV.DB.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public List<Account> selectByPage(String keyword, int pageNumber, int rowsPerPage) {
        List<Account> list = new ArrayList<>();
        int offset = (pageNumber - 1) * rowsPerPage;

        String sql = """
                     SELECT * FROM account 
                     WHERE (full_name LIKE ? OR username LIKE ? OR phone LIKE ? OR email LIKE ?)
                     ORDER BY account_id DESC LIMIT ?, ?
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
                    list.add(mapResultSetToAccount(rs));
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
                     SELECT COUNT(*) FROM account 
                     WHERE (full_name LIKE ? OR username LIKE ? OR phone LIKE ? OR email LIKE ?)
                     """;
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            ps.setString(3, searchPattern);
            ps.setString(4, searchPattern);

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

    public boolean insert(Account acc) {
        String sql = "INSERT INTO account (full_name, username, password, email, age, gender, address, phone, role, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, acc.getFullName());
            ps.setString(2, acc.getUsername());
            ps.setString(3, acc.getPassword());
            ps.setString(4, acc.getEmail());
            ps.setInt(5, acc.getAge());
            ps.setString(6, acc.getGender());
            ps.setString(7, acc.getAddress());
            ps.setString(8, acc.getPhone());
            ps.setString(9, acc.getRole().getValue()); // Lấy chuỗi tiếng Việt từ Enum để lưu vào DB
            ps.setInt(10, acc.getStatus().getValue());

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Account acc) {
        String sql = "UPDATE account SET full_name=?, email=?, age=?, gender=?, address=?, phone=?, role=?, status=? "
                + "WHERE account_id=?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, acc.getFullName());
            ps.setString(2, acc.getEmail());
            ps.setInt(3, acc.getAge());
            ps.setString(4, acc.getGender());
            ps.setString(5, acc.getAddress());
            ps.setString(6, acc.getPhone());
            ps.setString(7, acc.getRole().getValue()); // Lấy chuỗi tiếng Việt từ Enum để lưu vào DB
            ps.setInt(8, acc.getStatus().getValue());
            ps.setInt(9, acc.getAccountId());

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int accountId) {
        String sql = "UPDATE account SET status = ? WHERE account_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, AccountStatusEnum.INACTIVE.getValue());
            ps.setInt(2, accountId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Account selectById(int accountId) {
        String sql = "SELECT * FROM account WHERE account_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAccount(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updatePassword(int accountId, String newPassword) {
        String sql = "UPDATE account SET password = ? WHERE account_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, accountId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Account selectByUsername(String username) {
        String sql = "SELECT * FROM account WHERE (username = ? OR email = ?) AND status = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, username);
            ps.setInt(3, AccountStatusEnum.ACTIVE.getValue());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAccount(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean isDuplicateInfo(String info, String type, int currentId) {
        String sql = "SELECT account_id FROM account WHERE " + type + " = ? AND account_id != ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, info);
            ps.setInt(2, currentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private Account mapResultSetToAccount(ResultSet rs) throws SQLException {
        return new Account(
                rs.getInt("account_id"),
                rs.getString("full_name"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("email"),
                rs.getInt("age"),
                rs.getString("gender"),
                rs.getString("address"),
                rs.getString("phone"),
                RoleEnum.fromValue(rs.getString("role")), // Ánh xạ chuỗi DB thành Enum 
                AccountStatusEnum.fromValue(rs.getInt("status"))
        );
    }
}
