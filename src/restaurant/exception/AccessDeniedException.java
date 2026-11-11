package restaurant.exception;

/**
 * Thrown when the signed-in user's role does not allow an action.
 */
public class AccessDeniedException extends RestaurantException {
    private static final long serialVersionUID = 1L;

    public AccessDeniedException(String message) {
        super(message);
    }
}
