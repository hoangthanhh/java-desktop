package QLTV.Controller;

import QLTV.Model.Account;
import QLTV.View.FrmLogin;
import QLTV.View.FrmMain;
import QLTV.view.*;
import javax.swing.event.MenuEvent;
import javax.swing.event.MenuListener;

public class MainController {

    private FrmMain mainView;
    private Account currentAccount;

    public MainController(FrmMain mainView, Account currentAccount) {
        this.mainView = mainView;
        this.currentAccount = currentAccount;

        initEvents();
    }

    private void initEvents() {
        mainView.getMniTrangChu().addActionListener(e -> mainView.resetToWelcomeScreen());

        mainView.getMniDangXuat().addActionListener(e -> handleLogout());

        mainView.getMnuTaiKhoan().addMenuListener(new MenuListener() {
            @Override
            public void menuSelected(MenuEvent e) {
                FrmQLTK qltkView = new FrmQLTK();
                int currentUserId = currentAccount.getAccountId(); 
                AccountController accountController = new AccountController(qltkView, currentUserId);
                
                mainView.setContentPanel(qltkView);
            }

            @Override
            public void menuDeselected(MenuEvent e) {
            }

            @Override
            public void menuCanceled(MenuEvent e) {
            }
        });

        mainView.getMnuBaoCao().addMenuListener(new MenuListener() {
            @Override
            public void menuSelected(MenuEvent e) {
                PnlReport pnlReport = new PnlReport();
                new ReportController(pnlReport);
                mainView.setContentPanel(pnlReport);
            }

            @Override
            public void menuDeselected(MenuEvent e) {
            }

            @Override
            public void menuCanceled(MenuEvent e) {
            }
        });

        mainView.getMnuSach().addMenuListener(new MenuListener() {
            @Override
            public void menuSelected(MenuEvent e) {
                FrmBook frmBook = new FrmBook();
                new BookController(frmBook);
                mainView.setContentPanel(frmBook);
            }

            @Override
            public void menuDeselected(MenuEvent e) {
            }

            @Override
            public void menuCanceled(MenuEvent e) {
            }
        });

        mainView.getMnuHoiVien().addMenuListener(new MenuListener() {
            @Override
            public void menuSelected(MenuEvent e) {
                FrmMember frmMember = new FrmMember();
                new MemberController(frmMember);
                mainView.setContentPanel(frmMember);
            }

            @Override
            public void menuDeselected(MenuEvent e) {
            }

            @Override
            public void menuCanceled(MenuEvent e) {
            }
        });

        mainView.getMnuLuotMuon().addMenuListener(new MenuListener() {
            @Override
            public void menuSelected(MenuEvent e) {
                FrmBorrowRecord frmBorrow = new FrmBorrowRecord();
                new BorrowRecordController(frmBorrow, currentAccount.getAccountId());
                mainView.setContentPanel(frmBorrow);
            }

            @Override
            public void menuDeselected(MenuEvent e) {
            }

            @Override
            public void menuCanceled(MenuEvent e) {
            }
        });

        // PHIẾU NHẬP
        mainView.getMnuPhieuNhap().addMenuListener(new MenuListener() {
            @Override
            public void menuSelected(MenuEvent e) {
                FrmImportReceipt frmImport = new FrmImportReceipt();
                new ImportReceiptController(frmImport, currentAccount.getAccountId());
                mainView.setContentPanel(frmImport);
            }

            @Override
            public void menuDeselected(MenuEvent e) {
            }

            @Override
            public void menuCanceled(MenuEvent e) {
            }
        });
    }

    private void handleLogout() {
        if (mainView.showLogoutConfirm()) {

            mainView.closeAllWindows();

            // Khởi tạo luồng Login mới
            FrmLogin loginView = new FrmLogin();
            new LoginController(loginView);
            loginView.setVisible(true);
        }
    }
}
