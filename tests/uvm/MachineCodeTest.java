package uvm;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Random;

/** Tests exact reference machine code and independent round trips. */
final class MachineCodeTest {
    private static final HexFormat HEX = HexFormat.of();
    private static final int TRIALS = 1000;

    private MachineCodeTest() {
    }

    /** Checks every reference byte plus edge cases. */
    static void run() throws Exception {
        List<Instruction> commands = AssemblyParser.parse(
                Files.readAllLines(Path.of("examples/specification.asm")));
        List<String> expected = List.of(
                "33f30000c81b00",
                "488e00ea012000",
                "f1fa1600670100",
                "3ac400580300");
        for (int index = 0; index < expected.size(); index++) {
            byte[] reference = HEX.parseHex(expected.get(index));
            Instruction command = commands.get(index);
            Checks.equal(expected.get(index),
                    HEX.formatHex(MachineCode.encode(command)),
                    "Exact machine code " + command.spec());
            Checks.equal(command, MachineCode.decode(reference),
                    "Reference decode " + command.spec());
        }
        byte[] all = MachineCode.encodeProgram(commands);
        Checks.equal(String.join("", expected), HEX.formatHex(all),
                "Complete machine code");
        checkRoundTrips();
        checkMalformed();
    }

    /** Tests minimum, maximum and reproducible random field values. */
    private static void checkRoundTrips() {
        Random random = new Random(27);
        for (InstructionSpec spec : InstructionSpec.values()) {
            Integer[] maximum = new Integer[spec.operandCount()];
            Integer[] minimum = new Integer[spec.operandCount()];
            Arrays.fill(minimum, 0);
            for (int index = 0; index < maximum.length; index++) {
                maximum[index] = (1 << spec.width(index)) - 1;
            }
            checkRoundTrip(new Instruction(spec, List.of(minimum)));
            checkRoundTrip(new Instruction(spec, List.of(maximum)));
            for (int trial = 0; trial < TRIALS; trial++) {
                Integer[] operands = new Integer[spec.operandCount()];
                for (int index = 0; index < operands.length; index++) {
                    operands[index] = random.nextInt(1 << spec.width(index));
                }
                checkRoundTrip(new Instruction(spec, List.of(operands)));
            }
        }
    }

    /** Ensures encoded fields survive decoding without changes. */
    private static void checkRoundTrip(Instruction instruction) {
        Checks.equal(instruction, MachineCode.decode(
                MachineCode.encode(instruction)), "Round trip");
    }

    /** Rejects truncated, illegal and noncanonical machine code. */
    private static void checkMalformed() {
        List<String> invalid = List.of("", "00", "33", "3ac40058030000",
                "3ac400580380", "33f30000c81b80");
        for (String code : invalid) {
            Checks.rejects(() -> MachineCode.decode(HEX.parseHex(code)), code);
        }
    }
}
