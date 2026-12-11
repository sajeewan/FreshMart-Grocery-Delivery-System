package freshmart.patterns.decorator;

public class DiscountDecorator extends BillDecorator {

    private final double discountAmount;

    public DiscountDecorator(Bill bill, double discountAmount) {
        super(bill);
        this.discountAmount = Math.max(0, discountAmount);
    }

    @Override
    public double getAmount() {
        return bill.getAmount() - discountAmount;
    }

    @Override
    public String getDescription() {
        return bill.getDescription()
                + "\nDiscount: -LKR " + String.format("%.2f", discountAmount);
    }

    public double getDiscountAmount() {
        return discountAmount;
    }
}