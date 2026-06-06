package QLTV.Model;

public enum MemberStatus {
    ACTIVE(1),
    INACTIVE(0);

    private final int value;

    MemberStatus(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}