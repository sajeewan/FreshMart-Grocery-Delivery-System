package freshmart.patterns.strategy;


public interface PricingStrategy {

    String getCategoryName();

    double getDeliveryFee();

    double getMinimumOrder();

    double getDiscountRate();

    double getTaxRate();
}
