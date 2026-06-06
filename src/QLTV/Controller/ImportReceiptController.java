package QLTV.Controller;

import QLTV.Service.ImportReceiptService;
import QLTV.view.FrmCreateImport;
import QLTV.view.FrmImportDetail;
import QLTV.view.FrmImportReceipt;
import javax.swing.*;
import java.util.List;

public class ImportReceiptController {

    private FrmImportReceipt view;
    private ImportReceiptService importService;

    private int currentPage = 1;
    private final int rowsPerPage = 15;
    private int totalPages = 1;
    private String currentKeyword = "";

    private int currentLoggedInUserId;

    public ImportReceiptController(FrmImportReceipt view, int currentLoggedInUserId) {
        this.view = view;
        this.currentLoggedInUserId = currentLoggedInUserId;
        this.importService = new ImportReceiptService();

        initEvents();
        loadTableData();
    }

    private void initEvents() {
        view.getBtnTim().addActionListener(e -> {
            currentKeyword = view.getTxtTimKiem().getText().trim();
            currentPage = 1;
            loadTableData();
        });
        view.getBtnReset().addActionListener(e -> {
            view.getTxtTimKiem().setText("");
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
        view.getBtnChiTiet().addActionListener(e -> handleShowDetail());
    }

    private void loadTableData() {
        try {
            totalPages = importService.getTotalPages(currentKeyword, rowsPerPage);

            if (totalPages == 0) {
                totalPages = 1;
            }

            if (currentPage > totalPages) {
                currentPage = totalPages;
            }

            view.getLblTrang().setText("Trang " + currentPage + " / " + totalPages);

            List<Object[]> list = importService.getImportReceiptsByPage(currentKeyword, currentPage, rowsPerPage);
            view.showTableData(list, currentPage, rowsPerPage);

        } catch (Exception ex) {
            view.showErrorMessage("Lỗi tải dữ liệu: " + ex.getMessage());
        }
    }

    private void handleShowCreateDialog() {
        java.awt.Frame parentFrame = (java.awt.Frame) SwingUtilities.getWindowAncestor(view);
        FrmCreateImport createView = new FrmCreateImport(parentFrame);

        new CreateImportController(createView, this.currentLoggedInUserId, () -> loadTableData());

        createView.setVisible(true);
    }

    private void handleShowDetail() {
        int selectedRow = view.getTable().getSelectedRow();
        if (selectedRow < 0) {
            view.showWarningMessage("Vui lòng chọn một phiếu nhập trên bảng để xem chi tiết!");
            return;
        }

        String maPn = view.getTable().getValueAt(selectedRow, 1).toString();

        try {
            List<Object[]> details = importService.getImportDetails(maPn);

            if (details == null || details.isEmpty()) {
                view.showWarningMessage("Không tìm thấy dữ liệu chi tiết cho phiếu nhập này!");
                return;
            }

            java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(view);
            FrmImportDetail detailDialog = new FrmImportDetail(parent, maPn, details);
            detailDialog.setVisible(true);

        } catch (Exception ex) {
            view.showErrorMessage("Lỗi tải chi tiết: " + ex.getMessage());
        }
    }
}