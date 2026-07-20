package QLTV.Constant;

public enum RoleEnum {
    ADMIN("Quản trị viên"),
    LIBRARIAN("Thủ Thư");

    private final String value;

    RoleEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static RoleEnum fromValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Lỗi dữ liệu: Vai trò đang bị trống!");
        }
        String trimmed = value.trim();
        for (RoleEnum role : values()) {
            if (role.getValue().equalsIgnoreCase(trimmed) || role.name().equalsIgnoreCase(trimmed)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Lỗi: Không tìm thấy quyền khớp với giá trị");
    }
}