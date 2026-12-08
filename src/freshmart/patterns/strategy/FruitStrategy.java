package freshmart.patterns.strategy;

import freshmart.model.Category;

public class FruitStrategy implements PricingStrategy {

    private final Category category;

    public FruitStrategy(Category category) {
        this.category = category;
    }

    @Override
    public String getCategoryName() {
        return category.getCategoryName();
    }

    @Override
    public double getDeliveryFee() {
        return category.getDeliveryFee();
    }

    @Override
    public double getMinimumOrder() {
        return category.getMinimumOrder();
    }

    @Override
    public double getDiscountRate() {
        return category.getDiscountRate();
    }

    @Override
    public double getTaxRate() {
        return category.getTaxRate();
    }
}
