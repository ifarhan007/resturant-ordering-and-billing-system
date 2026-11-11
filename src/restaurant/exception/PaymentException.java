package restaurant.exception;

/**
 * Thrown when a payment cannot be accepted (e.g. not enough cash).
 */
public class PaymentException extends RestaurantException {
    private static final long serialVersionUID = 1L;

    public PaymentException(String message) {
        super(message);
    }
}
