package restaurant.test;

/** One named, self-contained test. The body returns a short description of what it observed. */
public final class TestCase {

    /** The test body. Throw an AssertionError (or any exception) to fail. */
    public interface Body {
        String run() throws Exception;
    }

    private final String name;
    private final TestType type;
    private final String module;
    private final Body body;

    public TestCase(String name, TestType type, String module, Body body) {
        this.name = name;
        this.type = type;
        this.module = module;
        this.body = body;
    }

    public String getName() {
        return name;
    }

    public TestType getType() {
        return type;
    }

    public String getModule() {
        return module;
    }

    /** Runs the test and never throws: the outcome is captured in the result. */
    public TestResult run() {
        long start = System.nanoTime();
        try {
            String detail = body.run();
            return new TestResult(this, true, detail, System.nanoTime() - start);
        } catch (Throwable t) {
            String msg = t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
            return new TestResult(this, false, msg, System.nanoTime() - start);
        }
    }
}
