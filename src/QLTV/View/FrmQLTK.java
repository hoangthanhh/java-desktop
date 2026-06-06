package QLTV.view;

import QLTV.Model.Account;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.util.List;

public class FrmQLTK extends JPanel {

    private JButton btnThem, btnSua, btnXoa, btnTim, btnDoiMatKhau, btnReset;
    private JButton btnTrangTruoc, btnTrangSau;
    private JLabel lblTrang;
    private JTable table;
    private JTextField txtTim;

    private JTextField txtTenND, txtTenDN, txtMatKhau, txtEmail, txtTuoi, txtDiaChi, txtSDT;
    private JComboBox<String> cboVaiTro, cboTrangThai;
    private JRadioButton radNam, radNu;
    private ButtonGroup grpGioiTinh;

    private final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private final Color COLOR_BG = new Color(245, 247, 250);
    private final Color COLOR_WHITE = Color.WHITE;
    private final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    private final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    private final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);

    public FrmQLTK() {
        initUI();
    }

    private void initUI() {
        setBackground(COLOR_BG);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel lblWelcome = new JLabel("QUẢN LÝ TÀI KHOẢN", SwingConstants.CENTER);
        lblWelcome.setFont(FONT_TITLE);
        lblWelcome.setForeground(COLOR_PRIMARY);
        lblWelcome.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // THAY ĐỔI: Sử dụng GridBagLayout để căn chỉnh form nhập liệu cân đối
        JPanel pnlInput = new JPanel(new GridBagLayout());
        pnlInput.setBackground(COLOR_WHITE);

        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                " Thông tin tài khoản "
        );
        titledBorder.setTitleFont(new Font("Segoe UI", Font.BOLD, 14));
        titledBorder.setTitleColor(COLOR_PRIMARY);
        pnlInput.setBorder(BorderFactory.createCompoundBorder(
                titledBorder,
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        // Khởi tạo các thành phần điều khiển
        txtTenND = createTextField();
        txtTenDN = createTextField();
        txtMatKhau = createTextField();
        txtEmail = createTextField();
        txtTuoi = createTextField();
        txtDiaChi = createTextField();
        txtSDT = createTextField();

        cboVaiTro = new JComboBox<>(new String[]{"Quản trị viên", "Thủ Thư"});
        cboVaiTro.setFont(FONT_NORMAL);
        cboVaiTro.setBackground(Color.WHITE);

        cboTrangThai = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});
        cboTrangThai.setFont(FONT_NORMAL);
        cboTrangThai.setBackground(Color.WHITE);

        radNam = new JRadioButton("Nam");
        radNu = new JRadioButton("Nữ");
        radNam.setFont(FONT_NORMAL);
        radNu.setFont(FONT_NORMAL);
        radNam.setOpaque(false);
        radNu.setOpaque(false);

        grpGioiTinh = new ButtonGroup();
        grpGioiTinh.add(radNam);
        grpGioiTinh.add(radNu);
        radNam.setSelected(true);

        JPanel pnlGioiTinh = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pnlGioiTinh.setOpaque(false);
        pnlGioiTinh.add(radNam);
        pnlGioiTinh.add(radNu);

        // Thiết lập cấu hình GridBagConstraints để phân bổ tọa độ hiển thị
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 12, 6, 12); // Khoảng cách đệm giữa các ô nhập liệu

        // Hàng 1: Tên người dùng & Tên đăng nhập
        addInputGBC(pnlInput, "Tên người dùng (*):", txtTenND, 0, 0, gbc);
        addInputGBC(pnlInput, "Tên đăng nhập (*):", txtTenDN, 1, 0, gbc);

        // Hàng 2: Mật khẩu & Email
        addInputGBC(pnlInput, "Mật khẩu (*):", txtMatKhau, 0, 1, gbc);
        addInputGBC(pnlInput, "Email (*):", txtEmail, 1, 1, gbc);

        // Hàng 3: Số điện thoại & Tuổi
        addInputGBC(pnlInput, "Số điện thoại (*):", txtSDT, 0, 2, gbc);
        addInputGBC(pnlInput, "Tuổi :", txtTuoi, 1, 2, gbc);

        // Hàng 4: Giới tính & Vai trò
        addInputGBC(pnlInput, "Giới tính :", pnlGioiTinh, 0, 3, gbc);
        addInputGBC(pnlInput, "Vai trò (*):", cboVaiTro, 1, 3, gbc);

        // Hàng 5: Địa chỉ & Trạng thái
        addInputGBC(pnlInput, "Địa chỉ:", txtDiaChi, 0, 4, gbc);
        addInputGBC(pnlInput, "Trạng thái:", cboTrangThai, 1, 4, gbc);


        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        pnlBtn.setOpaque(false);

        btnThem = createButton("Thêm mới", new Color(40, 167, 69));
        btnSua = createButton("Cập nhật", new Color(255, 193, 7));
        btnXoa = createButton("Xóa (Khóa)", new Color(220, 53, 69));
        btnDoiMatKhau = createButton("Đổi mật khẩu", COLOR_PRIMARY);
        btnReset = createButton("Làm mới", new Color(108, 117, 125));

        btnSua.setForeground(Color.BLACK);

        pnlBtn.add(btnThem);
        pnlBtn.add(btnSua);
        pnlBtn.add(btnXoa);
        pnlBtn.add(btnDoiMatKhau);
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
        txtTim.setPreferredSize(new Dimension(200, 30));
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

        table.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"ID", "STT", "Tên ND", "Tên ĐN", "Email", "Tuổi", "Giới tính", "Địa chỉ", "SĐT", "Vai trò", "Trạng thái"}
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

    // THÊM MỚI: Hàm bổ trợ chia GridBagLayout theo cặp nhãn - thành phần điều khiển
    private void addInputGBC(JPanel panel, String labelText, JComponent comp, int columnPair, int row, GridBagConstraints gbc) {
        JLabel lbl;
        if (labelText.contains("(*)")) {
            String text = labelText.replace("(*)", "").trim();
            lbl = new JLabel("<html>" + text + " <font color='red'>(*)</font></html>");
        } else {
            lbl = new JLabel(labelText);
        }
        lbl.setFont(FONT_LABEL);

        // 1. Cấu hình vị trí cho Nhãn (Label)
        gbc.gridx = columnPair * 2;
        gbc.gridy = row;
        gbc.weightx = 0.0; // Nhãn giữ nguyên kích thước vừa đủ
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(lbl, gbc);

        // 2. Cấu hình vị trí cho Thành phần nhập dữ liệu (Component)
        gbc.gridx = columnPair * 2 + 1;
        gbc.gridy = row;
        gbc.weightx = 1.0; // Ô nhập liệu tự mở rộng chiếm không gian trống
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(comp, gbc);
    }

    public void showTableData(List<Account> list, int currentPage, int rowsPerPage) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        int stt = (currentPage - 1) * rowsPerPage + 1;

        for (Account acc : list) {
            String strTrangThai = (acc.getStatus() == 1) ? "Hoạt động" : "Đã khóa";
            model.addRow(new Object[]{
                acc.getAccountId(),
                stt++,
                acc.getFullName(),
                acc.getUsername(),
                acc.getEmail(),
                acc.getAge() == 0 ? "" : acc.getAge(),
                acc.getGender(),
                acc.getAddress(),
                acc.getPhone(),
                acc.getRole(),
                strTrangThai
            });
        }
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);
    }

    public void addTableMouseListener(MouseAdapter adapter) {
        table.addMouseListener(adapter);
    }

    public int getSelectedRow() {
        return table.getSelectedRow();
    }

    public int getSelectedAccountId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return -1;
        }
        return Integer.parseInt(table.getValueAt(row, 0).toString());
    }

    public void clearForm() {
        txtTenND.setText("");
        txtTenDN.setText("");
        txtTenDN.setEditable(true);
        txtMatKhau.setText("");
        txtMatKhau.setEditable(true);
        txtEmail.setText("");
        txtTuoi.setText("");
        txtDiaChi.setText("");
        txtSDT.setText("");
        radNam.setSelected(true);
        cboVaiTro.setSelectedIndex(0);
        cboTrangThai.setSelectedIndex(0);
        table.clearSelection();
    }

    public void fillForm(int row) {
        txtTenND.setText(table.getValueAt(row, 2).toString());
        txtTenDN.setText(table.getValueAt(row, 3).toString());
        txtTenDN.setEditable(false);
        txtMatKhau.setText("******");
        txtMatKhau.setEditable(false); 
        txtEmail.setText(table.getValueAt(row, 4) != null ? table.getValueAt(row, 4).toString() : "");
        txtTuoi.setText(table.getValueAt(row, 5) != null ? table.getValueAt(row, 5).toString() : "");
        String gt = table.getValueAt(row, 6).toString();
        if ("Nam".equalsIgnoreCase(gt)) {
            radNam.setSelected(true);
        } else {
            radNu.setSelected(true);
        }
        txtDiaChi.setText(table.getValueAt(row, 7) != null ? table.getValueAt(row, 7).toString() : "");
        txtSDT.setText(table.getValueAt(row, 8) != null ? table.getValueAt(row, 8).toString() : "");
        
        String vaiTro = table.getValueAt(row, 9).toString().trim();
        if (vaiTro.equalsIgnoreCase("Quản trị viên")) {
            cboVaiTro.setSelectedItem("Quản trị viên");
        } else {
            cboVaiTro.setSelectedItem("Thủ Thư");
        }
        
        String trangThai = table.getValueAt(row, 10).toString().trim();
        if (trangThai.equalsIgnoreCase("Hoạt động")) {
            cboTrangThai.setSelectedIndex(0);
        } else {
            cboTrangThai.setSelectedIndex(1);
        }
    }

    public String getTenND() { return txtTenND.getText().trim(); }
    public String getTenDN() { return txtTenDN.getText().trim(); }
    public String getMatKhau() { return txtMatKhau.getText(); }
    public String getEmail() { return txtEmail.getText().trim(); }
    public String getTuoiStr() { return txtTuoi.getText().trim(); }
    public String getDiaChi() { return txtDiaChi.getText().trim(); }
    public String getSDT() { return txtSDT.getText().trim(); }
    public String getGioiTinh() { return radNam.isSelected() ? "Nam" : "Nữ"; }
    public String getVaiTro() { return cboVaiTro.getSelectedItem().toString(); }
    public int getTrangThai() { return cboTrangThai.getSelectedIndex() == 0 ? 1 : 0; }
    public String getKeyword() { return txtTim.getText().trim(); }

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

    public String showInputDialog(String msg) {
        return JOptionPane.showInputDialog(this, msg);
    }

    public JButton getBtnThem() { return btnThem; }
    public JButton getBtnSua() { return btnSua; }
    public JButton getBtnXoa() { return btnXoa; }
    public JButton getBtnTim() { return btnTim; }
    public JButton getBtnDoiMatKhau() { return btnDoiMatKhau; }
    public JButton getBtnReset() { return btnReset; }
    public JButton getBtnTrangTruoc() { return btnTrangTruoc; }
    public JButton getBtnTrangSau() { return btnTrangSau; }
}