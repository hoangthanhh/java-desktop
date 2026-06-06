package QLTV.Controller;

import QLTV.Model.Account;
import QLTV.Service.AuthService;
import QLTV.View.FrmLogin;
import QLTV.View.FrmMain;


public class LoginController {

    private FrmLogin loginView;
    private AuthService authService; 

    public LoginController(FrmLogin loginView) {
        this.loginView = loginView;
        this.authService = new AuthService();

        initEvents();
    }

    private void initEvents() {
        loginView.getBtnLogin().addActionListener(e -> handleLogin());     
    }

    private void handleLogin() {
        String username = loginView.getUsername();
        String password = loginView.getPassword();

        

        try {
            Account acc = authService.authenticate(username, password);

            loginView.showMessage("Đăng nhập thành công! Chào mừng " + acc.getFullName());

            loginView.dispose();
            
            FrmMain mainView = new FrmMain(acc.getFullName(), acc.getRole());
            MainController mainController = new MainController(mainView, acc);
            
            mainView.setVisible(true);

        } catch (Exception ex) {
            loginView.showErrorMessage(ex.getMessage());
        }
    }
}