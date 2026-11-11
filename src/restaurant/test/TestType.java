package restaurant.test;

/** The three kinds of test the presentation promised: normal, invalid and boundary-case inputs. */
public enum TestType {
    NORMAL("Normal"),
    INVALID("Invalid input"),
    BOUNDARY("Boundary");

    private final String label;

    TestType(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
