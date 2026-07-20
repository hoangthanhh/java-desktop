package QLTV.Controller;

import QLTV.Model.Account;
import QLTV.Service.AccountService;
import QLTV.Util.DataValidator;
import QLTV.Constant.AccountStatusEnum;
import QLTV.Constant.RoleEnum; // Import RoleEnum
import QLTV.view.FrmQLTK;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class AccountController {

    private FrmQLTK view;
    private AccountService accountService;

    private int currentPage = 1;
    private final int rowsPerPage = 10;
    private int totalPages = 1;
    private String currentKeyword = "";
    private int currentLoggedInUserId;

    public AccountController(FrmQLTK view, int currentLoggedInUserId) {
        this.view = view;
        this.accountService = new AccountService();
        this.currentLoggedInUserId = currentLoggedInUserId;
        initEvents();
        loadTableData();
    }

    private void initEvents() {
        view.getBtnThem().addActionListener(e -> handleAdd());
        view.getBtnSua().addActionListener(e -> handleUpdate());
        view.getBtnXoa().addActionListener(e -> handleDelete());
        view.getBtnReset().addActionListener(e -> handleReset());
        view.getBtnDoiMatKhau().addActionListener(e -> handleResetPassword());

        view.getBtnTim().addActionListener(e -> handleSearch());
        view.getBtnTrangTruoc().addActionListener(e -> handlePrevPage());
        view.getBtnTrangSau().addActionListener(e -> handleNextPage());

        view.addTableMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = view.getSelectedRow();
                if (row >= 0) {
                    view.fillForm(row);
                }
            }
        });
    }

    private void loadTableData() {
        try {
            totalPages = accountService.getTotalPages(currentKeyword, rowsPerPage);
            if (totalPages == 0) totalPages = 1;
            if (currentPage > totalPages) currentPage = totalPages;

            view.updatePaginationLabel(currentPage, totalPages);

            List<Account> listAcc = accountService.getAccountsByPage(currentKeyword, currentPage, rowsPerPage);
            view.showTableData(listAcc, currentPage, rowsPerPage);

        } catch (Exception ex) {
            view.showErrorMessage("Lỗi tải dữ liệu: " + ex.getMessage());
        }
    }

    private Account getAccountFromForm() throws Exception {
        Account account = new Account();

        int selectedId = view.getSelectedAccountId();
        account.setAccountId(selectedId);

        account.setFullName(view.getTenND());
        account.setUsername(view.getTenDN());
        account.setEmail(view.getEmail());
        account.setGender(view.getGioiTinh());
        account.setAddress(view.getDiaChi());
        account.setPhone(view.getSDT());
        
        account.setRole(RoleEnum.fromValue(view.getVaiTro()));
        account.setStatus(AccountStatusEnum.fromValue(view.getTrangThai())); 

        String ageStr = view.getTuoiStr();
        if (!DataValidator.isEmpty(ageStr)) {
            if (!DataValidator.isInteger(ageStr)) {
                throw new Exception("Tuổi phải là một số nguyên!");
            }
            account.setAge(Integer.parseInt(ageStr));
        } else {
            account.setAge(0);
        }
        return account;
    }

    private void handleAdd() {
        try {
            Account account = getAccountFromForm();
            account.setPassword(view.getMatKhau());

            accountService.addAccount(account);

            view.showMessage("Thêm tài khoản thành công!");
            handleReset();
            loadTableData();
        } catch (Exception ex) {
            view.showErrorMessage(ex.getMessage());
        }
    }

    private void handleUpdate() {
        int selectedAccountId = view.getSelectedAccountId(); 
        if (selectedAccountId <= 0) {
            view.showErrorMessage("Vui lòng chọn tài khoản cần cập nhật!");
            return;
        }
        try {
            Account account = getAccountFromForm();
            account.setAccountId(selectedAccountId);
            
            accountService.updateAccount(account);
            view.showMessage("Cập nhật tài khoản thành công!");
            handleReset();
            loadTableData();
        } catch (Exception ex) {
            view.showErrorMessage(ex.getMessage());
        }
    }

    private void handleDelete() {
        int selectedId = view.getSelectedAccountId();
        if (selectedId == -1) {
            view.showErrorMessage("Vui lòng click chọn một tài khoản dưới bảng để thao tác!");
            return;
        }

        int confirm = view.showConfirmDialog("Bạn có chắc chắn muốn vô hiệu hóa (Khóa) tài khoản này?", "Xác nhận");
        if (confirm == 0) {
            try {
                accountService.deleteAccount(selectedId, currentLoggedInUserId);
                view.showMessage("Đã khóa tài khoản thành công!"); 
                handleReset();
                loadTableData();
            } catch (Exception ex) {
                view.showErrorMessage(ex.getMessage()); 
            }
        }
    }

    private void handleResetPassword() {
        int selectedId = view.getSelectedAccountId();
        if (selectedId == -1) {
            view.showErrorMessage("Vui lòng click chọn một tài khoản dưới bảng để đặt lại mật khẩu!");
            return;
        }

        String newPass = view.showInputDialog("Nhập mật khẩu mới cho tài khoản:");
        if (newPass != null && !newPass.trim().isEmpty()) {
            try {
                accountService.resetPassword(selectedId, newPass);
                view.showMessage("Đặt lại mật khẩu thành công!");
            } catch (Exception ex) {
                view.showErrorMessage("Lỗi: " + ex.getMessage());
            }
        }
    }

    private void handleReset() {
        view.clearForm();
    }

    private void handleSearch() {
        currentKeyword = view.getKeyword();
        currentPage = 1;
        loadTableData();
    }

    private void handlePrevPage() {
        if (currentPage > 1) {
            currentPage--;
            loadTableData();
        }
    }

    private void handleNextPage() {
        if (currentPage < totalPages) {
            currentPage++;
            loadTableData();
        }
    }
}