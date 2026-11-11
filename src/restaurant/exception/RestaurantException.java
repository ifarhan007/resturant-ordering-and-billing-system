package restaurant.exception;

/**
 * Base class for every error the system reports to the user (unchecked, so it works inside lambdas).
 */
public class RestaurantException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RestaurantException(String message) {
        super(message);
    }
}
