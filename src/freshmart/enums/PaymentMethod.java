package freshmart.enums;

public enum PaymentMethod {
    CASH_ON_DELIVERY("Cash on Delivery"),
    CARD("Card");

    private final String displayName;

    PaymentMethod(String displayName) {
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