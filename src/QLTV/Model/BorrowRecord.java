package QLTV.Model;

import QLTV.Constant.BorrowStatusEnum;
import java.time.LocalDate;

public class BorrowRecord {

    private String borrowId;            // ma_lm
    private String memberId;            // mahv
    private int accountId;              // idtk
    private LocalDate borrowDate;       // tg_muon
    private LocalDate dueDate;          // hantra
    private LocalDate returnDate;       // tg_tra_tt
    private double fine;                // Default 0 phiphat
    private BorrowStatusEnum status;    

    public BorrowRecord() {
    }

    public BorrowRecord(String borrowId, String memberId, int accountId, LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate, double fine, BorrowStatusEnum status) {
        this.borrowId = borrowId;
        this.memberId = memberId;
        this.accountId = accountId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.fine = fine;
        this.status = status;
    }

    public String getBorrowId() {
        return borrowId;
    }

    public void setBorrowId(String borrowId) {
        this.borrowId = borrowId;
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(LocalDate borrowDate) {
        this.borrowDate = borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public double getFine() {
        return fine;
    }

    public void setFine(double fine) {
        this.fine = fine;
    }

    public BorrowStatusEnum getStatus() {
        return status;
    }

    public void setStatus(BorrowStatusEnum status) {
        this.status = status;
    }
}
