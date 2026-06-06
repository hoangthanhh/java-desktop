package QLTV;

import QLTV.Controller.LoginController;
import QLTV.View.FrmLogin;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
       
        java.awt.EventQueue.invokeLater(() -> {
            FrmLogin loginView = new FrmLogin();
            LoginController loginController = new LoginController(loginView);   
            loginView.setVisible(true);
        });
    }
}