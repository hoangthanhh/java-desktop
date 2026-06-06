package QLTV.view;

import QLTV.Model.BorrowDetail;
import QLTV.Util.ImageUtil;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class FrmBorrowDetail extends JDialog {
    private String borrowCode;
    private String fullName;
    private List<Object[]> listDetails;

    public FrmBorrowDetail(Frame parent, String borrowCode, String fullName, List<Object[]> listDetails) {
        super(parent, "Chi tiết lượt mượn", true);
        this.borrowCode = borrowCode;
        this.fullName = fullName;
        this.listDetails = listDetails;
        initUI();
    }

    private void initUI() {
        setSize(600, 500);
        setLocationRelativeTo(getParent());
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
        JLabel lblTitle = new JLabel(" Chi tiết Phiếu mượn");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        pnlHeader.add(lblTitle);

        JPanel pnlBody = new JPanel(new BorderLayout(0, 20));
        pnlBody.setBackground(Color.WHITE);
        pnlBody.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JPanel pnlInfo = new JPanel(new GridLayout(2, 1, 5, 5));
        pnlInfo.setBackground(Color.WHITE);
        
        JLabel lblMa = new JLabel("Mã phiếu: " + borrowCode);
        lblMa.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblMa.setForeground(new Color(50, 50, 50));
        
        JLabel lblHv = new JLabel("Hội viên mượn: " + fullName);
        lblHv.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblHv.setForeground(new Color(0, 123, 255));
        
        pnlInfo.add(lblMa);
        pnlInfo.add(lblHv);

        JPanel pnlBooks = new JPanel();
        pnlBooks.setLayout(new BoxLayout(pnlBooks, BoxLayout.Y_AXIS));
        pnlBooks.setBackground(Color.WHITE);

        for (Object[] row : listDetails) {
            BorrowDetail detail = (BorrowDetail) row[0];
            String tenSach = (String) row[1];
            String anhSach = (String) row[2];

            JPanel pnlCard = createBookCard(detail, tenSach, anhSach);
            pnlBooks.add(pnlCard);
            pnlBooks.add(Box.createRigidArea(new Dimension(0, 15))); // Khoảng cách giữa các cuốn sách
        }

        JScrollPane scrollBooks = new JScrollPane(pnlBooks);
        scrollBooks.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)), "Danh sách sách"));
        scrollBooks.getViewport().setBackground(Color.WHITE);
        scrollBooks.getVerticalScrollBar().setUnitIncrement(16);

        pnlBody.add(pnlInfo, BorderLayout.NORTH);
        pnlBody.add(scrollBooks, BorderLayout.CENTER);

        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        pnlFooter.setBackground(Color.WHITE);

        JButton btnBack = new JButton("Đóng");
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBack.setBackground(new Color(108, 117, 125));
        btnBack.setForeground(Color.WHITE);
        btnBack.setFocusPainted(false);
        btnBack.setBorderPainted(false);
        btnBack.setBorder(BorderFactory.createEmptyBorder(8, 25, 8, 25));
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.addActionListener(e -> dispose());
        
        pnlFooter.add(btnBack);

        add(pnlHeader, BorderLayout.NORTH);
        add(pnlBody, BorderLayout.CENTER);
        add(pnlFooter, BorderLayout.SOUTH);
    }

    private JPanel createBookCard(BorrowDetail detail, String tenSach, String anhSach) {
        JPanel panel = new JPanel(new BorderLayout(15, 0));
        panel.setBackground(new Color(248, 249, 250));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120)); // Giới hạn chiều cao

        // Ảnh sách
        JLabel lblImg = new JLabel("", SwingConstants.CENTER);
        lblImg.setPreferredSize(new Dimension(75, 100));
        lblImg.setBackground(Color.WHITE);
        lblImg.setOpaque(true);
        lblImg.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));

        if (anhSach != null && !anhSach.isEmpty()) {
            ImageIcon icon = ImageUtil.readAndResizeImage(anhSach, 75, 100);
            if (icon != null) lblImg.setIcon(icon);
            else lblImg.setText("Lỗi ảnh");
        } else {
            lblImg.setText("N/A");
        }

        // Khung Text bên phải ảnh
        JPanel pnlText = new JPanel(new GridLayout(3, 1));
        pnlText.setBackground(new Color(248, 249, 250));
        
        JLabel lblTen = new JLabel("Tên sách: " + (tenSach != null ? tenSach : "Không rõ"));
        lblTen.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTen.setForeground(new Color(40, 40, 40));

        JLabel lblMa = new JLabel("Mã sách: " + detail.getBookId());
        lblMa.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMa.setForeground(Color.GRAY);

        JLabel lblSL = new JLabel("Số lượng mượn: " + detail.getQuantity() + " quyển");
        lblSL.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSL.setForeground(new Color(220, 53, 69)); // Màu đỏ nổi bật

        pnlText.add(lblTen);
        pnlText.add(lblMa);
        pnlText.add(lblSL);

        panel.add(lblImg, BorderLayout.WEST);
        panel.add(pnlText, BorderLayout.CENTER);

        return panel;
    }
}