package restaurant.exception;

/**
 * Thrown when user input fails validation (empty name, negative price, bad quantity...).
 */
public class InvalidInputException extends RestaurantException {
    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }
}
