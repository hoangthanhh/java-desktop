package QLTV.Constant;

public enum AccountStatusEnum {
    ACTIVE(1, "Hoạt động"),
    INACTIVE(0, "Đã khóa");

    private final int value;
    private final String description;

    AccountStatusEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public int getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public static AccountStatusEnum fromValue(int value) {
        for (AccountStatusEnum status : values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Lỗi: Không tìm thấy trạng thái tài khoản khớp với giá trị");
    }
}
