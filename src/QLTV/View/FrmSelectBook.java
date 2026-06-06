package QLTV.view;

import QLTV.Model.Book;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.util.List;

public class FrmSelectBook extends JDialog {

    private JTextField txtTimKiem;
    private JButton btnTim, btnChon, btnHuy, btnTruoc, btnSau;
    private JLabel lblTrang;
    private JTable table;

    private boolean isSelected = false;
    private String selectedMaSach = null;
    private String selectedTenSach = null;

    // --- HẰNG SỐ ĐỒNG BỘ GIAO DIỆN (CSS STYLE) ---
    private final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private final Color COLOR_BG = new Color(245, 247, 250);
    private final Color COLOR_WHITE = Color.WHITE;
    private final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    private final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    private final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);

    public FrmSelectBook(Frame parent, boolean modal) {
        super(parent, "Tìm kiếm và Chọn Sách", modal);
        initUI();
    }

    private void initUI() {
        setSize(850, 500);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(COLOR_BG);

        // --- TOP: Tiêu đề & Thanh tìm kiếm ---
        JPanel pnlNorth = new JPanel(new BorderLayout(5, 5));
        pnlNorth.setOpaque(false);
        pnlNorth.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));

        JLabel lblTitle = new JLabel("CHỌN ĐẦU SÁCH MƯỢN", SwingConstants.CENTER);
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(COLOR_PRIMARY);
        pnlNorth.add(lblTitle, BorderLayout.NORTH);

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        pnlSearch.setOpaque(false);
        
        JLabel lblTim = new JLabel("Nhập Tên / Mã Sách:");
        lblTim.setFont(FONT_LABEL);
        txtTimKiem = createTextField();
        txtTimKiem.setPreferredSize(new Dimension(300, 32));
        btnTim = createButton("Tìm kiếm", COLOR_PRIMARY);
        
        pnlSearch.add(lblTim);
        pnlSearch.add(txtTimKiem);
        pnlSearch.add(btnTim);
        pnlNorth.add(pnlSearch, BorderLayout.CENTER);

        // --- CENTER: Bảng danh sách kết quả ---
        JPanel pnlCenter = new JPanel(new BorderLayout());
        pnlCenter.setOpaque(false);
        pnlCenter.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        table = new JTable();
        table.setFont(FONT_NORMAL);
        table.setRowHeight(34);
        table.setSelectionBackground(new Color(204, 229, 255));
        table.setSelectionForeground(Color.BLACK);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 30));

        javax.swing.table.DefaultTableCellRenderer headerRenderer = new javax.swing.table.DefaultTableCellRenderer();
        headerRenderer.setBackground(COLOR_PRIMARY);
        headerRenderer.setForeground(COLOR_WHITE);
        headerRenderer.setFont(FONT_LABEL);
        headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getTableHeader().setDefaultRenderer(headerRenderer);

        table.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Mã Sách", "Tên Sách", "Tác Giả", "Thể Loại", "Tồn Kho"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        });
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(COLOR_WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        pnlCenter.add(scroll, BorderLayout.CENTER);

        // --- BOTTOM: Phân trang & Cụm nút xác nhận ---
        JPanel pnlBottom = new JPanel(new BorderLayout());
        pnlBottom.setOpaque(false);
        pnlBottom.setBorder(BorderFactory.createEmptyBorder(10, 20, 15, 20));

        JPanel pnlPagination = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlPagination.setOpaque(false);
        btnTruoc = createButton("< Trước", COLOR_PRIMARY);
        lblTrang = new JLabel("Trang 1 / ?");
        lblTrang.setFont(FONT_LABEL);
        btnSau = createButton("Sau >", COLOR_PRIMARY);
        pnlPagination.add(btnTruoc);
        pnlPagination.add(lblTrang);
        pnlPagination.add(btnSau);

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlActions.setOpaque(false);
        btnChon = createButton("Chọn Sách", new Color(40, 167, 69));
        btnHuy = createButton("Hủy", new Color(108, 117, 125));
        pnlActions.add(btnChon);
        pnlActions.add(btnHuy);

        pnlBottom.add(pnlPagination, BorderLayout.WEST);
        pnlBottom.add(pnlActions, BorderLayout.EAST);

        add(pnlNorth, BorderLayout.NORTH);
        add(pnlCenter, BorderLayout.CENTER);
        add(pnlBottom, BorderLayout.SOUTH);
    }

    // --- CÁC HÀM TIỆN ÍCH THIẾT KẾ ĐỒNG BỘ UI ---
    private JTextField createTextField() {
        JTextField txt = new JTextField();
        txt.setFont(FONT_NORMAL);
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(204, 204, 204)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        return txt;
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 15, 6, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        return btn;
    }

    // =================================================================================
    // CÁC HÀM GIAO TIẾP VỚI CONTROLLER (PASSIVE VIEW PATTERN)
    // =================================================================================
    public void showTableData(List<Book> list) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        for (Book b : list) {
            model.addRow(new Object[]{
                b.getBookCode(),
                b.getTitle(),
                b.getAuthor(),
                b.getCategory(),
                b.getQuantity()
            });
        }
    }

    public void updatePaginationLabel(int current, int total) {
        lblTrang.setText("Trang " + current + " / " + total);
    }

    public void confirmSelection() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            selectedMaSach = table.getValueAt(row, 0).toString();
            selectedTenSach = table.getValueAt(row, 1).toString();
            isSelected = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một cuốn sách trên bảng dữ liệu!", "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void showErrorMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Hệ thống lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public String getKeyword() {
        return txtTimKiem.getText().trim();
    }

    public boolean isSelected() { return isSelected; }
    public String getSelectedMaSach() { return selectedMaSach; }
    public String getSelectedTenSach() { return selectedTenSach; }

    // Đẩy sự kiện ra ngoài Controller xử lý
    public JButton getBtnTim() { return btnTim; }
    public JButton getBtnTruoc() { return btnTruoc; }
    public JButton getBtnSau() { return btnSau; }
    public JButton getBtnChon() { return btnChon; }
    public JButton getBtnHuy() { return btnHuy; }
    public void addTableMouseListener(MouseAdapter adapter) { table.addMouseListener(adapter); }
}