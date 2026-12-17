package uvm;

import java.io.IOException;
import java.nio.file.Path;

/** Reproduces all required assembly and execution demonstrations. */
public final class Demo {
    private static final int NO_ARGUMENTS = 0;
    private static final int VECTOR_FIRST = 500;
    private static final int VECTOR_LAST = 507;
    private static final int COPY_FIRST = 600;
    private static final int COPY_LAST = 607;
    private static final int SWAP_LAST = 603;
    private static final int VECTOR_CASES = 3;

    private Demo() {
    }

    /** Runs the complete demo from the project directory. */
    public static void main(String[] args) {
        try {
            if (args.length != NO_ARGUMENTS) {
                throw new IllegalArgumentException("Usage: Demo");
            }
            run();
        } catch (IOException | IllegalArgumentException error) {
            System.err.println("Demo: " + error.getMessage());
            System.exit(1);
        }
    }

    /** Assembles the reference bytes, then runs the five execution examples. */
    public static void run() throws IOException {
        System.out.println("=== Reference machine code ===");
        Assembler.run(new String[]{"examples/specification.asm",
                "build/specification.bin", "--test"});
        runExample("copy", COPY_FIRST, COPY_LAST);
        runExample("bswap", COPY_FIRST, SWAP_LAST);
        for (int index = 1; index <= VECTOR_CASES; index++) {
            runExample("vector" + index, VECTOR_FIRST, VECTOR_LAST);
        }
    }

    /** Saves each binary and dump and prints the resulting cell values. */
    private static void runExample(String name, int first, int last)
            throws IOException {
        System.out.println("=== " + name + " ===");
        String binary = Path.of("build", name + ".bin").toString();
        String dump = Path.of("build", name + ".xml").toString();
        Assembler.run(new String[]{"examples/" + name + ".asm", binary});
        Memory memory = Interpreter.run(new String[]{
                binary, dump, Integer.toString(first), Integer.toString(last)});
        for (int address = first; address <= last; address++) {
            System.out.printf("M[%d] = 0x%08X (%s)%n", address,
                    memory.read(address),
                    Integer.toUnsignedString(memory.read(address)));
        }
    }
}
