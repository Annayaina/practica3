package uvm;

import java.util.Objects;

/** Dependency-free assertions; failures terminate the test runner. */
final class Checks {
    private Checks() {
    }

    /** Compares expected and actual values with a diagnostic. */
    static void equal(Object expected, Object actual, String label) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(label + ": expected " + expected
                    + ", got " + actual);
        }
    }

    /** Verifies that an invalid operation is rejected. */
    static void rejects(Runnable action, String label) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError(label + ": expected rejection");
    }
}
