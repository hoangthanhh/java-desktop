package QLTV.View;

import javax.swing.*;
import java.awt.*;

public class FrmLogin extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public FrmLogin() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Đăng nhập hệ thống quản lý thư viện");
        setSize(400, 340);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(Color.WHITE); 
        setContentPane(mainPanel);

        JLabel lblTitle = new JLabel("Đăng nhập hệ thống thư viện");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitle.setBounds(0, 20, 400, 30);
        mainPanel.add(lblTitle);

        JLabel lblUsernameTitle = new JLabel("Tên đăng nhập hoặc Email:");
        lblUsernameTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUsernameTitle.setBounds(40, 75, 300, 25);
        mainPanel.add(lblUsernameTitle);

        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername.setBounds(40, 100, 310, 35);
        mainPanel.add(txtUsername);

        JLabel lblPasswordTitle = new JLabel("Mật khẩu:");
        lblPasswordTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPasswordTitle.setBounds(40, 145, 300, 25);
        mainPanel.add(lblPasswordTitle);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setBounds(40, 170, 310, 35);
        mainPanel.add(txtPassword);

        btnLogin = new JButton("Đăng nhập");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnLogin.setBackground(new Color(0, 123, 255)); // Đổi sang màu xanh hiện đại hơn
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setOpaque(true);                 
        btnLogin.setContentAreaFilled(true);      
        btnLogin.setBorderPainted(false);         
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setBounds(40, 225, 310, 40);

        mainPanel.add(btnLogin);
    }

    // =================================================================================
    // CÁC HÀM GIAO TIẾP VỚI CONTROLLER 
    // =================================================================================

    public String getUsername() {
        return txtUsername.getText().trim();
    }

    public String getPassword() {
        return new String(txtPassword.getPassword());
    }

    public JButton getBtnLogin() {
        return btnLogin;
    }

    public void showMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showErrorMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Lỗi đăng nhập", JOptionPane.ERROR_MESSAGE);
    }

    public void showWarningMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
    }
}