package QLTV.Constant;

public enum BorrowStatusEnum {
    BORROWING(1, "Đang mượn"),
    RETURNED(2, "Đã trả");

    private final int value;
    private final String description;

    BorrowStatusEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public int getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }
    
    public static BorrowStatusEnum fromValue(int value) {
        for (BorrowStatusEnum status : values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Lỗi: Không tìm thấy trạng thái trả sách khớp với giá trị"); 
    }
}