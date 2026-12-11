package freshmart.model;


public class BuyNowSelection {

    private Product product;
    private int quantity;

    public boolean hasSelection() {
        return product != null && quantity > 0;
    }

    public void clear() {
        product = null;
        quantity = 0;
    }

    public void set(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getLineTotal() {
        if (!hasSelection()) {
            return 0;
        }
        return product.getUnitPrice() * quantity;
    }
}
