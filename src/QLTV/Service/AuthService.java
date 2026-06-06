package QLTV.Service;

import QLTV.DAO.AccountDAO;
import QLTV.Model.Account;
import QLTV.Util.PasswordUtil;

public class AuthService {
    private AccountDAO accountDAO;
    private PasswordUtil passwordUtil;

    public AuthService() {
        this.accountDAO = new AccountDAO();
        this.passwordUtil = new PasswordUtil();
    }

    // Đăng nhập
    public Account authenticate(String username, String password) throws Exception {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new Exception("Vui lòng nhập đầy đủ Tên đăng nhập và Mật khẩu!");
        }
        Account acc = accountDAO.selectByUsername(username);
        if (acc == null) {
            throw new Exception("Tên đăng nhập hoặc Email không tồn tại trong hệ thống!");
        }
        if (!passwordUtil.checkPassword(password, acc.getPassword())) {
            throw new Exception("Mật khẩu không chính xác!");
        }
        return acc;
    }
}