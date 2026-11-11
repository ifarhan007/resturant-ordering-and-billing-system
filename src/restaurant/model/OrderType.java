package restaurant.model;

/** How the customer eats: at a table or takes the food away. */
public enum OrderType {
    DINE_IN("Dine-in"),
    TAKEAWAY("Takeaway");

    private final String label;

    OrderType(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
