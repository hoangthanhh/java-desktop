package QLTV.Controller;

import QLTV.Model.BorrowRecord;
import QLTV.Service.BorrowRecordService;
import QLTV.view.FrmBorrowDetail;
import QLTV.view.FrmBorrowRecord;
import QLTV.view.FrmCreateBorrow;
import java.text.DecimalFormat;
import javax.swing.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BorrowRecordController {

    private FrmBorrowRecord view;
    private BorrowRecordService borrowService;

    private int currentPage = 1;
    private final int rowsPerPage = 10;
    private int totalPages = 1;
    private String currentKeyword = "";
    private String currentStatusFilter = "Tất cả";
    private static final DecimalFormat MONEY_FORMAT = new DecimalFormat("#,### VNĐ");

    private int currentLoggedInUserId;

    public BorrowRecordController(FrmBorrowRecord view, int currentLoggedInUserId) {
        this.view = view;
        this.currentLoggedInUserId = currentLoggedInUserId;
        this.borrowService = new BorrowRecordService();

        initEvents();
        loadTableData();
    }

    private void initEvents() {
        view.getBtnTim().addActionListener(e -> {
            currentKeyword = view.getKeyword();
            currentStatusFilter = view.getStatusFilter();
            currentPage = 1;
            loadTableData();
        });

        view.getBtnReset().addActionListener(e -> {
            view.resetKeyword();
            view.resetStatusFilter();
            view.getBtnTim().doClick();
        });

        view.getBtnTrangTruoc().addActionListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                loadTableData();
            }
        });

        view.getBtnTrangSau().addActionListener(e -> {
            if (currentPage < totalPages) {
                currentPage++;
                loadTableData();
            }
        });

        view.getBtnTaoPhieu().addActionListener(e -> handleShowCreateDialog());
        view.getBtnNhanTra().addActionListener(e -> handleReturnBook());
        view.getBtnChiTiet().addActionListener(e -> handleShowDetail());
    }

    private void loadTableData() {
        try {
            totalPages = borrowService.getTotalPages(currentKeyword, currentStatusFilter, rowsPerPage);
            if (totalPages == 0) {
                totalPages = 1;
            }
            if (currentPage > totalPages) {
                currentPage = totalPages;
            }

            view.updatePaginationLabel(currentPage, totalPages);

            // tạo DTO , khai báo list tường minh, list gì?
            List<Object[]> list = borrowService.getBorrowRecordsByPage(currentKeyword, currentStatusFilter, currentPage, rowsPerPage);
            List<Object[]> formattedList = new ArrayList<>();

            // doi sang stream, doi ten bien sang tieng anh
            for (Object[] rowObj : list) {
                BorrowRecord br = (BorrowRecord) rowObj[0];
                String tenHv = (String) rowObj[1];
                String sdt = rowObj.length > 2 && rowObj[2] != null ? rowObj[2].toString() : "N/A";
                String trangThaiStr = br.getStatus() == 1 ? "Đang mượn" : "Đã trả";

                formattedList.add(new Object[]{
                    br.getBorrowId(), br.getMemberId(), tenHv, sdt,
                    br.getBorrowDate().toString(),
                    br.getDueDate().toString(),
                    br.getReturnDate() != null ? br.getReturnDate().toString() : "Chưa trả",
                    MONEY_FORMAT.format(br.getFine()),
                    trangThaiStr
                });
            }

            view.showTableData(formattedList, currentPage, rowsPerPage);
        } catch (Exception ex) {
            view.showErrorMessage("Lỗi tải dữ liệu: " + ex.getMessage());
        }
    }

    private void handleShowCreateDialog() {
        java.awt.Frame parentFrame = (java.awt.Frame) SwingUtilities.getWindowAncestor(view);
        FrmCreateBorrow createView = new FrmCreateBorrow(parentFrame);

        new CreateBorrowController(createView, this.currentLoggedInUserId, () -> loadTableData());

        createView.setVisible(true);
    }

    private void handleReturnBook() {
        int row = view.getSelectedRow();
        if (row < 0) {
            view.showErrorMessage("Vui lòng chọn 1 Phiếu đang mượn!");
            return;
        }
        
        // khoi tao hang so statusColumn,... trang thai khoi tao hang so (sửa lại hardcode) sử dụng ENUM
        String status = view.getSelectedValueAt(9);
        if (status.equalsIgnoreCase("Đã trả")) {
            view.showErrorMessage("Phiếu này đã được trả sách hoàn tất!");
            return;
        }

        String maLm = view.getSelectedValueAt(1);
        LocalDate hanTra = LocalDate.parse(view.getSelectedValueAt(6));
        LocalDate homNay = LocalDate.now();
        double phiPhat = borrowService.calculatePenalty(hanTra, homNay);

        String thongBao = "Bạn có xác nhận nhận trả phiếu " + maLm + " không?\n";
        if (phiPhat > 0) {
            thongBao += "CẢNH BÁO: Khách trả trễ hạn.\nTiền phạt dự kiến: " + String.format("%,.0f VNĐ", phiPhat);
        } else {
            thongBao += "Khách trả đúng hạn. Tiền phạt: 0 VNĐ.";
        }

        if (view.showConfirmDialog(thongBao, "Xác nhận Nhận trả") == JOptionPane.YES_OPTION) {
            try {
                borrowService.returnBook(maLm, homNay, phiPhat);
                view.showMessage("Trả sách thành công!");
                loadTableData();
            } catch (Exception ex) {
                view.showErrorMessage("Lỗi: " + ex.getMessage());
            }
        }
    }

    private void handleShowDetail() {
        int row = view.getSelectedRow();
        if (row < 0) {
            view.showErrorMessage("Vui lòng chọn 1 Phiếu mượn trên bảng để xem chi tiết!");
            return;
        }
        String maLm = view.getSelectedValueAt(1);
        String tenHv = view.getSelectedValueAt(3);
        // khai báo tường minh
        List<Object[]> borrowDetails = borrowService.getBorrowDetails(maLm);
        if (borrowDetails == null || borrowDetails.isEmpty()) {
            view.showErrorMessage("Không tìm thấy dữ liệu!");
            return;
        }
        java.awt.Frame parentFrame = (java.awt.Frame) SwingUtilities.getWindowAncestor(view);
        new FrmBorrowDetail(parentFrame, maLm, tenHv, borrowDetails).setVisible(true);
    }
}
