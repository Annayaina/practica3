package uvm;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Validates the three independent eight-element in-place computations. */
final class VectorTest {
    private static final int FIRST_ADDRESS = 500;
    private static final int LENGTH = 8;
    private static final int LAST_ADDRESS = FIRST_ADDRESS + LENGTH - 1;

    private VectorTest() {
    }

    /** Compares each actual XML output with independently calculated values. */
    static void run() throws Exception {
        check("vector1", new long[]{
                0x01000000L, 0x02000000L, 0x03000000L, 0x04000000L,
                0x05000000L, 0x06000000L, 0x07000000L, 0x08000000L});
        check("vector2", new long[]{
                0x04030201L, 0x44332211L, 0xCDAB0000L, 0xFF000000L,
                0x00FF0000L, 0x0000FF00L, 0x0000000FL, 0x78563412L});
        check("vector3", new long[]{
                0x00000000L, 0xFFFFFF1FL, 0x0000001FL, 0x80000000L,
                0x00800000L, 0x00008000L, 0x01000001L, 0x00111100L});
    }

    /** Ensures the commands overwrite the original vector and checks XML. */
    private static void check(String name, long[] expected) throws Exception {
        Path source = Path.of("examples", name + ".asm");
        checkInPlace(source);
        Path directory = Files.createTempDirectory("uvm-vector-");
        Path binary = directory.resolve(name + ".bin");
        Path dump = directory.resolve(name + ".xml");
        try {
            Assembler.run(new String[]{source.toString(), binary.toString()});
            Memory memory = Interpreter.run(new String[]{binary.toString(),
                    dump.toString(), Integer.toString(FIRST_ADDRESS),
                    Integer.toString(LAST_ADDRESS)});
            for (int index = 0; index < LENGTH; index++) {
                Checks.equal(expected[index],
                        Integer.toUnsignedLong(memory.read(FIRST_ADDRESS + index)),
                        name + " result at index " + index);
            }
            DumpChecks.matches(dump, FIRST_ADDRESS, expected);
        } finally {
            Files.deleteIfExists(dump);
            Files.deleteIfExists(binary);
            Files.deleteIfExists(directory);
        }
    }

    /** Checks eight initializations and eight BSWAPs at the same addresses. */
    private static void checkInPlace(Path source) throws Exception {
        List<Instruction> commands =
                AssemblyParser.parse(Files.readAllLines(source));
        Checks.equal(LENGTH * 2, commands.size(), "Vector command count");
        for (int index = 0; index < LENGTH; index++) {
            int address = FIRST_ADDRESS + index;
            Instruction load = commands.get(index);
            Instruction swap = commands.get(LENGTH + index);
            Checks.equal(InstructionSpec.LOAD, load.spec(), "Initialization");
            Checks.equal(address, load.operand(1), "Original vector address");
            Checks.equal(InstructionSpec.BSWAP, swap.spec(), "Operation");
            Checks.equal(address, swap.operand(0), "BSWAP source address");
            Checks.equal(address, swap.operand(1), "BSWAP result address");
        }
    }
}
