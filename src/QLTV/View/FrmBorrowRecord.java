package QLTV.view;

import QLTV.DTO.BorrowRecordDTO;
import QLTV.Model.BorrowRecord;
import QLTV.Constant.BorrowStatusEnum;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class FrmBorrowRecord extends JPanel {

    private JButton btnTaoPhieu, btnNhanTra, btnChiTiet, btnReset, btnTim;
    private JTextField txtTimKiem;
    private JComboBox<String> cboTrangThai;
    private JButton btnTrangTruoc, btnTrangSau;
    private JLabel lblTrang;
    private JTable table;

    private final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private final Color COLOR_WHITE = Color.WHITE;
    private final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    private final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);

    public FrmBorrowRecord() {
        initUI();
    }

    private void initUI() {
        setBackground(new Color(245, 247, 250));
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel lblWelcome = new JLabel("QUẢN LÝ LƯỢT MƯỢN SÁCH", SwingConstants.CENTER);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblWelcome.setForeground(COLOR_PRIMARY);
        lblWelcome.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JPanel pnlActionBar = new JPanel(new BorderLayout(10, 10));
        pnlActionBar.setOpaque(false);

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlButtons.setOpaque(false);

        btnTaoPhieu = createButton("+ Tạo Phiếu Mượn", new Color(40, 167, 69));
        btnNhanTra = createButton("Nhận Trả Sách", new Color(255, 193, 7));
        btnNhanTra.setForeground(Color.BLACK);
        btnChiTiet = createButton("Xem Chi Tiết", COLOR_PRIMARY);
        btnReset = createButton("Làm Mới", new Color(108, 117, 125));

        pnlButtons.add(btnTaoPhieu);
        pnlButtons.add(btnNhanTra);
        pnlButtons.add(btnChiTiet);
        pnlButtons.add(btnReset);

        JPanel pnlSearchFilter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlSearchFilter.setOpaque(false);

        cboTrangThai = new JComboBox<>(new String[]{"Tất cả", "Đang mượn", "Đã trả"});
        txtTimKiem = new JTextField();
        txtTimKiem.setPreferredSize(new Dimension(280, 30));
        btnTim = createButton("Tìm", COLOR_PRIMARY);

        pnlSearchFilter.add(new JLabel("Trạng thái:"));
        pnlSearchFilter.add(cboTrangThai);
        pnlSearchFilter.add(txtTimKiem);
        pnlSearchFilter.add(btnTim);

        pnlActionBar.add(pnlButtons, BorderLayout.WEST);
        pnlActionBar.add(pnlSearchFilter, BorderLayout.EAST);

        JPanel pnlNorth = new JPanel(new BorderLayout());
        pnlNorth.setOpaque(false);
        pnlNorth.add(lblWelcome, BorderLayout.NORTH);
        pnlNorth.add(pnlActionBar, BorderLayout.CENTER);
        add(pnlNorth, BorderLayout.NORTH);

        table = new JTable();
        table.setFont(FONT_NORMAL);
        table.setRowHeight(47);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        javax.swing.table.DefaultTableCellRenderer headerRenderer = new javax.swing.table.DefaultTableCellRenderer();
        headerRenderer.setBackground(COLOR_PRIMARY);
        headerRenderer.setForeground(COLOR_WHITE);
        headerRenderer.setFont(FONT_LABEL);
        headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getTableHeader().setDefaultRenderer(headerRenderer);

        table.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"STT", "Mã Lượt Mượn", "Mã HV", "Tên Hội Viên", "SĐT", "Ngày Mượn", "Hạn Trả", "Ngày Trả TT", "Phí Phạt", "Trạng Thái"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel pnlPagination = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        pnlPagination.setOpaque(false);
        btnTrangTruoc = createButton("Trước", COLOR_PRIMARY);
        lblTrang = new JLabel("Trang 1 / ?");
        lblTrang.setFont(FONT_LABEL);
        btnTrangSau = createButton("Sau", COLOR_PRIMARY);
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
        btn.setBorderPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // CÁC HÀM GIAO TIẾP VỚI CONTROLLER 
    public void showTableData(java.util.List<BorrowRecordDTO> list, int currentPage, int rowsPerPage) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        java.text.DecimalFormat moneyFormat = new java.text.DecimalFormat("#,### VNĐ");
        java.util.concurrent.atomic.AtomicInteger stt = new java.util.concurrent.atomic.AtomicInteger((currentPage - 1) * rowsPerPage + 1);

        // Sử dụng Stream để duyệt và đổ dữ liệu DTO lên bảng
        list.stream().forEach(dto -> {
            // Không cần chọc qua BorrowRecord nữa, gọi thẳng từ DTO
            String statusStr = dto.getStatus().getDescription();

            model.addRow(new Object[]{
                stt.getAndIncrement(),
                dto.getBorrowId(), // Gọi thẳng dto
                dto.getMemberId(),
                dto.getMemberName(),
                dto.getMemberPhone() != null ? dto.getMemberPhone() : "N/A",
                dto.getBorrowDate().toString(),
                dto.getDueDate().toString(),
                dto.getReturnDate() != null ? dto.getReturnDate().toString() : "Chưa trả",
                moneyFormat.format(dto.getFine()),
                statusStr
            });
        });
    }

    public void updatePaginationLabel(int current, int total) {
        lblTrang.setText("Trang " + current + " / " + total);
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
    }

    public int showConfirmDialog(String message, String title) {
        return JOptionPane.showConfirmDialog(this, message, title, JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
    }

    public String getKeyword() {
        return txtTimKiem.getText().trim();
    }

    public void resetKeyword() {
        txtTimKiem.setText("");
    }

    public String getStatusFilter() {
        return cboTrangThai.getSelectedItem().toString();
    }

    public void resetStatusFilter() {
        cboTrangThai.setSelectedIndex(0);
    }

    // Hỗ trợ lấy dữ liệu dòng đang chọn
    public int getSelectedRow() {
        return table.getSelectedRow();
    }

    public String getSelectedValueAt(int columnIndex) {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return table.getValueAt(row, columnIndex).toString();
    }

    // Getters cho các nút để gán Event
    public JButton getBtnTaoPhieu() {
        return btnTaoPhieu;
    }

    public JButton getBtnNhanTra() {
        return btnNhanTra;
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
}
