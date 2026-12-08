package freshmart.patterns.strategy;

import freshmart.model.Category;


public final class PricingStrategyFactory {

    private PricingStrategyFactory() {
    }

    public static PricingStrategy from(Category category) {
        if (category == null || category.getCategoryName() == null) {
            throw new IllegalArgumentException("Category is required.");
        }

        String name = category.getCategoryName().trim().toLowerCase();

        return switch (name) {
            case "vegetables" -> new VegetableStrategy(category);
            case "fruits" -> new FruitStrategy(category);
            case "dairy" -> new DairyStrategy(category);
            case "household essentials" -> new HouseholdStrategy(category);
            default -> throw new IllegalArgumentException(
                    "No pricing strategy for category: " + category.getCategoryName()
            );
        };
    }
}
