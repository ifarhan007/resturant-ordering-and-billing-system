package restaurant.model;

import java.math.BigDecimal;
import java.util.Locale;

import restaurant.exception.PaymentException;

/** Mobile financial services (bKash, Nagad, Rocket, Upay) identified by a transaction ID. */
public class MobilePayment extends Payment {

    public static final String[] PROVIDERS = {"bKash", "Nagad", "Rocket", "Upay"};

    private final String provider;
    private final String transactionId;

    public MobilePayment(String provider, String transactionId) {
        boolean known = false;
        for (String p : PROVIDERS) {
            known |= p.equals(provider);
        }
        if (!known) {
            throw new PaymentException("Choose a mobile wallet provider");
        }
        String txn = transactionId == null ? "" : transactionId.trim().toUpperCase(Locale.ROOT);
        if (!txn.matches("[A-Z0-9]{6,20}")) {
            throw new PaymentException("Transaction ID must be 6-20 letters or digits");
        }
        this.provider = provider;
        this.transactionId = txn;
    }

    @Override
    public void validate(BigDecimal amountDue) {
        // Verified by the wallet provider; the transaction ID is our proof.
    }

    public String getProvider() {
        return provider;
    }

    public String getTransactionId() {
        return transactionId;
    }

    @Override
    public String getMethodName() {
        return provider;
    }

    @Override
    public String getDetails() {
        return "TrxID " + transactionId;
    }

    @Override
    public String encode() {
        return "MOBILE:" + provider + ":" + transactionId;
    }
}
