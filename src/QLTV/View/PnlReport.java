package QLTV.view;

import QLTV.DTO.TopBookDTO;
import QLTV.DTO.TopMemberDTO;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class PnlReport extends JPanel {

    private JComboBox<String> cboMonth;
    private JComboBox<String> cboYear;
    private JButton btnFilter;

    private JLabel lblTotalBooks;
    private JLabel lblTotalBorrows;
    private JLabel lblLateReturns;

    private JTable tblTopBooks;
    private JTable tblTopMembers;

    private final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private final Color COLOR_BG = new Color(245, 247, 250); 
    private final Color COLOR_GREEN = new Color(46, 204, 113); 
    private final Color COLOR_BLUE = new Color(52, 152, 219); 
    private final Color COLOR_RED = new Color(231, 76, 60);   

    public PnlReport() {
        initComponents();
        initUI();
    }

    private void initComponents() {
        cboMonth = new JComboBox<>(new String[]{"1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12"});
        cboYear = new JComboBox<>(new String[]{"2025", "2026"});
        btnFilter = new JButton("Thống kê");

        lblTotalBooks = new JLabel("0", SwingConstants.CENTER);
        lblTotalBorrows = new JLabel("0", SwingConstants.CENTER);
        lblLateReturns = new JLabel("0", SwingConstants.CENTER);

        tblTopBooks = new JTable();
        tblTopMembers = new JTable();
    }

    private void initUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // --- 1. KHU VỰC BỘ LỌC (FILTER) ---
        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlFilter.setBackground(Color.WHITE);
        pnlFilter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));

        JLabel lblThang = new JLabel("Chọn tháng: ");
        lblThang.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JLabel lblNam = new JLabel("Năm: ");
        lblNam.setFont(new Font("Segoe UI", Font.BOLD, 14));

        cboMonth.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cboYear.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        btnFilter.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnFilter.setBackground(COLOR_PRIMARY);
        btnFilter.setForeground(Color.WHITE);
        btnFilter.setFocusPainted(false);
        btnFilter.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnFilter.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btnFilter.setOpaque(true);
        btnFilter.setUI(new javax.swing.plaf.basic.BasicButtonUI());

        pnlFilter.add(lblThang);
        pnlFilter.add(cboMonth);
        pnlFilter.add(lblNam);
        pnlFilter.add(cboYear);
        pnlFilter.add(btnFilter);

        JPanel pnlKPI = new JPanel(new GridLayout(1, 3, 25, 0));
        pnlKPI.setBackground(COLOR_BG);
        
        pnlKPI.add(createRoundedCard("SỐ LƯỢNG SÁCH ĐƯỢC MƯỢN", lblTotalBooks, COLOR_GREEN));
        pnlKPI.add(createRoundedCard("TỔNG SỐ LƯỢT MƯỢN", lblTotalBorrows, COLOR_BLUE));
        pnlKPI.add(createRoundedCard("SỐ LƯỢT MƯỢN ĐANG TRỄ HẸN", lblLateReturns, COLOR_RED));

        JPanel pnlTop = new JPanel(new BorderLayout(0, 20));
        pnlTop.setBackground(COLOR_BG);
        pnlTop.add(pnlFilter, BorderLayout.NORTH);
        pnlTop.add(pnlKPI, BorderLayout.CENTER);

        JPanel pnlTables = new JPanel(new GridLayout(1, 2, 25, 0));
        pnlTables.setBackground(COLOR_BG);
        
        pnlTables.add(createTablePanel("TOP SÁCH ĐƯỢC MƯỢN NHIỀU NHẤT", tblTopBooks, 
                new String[]{"Mã Sách", "Tên Sách", "Lượt mượn"}));
                
        pnlTables.add(createTablePanel("TOP HỘI VIÊN MƯỢN NHIỀU NHẤT", tblTopMembers, 
                new String[]{"Mã HV", "Tên Hội Viên", "Lượt mượn"}));

        add(pnlTop, BorderLayout.NORTH);
        add(pnlTables, BorderLayout.CENTER);
    }


    private JPanel createRoundedCard(String title, JLabel lblValue, Color bgColor) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20); 
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false); 
        card.setBorder(BorderFactory.createEmptyBorder(25, 10, 25, 10));

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setForeground(new Color(255, 255, 255, 220)); 
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));

        lblValue.setForeground(Color.WHITE);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 42)); 

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        
        return card;
    }

    private JPanel createTablePanel(String title, JTable table, String[] columns) {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(Color.WHITE);
        
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)), title);
        border.setTitleFont(new Font("Segoe UI", Font.BOLD, 14));
        border.setTitleColor(COLOR_PRIMARY);
        pnl.setBorder(BorderFactory.createCompoundBorder(border, BorderFactory.createEmptyBorder(5, 5, 5, 5)));

        // Định dạng Table
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(30);
        table.setSelectionBackground(new Color(204, 229, 255));
        table.setModel(new DefaultTableModel(new Object[][]{}, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        });

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        javax.swing.table.DefaultTableCellRenderer headerRenderer = new javax.swing.table.DefaultTableCellRenderer();
        headerRenderer.setBackground(COLOR_PRIMARY);
        headerRenderer.setForeground(Color.WHITE);
        headerRenderer.setFont(new Font("Segoe UI", Font.BOLD, 14));
        headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getTableHeader().setDefaultRenderer(headerRenderer);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        pnl.add(scroll, BorderLayout.CENTER);
        return pnl;
    }

    public void setDefaultFilter(int month, int year) {
        cboMonth.setSelectedItem(String.valueOf(month));
        cboYear.setSelectedItem(String.valueOf(year));
    }

    public int getSelectedMonth() { return Integer.parseInt(cboMonth.getSelectedItem().toString()); }
    public int getSelectedYear() { return Integer.parseInt(cboYear.getSelectedItem().toString()); }

    public void setKPIs(int books, int borrows, int late) {
        lblTotalBooks.setText(String.valueOf(books));
        lblTotalBorrows.setText(String.valueOf(borrows));
        lblLateReturns.setText(String.valueOf(late));
    }

    // Ứng dụng Stream API để đổ dữ liệu DTO
    public void showTopBooks(List<TopBookDTO> data) {
        DefaultTableModel model = (DefaultTableModel) tblTopBooks.getModel();
        model.setRowCount(0);
        data.stream().forEach(dto -> {
            model.addRow(new Object[]{dto.getBookId(), dto.getBookTitle(), dto.getTotalBorrows()});
        });
    }

    // Ứng dụng Stream API để đổ dữ liệu DTO
    public void showTopMembers(List<TopMemberDTO> data) {
        DefaultTableModel model = (DefaultTableModel) tblTopMembers.getModel();
        model.setRowCount(0);
        data.stream().forEach(dto -> {
            model.addRow(new Object[]{dto.getMemberId(), dto.getMemberName(), dto.getTotalBorrows()});
        });
    }

    public void showErrorMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public JButton getBtnFilter() { return btnFilter; }
}