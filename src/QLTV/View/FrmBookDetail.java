package QLTV.view;

import QLTV.Model.Book;
import QLTV.Util.ImageUtil;
import javax.swing.*;
import java.awt.*;

public class FrmBookDetail extends JDialog {
    private Book book;

    public FrmBookDetail(Frame parent, Book book) {
        super(parent, "Chi tiết sách", true);
        this.book = book;
        initUI();
    }

    private void initUI() {
        setSize(750, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        JPanel pnlHeader = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(113, 89, 193)); 
                g2.fillRoundRect(0, 0, getWidth(), getHeight() + 20, 15, 15);
                g2.dispose();
            }
        };
        pnlHeader.setPreferredSize(new Dimension(0, 50));
        pnlHeader.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 12));
        JLabel lblTitle = new JLabel(" Thông tin chi tiết sách");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        pnlHeader.add(lblTitle);

        JPanel pnlBody = new JPanel(new BorderLayout(25, 0));
        pnlBody.setBackground(Color.WHITE);
        pnlBody.setBorder(BorderFactory.createEmptyBorder(30, 30, 20, 30));

        // 1. Bên trái: Khung chứa Ảnh
        JLabel lblImg = new JLabel("Chưa có ảnh", SwingConstants.CENTER);
        lblImg.setPreferredSize(new Dimension(200, 280));
        lblImg.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        lblImg.setBackground(new Color(245, 245, 245));
        lblImg.setOpaque(true);
        lblImg.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblImg.setForeground(new Color(180, 180, 180));

        // Load ảnh từ đường dẫn lưu trong DB thông qua ImageUtil
        if (book.getBookImage() != null && !book.getBookImage().isEmpty()) {
            ImageIcon icon = ImageUtil.readAndResizeImage(book.getBookImage(), 200, 280);
            if (icon != null) {
                lblImg.setIcon(icon);
                lblImg.setText("");
            }
        }

        // 2. Bên phải: Khung hiển thị thông tin Text
        JPanel pnlInfo = new JPanel(new GridLayout(7, 2, 5, 8));
        pnlInfo.setBackground(Color.WHITE);

        addInfoRow(pnlInfo, "Mã sách:", book.getBookCode(), false);
        addInfoRow(pnlInfo, "Tên sách:", book.getTitle(), true);
        addInfoRow(pnlInfo, "Tác giả:", book.getAuthor(), false);
        addInfoRow(pnlInfo, "Thể loại:", book.getCategory(), false);
        addInfoRow(pnlInfo, "Năm xuất bản:", book.getPublishYear() == 0 ? "" : String.valueOf(book.getPublishYear()), false);
        addInfoRow(pnlInfo, "Tổng số lượng:", String.valueOf(book.getQuantity()), false);
        addInfoRow(pnlInfo, "Ảnh:", book.getBookImage() != null ? book.getBookImage() : "N/A", false);

        pnlBody.add(lblImg, BorderLayout.WEST);
        pnlBody.add(pnlInfo, BorderLayout.CENTER);

        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        pnlFooter.setBackground(Color.WHITE);

        // Chỉ giữ lại một nút Quay lại
        JButton btnBack = new JButton("Quay lại");
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBack.setBackground(new Color(108, 117, 125));
        btnBack.setForeground(Color.WHITE);
        btnBack.setFocusPainted(false);
        btnBack.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btnBack.addActionListener(e -> dispose()); // Tự đóng JDialog khi bấm

        pnlFooter.add(btnBack);

        add(pnlHeader, BorderLayout.NORTH);
        add(pnlBody, BorderLayout.CENTER);
        add(pnlFooter, BorderLayout.SOUTH);
    }

    private void addInfoRow(JPanel pnl, String label, String value, boolean isBold) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(100, 100, 100));

        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", isBold ? Font.BOLD : Font.PLAIN, 14));
        val.setForeground(isBold ? new Color(113, 89, 193) : Color.BLACK);

        pnl.add(lbl);
        pnl.add(val);
    }
}