package QLTV.view;

import QLTV.DTO.ImportReceiptDTO;
import QLTV.Model.ImportReceipt;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class FrmImportReceipt extends JPanel {

    private JButton btnTaoPhieu, btnChiTiet, btnReset, btnTim;
    private JTextField txtTimKiem;
    private JButton btnTrangTruoc, btnTrangSau;
    private JLabel lblTrang;
    private JTable table;

    // Hằng số giao diện đồng bộ
    private final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private final Color COLOR_BG = new Color(245, 247, 250);
    private final Color COLOR_WHITE = Color.WHITE;
    private final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    private final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);

    public FrmImportReceipt() {
        initUI();
    }

    private void initUI() {
        setBackground(COLOR_BG);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // --- 1. TIÊU ĐỀ ---
        JLabel lblWelcome = new JLabel("QUẢN LÝ PHIẾU NHẬP SÁCH", SwingConstants.CENTER);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblWelcome.setForeground(COLOR_PRIMARY);
        lblWelcome.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        // --- 2. THANH CÔNG CỤ (ACTION BAR) ---
        JPanel pnlActionBar = new JPanel(new BorderLayout(10, 10));
        pnlActionBar.setOpaque(false);

        // Cụm nút bấm bên trái
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlButtons.setOpaque(false);

        btnTaoPhieu = createButton("+ Lập Phiếu Nhập", new Color(40, 167, 69));
        btnChiTiet = createButton("Xem Chi Tiết", COLOR_PRIMARY);
        btnReset = createButton("Làm Mới", new Color(108, 117, 125));

        pnlButtons.add(btnTaoPhieu);
        pnlButtons.add(btnChiTiet);
        pnlButtons.add(btnReset);

        // Cụm tìm kiếm bên phải
        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlSearch.setOpaque(false);

        txtTimKiem = new JTextField();
        txtTimKiem.setPreferredSize(new Dimension(300, 30));
        txtTimKiem.setFont(FONT_NORMAL);
        txtTimKiem.setToolTipText("Tìm theo Mã phiếu, Người nhập, Tên sách...");

        btnTim = createButton("Tìm", COLOR_PRIMARY);
        btnTim.setPreferredSize(new Dimension(70, 28));

        pnlSearch.add(new JLabel("Tìm kiếm:"));
        pnlSearch.add(txtTimKiem);
        pnlSearch.add(btnTim);

        pnlActionBar.add(pnlButtons, BorderLayout.WEST);
        pnlActionBar.add(pnlSearch, BorderLayout.EAST);

        JPanel pnlNorth = new JPanel(new BorderLayout());
        pnlNorth.setOpaque(false);
        pnlNorth.add(lblWelcome, BorderLayout.NORTH);
        pnlNorth.add(pnlActionBar, BorderLayout.CENTER);
        add(pnlNorth, BorderLayout.NORTH);

        // --- 3. BẢNG DANH SÁCH PHIẾU NHẬP ---
        table = new JTable();
        table.setFont(FONT_NORMAL);
        table.setRowHeight(34);
        table.setSelectionBackground(new Color(204, 229, 255));
        table.setSelectionForeground(Color.BLACK);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 60));

        javax.swing.table.DefaultTableCellRenderer headerRenderer = new javax.swing.table.DefaultTableCellRenderer();
        headerRenderer.setBackground(COLOR_PRIMARY);
        headerRenderer.setForeground(COLOR_WHITE);
        headerRenderer.setFont(FONT_LABEL);
        headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getTableHeader().setDefaultRenderer(headerRenderer);

        // Định dạng cột hiển thị
        table.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"STT", "Mã Phiếu Nhập", "Thời Gian Nhập", "Người Lập Phiếu", "Tổng Số Lượng Nhập"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- 4. THANH PHÂN TRANG ---
        JPanel pnlPagination = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        pnlPagination.setOpaque(false);

        btnTrangTruoc = createButton("Trước", COLOR_PRIMARY);
        btnTrangTruoc.setPreferredSize(new Dimension(80, 28));

        lblTrang = new JLabel("Trang 1 / ?");
        lblTrang.setFont(FONT_LABEL);

        btnTrangSau = createButton("Sau", COLOR_PRIMARY);
        btnTrangSau.setPreferredSize(new Dimension(80, 28));

        pnlPagination.add(btnTrangTruoc);
        pnlPagination.add(lblTrang);
        pnlPagination.add(btnTrangSau);

        add(pnlPagination, BorderLayout.SOUTH);
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        return btn;
    }

    public void showTableData(java.util.List<ImportReceiptDTO> list, int currentPage, int rowsPerPage) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        java.util.concurrent.atomic.AtomicInteger stt = new java.util.concurrent.atomic.AtomicInteger((currentPage - 1) * rowsPerPage + 1);

        list.stream().forEach(dto -> {
            model.addRow(new Object[]{
                stt.getAndIncrement(),
                dto.getReceiptId(),
                dto.getImportDate().toString(),
                dto.getCreatorName(),
                dto.getTotalQuantity()
            });
        });
    }

    // --- CÁC HÀM GIAO TIẾP DIALOG THÔNG BÁO ---
    public void showMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showWarningMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
    }

    public void showErrorMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    // --- GETTERS CHO CONTROLLER SỬ DỤNG ---
    public JButton getBtnTaoPhieu() {
        return btnTaoPhieu;
    }

    public JButton getBtnChiTiet() {
        return btnChiTiet;
    }

    public JButton getBtnReset() {
        return btnReset;
    }

    public JButton getBtnTim() {
        return btnTim;
    }

    public JButton getBtnTrangTruoc() {
        return btnTrangTruoc;
    }

    public JButton getBtnTrangSau() {
        return btnTrangSau;
    }

    public JTextField getTxtTimKiem() {
        return txtTimKiem;
    }

    public JTable getTable() {
        return table;
    }

    public JLabel getLblTrang() {
        return lblTrang;
    }
}
