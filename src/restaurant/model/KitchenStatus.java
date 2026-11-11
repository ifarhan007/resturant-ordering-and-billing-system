package restaurant.model;

/** Where an order is in the kitchen workflow. */
public enum KitchenStatus {
    /** Being built at the counter, not yet sent. */
    DRAFT("Draft"),
    /** Waiting in the FIFO kitchen queue. */
    IN_QUEUE("In kitchen"),
    /** Cooked and handed to the customer. */
    SERVED("Served");

    private final String label;

    KitchenStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
