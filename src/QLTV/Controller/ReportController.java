package QLTV.Controller;

import QLTV.Service.ReportService;
import QLTV.view.PnlReport;

import java.time.LocalDate;
import java.util.List;

public class ReportController {
    private PnlReport view;
    private ReportService reportService;

    public ReportController(PnlReport view) {
        this.view = view;
        this.reportService = new ReportService();

        initEvents();
        initDefaultFilter();
        executeReport(); 
    }

    private void initEvents() {
        view.getBtnFilter().addActionListener(e -> executeReport());
    }

    private void initDefaultFilter() {
        LocalDate now = LocalDate.now();
        view.setDefaultFilter(now.getMonthValue(), now.getYear());
    }

    private void executeReport() {
        try {
            int month = view.getSelectedMonth();
            int year = view.getSelectedYear();

            int totalBooks = reportService.getTotalBooksBorrowed(month, year);
            int totalBorrows = reportService.getTotalBorrows(month, year);
            int lateReturns = reportService.getLateReturnsCount(month, year);
            List<Object[]> topBooks = reportService.getTopBorrowedBooks(month, year);
            List<Object[]> topMembers = reportService.getTopMembers(month, year);

            view.setKPIs(totalBooks, totalBorrows, lateReturns);
            view.showTopBooks(topBooks);
            view.showTopMembers(topMembers);

        } catch (Exception e) {
            view.showErrorMessage("Lỗi khi tải báo cáo: " + e.getMessage());
        }
    }
}