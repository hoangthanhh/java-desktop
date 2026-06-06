package QLTV.Model;

public enum BorrowStatus {
    BORROWING(1, "Đang mượn"),
    RETURNED(2, "Đã trả"),
    CANCELLED(0, "Đã hủy");

    private final int value;
    private final String description;

    BorrowStatus(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public int getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }
}