package restaurant.model;

import java.math.BigDecimal;

import restaurant.util.Money;

/**
 * <b>Abstraction + polymorphism:</b> every way of paying (cash, card, mobile wallet) is a
 * Payment. Each subclass validates itself and describes itself on the receipt.
 */
public abstract class Payment {

    /** "Cash", "Card" or "Mobile". */
    public abstract String getMethodName();

    /** Throws PaymentException if this payment cannot cover the amount due. */
    public abstract void validate(BigDecimal amountDue);

    /** Extra line for the receipt, e.g. "Card ending 4242". */
    public abstract String getDetails();

    /** Single-line text form used when saving to disk. */
    public abstract String encode();

    /** Change to give back (only cash can produce change). */
    public BigDecimal getChange(BigDecimal amountDue) {
        return Money.ZERO;
    }

    /** What the customer handed over. */
    public BigDecimal getAmountReceived(BigDecimal amountDue) {
        return amountDue;
    }

    /** Factory that re-creates a payment from {@link #encode()}. */
    public static Payment decode(String text) {
        String[] parts = text.split(":", 3);
        switch (parts[0]) {
            case "CASH":
                return new CashPayment(new BigDecimal(parts[1]));
            case "CARD":
                return new CardPayment(parts[1]);
            case "MOBILE":
                return new MobilePayment(parts[1], parts[2]);
            default:
                throw new IllegalArgumentException("Unknown payment: " + text);
        }
    }

    @Override
    public String toString() {
        return getMethodName() + " - " + getDetails();
    }
}
