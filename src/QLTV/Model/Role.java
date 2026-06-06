package QLTV.Model;

public enum Role {
    ADMIN("Quản trị viên"),
    LIBRARIAN("Thủ Thư");

    private final String value;

    Role(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public boolean equalsName(String otherName) {
        return otherName != null && value.equalsIgnoreCase(otherName.trim());
    }
}