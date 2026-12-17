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
        SwapTest.run();
        System.out.println("PASS: Stage 4 - 32-bit BSWAP and XML");
        VectorTest.run();
        System.out.println("PASS: Stage 5 - three in-place vectors");
        System.out.println("ALL 5 STAGES PASSED");
    }
}
