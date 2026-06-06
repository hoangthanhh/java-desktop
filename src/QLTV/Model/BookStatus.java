package QLTV.Model;

public enum BookStatus {
    ACTIVE(1),
    INACTIVE(0);

    private final int value;

    BookStatus(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}