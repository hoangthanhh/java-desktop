package QLTV.Util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {
    // Hàm mã hóa mật khẩu bỏ static
    public  String hashPassword(String plainText) {
        return BCrypt.hashpw(plainText, BCrypt.gensalt(12));
    }

    // Hàm kiểm tra mật khẩu bỏ static
    public  boolean checkPassword(String plainText, String hashedPassword) {
        return BCrypt.checkpw(plainText, hashedPassword);
    }
}