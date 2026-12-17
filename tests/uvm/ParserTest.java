package uvm;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Independent reference-field tests for stage 1. */
final class ParserTest {
    private ParserTest() {
    }

    /** Checks all reference fields, syntax and operand validation. */
    static void run() throws Exception {
        List<Instruction> instructions = AssemblyParser.parse(
                Files.readAllLines(Path.of("examples/specification.asm")));
        List<String> expected = List.of(
                "(A=51, B=972, C=889)",
                "(A=8, B=569, C=490, D=8)",
                "(A=49, B=235, C=91, D=359)",
                "(A=58, B=784, C=856)");
        Checks.equal(expected, instructions.stream()
                .map(Instruction::formatFields).toList(), "Reference fields");
        List<Instruction> parsed = AssemblyParser.parse(
                List.of(" ", "; comment", "load 0x10, 008 ; example"));
        Checks.equal("(A=51, B=16, C=8)",
                parsed.get(0).formatFields(), "Flexible syntax");
        rejectsInvalidInput();
    }

    /** Covers unknown commands, missing arguments and overflowing fields. */
    private static void rejectsInvalidInput() {
        for (String line : List.of("NOPE 1", "LOAD 1", "LOAD 1, 2, 3",
                "LOAD -1, 2", "LOAD 536870912, 0", "BSWAP 262144, 0",
                "READ 0, 0, 256", "WRITE 256, 0, 0", "LOAD 1,",
                "READ 1, x, 2")) {
            Checks.rejects(() -> AssemblyParser.parse(List.of(line)), line);
        }
    }
}
