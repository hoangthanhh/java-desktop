package QLTV.view;

import QLTV.Model.Member;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.util.List;

public class FrmSelectMember extends JDialog {

    private JTextField txtTimKiem;
    private JButton btnTim, btnChon, btnHuy, btnTruoc, btnSau;
    private JLabel lblTrang;
    private JTable table;

    private boolean isSelected = false;
    private String selectedMaHv = null;
    private String selectedTenHv = null;

    // --- HẰNG SỐ UI ---
    private final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private final Color COLOR_BG = new Color(245, 247, 250);
    private final Color COLOR_WHITE = Color.WHITE;
    private final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    private final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    private final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);

    public FrmSelectMember(Frame parent, boolean modal) {
        super(parent, "Tìm kiếm và Chọn Hội Viên", modal);
        initUI();
    }

    private void initUI() {
        setSize(800, 500);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(COLOR_BG);

        // TOP
        JPanel pnlNorth = new JPanel(new BorderLayout(5, 5));
        pnlNorth.setOpaque(false);
        pnlNorth.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));

        JLabel lblTitle = new JLabel("CHỌN HỘI VIÊN", SwingConstants.CENTER);
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(COLOR_PRIMARY);
        pnlNorth.add(lblTitle, BorderLayout.NORTH);

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        pnlSearch.setOpaque(false);
        txtTimKiem = createTextField();
        txtTimKiem.setPreferredSize(new Dimension(300, 32));
        btnTim = createButton("Tìm kiếm", COLOR_PRIMARY);
        
        pnlSearch.add(new JLabel("Nhập Tên / Mã / SĐT:"));
        pnlSearch.add(txtTimKiem);
        pnlSearch.add(btnTim);
        pnlNorth.add(pnlSearch, BorderLayout.CENTER);

        // CENTER
        JPanel pnlCenter = new JPanel(new BorderLayout());
        pnlCenter.setOpaque(false);
        pnlCenter.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        table = new JTable();
        table.setFont(FONT_NORMAL);
        table.setRowHeight(34);
        table.setSelectionBackground(new Color(204, 229, 255));
        table.setSelectionForeground(Color.BLACK);
        
        // 🛠️ FIX 1: ÉP MÀU HEADER BẰNG CÁCH OVERRIDE COMPONENT RENDERER
        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(COLOR_PRIMARY); // Ép màu nền
                c.setForeground(COLOR_WHITE);   // Ép màu chữ
                c.setFont(FONT_LABEL);          // Ép font
                ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                ((JLabel) c).setOpaque(true);   // Bắt buộc để màu nền hiển thị
                return c;
            }
        });

        table.setModel(new DefaultTableModel(new Object[][]{}, new String[]{"Mã HV", "Tên Hội Viên", "SĐT", "Địa Chỉ"}) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(COLOR_WHITE);
        pnlCenter.add(scroll, BorderLayout.CENTER);

        // BOTTOM
        JPanel pnlBottom = new JPanel(new BorderLayout());
        pnlBottom.setOpaque(false);
        pnlBottom.setBorder(BorderFactory.createEmptyBorder(10, 20, 15, 20));

        JPanel pnlPagination = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlPagination.setOpaque(false);
        btnTruoc = createButton("< Trước", COLOR_PRIMARY);
        lblTrang = new JLabel("Trang 1 / ?");
        lblTrang.setFont(FONT_LABEL);
        btnSau = createButton("Sau >", COLOR_PRIMARY);
        pnlPagination.add(btnTruoc); pnlPagination.add(lblTrang); pnlPagination.add(btnSau);

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlActions.setOpaque(false);
        btnChon = createButton("Chọn Hội Viên", new Color(40, 167, 69));
        btnHuy = createButton("Hủy", new Color(108, 117, 125));
        pnlActions.add(btnChon); pnlActions.add(btnHuy);

        pnlBottom.add(pnlPagination, BorderLayout.WEST);
        pnlBottom.add(pnlActions, BorderLayout.EAST);

        add(pnlNorth, BorderLayout.NORTH);
        add(pnlCenter, BorderLayout.CENTER);
        add(pnlBottom, BorderLayout.SOUTH);
    }

    private JTextField createTextField() {
        JTextField txt = new JTextField();
        txt.setFont(FONT_NORMAL);
        txt.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(204, 204, 204)), BorderFactory.createEmptyBorder(4, 8, 4, 8)));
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
        
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        
        return btn;
    }

    // GETTERS / SETTERS CHO CONTROLLER
    public void showTableData(List<Member> list) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        for (Member m : list) {
            model.addRow(new Object[]{ m.getMemberId(), m.getFullName(), m.getPhone(), m.getAddress() });
        }
    }

    public void updatePaginationLabel(int current, int total) {
        lblTrang.setText("Trang " + current + " / " + total);
    }

    public void confirmSelection() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            selectedMaHv = table.getValueAt(row, 0).toString();
            selectedTenHv = table.getValueAt(row, 1).toString();
            isSelected = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 hội viên trên bảng!", "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void showErrorMessage(String msg) { JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.ERROR_MESSAGE); }

    public String getKeyword() { return txtTimKiem.getText().trim(); }
    public boolean isSelected() { return isSelected; }
    public String getSelectedMaHv() { return selectedMaHv; }
    public String getSelectedTenHv() { return selectedTenHv; }

    public JButton getBtnTim() { return btnTim; }
    public JButton getBtnTruoc() { return btnTruoc; }
    public JButton getBtnSau() { return btnSau; }
    public JButton getBtnChon() { return btnChon; }
    public JButton getBtnHuy() { return btnHuy; }
    public void addTableMouseListener(MouseAdapter adapter) { table.addMouseListener(adapter); }
}