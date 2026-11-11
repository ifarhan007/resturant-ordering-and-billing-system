package restaurant.test;

import java.math.BigDecimal;
import java.util.Objects;

/** Tiny assertion library (so the project needs no external JUnit jar). */
public final class Check {

    private Check() {
    }

    public static void isTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void equal(Object expected, Object actual, String what) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(what + ": expected " + expected + " but got " + actual);
        }
    }

    public static void money(String expected, BigDecimal actual, String what) {
        if (actual == null || new BigDecimal(expected).compareTo(actual) != 0) {
            throw new AssertionError(what + ": expected " + expected + " but got "
                    + (actual == null ? "null" : actual.toPlainString()));
        }
    }

    /** Asserts that the action throws the given exception type and returns its message. */
    public static String rejects(Class<? extends Throwable> type, Runnable action) {
        try {
            action.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) {
                return t.getMessage();
            }
            throw new AssertionError("Expected " + type.getSimpleName() + " but got "
                    + t.getClass().getSimpleName() + ": " + t.getMessage());
        }
        throw new AssertionError("Expected " + type.getSimpleName() + " but the input was accepted");
    }
}
