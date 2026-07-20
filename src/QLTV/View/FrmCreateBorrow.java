package QLTV.view;

import QLTV.DTO.BorrowCartItemDTO;
import com.toedter.calendar.JDateChooser;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class FrmCreateBorrow extends JDialog {

    private JTextField txtMaLm;
    private JDateChooser dateChooserHanTra; 

    // Components chọn Hội Viên
    private JTextField txtHoiVien;
    private JButton btnChonHV;

    // Components chọn Sách
    private JTextField txtSach;
    private JButton btnChonSach;
    
    private JComboBox<Integer> cboSoLuong; 
    private JButton btnAddCart, btnEditCart, btnRemoveCart, btnSubmit, btnCancel; 
    private JTable tblCart;

    public FrmCreateBorrow(Frame parent) {
        super(parent, "Tạo Phiếu Mượn Sách", true);
        initUI();
    }

    private void initUI() {
        setSize(880, 500); 
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Color.WHITE);

        // --- BÊN TRÁI ---
        JPanel pnlLeft = new JPanel(new GridLayout(6, 1, 5, 10));
        pnlLeft.setBackground(Color.WHITE);
        pnlLeft.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY), "Thông tin chung"),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        pnlLeft.setPreferredSize(new Dimension(300, 0));

        txtMaLm = new JTextField();
        txtMaLm.setEditable(false);
        txtMaLm.setBackground(new Color(240, 240, 240));

        // Group chọn hội viên
        JPanel pnlChonHV = new JPanel(new BorderLayout(5, 0));
        pnlChonHV.setBackground(Color.WHITE);
        txtHoiVien = new JTextField();
        txtHoiVien.setEditable(false); 
        txtHoiVien.setBackground(new Color(250, 250, 250));
        btnChonHV = createButton("Chọn", new Color(0, 123, 255));
        pnlChonHV.add(txtHoiVien, BorderLayout.CENTER);
        pnlChonHV.add(btnChonHV, BorderLayout.EAST);
        
        dateChooserHanTra = new JDateChooser();
        dateChooserHanTra.setDateFormatString("dd-MM-yyyy");

        pnlLeft.add(new JLabel("Mã Phiếu Mượn (Tự động):"));
        pnlLeft.add(txtMaLm);
        pnlLeft.add(new JLabel("Chọn Hội Viên:"));
        pnlLeft.add(pnlChonHV);
        pnlLeft.add(new JLabel("Hạn Trả:"));
        pnlLeft.add(dateChooserHanTra);

        // --- BÊN PHẢI ---
        JPanel pnlRight = new JPanel(new BorderLayout(10, 10));
        pnlRight.setBackground(Color.WHITE);
        pnlRight.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY), "Danh sách sách mượn"),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JPanel pnlAddBook = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlAddBook.setBackground(Color.WHITE);
        
        // Group chọn sách
        JPanel pnlChonSach = new JPanel(new BorderLayout(5, 0));
        pnlChonSach.setPreferredSize(new Dimension(220, 30));
        txtSach = new JTextField();
        txtSach.setEditable(false);
        txtSach.setBackground(new Color(250, 250, 250));
        btnChonSach = createButton("Chọn", new Color(0, 123, 255));
        pnlChonSach.add(txtSach, BorderLayout.CENTER);
        pnlChonSach.add(btnChonSach, BorderLayout.EAST);
        
        cboSoLuong = new JComboBox<>(new Integer[]{1, 2});
        cboSoLuong.setPreferredSize(new Dimension(50, 30));
        cboSoLuong.setBackground(Color.WHITE);
        
        btnAddCart = createButton("Thêm", new Color(40, 167, 69));
        btnEditCart = createButton("Sửa", new Color(255, 193, 7)); 
        btnEditCart.setForeground(Color.BLACK); // Riêng nút sửa nền vàng thì chữ màu đen
        btnRemoveCart = createButton("Xóa", new Color(220, 53, 69));

        pnlAddBook.add(pnlChonSach);
        pnlAddBook.add(new JLabel("SL:"));
        pnlAddBook.add(cboSoLuong);
        pnlAddBook.add(btnAddCart);
        pnlAddBook.add(btnEditCart);
        pnlAddBook.add(btnRemoveCart);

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
                new String[]{"Mã Sách", "Tên Sách", "Số Lượng"}
        ) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });

        pnlRight.add(pnlAddBook, BorderLayout.NORTH);
        pnlRight.add(new JScrollPane(tblCart), BorderLayout.CENTER);

        // --- FOOTER ---
        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        pnlFooter.setBackground(Color.WHITE);
        
        btnSubmit = createButton("Tạo Phiếu Mượn", new Color(0, 123, 255));
        btnCancel = createButton("Hủy Bỏ", new Color(108, 117, 125));
        btnCancel.addActionListener(e -> dispose());

        pnlFooter.add(btnSubmit); pnlFooter.add(btnCancel);

        add(pnlLeft, BorderLayout.WEST);
        add(pnlRight, BorderLayout.CENTER);
        add(pnlFooter, BorderLayout.SOUTH);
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

    // GETTERS & SETTERS

    public void setMaLm(String maLm) { txtMaLm.setText(maLm); }
    public String getMaPhieu() { return txtMaLm.getText().trim(); }

    public void setReturnDate(java.util.Date date) { dateChooserHanTra.setDate(date); }
    public java.util.Date getReturnDateInput() { return dateChooserHanTra.getDate(); }

    public JButton getBtnChonHV() { return btnChonHV; }
    public void setHoiVienInfo(String info) { txtHoiVien.setText(info); }
    public String getMaHoiVienSelected() {
        String str = txtHoiVien.getText().trim();
        if (str.isEmpty()) return null;
        return str.substring(str.lastIndexOf(" - ") + 3).trim();
    }

    public JButton getBtnChonSach() { return btnChonSach; }
    public void setSachInfo(String info) { txtSach.setText(info); }
    public String getSelectedBookCode() {
        String str = txtSach.getText().trim();
        if (str.isEmpty()) return null;
        return str.substring(str.lastIndexOf(" - ") + 3).trim();
    }
    public String getSelectedBookName() {
        String str = txtSach.getText().trim();
        if (str.isEmpty()) return null;
        return str.substring(0, str.lastIndexOf(" - ")).trim();
    }

    public int getSelectedQuantity() { return (Integer) cboSoLuong.getSelectedItem(); }
    public void addCartItem(BorrowCartItemDTO item) { 
        ((DefaultTableModel) tblCart.getModel()).addRow(new Object[]{item.getBookId(), item.getBookTitle(), item.getQuantity()}); 
    }
    
    public void updateCartItem(int row, BorrowCartItemDTO item) {
        DefaultTableModel model = (DefaultTableModel) tblCart.getModel();
        model.setValueAt(item.getBookId(), row, 0);
        model.setValueAt(item.getBookTitle(), row, 1); 
        model.setValueAt(item.getQuantity(), row, 2); 
    }
    
    public void removeRowInCart(int row) { ((DefaultTableModel) tblCart.getModel()).removeRow(row); }
    public int getSelectedCartRow() { return tblCart.getSelectedRow(); }
    public void clearCartSelection() { tblCart.clearSelection(); }
    
    public java.util.List<BorrowCartItemDTO> getCartData() {
        java.util.List<BorrowCartItemDTO> list = new java.util.ArrayList<>();
        DefaultTableModel model = (DefaultTableModel) tblCart.getModel();
        for (int i = 0; i < model.getRowCount(); i++) {
            list.add(new BorrowCartItemDTO(
                model.getValueAt(i, 0).toString(),
                model.getValueAt(i, 1).toString(),
                Integer.parseInt(model.getValueAt(i, 2).toString())
            ));
        }
        return list;
    }
    
    public void fillCartRowToForm(int row) {
        String bookId = tblCart.getValueAt(row, 0).toString();
        String bookTitle = tblCart.getValueAt(row, 1).toString();
        int quantity = Integer.parseInt(tblCart.getValueAt(row, 2).toString()); 
        
        txtSach.setText(bookTitle + " - " + bookId);
        cboSoLuong.setSelectedItem(quantity);
    }

    public void showMessage(String msg) { JOptionPane.showMessageDialog(this, msg, "Thông báo", JOptionPane.INFORMATION_MESSAGE); }
    public void showErrorMessage(String msg) { JOptionPane.showMessageDialog(this, msg, "Cảnh báo", JOptionPane.WARNING_MESSAGE); }

    public JButton getBtnAddCart() { return btnAddCart; }
    public JButton getBtnEditCart() { return btnEditCart; }
    public JButton getBtnRemoveCart() { return btnRemoveCart; }
    public JButton getBtnSubmit() { return btnSubmit; }
    public JTable getTblCart() { return tblCart; }
}