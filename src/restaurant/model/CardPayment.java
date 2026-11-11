package restaurant.model;

import java.math.BigDecimal;

import restaurant.exception.PaymentException;

/** Debit/credit card. Only the last 4 digits are kept (never the full number). */
public class CardPayment extends Payment {

    private final String lastFourDigits;

    public CardPayment(String lastFourDigits) {
        String digits = lastFourDigits == null ? "" : lastFourDigits.trim();
        if (!digits.matches("[0-9]{4}")) {
            throw new PaymentException("Enter exactly the last 4 digits of the card");
        }
        this.lastFourDigits = digits;
    }

    @Override
    public void validate(BigDecimal amountDue) {
        // The card terminal approves the exact amount, nothing else to check.
    }

    public String getLastFourDigits() {
        return lastFourDigits;
    }

    @Override
    public String getMethodName() {
        return "Card";
    }

    @Override
    public String getDetails() {
        return "Card ending " + lastFourDigits;
    }

    @Override
    public String encode() {
        return "CARD:" + lastFourDigits;
    }
}
