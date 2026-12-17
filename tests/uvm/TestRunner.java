package uvm;

/** Executes the automated tests without any external libraries. */
public final class TestRunner {
    private TestRunner() {
    }

    /** Runs the test groups and prints a success message. */
    public static void main(String[] args) throws Exception {
        ParserTest.run();
        System.out.println("PASS: Stage 1 - parser and reference fields");
        MachineCodeTest.run();
        System.out.println("PASS: Stage 2 - exact binary and round trips");
        MemoryTest.run();
        System.out.println("PASS: Stage 3 - shared memory, copy and XML");
    }
}
