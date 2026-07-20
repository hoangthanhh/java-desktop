package QLTV.Constant;

public enum BookStatusEnum {
    ACTIVE(1, "Hoạt động"),
    INACTIVE(0, "Ngừng sử dụng");

    private final int value;
    private final String description;

    BookStatusEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public int getValue() {
        return value;
    }
    
    public String getDescription() { return description; }

    public static BookStatusEnum fromValue(int value) {
        for (BookStatusEnum status : values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Lỗi: Không tìm thấy trạng thái sách khớp với giá trị");
    }
}
