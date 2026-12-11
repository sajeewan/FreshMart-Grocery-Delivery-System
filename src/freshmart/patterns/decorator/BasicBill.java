package freshmart.patterns.decorator;

public class BasicBill implements Bill {

    private final double productTotal;

    public BasicBill(double productTotal) {
        this.productTotal = productTotal;
    }

    @Override
    public double getAmount() {
        return productTotal;
    }

    @Override
    public String getDescription() {
        return "Product total: LKR " + String.format("%.2f", productTotal);
    }
}