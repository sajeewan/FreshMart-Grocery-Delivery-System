package freshmart.patterns.decorator;

import freshmart.model.Category;
import freshmart.model.OrderItem;
import freshmart.patterns.strategy.PricingStrategy;
import freshmart.patterns.strategy.PricingStrategyFactory;
import freshmart.service.CategoryService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Strategy (category rates) + Decorator layers:
 * product total -> discount -> delivery fee -> tax -> final.
 *
 * Assumptions:
 * - discount only if product total > LKR 10,000
 * - delivery fee = highest category fee in the order
 * - minimum order checked against each item's category strategy
 */
public class BillCalculator {

    public static final double DISCOUNT_THRESHOLD = 10000.0;

    private final CategoryService categoryService = new CategoryService();

    public BillResult calculate(List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("No items to bill.");
        }

        Map<String, Category> categoriesByName = new HashMap<>();
        for (Category category : categoryService.getAllCategories()) {
            categoriesByName.put(category.getCategoryName(), category);
        }

        double productTotal = 0;
        double discountAmount = 0;
        double taxAmount = 0;
        double maxDeliveryFee = 0;
        String strategyNames = "";

        for (OrderItem item : items) {
            productTotal += item.getLineTotal();

            Category category = categoriesByName.get(item.getCategoryName());
            if (category == null) {
                throw new IllegalStateException("Missing category: " + item.getCategoryName());
            }

            PricingStrategy strategy = PricingStrategyFactory.from(category);
            maxDeliveryFee = Math.max(maxDeliveryFee, strategy.getDeliveryFee());

            if (!strategyNames.isEmpty()) {
                strategyNames += ", ";
            }
            strategyNames += strategy.getClass().getSimpleName();
        }

        for (OrderItem item : items) {
            Category category = categoriesByName.get(item.getCategoryName());
            PricingStrategy strategy = PricingStrategyFactory.from(category);

            if (productTotal < strategy.getMinimumOrder()) {
                throw new IllegalArgumentException(
                        "Minimum order for " + strategy.getCategoryName()
                                + " is LKR " + String.format("%.2f", strategy.getMinimumOrder())
                                + ". Current product total: LKR "
                                + String.format("%.2f", productTotal)
                );
            }
        }

        boolean discountEligible = productTotal > DISCOUNT_THRESHOLD;

        for (OrderItem item : items) {
            Category category = categoriesByName.get(item.getCategoryName());
            PricingStrategy strategy = PricingStrategyFactory.from(category);

            double lineDiscount = 0;
            if (discountEligible) {
                lineDiscount = item.getLineTotal() * (strategy.getDiscountRate() / 100.0);
                discountAmount += lineDiscount;
            }

            double taxableBase = item.getLineTotal() - lineDiscount;
            taxAmount += taxableBase * (strategy.getTaxRate() / 100.0);
        }

        Bill bill = new BasicBill(productTotal);
        DiscountDecorator discounted = new DiscountDecorator(bill, discountAmount);
        DeliveryFeeDecorator withDelivery = new DeliveryFeeDecorator(discounted, maxDeliveryFee);
        TaxDecorator withTax = new TaxDecorator(withDelivery, taxAmount);

        BillResult result = new BillResult();
        result.productTotal = productTotal;
        result.discountAmount = discountAmount;
        result.deliveryFee = maxDeliveryFee;
        result.taxAmount = taxAmount;
        result.finalAmount = withTax.getAmount();
        result.strategySummary = strategyNames;
        result.discountEligible = discountEligible;
        result.description = withTax.getDescription()
                + "\nStrategies: " + strategyNames
                + (discountEligible
                        ? ""
                        : "\n(Discount applies only if product total > LKR "
                                + String.format("%.2f", DISCOUNT_THRESHOLD) + ")");
        return result;
    }

    public static class BillResult {
        public double productTotal;
        public double discountAmount;
        public double deliveryFee;
        public double taxAmount;
        public double finalAmount;
        public String strategySummary;
        public boolean discountEligible;
        public String description;
    }
}