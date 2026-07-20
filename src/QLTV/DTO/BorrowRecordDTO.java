package QLTV.DTO;

import QLTV.Constant.BorrowStatusEnum;
import java.time.LocalDate;

public class BorrowRecordDTO {

    private String borrowId;
    private String memberId;
    private String memberName;
    private String memberPhone;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private double fine;
    private BorrowStatusEnum status;

    public BorrowRecordDTO(String borrowId, String memberId, String memberName, String memberPhone,
            LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate, double fine, BorrowStatusEnum status) {
        this.borrowId = borrowId;
        this.memberId = memberId;
        this.memberName = memberName;
        this.memberPhone = memberPhone;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.fine = fine;
        this.status = status;
    }

    public String getBorrowId() {
        return borrowId;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public String getMemberPhone() {
        return memberPhone;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public double getFine() {
        return fine;
    }

    public BorrowStatusEnum getStatus() {
        return status;
    }
}
