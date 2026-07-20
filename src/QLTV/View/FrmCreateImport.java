package QLTV.view;

import QLTV.DTO.ImportCartItemDTO;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class FrmCreateImport extends JDialog {

    private JTextField txtMaPn;

    private JRadioButton radSachCu, radSachMoi;
    private JTextField txtSach;
    private JButton btnChonSach;
    private JTextField txtMaSachMoi, txtTenSachMoi, txtTacGia, txtNamXb, txtTheLoai, txtAnhSach;
    private JTextField txtSoLuongNhap;
    private JButton btnChonAnh, btnAddCart, btnEditCart, btnRemoveCart;

    private JTable tblCart;
    private JButton btnSubmit, btnCancel;

    public FrmCreateImport(Frame parent) {
        super(parent, "Lập Phiếu Nhập Sách Vào Kho", true);
        initUI();
        initToggleEvents();
    }

    private void initUI() {
        setSize(1000, 600);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Color.WHITE);

        // 1. PHÍA BẮC: THÔNG TIN CHUNG PHIẾU
        JPanel pnlNorth = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        pnlNorth.setBackground(Color.WHITE);
        pnlNorth.setBorder(BorderFactory.createTitledBorder("Thông tin phiếu nhập"));

        txtMaPn = new JTextField(15);
        txtMaPn.setEditable(false);
        txtMaPn.setBackground(new Color(240, 240, 240));
        pnlNorth.add(new JLabel("Mã Phiếu Nhập (Tự động):"));
        pnlNorth.add(txtMaPn);
        add(pnlNorth, BorderLayout.NORTH);

        // 2. KHUNG TRUNG TÂM (CHIA 2 NỬA)
        JPanel pnlCenter = new JPanel(new GridLayout(1, 2, 15, 0));
        pnlCenter.setOpaque(false);
        pnlCenter.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        // --- BÊN TRÁI: KHU VỰC THAO TÁC THÊM SÁCH ---
        JPanel pnlInputBook = new JPanel(new BorderLayout(0, 10));
        pnlInputBook.setBackground(Color.WHITE);
        pnlInputBook.setBorder(BorderFactory.createTitledBorder("Khai báo sách nhập kho"));

        JPanel pnlToggle = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        pnlToggle.setOpaque(false);
        radSachCu = new JRadioButton("Sách đã có trong hệ thống", true);
        radSachCu.setBackground(Color.WHITE);
        radSachMoi = new JRadioButton("Thêm đầu sách mới", false);
        radSachMoi.setBackground(Color.WHITE);

        ButtonGroup btnGroup = new ButtonGroup();
        btnGroup.add(radSachCu);
        btnGroup.add(radSachMoi);
        pnlToggle.add(radSachCu);
        pnlToggle.add(radSachMoi);
        pnlInputBook.add(pnlToggle, BorderLayout.NORTH);

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.weightx = 1.0;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        pnlForm.add(new JLabel("Chọn sách có sẵn:"), gbc);
        JPanel pnlChonSach = new JPanel(new BorderLayout(5, 0));
        pnlChonSach.setOpaque(false);
        txtSach = new JTextField();
        txtSach.setEditable(false);
        txtSach.setBackground(new Color(250, 250, 250));
        btnChonSach = createButton("Chọn", new Color(0, 123, 255));
        pnlChonSach.add(txtSach, BorderLayout.CENTER);
        pnlChonSach.add(btnChonSach, BorderLayout.EAST);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        pnlForm.add(pnlChonSach, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        pnlForm.add(new JLabel("Mã sách mới: (*)"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtMaSachMoi = new JTextField();
        pnlForm.add(txtMaSachMoi, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.0;
        pnlForm.add(new JLabel("Tên sách mới: (*)"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtTenSachMoi = new JTextField();
        pnlForm.add(txtTenSachMoi, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.0;
        pnlForm.add(new JLabel("Tác giả: (*)"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtTacGia = new JTextField();
        pnlForm.add(txtTacGia, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0.0;
        pnlForm.add(new JLabel("Thể loại:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtTheLoai = new JTextField();
        pnlForm.add(txtTheLoai, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.weightx = 0.0;
        pnlForm.add(new JLabel("Năm xuất bản:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtNamXb = new JTextField();
        pnlForm.add(txtNamXb, gbc);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.weightx = 0.0;
        pnlForm.add(new JLabel("Đường dẫn ảnh:"), gbc);
        JPanel pnlFile = new JPanel(new BorderLayout(5, 0));
        pnlFile.setOpaque(false);
        txtAnhSach = new JTextField();
        txtAnhSach.setEditable(false);
        txtAnhSach.setBackground(new Color(250, 250, 250));
        btnChonAnh = createButton("...", new Color(108, 117, 125));
        pnlFile.add(txtAnhSach, BorderLayout.CENTER);
        pnlFile.add(btnChonAnh, BorderLayout.EAST);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        pnlForm.add(pnlFile, gbc);

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.weightx = 0.0;
        JLabel lblSl = new JLabel("SỐ LƯỢNG NHẬP: (*)");
        lblSl.setForeground(new Color(220, 53, 69));
        pnlForm.add(lblSl, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtSoLuongNhap = new JTextField("1");
        txtSoLuongNhap.setFont(new Font("Segoe UI", Font.BOLD, 14));
        pnlForm.add(txtSoLuongNhap, gbc);

        pnlInputBook.add(pnlForm, BorderLayout.CENTER);

        JPanel pnlActionCart = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        pnlActionCart.setOpaque(false);
        btnAddCart = createButton("Thêm vào phiếu", new Color(40, 167, 69));
        btnEditCart = createButton("Sửa dòng", new Color(255, 193, 7));
        btnEditCart.setForeground(Color.BLACK);
        btnRemoveCart = createButton("Xóa dòng", new Color(220, 53, 69));
        pnlActionCart.add(btnAddCart);
        pnlActionCart.add(btnEditCart);
        pnlActionCart.add(btnRemoveCart);
        pnlInputBook.add(pnlActionCart, BorderLayout.SOUTH);

        // --- BÊN PHẢI: XEM TRƯỚC DANH SÁCH PHIẾU NHẬP ---
        JPanel pnlTableCart = new JPanel(new BorderLayout());
        pnlTableCart.setBackground(Color.WHITE);
        pnlTableCart.setBorder(BorderFactory.createTitledBorder("Danh sách mặt hàng sách trong phiếu"));

        tblCart = new JTable();
        tblCart.setRowHeight(30);
        tblCart.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader header = tblCart.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(new Color(0, 123, 255));
                c.setForeground(Color.WHITE);
                c.setFont(new Font("Segoe UI", Font.BOLD, 13));
                ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                ((JLabel) c).setOpaque(true);
                return c;
            }
        });

        tblCart.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Mã Sách", "Tên Sách", "Tác Giả", "Số Lượng", "Loại"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        pnlTableCart.add(new JScrollPane(tblCart), BorderLayout.CENTER);

        pnlCenter.add(pnlInputBook);
        pnlCenter.add(pnlTableCart);
        add(pnlCenter, BorderLayout.CENTER);

        // 3. PHÍA NAM: NÚT HOÀN TẤT PHIẾU
        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        pnlFooter.setBackground(Color.WHITE);
        btnSubmit = createButton("Lưu Phiếu Nhập", new Color(0, 123, 255));
        btnCancel = createButton("Hủy Bỏ", new Color(108, 117, 125));
        btnCancel.addActionListener(e -> dispose());
        pnlFooter.add(btnSubmit);
        pnlFooter.add(btnCancel);
        add(pnlFooter, BorderLayout.SOUTH);

        toggleInputFields(false);
    }

    private void initToggleEvents() {
        radSachCu.addActionListener(e -> toggleInputFields(false));
        radSachMoi.addActionListener(e -> toggleInputFields(true));
    }

    public void toggleInputFields(boolean isNewBook) {
        btnChonSach.setEnabled(!isNewBook);
        txtMaSachMoi.setEnabled(isNewBook);
        txtTenSachMoi.setEnabled(isNewBook);
        txtTacGia.setEnabled(isNewBook);
        txtTheLoai.setEnabled(isNewBook);
        txtNamXb.setEnabled(isNewBook);
        btnChonAnh.setEnabled(isNewBook);

        if (!isNewBook) {
            txtMaSachMoi.setText("");
            txtTenSachMoi.setText("");
            txtTacGia.setText("");
            txtTheLoai.setText("");
            txtNamXb.setText("");
            txtAnhSach.setText("");
        } else {
            txtSach.setText("");
        }
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public void showMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showWarningMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
    }

    public void showErrorMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    // --- GETTERS & SETTERS CHO CONTROLLER SỬ DỤNG ---
    public void setMaPn(String maPn) {
        txtMaPn.setText(maPn);
    }

    public JTextField getTxtMaPn() {
        return txtMaPn;
    }

    public String getMaPn() {
        return txtMaPn.getText().trim();
    }

    public JRadioButton getRadSachCu() {
        return radSachCu;
    }

    public JRadioButton getRadSachMoi() {
        return radSachMoi;
    }

    public boolean isNewBookMode() {
        return radSachMoi.isSelected();
    }

    public JButton getBtnChonSach() {
        return btnChonSach;
    }

    public void setSachSanCoInfo(String info) {
        txtSach.setText(info);
    }

    public String getSelectedBookCode() {
        String str = txtSach.getText().trim();
        if (str.isEmpty()) {
            return null;
        }
        return str.substring(str.lastIndexOf(" - ") + 3).trim();
    }

    public String getSelectedBookName() {
        String str = txtSach.getText().trim();
        if (str.isEmpty()) {
            return null;
        }
        return str.substring(0, str.lastIndexOf(" - ")).trim();
    }

    public JTextField getTxtMaSachMoi() {
        return txtMaSachMoi;
    }

    public JTextField getTxtTenSachMoi() {
        return txtTenSachMoi;
    }

    public JTextField getTxtTacGia() {
        return txtTacGia;
    }

    public JTextField getTxtNamXb() {
        return txtNamXb;
    }

    public JTextField getTxtTheLoai() {
        return txtTheLoai;
    }

    public String getMaSachMoi() {
        return txtMaSachMoi.getText().trim();
    }

    public String getTenSachMoi() {
        return txtTenSachMoi.getText().trim();
    }

    public String getTacGia() {
        return txtTacGia.getText().trim();
    }

    public String getNamXb() {
        return txtNamXb.getText().trim();
    }

    public String getNamXB() {
        return txtNamXb.getText().trim();
    }

    public String getTheLoai() {
        return txtTheLoai.getText().trim();
    }

    public JButton getBtnChonAnh() {
        return btnChonAnh;
    }

    public JTextField getTxtAnhSach() {
        return txtAnhSach;
    }

    public String getAnhSach() {
        return txtAnhSach.getText().trim();
    }

    public JTextField getTxtSoLuongNhap() {
        return txtSoLuongNhap;
    }

    public String getSoLuongNhap() {
        return txtSoLuongNhap.getText().trim();
    }

    public JButton getBtnAddCart() {
        return btnAddCart;
    }

    public JButton getBtnEditCart() {
        return btnEditCart;
    }

    public JButton getBtnRemoveCart() {
        return btnRemoveCart;
    }

    public JTable getTblCart() {
        return tblCart;
    }

    public int getSelectedCartRow() {
        return tblCart.getSelectedRow();
    }

    public void clearCartSelection() {
        tblCart.clearSelection();
    }

    public void removeRowInCart(int row) {
        ((DefaultTableModel) tblCart.getModel()).removeRow(row);
    }

    public JButton getBtnSubmit() {
        return btnSubmit;
    }

    public void addCartItem(ImportCartItemDTO item) {
        ((DefaultTableModel) tblCart.getModel()).addRow(new Object[]{
            item.getBookId(),
            item.getBookTitle(),
            item.getAuthor(),
            item.getQuantity(),
            item.getType()
        });
    }

    public void updateCartItem(int row, ImportCartItemDTO item) {
        DefaultTableModel model = (DefaultTableModel) tblCart.getModel();
        model.setValueAt(item.getBookId(), row, 0);
        model.setValueAt(item.getBookTitle(), row, 1);
        model.setValueAt(item.getAuthor(), row, 2);
        model.setValueAt(item.getQuantity(), row, 3);
        model.setValueAt(item.getType(), row, 4);
    }

    public List<ImportCartItemDTO> getCartData() {
        List<ImportCartItemDTO> list = new ArrayList<>();
        DefaultTableModel model = (DefaultTableModel) tblCart.getModel();
        for (int i = 0; i < model.getRowCount(); i++) {
            list.add(new ImportCartItemDTO(
                    model.getValueAt(i, 0).toString(),
                    model.getValueAt(i, 1).toString(),
                    model.getValueAt(i, 2).toString(),
                    Integer.parseInt(model.getValueAt(i, 3).toString()),
                    model.getValueAt(i, 4).toString()
            ));
        }
        return list;
    }
}
