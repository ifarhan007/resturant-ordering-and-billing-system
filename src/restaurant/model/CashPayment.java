package restaurant.model;

import java.math.BigDecimal;

import restaurant.exception.PaymentException;
import restaurant.util.Money;

/** Cash: the customer hands over an amount and may receive change. */
public class CashPayment extends Payment {

    private final BigDecimal tendered;

    public CashPayment(BigDecimal tendered) {
        if (tendered == null || tendered.signum() < 0) {
            throw new PaymentException("Enter the cash amount received");
        }
        this.tendered = Money.round(tendered);
    }

    @Override
    public void validate(BigDecimal amountDue) {
        if (tendered.compareTo(amountDue) < 0) {
            throw new PaymentException("Cash received (" + Money.format(tendered)
                    + ") is less than the total (" + Money.format(amountDue) + ")");
        }
    }

    @Override
    public BigDecimal getChange(BigDecimal amountDue) {
        return Money.round(tendered.subtract(amountDue).max(BigDecimal.ZERO));
    }

    @Override
    public BigDecimal getAmountReceived(BigDecimal amountDue) {
        return tendered;
    }

    public BigDecimal getTendered() {
        return tendered;
    }

    @Override
    public String getMethodName() {
        return "Cash";
    }

    @Override
    public String getDetails() {
        return "Received " + Money.format(tendered);
    }

    @Override
    public String encode() {
        return "CASH:" + tendered.toPlainString();
    }
}
