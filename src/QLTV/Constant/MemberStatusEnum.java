package QLTV.Constant;

public enum MemberStatusEnum {
    ACTIVE(1, "Hoạt động"),
    INACTIVE(0, "Đã khóa");

    private final int value;
    private final String description;

    MemberStatusEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public int getValue() {
        return value;
    }
    
    public String getDescription() { return description; }

    public static MemberStatusEnum fromValue(int value) {
        for (MemberStatusEnum status : values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Lỗi: Không tìm thấy thạng thái hội viên khớp với giá trị");
    }
}
