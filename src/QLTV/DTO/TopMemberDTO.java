package QLTV.DTO;

public class TopMemberDTO {
    private String memberId;
    private String memberName;
    private int totalBorrows;

    public TopMemberDTO(String memberId, String memberName, int totalBorrows) {
        this.memberId = memberId;
        this.memberName = memberName;
        this.totalBorrows = totalBorrows;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public int getTotalBorrows() {
        return totalBorrows;
    }
}
