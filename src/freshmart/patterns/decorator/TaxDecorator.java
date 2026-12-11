package freshmart.patterns.decorator;

public class TaxDecorator extends BillDecorator {

    private final double taxAmount;

    public TaxDecorator(Bill bill, double taxAmount) {
        super(bill);
        this.taxAmount = Math.max(0, taxAmount);
    }

    @Override
    public double getAmount() {
        return bill.getAmount() + taxAmount;
    }

    @Override
    public String getDescription() {
        return bill.getDescription()
                + "\nTax: LKR " + String.format("%.2f", taxAmount)
                + "\nFinal amount: LKR " + String.format("%.2f", getAmount());
    }

    public double getTaxAmount() {
        return taxAmount;
    }
}