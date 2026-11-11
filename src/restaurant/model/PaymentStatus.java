package restaurant.model;

/** Whether an order has been billed and paid. */
public enum PaymentStatus {
    UNPAID("Unpaid"),
    PAID("Paid");

    private final String label;

    PaymentStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
