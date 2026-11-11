package restaurant.test;

/** The outcome of running one TestCase. */
public final class TestResult {

    private final TestCase test;
    private final boolean passed;
    private final String detail;
    private final long nanos;

    public TestResult(TestCase test, boolean passed, String detail, long nanos) {
        this.test = test;
        this.passed = passed;
        this.detail = detail == null ? "" : detail;
        this.nanos = nanos;
    }

    public TestCase getTest() {
        return test;
    }

    public boolean isPassed() {
        return passed;
    }

    public String getDetail() {
        return detail;
    }

    public long getNanos() {
        return nanos;
    }

    public double getMillis() {
        return nanos / 1_000_000.0;
    }
}
