package restaurant.model;

import java.math.BigDecimal;

import restaurant.util.Money;

/** The "null object" discount: takes nothing off. A singleton. */
public final class NoDiscount extends Discount {

    public static final NoDiscount INSTANCE = new NoDiscount();

    private NoDiscount() {
    }

    @Override
    protected BigDecimal computeRaw(BigDecimal subtotal) {
        return Money.ZERO;
    }

    @Override
    public String getLabel() {
        return "No discount";
    }

    @Override
    public String getCode() {
        return "NONE";
    }

    @Override
    public BigDecimal getValue() {
        return Money.ZERO;
    }

    @Override
    public boolean isNone() {
        return true;
    }
}
