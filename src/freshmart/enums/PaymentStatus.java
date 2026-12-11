package freshmart.enums;

public enum PaymentStatus {
    UNPAID("Unpaid"),
    PENDING("Pending"),
    PAID("Paid"),
    FAILED("Failed");

    private final String displayName;

    PaymentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}