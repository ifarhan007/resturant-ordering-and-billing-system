package restaurant.exception;

/**
 * Thrown when a menu item or order number does not exist.
 */
public class ItemNotFoundException extends RestaurantException {
    private static final long serialVersionUID = 1L;

    public ItemNotFoundException(String message) {
        super(message);
    }
}
