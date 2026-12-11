package freshmart.patterns.decorator;

public abstract class BillDecorator implements Bill {

    protected final Bill bill;

    protected BillDecorator(Bill bill) {
        this.bill = bill;
    }
}