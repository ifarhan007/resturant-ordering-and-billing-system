package restaurant.model;

import java.math.BigDecimal;

import restaurant.exception.InvalidInputException;
import restaurant.util.Money;

/** Takes a fixed amount off, e.g. Tk 50. Never more than the subtotal. */
public class FlatDiscount extends Discount {

    private final BigDecimal amount;
    private final String label;

    public FlatDiscount(BigDecimal amount) {
        this(amount, null);
    }

    public FlatDiscount(BigDecimal amount, String label) {
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidInputException("Discount amount must be greater than zero");
        }
        if (amount.compareTo(MenuItem.MAX_PRICE) > 0) {
            throw new InvalidInputException("Discount amount is too large");
        }
        this.amount = Money.round(amount);
        this.label = label != null && !label.isEmpty() ? label : Money.format(this.amount) + " off";
    }

    @Override
    protected BigDecimal computeRaw(BigDecimal subtotal) {
        return amount;
    }

    @Override
    public String getLabel() {
        return label;
    }

    @Override
    public String getCode() {
        return "FLAT";
    }

    @Override
    public BigDecimal getValue() {
        return amount;
    }
}
