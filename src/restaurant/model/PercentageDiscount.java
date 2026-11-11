package restaurant.model;

import java.math.BigDecimal;

import restaurant.exception.InvalidInputException;
import restaurant.util.Money;

/** Takes a percentage off the subtotal, e.g. 10%. */
public class PercentageDiscount extends Discount {

    private static final BigDecimal MAX = new BigDecimal("100");

    private final BigDecimal percent;
    private final String label;

    public PercentageDiscount(BigDecimal percent) {
        this(percent, null);
    }

    public PercentageDiscount(BigDecimal percent, String label) {
        if (percent == null || percent.signum() <= 0 || percent.compareTo(MAX) > 0) {
            throw new InvalidInputException("Discount must be more than 0% and at most 100%");
        }
        this.percent = percent.stripTrailingZeros();
        this.label = label != null && !label.isEmpty() ? label : this.percent.toPlainString() + "% off";
    }

    @Override
    protected BigDecimal computeRaw(BigDecimal subtotal) {
        return Money.percentOf(subtotal, percent);
    }

    @Override
    public String getLabel() {
        return label;
    }

    @Override
    public String getCode() {
        return "PERCENT";
    }

    @Override
    public BigDecimal getValue() {
        return percent;
    }
}
