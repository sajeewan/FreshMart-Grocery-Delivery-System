package freshmart.patterns.decorator;

public class DeliveryFeeDecorator extends BillDecorator {

    private final double deliveryFee;

    public DeliveryFeeDecorator(Bill bill, double deliveryFee) {
        super(bill);
        this.deliveryFee = Math.max(0, deliveryFee);
    }

    @Override
    public double getAmount() {
        return bill.getAmount() + deliveryFee;
    }

    @Override
    public String getDescription() {
        return bill.getDescription()
                + "\nDelivery fee: LKR " + String.format("%.2f", deliveryFee);
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }
}