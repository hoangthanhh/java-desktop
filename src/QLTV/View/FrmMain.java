package QLTV.View;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.MenuEvent;
import javax.swing.event.MenuListener;
import java.awt.*;
import java.time.LocalDate;

public class FrmMain extends JFrame {

    private final Color PRIMARY_COLOR = new Color(102, 102, 255);
    private final Font MENU_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private final Font MENU_ITEM_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    //========== MENU ==========
    private JMenuBar menuBar;
    
    private JMenu mnuHeThong;
    private JMenu mnuTaiKhoan;
    private JMenu mnuSach;
    private JMenu mnuHoiVien;
    private JMenu mnuLuotMuon;
    private JMenu mnuPhieuNhap;
    private JMenu mnuBaoCao;

    //========== MENU ITEM (Menu con) ==========
    // Thuộc Hệ thống quản lý
    private JMenuItem mniTrangChu;
    private JMenuItem mniDangXuat;


    //========== CENTER ==========
    private JPanel pnlContent;

    //========== STATUS ==========
    private JLabel lblStatus;

    private String username;
    private String role;

    public FrmMain(String username, String role) {
        this.username = username;
        this.role = role;

        initComponents();
        initUI();
    }

    private void initComponents() {
        // 1. Khởi tạo các Menu cha
        mnuHeThong = createMenu("Hệ thống quản lý");
        mnuTaiKhoan = createMenu("Quản lý tài khoản");
        mnuSach = createMenu("Quản lý sách");
        mnuHoiVien = createMenu("Quản lý hội viên");
        mnuLuotMuon = createMenu("Quản lý lượt mượn");
        mnuPhieuNhap = createMenu("Quản lý phiếu nhập");
        mnuBaoCao = createMenu("Báo cáo thống kê");

        // 2. Khởi tạo Menu con cho Hệ thống quản lý
        mniTrangChu = createMenuItem("Trang chủ");
        mniDangXuat = createMenuItem("Đăng xuất");

        mnuHeThong.add(mniTrangChu);
        mnuHeThong.addSeparator(); 
        mnuHeThong.add(mniDangXuat);
        mnuHeThong.addSeparator();

        
    }

    private void initUI() {
        setTitle("HỆ THỐNG QUẢN LÝ THƯ VIỆN");
        setSize(1280, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        //---------------- MENU BAR ----------------
        menuBar = new JMenuBar();
        menuBar.setLayout(new GridLayout(1, 0)); 
        menuBar.setOpaque(true);
        menuBar.setBackground(PRIMARY_COLOR);
        menuBar.setBorder(new EmptyBorder(0, 0, 0, 0));

        menuBar.add(mnuHeThong);
        menuBar.add(mnuTaiKhoan);
        menuBar.add(mnuSach);
        menuBar.add(mnuHoiVien);
        menuBar.add(mnuLuotMuon);
        menuBar.add(mnuPhieuNhap);
        menuBar.add(mnuBaoCao);

        setJMenuBar(menuBar);

        // Phân quyền: Chỉ Quản trị viên mới thấy menu Quản lý tài khoản
        if (!role.equalsIgnoreCase("Quản trị viên")) {
            menuBar.remove(mnuTaiKhoan);
        }

        pnlContent = new JPanel(new BorderLayout());
        pnlContent.setBackground(Color.WHITE);
        pnlContent.setBorder(new EmptyBorder(20, 20, 20, 20));

        resetToWelcomeScreen(); // Mặc định hiển thị màn hình chào mừng
        add(pnlContent, BorderLayout.CENTER);

        //---------------- STATUS BAR ----------------
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(new Color(245, 245, 245));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        lblStatus = new JLabel("Xin chào: " + username + " | " + role);
        JLabel lblDate = new JLabel(LocalDate.now().toString());

        statusPanel.add(lblStatus, BorderLayout.WEST);
        statusPanel.add(lblDate, BorderLayout.EAST);

        add(statusPanel, BorderLayout.SOUTH);
    }

    // Hàm tiện ích tạo Menu Cha
    private JMenu createMenu(String title) {
        JMenu menu = new JMenu(title);
        menu.setFont(MENU_FONT);
        menu.setForeground(Color.WHITE);
        menu.setOpaque(true);
        menu.setBackground(PRIMARY_COLOR);
        menu.setHorizontalAlignment(SwingConstants.CENTER);
        menu.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        return menu;
    }

    // Hàm tiện ích tạo Menu Con (Dropdown)
    private JMenuItem createMenuItem(String title) {
        JMenuItem menuItem = new JMenuItem(title);
        menuItem.setFont(MENU_ITEM_FONT);
        menuItem.setBackground(Color.WHITE);
        menuItem.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        return menuItem;
    }

    

    // Hàm nhúng Panel chức năng vào giữa màn hình
    public void setContentPanel(JPanel panel) {
        pnlContent.removeAll();
        pnlContent.add(panel, BorderLayout.CENTER);
        pnlContent.revalidate();
        pnlContent.repaint();
    }

    // Hàm trả về giao diện Welcome
    public void resetToWelcomeScreen() {
        pnlContent.removeAll();

        JPanel pnlWelcome = new JPanel();
        pnlWelcome.setLayout(new BoxLayout(pnlWelcome, BoxLayout.Y_AXIS));
        pnlWelcome.setBackground(Color.WHITE);

        JLabel lblWelcome = new JLabel("CHÀO MỪNG ĐẾN VỚI HỆ THỐNG QUẢN LÝ THƯ VIỆN");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblWelcome.setForeground(PRIMARY_COLOR);
        lblWelcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Phần mềm hỗ trợ quản lý thư viện hiệu quả");
        lblSub.setFont(new Font("Segoe UI", Font.ITALIC, 18));
        lblSub.setForeground(Color.GRAY);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        pnlWelcome.add(Box.createVerticalGlue());
        pnlWelcome.add(lblWelcome);
        pnlWelcome.add(Box.createRigidArea(new Dimension(0, 20)));
        pnlWelcome.add(lblSub);
        pnlWelcome.add(Box.createVerticalGlue());

        JLabel lblFooter = new JLabel("Developed by Hoang Thanh © 2026", SwingConstants.CENTER);
        lblFooter.setForeground(Color.GRAY);

        pnlContent.add(pnlWelcome, BorderLayout.CENTER);
        pnlContent.add(lblFooter, BorderLayout.SOUTH);

        pnlContent.revalidate();
        pnlContent.repaint();
    }
    
    public boolean showLogoutConfirm() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn đăng xuất?",
                "Xác nhận đăng xuất",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        return confirm == JOptionPane.YES_NO_OPTION; // Trả về true nếu bấm Yes
    }

    public void closeAllWindows() {
        for (Window window : Window.getWindows()) {
            window.dispose();
        }
    }

    public JMenu getMnuHeThong() {
        return mnuHeThong;
    }

    public void setMnuHeThong(JMenu mnuHeThong) {
        this.mnuHeThong = mnuHeThong;
    }

    public JMenu getMnuTaiKhoan() {
        return mnuTaiKhoan;
    }

    public void setMnuTaiKhoan(JMenu mnuTaiKhoan) {
        this.mnuTaiKhoan = mnuTaiKhoan;
    }

    public JMenu getMnuSach() {
        return mnuSach;
    }

    public void setMnuSach(JMenu mnuSach) {
        this.mnuSach = mnuSach;
    }

    public JMenu getMnuHoiVien() {
        return mnuHoiVien;
    }

    public void setMnuHoiVien(JMenu mnuHoiVien) {
        this.mnuHoiVien = mnuHoiVien;
    }

    public JMenu getMnuLuotMuon() {
        return mnuLuotMuon;
    }

    public void setMnuLuotMuon(JMenu mnuLuotMuon) {
        this.mnuLuotMuon = mnuLuotMuon;
    }

    public JMenu getMnuPhieuNhap() {
        return mnuPhieuNhap;
    }

    public void setMnuPhieuNhap(JMenu mnuPhieuNhap) {
        this.mnuPhieuNhap = mnuPhieuNhap;
    }

    public JMenu getMnuBaoCao() {
        return mnuBaoCao;
    }

    public void setMnuBaoCao(JMenu mnuBaoCao) {
        this.mnuBaoCao = mnuBaoCao;
    }

    public JMenuItem getMniTrangChu() {
        return mniTrangChu;
    }

    public void setMniTrangChu(JMenuItem mniTrangChu) {
        this.mniTrangChu = mniTrangChu;
    } 

    public JMenuItem getMniDangXuat() {
        return mniDangXuat;
    }

    public void setMniDangXuat(JMenuItem mniDangXuat) {
        this.mniDangXuat = mniDangXuat;
    }

    public JPanel getPnlContent() {
        return pnlContent;
    }

    public void setPnlContent(JPanel pnlContent) {
        this.pnlContent = pnlContent;
    }

    public JLabel getLblStatus() {
        return lblStatus;
    }

    public void setLblStatus(JLabel lblStatus) {
        this.lblStatus = lblStatus;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    
}