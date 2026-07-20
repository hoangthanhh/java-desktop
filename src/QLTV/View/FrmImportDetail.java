package QLTV.view;

import QLTV.DTO.ImportDetailDTO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class FrmImportDetail extends JDialog {

    private JTable tblDetails;

    public FrmImportDetail(Frame parent, String receiptId, List<ImportDetailDTO> details) {
        super(parent, "Chi tiết phiếu nhập", true);
        initUI(receiptId, details);
    }

    private void initUI(String maPn, List<ImportDetailDTO> details) {
        setSize(650, 450);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // --- Header (Thanh màu tím bo góc trên giống FrmBookDetail) ---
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
        JLabel lblTitle = new JLabel(" Chi tiết mặt hàng trong Phiếu: " + maPn);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        pnlHeader.add(lblTitle);

        // --- Body (Chứa JTable) ---
        JPanel pnlBody = new JPanel(new BorderLayout());
        pnlBody.setBackground(Color.WHITE);
        pnlBody.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        tblDetails = new JTable();
        tblDetails.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tblDetails.setRowHeight(30);
        tblDetails.setSelectionBackground(new Color(204, 229, 255));

        JTableHeader header = tblDetails.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        javax.swing.table.DefaultTableCellRenderer headerRenderer = new javax.swing.table.DefaultTableCellRenderer();
        headerRenderer.setBackground(new Color(0, 123, 255));
        headerRenderer.setForeground(Color.WHITE);
        headerRenderer.setFont(new Font("Segoe UI", Font.BOLD, 14));
        headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tblDetails.getTableHeader().setDefaultRenderer(headerRenderer);

        tblDetails.setModel(new DefaultTableModel(
                new Object[][]{}, new String[]{"Mã sách", "Tên sách", "Số lượng nhập"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        // Đổ dữ liệu
        DefaultTableModel model = (DefaultTableModel) tblDetails.getModel();
        details.stream().forEach(dto -> {
            model.addRow(new Object[]{dto.getBookId(), dto.getBookTitle(), dto.getQuantity()});
        });

        JScrollPane scroll = new JScrollPane(tblDetails);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        pnlBody.add(scroll, BorderLayout.CENTER);

        // --- Footer (Nút bấm) ---
        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        pnlFooter.setBackground(Color.WHITE);

        JButton btnClose = new JButton("Quay lại");
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnClose.setBackground(new Color(108, 117, 125));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFocusPainted(false);
        btnClose.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btnClose.addActionListener(e -> dispose());

        pnlFooter.add(btnClose);

        add(pnlHeader, BorderLayout.NORTH);
        add(pnlBody, BorderLayout.CENTER);
        add(pnlFooter, BorderLayout.SOUTH);
    }
}
