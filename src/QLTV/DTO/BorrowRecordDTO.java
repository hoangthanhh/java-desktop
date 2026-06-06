package QLTV.DTO;

import QLTV.Model.BorrowRecord;

public class BorrowRecordDTO {
    private BorrowRecord borrowRecord;
    private String memberName;
    private String memberPhone;

    public BorrowRecordDTO(BorrowRecord borrowRecord, String memberName, String memberPhone) {
        this.borrowRecord = borrowRecord;
        this.memberName = memberName;
        this.memberPhone = memberPhone;
    }

    public BorrowRecord getBorrowRecord() {
        return borrowRecord;
    }

    public String getMemberName() {
        return memberName;
    }

    public String getMemberPhone() {
        return memberPhone;
    }
}