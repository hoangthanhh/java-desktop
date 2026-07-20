package QLTV.Service;

import QLTV.DAO.AccountDAO;
import QLTV.Model.Account;
import QLTV.Constant.RoleEnum; 
import QLTV.Constant.AccountStatusEnum;
import QLTV.Util.DataValidator;
import QLTV.Util.PasswordUtil;
import java.util.List;

public class AccountService {

    private AccountDAO accountDAO;
    private PasswordUtil passwordUtil;

    public AccountService() {
        this.accountDAO = new AccountDAO();
        this.passwordUtil = new PasswordUtil(); 
    }

    public List<Account> getAccountsByPage(String keyword, int pageNumber, int rowsPerPage) {
        return accountDAO.selectByPage(keyword, pageNumber, rowsPerPage);
    }

    public int getTotalPages(String keyword, int rowsPerPage) {
        int totalRows = accountDAO.getTotalRows(keyword);
        return (int) Math.ceil((double) totalRows / rowsPerPage);
    }

    public void addAccount(Account account) throws Exception {
        validateAccountData(account, account.getAccountId());

        if (DataValidator.isEmpty(account.getPassword())) {
            throw new Exception("Vui lòng nhập mật khẩu!");
        }
        if (!DataValidator.isValidPassword(account.getPassword())) {
            throw new Exception("Mật khẩu phải có ít nhất 6 ký tự và không chứa ký tự đặc biệt!");
        }
        
        if (account.getStatus() == AccountStatusEnum.INACTIVE) {
            throw new Exception("Chỉ được phép thêm mới tài khoản ở trạng thái Active!");
        }

        String hashedPass = passwordUtil.hashPassword(account.getPassword());
        account.setPassword(hashedPass);

        if (!accountDAO.insert(account)) {
            throw new Exception("Lỗi cơ sở dữ liệu khi thêm tài khoản!");
        }
    }

    public void updateAccount(Account account) throws Exception {     
        validateAccountData(account, account.getAccountId());
        Account oldAccount = accountDAO.selectById(account.getAccountId());
        
        if (oldAccount != null && oldAccount.getRole() == RoleEnum.ADMIN) {
            if (account.getRole() != RoleEnum.ADMIN) {
                throw new Exception("Hệ thống không cho phép hạ quyền của tài khoản Quản trị viên!");
            }
            if (account.getStatus() == AccountStatusEnum.INACTIVE) {
                throw new Exception("Không được vô hiệu hóa tài khoản Quản trị viên!");
            }
        }

        if (!accountDAO.update(account)) {
            throw new Exception("Lỗi cơ sở dữ liệu khi cập nhật tài khoản!");
        }
    }

    public void deleteAccount(int targetAccountId, int currentLoggedInUserId) throws Exception {
        if (targetAccountId == currentLoggedInUserId) {
            throw new Exception("Không được vô hiệu hóa tài khoản đang đăng nhập!");
        }

        Account targetAccount = accountDAO.selectById(targetAccountId);
        
        if (targetAccount != null) {
            if (targetAccount.getStatus() == AccountStatusEnum.INACTIVE) {
                throw new Exception("Tài khoản này đã bị vô hiệu hóa từ trước!");
            }
            
            // Kiểm tra quyền Admin bằng Enum trực tiếp
            if (targetAccount.getRole() == RoleEnum.ADMIN) {
                throw new Exception("Hệ thống không cho phép vô hiệu hóa tài khoản Quản trị viên!");
            }
        }

        if (!accountDAO.delete(targetAccountId)) {
            throw new Exception("Lỗi khi vô hiệu hóa tài khoản!");
        }
    }

    public void resetPassword(int accountId, String newPassword) throws Exception {
        if (!DataValidator.isValidPassword(newPassword)) {
            throw new Exception("Mật khẩu mới phải có ít nhất 6 ký tự và không chứa khoảng trắng!");
        }
        String hashedPass = passwordUtil.hashPassword(newPassword);
        if (!accountDAO.updatePassword(accountId, hashedPass)) {
            throw new Exception("Lỗi cơ sở dữ liệu khi đặt lại mật khẩu!");
        }
    }

    private void validateAccountData(Account account, int currentId) throws Exception {
        if (DataValidator.isEmpty(account.getFullName())
                || DataValidator.isEmpty(account.getUsername())
                || DataValidator.isEmpty(account.getEmail())
                || DataValidator.isEmpty(account.getPhone())
                || account.getRole() == null) {
            throw new Exception("Vui lòng nhập đầy đủ thông tin bắt buộc!");
        }

        if (!DataValidator.isValidCode(account.getUsername())) {
            throw new Exception("Định dạng tên đăng nhập không hợp lệ!");
        }
        
        if (!DataValidator.isValidName(account.getFullName())) {
            throw new Exception("Định dạng tên người dùng không hợp lệ!");
        }

        if (!DataValidator.isEmail(account.getEmail())) {
            throw new Exception("Định dạng email không hợp lệ!");
        }

        if (!DataValidator.isValidPhone(account.getPhone())) {
            throw new Exception("Số điện thoại không hợp lệ (bắt đầu bằng 0, gồm 10-11 số)!");
        }

        if (account.getAge() != 0) {
            if (!DataValidator.isValidAge(String.valueOf(account.getAge()))) {
                throw new Exception("Tuổi phải nằm trong khoảng từ 10 đến 60!");
            }
        }

        if (accountDAO.isDuplicateInfo(account.getUsername(), "username", currentId)) {
            throw new Exception("Tên đăng nhập đã tồn tại!");
        }

        if (accountDAO.isDuplicateInfo(account.getEmail(), "email", currentId)) {
            throw new Exception("Email đã tồn tại!");
        }

        if (accountDAO.isDuplicateInfo(account.getPhone(), "phone", currentId)) {
            throw new Exception("Số điện thoại đã tồn tại!");
        }
    }
}