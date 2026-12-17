package uvm;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Command-line assembler for variant 27. */
public final class Assembler {
    private static final int REQUIRED_ARGS = 2;
    private static final int TEST_ARGS = 3;

    private Assembler() {
    }

    /** Launches the assembler and reports errors to stderr. */
    public static void main(String[] args) {
        try {
            run(args);
        } catch (IOException | IllegalArgumentException error) {
            System.err.println("Assembler: " + error.getMessage());
            System.exit(1);
        }
    }

    /** Parses source, writes machine code and optionally prints its bytes. */
    public static void run(String[] args) throws IOException {
        boolean test = args.length == TEST_ARGS && args[2].equals("--test");
        if (args.length != REQUIRED_ARGS && !test) {
            throw new IllegalArgumentException(
                    "Usage: Assembler source.asm output.bin [--test]");
        }
        List<Instruction> instructions =
                AssemblyParser.parse(Files.readAllLines(Path.of(args[0])));
        byte[] binary = MachineCode.encodeProgram(instructions);
        Path output = Path.of(args[1]);
        Files.createDirectories(output.toAbsolutePath().getParent());
        Files.write(output, binary);
        if (test) {
            for (Instruction command : instructions) {
                System.out.println(MachineCode.formatBytes(
                        MachineCode.encode(command)));
            }
        }
        System.out.println("Binary size: " + Files.size(output) + " bytes");
    }
}
