package QLTV.Service;

import QLTV.DAO.ReportDAO;
import QLTV.DTO.TopBookDTO;
import QLTV.DTO.TopMemberDTO;

import java.util.List;

public class ReportService {
    private ReportDAO reportDAO;

    public ReportService() {
        this.reportDAO = new ReportDAO();
    }

    public int getTotalBooksBorrowed(int month, int year) {
        return reportDAO.getTotalBooksBorrowed(month, year);
    }

    public int getTotalBorrows(int month, int year) {
        return reportDAO.getTotalBorrows(month, year);
    }

    public int getLateReturnsCount(int month, int year) {
        return reportDAO.getLateReturnsCount(month, year);
    }

    public List<TopBookDTO> getTopBorrowedBooks(int month, int year) {
        return reportDAO.getTopBorrowedBooks(month, year);
    }

    public List<TopMemberDTO> getTopMembers(int month, int year) {
        return reportDAO.getTopMembers(month, year);
    }
}