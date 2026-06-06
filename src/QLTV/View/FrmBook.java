package QLTV.view;

import QLTV.Model.Book;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.util.List;

public class FrmBook extends JPanel {

    private JButton btnThem, btnSua, btnXoa, btnTim, btnReset, btnChiTiet;
    private JButton btnTrangTruoc, btnTrangSau, btnChonAnh;
    private JLabel lblTrang;
    private JTable table;
    private JTextField txtTim;

    private JTextField txtMaSach, txtTenSach, txtTacGia, txtNamXB, txtTheLoai, txtSoLuong, txtAnhSach;
    private JComboBox<String> cboTrangThai; // Thêm ComboBox Trạng thái

    private final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private final Color COLOR_BG = new Color(245, 247, 250);
    private final Color COLOR_WHITE = Color.WHITE;
    private final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    private final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    private final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);

    public FrmBook() {
        initUI();
    }

    private void initUI() {
        setBackground(COLOR_BG);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel lblWelcome = new JLabel("QUẢN LÝ SÁCH", SwingConstants.CENTER);
        lblWelcome.setFont(FONT_TITLE);
        lblWelcome.setForeground(COLOR_PRIMARY);
        lblWelcome.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // SỬ DỤNG GRIDBAGLAYOUT CHO FORM CÂN ĐỐI
        JPanel pnlInput = new JPanel(new GridBagLayout());
        pnlInput.setBackground(COLOR_WHITE);

        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                " Thông tin sách "
        );
        titledBorder.setTitleFont(new Font("Segoe UI", Font.BOLD, 14));
        titledBorder.setTitleColor(COLOR_PRIMARY);
        pnlInput.setBorder(BorderFactory.createCompoundBorder(
                titledBorder,
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        txtMaSach = createTextField();
        txtTenSach = createTextField();
        txtTacGia = createTextField();
        txtNamXB = createTextField();
        txtTheLoai = createTextField();
        txtSoLuong = createTextField();

        cboTrangThai = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});
        cboTrangThai.setFont(FONT_NORMAL);
        cboTrangThai.setBackground(Color.WHITE);

        txtAnhSach = createTextField();
        txtAnhSach.setEditable(false);
        txtAnhSach.setBackground(new Color(240, 240, 240));

        JPanel pnlChonAnh = new JPanel(new BorderLayout(5, 0));
        pnlChonAnh.setOpaque(false);
        pnlChonAnh.add(txtAnhSach, BorderLayout.CENTER);

        btnChonAnh = new JButton("...");
        btnChonAnh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnChonAnh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnChonAnh.setBackground(COLOR_PRIMARY);
        btnChonAnh.setForeground(COLOR_WHITE);
        btnChonAnh.setFocusPainted(false);
        btnChonAnh.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        pnlChonAnh.add(btnChonAnh, BorderLayout.EAST);

        // THIẾT LẬP TỌA ĐỘ BẰNG GRIDBAGCONSTRAINTS
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 12, 6, 12);

        // Hàng 1
        addInputGBC(pnlInput, "Mã sách (*):", txtMaSach, 0, 0, gbc);
        addInputGBC(pnlInput, "Tên sách (*):", txtTenSach, 1, 0, gbc);

        // Hàng 2
        addInputGBC(pnlInput, "Tác giả (*):", txtTacGia, 0, 1, gbc);
        addInputGBC(pnlInput, "Năm xuất bản:", txtNamXB, 1, 1, gbc);

        // Hàng 3
        addInputGBC(pnlInput, "Thể loại:", txtTheLoai, 0, 2, gbc);
        addInputGBC(pnlInput, "Số lượng (*):", txtSoLuong, 1, 2, gbc);

        // Hàng 4
        addInputGBC(pnlInput, "Trạng thái:", cboTrangThai, 0, 3, gbc);
        addInputGBC(pnlInput, "Ảnh bìa:", pnlChonAnh, 1, 3, gbc);

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        pnlBtn.setOpaque(false);

        btnThem = createButton("Thêm mới", new Color(40, 167, 69));
        btnSua = createButton("Cập nhật", new Color(255, 193, 7));
        btnXoa = createButton("Xóa (Khóa)", new Color(220, 53, 69));
        btnChiTiet = createButton("Xem chi tiết", COLOR_PRIMARY);
        btnReset = createButton("Làm mới", new Color(108, 117, 125));

        btnSua.setForeground(Color.BLACK);

        pnlBtn.add(btnThem);
        pnlBtn.add(btnSua);
        pnlBtn.add(btnXoa);
        pnlBtn.add(btnChiTiet);
        pnlBtn.add(btnReset);

        JPanel pnlTop = new JPanel(new BorderLayout(5, 5));
        pnlTop.setOpaque(false);
        pnlTop.add(pnlInput, BorderLayout.CENTER);
        pnlTop.add(pnlBtn, BorderLayout.SOUTH);

        JPanel pnlNorth = new JPanel(new BorderLayout());
        pnlNorth.setOpaque(false);
        pnlNorth.add(lblWelcome, BorderLayout.NORTH);
        pnlNorth.add(pnlTop, BorderLayout.CENTER);
        add(pnlNorth, BorderLayout.NORTH);

        JPanel pnlCenter = new JPanel(new BorderLayout(5, 5));
        pnlCenter.setOpaque(false);

        JPanel pnlActionContent = new JPanel(new BorderLayout());
        pnlActionContent.setOpaque(false);

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlSearch.setOpaque(false);
        JLabel lblTim = new JLabel("Tìm kiếm:");
        lblTim.setFont(FONT_LABEL);
        pnlSearch.add(lblTim);
        txtTim = createTextField();
        txtTim.setPreferredSize(new Dimension(250, 30));
        pnlSearch.add(txtTim);
        btnTim = createButton("Tìm", COLOR_PRIMARY);
        btnTim.setPreferredSize(new Dimension(80, 28));
        pnlSearch.add(btnTim);

        JPanel pnlPagination = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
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
        pnlActionContent.add(pnlSearch, BorderLayout.WEST);
        pnlActionContent.add(pnlPagination, BorderLayout.EAST);
        pnlCenter.add(pnlActionContent, BorderLayout.NORTH);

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

        // THÊM CỘT TRẠNG THÁI VÀO BẢNG
        table.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"STT", "Mã Sách", "Tên Sách", "Tác Giả", "Năm XB", "Thể Loại", "Số Lượng", "Trạng thái", "Ảnh"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(COLOR_WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));

        pnlCenter.add(scroll, BorderLayout.CENTER);
        add(pnlCenter, BorderLayout.CENTER);
    }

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
        btn.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btn.setOpaque(true);
        return btn;
    }

    // Hàm tạo GridBagLayout chuẩn
    private void addInputGBC(JPanel panel, String labelText, JComponent comp, int columnPair, int row, GridBagConstraints gbc) {
        JLabel lbl;
        if (labelText.contains("(*)")) {
            String text = labelText.replace("(*)", "").trim();
            lbl = new JLabel("<html>" + text + " <font color='red'>(*)</font></html>");
        } else {
            lbl = new JLabel(labelText);
        }
        lbl.setFont(FONT_LABEL);

        gbc.gridx = columnPair * 2;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(lbl, gbc);

        gbc.gridx = columnPair * 2 + 1;
        gbc.gridy = row;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(comp, gbc);
    }

    // =================================================================================
    // CÁC HÀM GIAO TIẾP VỚI CONTROLLER
    // =================================================================================
    public void showTableData(List<Book> list, int currentPage, int rowsPerPage) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        int stt = (currentPage - 1) * rowsPerPage + 1;
        for (Book b : list) {
            String strTrangThai = (b.getStatus() == 1) ? "Hoạt động" : "Ngừng sử dụng";
            model.addRow(new Object[]{
                stt++,
                b.getBookCode(),
                b.getTitle(),
                b.getAuthor(),
                b.getPublishYear() == 0 ? "" : b.getPublishYear(),
                b.getCategory(),
                b.getQuantity(),
                strTrangThai, // Trạng thái ở index 7
                b.getBookImage() // Ảnh đẩy xuống index 8
            });
        }

        // Ẩn cột Ảnh (Index 8)
        table.getColumnModel().getColumn(8).setMinWidth(0);
        table.getColumnModel().getColumn(8).setMaxWidth(0);
        table.getColumnModel().getColumn(8).setWidth(0);
    }

    public void addTableMouseListener(MouseAdapter adapter) {
        table.addMouseListener(adapter);
    }

    public int getSelectedRow() {
        return table.getSelectedRow();
    }

    public String getSelectedMaSach() {
        int row = table.getSelectedRow();
        return row < 0 ? null : table.getValueAt(row, 1).toString();
    }

    public void clearForm() {
        txtMaSach.setText("");
        txtMaSach.setEditable(true);
        txtTenSach.setText("");
        txtTacGia.setText("");
        txtNamXB.setText("");
        txtTheLoai.setText("");
        txtSoLuong.setText("");
        txtAnhSach.setText("");
        cboTrangThai.setSelectedIndex(0); // Reset trạng thái
        table.clearSelection();
    }

    public void fillForm(int row) {
        txtMaSach.setText(table.getValueAt(row, 1).toString());
        txtMaSach.setEditable(false);
        txtTenSach.setText(table.getValueAt(row, 2).toString());
        txtTacGia.setText(table.getValueAt(row, 3) != null ? table.getValueAt(row, 3).toString() : "");
        txtNamXB.setText(table.getValueAt(row, 4).toString());
        txtTheLoai.setText(table.getValueAt(row, 5) != null ? table.getValueAt(row, 5).toString() : "");
        txtSoLuong.setText(table.getValueAt(row, 6).toString());

        String trangThai = table.getValueAt(row, 7).toString().trim();
        if (trangThai.equalsIgnoreCase("Hoạt động")) {
            cboTrangThai.setSelectedIndex(0);
        } else {
            cboTrangThai.setSelectedIndex(1);
        }

        Object imgPath = table.getValueAt(row, 8); // Ảnh ở cột 8
        txtAnhSach.setText(imgPath != null ? imgPath.toString() : "");
    }

    // Getters
    public String getKeyword() {
        return txtTim.getText().trim();
    }

    public String getMaSach() {
        return txtMaSach.getText().trim();
    }

    public String getTenSach() {
        return txtTenSach.getText().trim();
    }

    public String getTacGia() {
        return txtTacGia.getText().trim();
    }

    public String getNamXB() {
        return txtNamXB.getText().trim();
    }

    public String getTheLoai() {
        return txtTheLoai.getText().trim();
    }

    public String getSoLuong() {
        return txtSoLuong.getText().trim();
    }

    public String getAnhSach() {
        return txtAnhSach.getText().trim();
    }

    public int getTrangThai() {
        return cboTrangThai.getSelectedIndex() == 0 ? 1 : 0;
    }

    public void setAnhSach(String path) {
        txtAnhSach.setText(path);
    }

    public void updatePaginationLabel(int current, int total) {
        lblTrang.setText("Trang " + current + " / " + total);
    }

    public void showMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showErrorMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
    }

    public int showConfirmDialog(String msg, String title) {
        return JOptionPane.showConfirmDialog(this, msg, title, JOptionPane.YES_NO_OPTION);
    }

    public JButton getBtnThem() {
        return btnThem;
    }

    public JButton getBtnSua() {
        return btnSua;
    }

    public JButton getBtnXoa() {
        return btnXoa;
    }

    public JButton getBtnTim() {
        return btnTim;
    }

    public JButton getBtnChiTiet() {
        return btnChiTiet;
    }

    public JButton getBtnReset() {
        return btnReset;
    }

    public JButton getBtnTrangTruoc() {
        return btnTrangTruoc;
    }

    public JButton getBtnTrangSau() {
        return btnTrangSau;
    }

    public JButton getBtnChonAnh() {
        return btnChonAnh;
    }
}
