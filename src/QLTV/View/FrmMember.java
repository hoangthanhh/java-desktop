package QLTV.view;

import QLTV.Model.Member;
import QLTV.Model.MemberStatus;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.util.List;

public class FrmMember extends JPanel {

    private JButton btnThem, btnSua, btnXoa, btnTim, btnReset;
    private JButton btnTrangTruoc, btnTrangSau;
    private JLabel lblTrang;
    private JTable table;
    private JTextField txtTim;

    private JTextField txtMaHV, txtTenHV, txtTuoi, txtDiaChi, txtSDT;
    private JRadioButton radNam, radNu;
    private ButtonGroup bgGioiTinh;
    private JComboBox<String> cboTrangThai; // Thêm ComboBox Trạng thái

    private final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private final Color COLOR_BG = new Color(245, 247, 250);
    private final Color COLOR_WHITE = Color.WHITE;
    private final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    private final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    private final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);

    public FrmMember() {
        initUI();
    }

    private void initUI() {
        setBackground(COLOR_BG);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel lblWelcome = new JLabel("QUẢN LÝ HỘI VIÊN", SwingConstants.CENTER);
        lblWelcome.setFont(FONT_TITLE);
        lblWelcome.setForeground(COLOR_PRIMARY);
        lblWelcome.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JPanel pnlInput = new JPanel(new GridBagLayout());
        pnlInput.setBackground(COLOR_WHITE);

        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                " Thông tin hội viên "
        );
        titledBorder.setTitleFont(new Font("Segoe UI", Font.BOLD, 14));
        titledBorder.setTitleColor(COLOR_PRIMARY);
        pnlInput.setBorder(BorderFactory.createCompoundBorder(
                titledBorder,
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        txtMaHV = createTextField();
        txtTenHV = createTextField();
        txtTuoi = createTextField();
        txtDiaChi = createTextField();
        txtSDT = createTextField();

        radNam = new JRadioButton("Nam");
        radNam.setFont(FONT_NORMAL);
        radNam.setBackground(COLOR_WHITE);
        radNam.setSelected(true);

        radNu = new JRadioButton("Nữ");
        radNu.setFont(FONT_NORMAL);
        radNu.setBackground(COLOR_WHITE);

        bgGioiTinh = new ButtonGroup();
        bgGioiTinh.add(radNam);
        bgGioiTinh.add(radNu);

        JPanel pnlGioiTinh = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlGioiTinh.setBackground(COLOR_WHITE);
        pnlGioiTinh.add(radNam);
        pnlGioiTinh.add(radNu);

        // Khởi tạo ComboBox Trạng Thái
        cboTrangThai = new JComboBox<>(new String[]{"Hoạt động (Active)", "Đã khóa (Inactive)"});
        cboTrangThai.setFont(FONT_NORMAL);
        cboTrangThai.setBackground(COLOR_WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 12, 6, 12);

        // Hàng 1
        addInputGBC(pnlInput, "Mã hội viên (*):", txtMaHV, 0, 0, gbc);
        addInputGBC(pnlInput, "Tên hội viên (*):", txtTenHV, 1, 0, gbc);

        // Hàng 2
        addInputGBC(pnlInput, "Số điện thoại (*):", txtSDT, 0, 1, gbc);
        addInputGBC(pnlInput, "Tuổi:", txtTuoi, 1, 1, gbc);

        // Hàng 3
        addInputGBC(pnlInput, "Giới tính:", pnlGioiTinh, 0, 2, gbc);
        addInputGBC(pnlInput, "Địa chỉ:", txtDiaChi, 1, 2, gbc);

        // Hàng 4
        addInputGBC(pnlInput, "Trạng thái:", cboTrangThai, 0, 3, gbc);

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        pnlBtn.setOpaque(false);

        btnThem = createButton("Thêm mới", new Color(40, 167, 69));
        btnSua = createButton("Cập nhật", new Color(255, 193, 7));
        btnXoa = createButton("Xóa (Khóa)", new Color(220, 53, 69));
        btnReset = createButton("Làm mới", new Color(108, 117, 125));
        btnSua.setForeground(Color.BLACK);

        pnlBtn.add(btnThem);
        pnlBtn.add(btnSua);
        pnlBtn.add(btnXoa);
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

        table.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"STT", "Mã HV", "Tên Hội Viên", "Giới Tính", "Tuổi", "Địa Chỉ", "SĐT", "Trạng thái"}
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
        btn.setOpaque(true);
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        return btn;
    }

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

    public void showTableData(List<Member> list, int currentPage, int rowsPerPage) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        int stt = (currentPage - 1) * rowsPerPage + 1;
        for (Member m : list) {
            String strTrangThai = (m.getStatus() == MemberStatus.ACTIVE.getValue()) ? "Hoạt động" : "Đã khóa";
            model.addRow(new Object[]{
                stt++,
                m.getMemberId(), m.getFullName(), m.getGender(),
                m.getAge() == 0 ? "" : m.getAge(),
                m.getAddress(), m.getPhone(),
                strTrangThai
            });
        }
    }

    public void addTableMouseListener(MouseAdapter adapter) {
        table.addMouseListener(adapter);
    }

    public int getSelectedRow() {
        return table.getSelectedRow();
    }

    public String getSelectedMemberId() {
        int row = table.getSelectedRow();
        return row < 0 ? null : table.getValueAt(row, 1).toString();
    }

    public void clearForm() {
        txtMaHV.setText("");
        txtMaHV.setEditable(true);
        txtTenHV.setText("");
        radNam.setSelected(true);
        txtTuoi.setText("");
        txtDiaChi.setText("");
        txtSDT.setText("");
        cboTrangThai.setSelectedIndex(0); // Reset combobox
        table.clearSelection();
    }

    public void fillForm(int row) {
        txtMaHV.setText(table.getValueAt(row, 1).toString());
        txtMaHV.setEditable(false);
        txtTenHV.setText(table.getValueAt(row, 2).toString());

        String gioiTinh = table.getValueAt(row, 3) != null ? table.getValueAt(row, 3).toString() : "";
        if (gioiTinh.equalsIgnoreCase("Nam")) {
            radNam.setSelected(true);
        } else {
            radNu.setSelected(true);
        }

        txtTuoi.setText(table.getValueAt(row, 4).toString());
        txtDiaChi.setText(table.getValueAt(row, 5) != null ? table.getValueAt(row, 5).toString() : "");
        txtSDT.setText(table.getValueAt(row, 6).toString());

        String trangThai = table.getValueAt(row, 7).toString().trim();
        if (trangThai.equalsIgnoreCase("Hoạt động")) {
            cboTrangThai.setSelectedIndex(0);
        } else {
            cboTrangThai.setSelectedIndex(1);
        }
    }

    public String getKeyword() {
        return txtTim.getText().trim();
    }

    public String getMaHV() {
        return txtMaHV.getText().trim();
    }

    public String getTenHV() {
        return txtTenHV.getText().trim();
    }

    public String getGioiTinh() {
        return radNam.isSelected() ? "Nam" : "Nữ";
    }

    public String getTuoiStr() {
        return txtTuoi.getText().trim();
    }

    public String getDiaChi() {
        return txtDiaChi.getText().trim();
    }

    public String getSDT() {
        return txtSDT.getText().trim();
    }

    public int getTrangThai() {
        return cboTrangThai.getSelectedIndex() == 0 ? MemberStatus.ACTIVE.getValue() : MemberStatus.INACTIVE.getValue();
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

    public JButton getBtnReset() {
        return btnReset;
    }

    public JButton getBtnTrangTruoc() {
        return btnTrangTruoc;
    }

    public JButton getBtnTrangSau() {
        return btnTrangSau;
    }
}
