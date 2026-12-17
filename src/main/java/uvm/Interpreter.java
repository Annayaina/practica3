package uvm;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Command-line interpreter and XML dump generator. */
public final class Interpreter {
    private static final int ARG_COUNT = 4;

    private Interpreter() {
    }

    /** Runs the interpreter, reporting invalid input to stderr. */
    public static void main(String[] args) {
        try {
            run(args);
        } catch (IOException | IllegalArgumentException error) {
            System.err.println("Interpreter: " + error.getMessage());
            System.exit(1);
        }
    }

    /** Loads binary code, executes it and saves the requested memory range. */
    public static Memory run(String[] args) throws IOException {
        if (args.length != ARG_COUNT) {
            throw new IllegalArgumentException(
                    "Usage: Interpreter program.bin dump.xml start end");
        }
        int start = Integer.parseInt(args[2]);
        int end = Integer.parseInt(args[3]);
        MemoryDump.validateRange(start, end);
        byte[] program = Files.readAllBytes(Path.of(args[0]));
        Memory memory = new VirtualMachine(program).execute();
        MemoryDump.save(memory, Path.of(args[1]), start, end);
        System.out.printf("XML dump: %s (%d..%d)%n", args[1], start, end);
        return memory;
    }
}
