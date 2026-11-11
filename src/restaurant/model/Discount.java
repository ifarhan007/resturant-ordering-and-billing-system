package restaurant.model;

import java.math.BigDecimal;

import restaurant.util.Money;

/**
 * <b>Abstraction + polymorphism:</b> a discount knows how to compute how much it takes off a
 * subtotal. The bill calculator just calls {@link #apply(BigDecimal)} without caring which kind
 * of discount it is (none, percentage, flat amount or promo code).
 * <p>
 * {@code apply} is a <i>template method</i>: subclasses only implement {@link #computeRaw},
 * and this class guarantees the discount is never negative and never larger than the subtotal.
 */
public abstract class Discount {

    /** The amount to subtract, always between 0 and the subtotal. */
    public final BigDecimal apply(BigDecimal subtotal) {
        if (subtotal == null || subtotal.signum() <= 0) {
            return Money.ZERO;
        }
        BigDecimal raw = computeRaw(subtotal);
        return Money.round(raw.max(BigDecimal.ZERO).min(subtotal));
    }

    protected abstract BigDecimal computeRaw(BigDecimal subtotal);

    /** Shown on the bill, e.g. "10% off" or "WELCOME10". */
    public abstract String getLabel();

    /** Persistence code: NONE, PERCENT or FLAT. */
    public abstract String getCode();

    /** The percentage or the flat amount. */
    public abstract BigDecimal getValue();

    public boolean isNone() {
        return false;
    }

    /** Re-creates a discount that was saved to disk. */
    public static Discount restore(String code, BigDecimal value, String label) {
        if ("PERCENT".equals(code)) {
            return new PercentageDiscount(value, label);
        }
        if ("FLAT".equals(code)) {
            return new FlatDiscount(value, label);
        }
        return NoDiscount.INSTANCE;
    }

    @Override
    public String toString() {
        return getLabel();
    }
}
