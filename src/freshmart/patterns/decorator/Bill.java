package freshmart.patterns.decorator;

/**
 * Decorator pattern component for layered bill calculation.
 */
public interface Bill {

    double getAmount();

    String getDescription();
}