package restaurant.exception;

/**
 * Thrown when a username or password is wrong.
 */
public class AuthenticationException extends RestaurantException {
    private static final long serialVersionUID = 1L;

    public AuthenticationException(String message) {
        super(message);
    }
}
