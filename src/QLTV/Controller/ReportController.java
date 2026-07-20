package QLTV.Controller;

import QLTV.DTO.TopBookDTO;
import QLTV.DTO.TopMemberDTO;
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
            int selectedMonth = view.getSelectedMonth();
            int selectedYear = view.getSelectedYear();

            int totalBooks = reportService.getTotalBooksBorrowed(selectedMonth, selectedYear);
            int totalBorrows = reportService.getTotalBorrows(selectedMonth, selectedYear);
            int lateReturns = reportService.getLateReturnsCount(selectedMonth, selectedYear);
            
            // Lấy DTO tường minh
            List<TopBookDTO> topBooks = reportService.getTopBorrowedBooks(selectedMonth, selectedYear);
            List<TopMemberDTO> topMembers = reportService.getTopMembers(selectedMonth, selectedYear);

            view.setKPIs(totalBooks, totalBorrows, lateReturns);
            view.showTopBooks(topBooks);
            view.showTopMembers(topMembers);

        } catch (Exception e) {
            view.showErrorMessage("Lỗi khi tải báo cáo: " + e.getMessage());
        }
    }
}