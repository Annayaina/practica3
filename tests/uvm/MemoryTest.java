package uvm;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;
import java.util.List;

/** Tests LOAD, READ, WRITE, shared code/data memory and XML output. */
final class MemoryTest {
    private MemoryTest() {
    }

    /** Runs the memory copy and boundary tests. */
    static void run() throws Exception {
        checkCopy();
        checkAddressing();
        checkBadPrograms();
    }

    /** Executes the copy example through both CLI implementations. */
    private static void checkCopy() throws Exception {
        Path directory = Files.createTempDirectory("uvm-copy-");
        Path binary = directory.resolve("copy.bin");
        Path dump = directory.resolve("copy.xml");
        try {
            Assembler.run(new String[]{
                    "examples/copy.asm", binary.toString()});
            Memory memory = Interpreter.run(new String[]{
                    binary.toString(), dump.toString(), "600", "607"});
            long[] expected = {11, 22, 33, 44, 55, 66, 77, 88};
            for (int index = 0; index < expected.length; index++) {
                Checks.equal(expected[index], (long) memory.read(500 + index),
                        "Source value unchanged");
                Checks.equal(expected[index], (long) memory.read(600 + index),
                        "Copied value");
            }
            DumpChecks.matches(dump, 600, expected);
        } finally {
            Files.deleteIfExists(dump);
            Files.deleteIfExists(binary);
            Files.deleteIfExists(directory);
        }
    }

    /** Verifies indirect addresses, max offset and shared code cells. */
    private static void checkAddressing() {
        Memory memory = execute(List.of(
                "LOAD 500, 300", "READ 400, 300, 0"));
        Checks.equal(0, memory.read(400), "Initially zero data");
        memory = execute(List.of("LOAD 261888, 300",
                "LOAD 123, 262143", "READ 400, 300, 255",
                "WRITE 255, 400, 300", "READ 401, 300, 255"));
        Checks.equal(123, memory.read(400), "Maximum effective address");
        Checks.equal(123, memory.read(401), "Maximum write offset");
        memory = execute(List.of("LOAD 44, 200"));
        Checks.equal(51, memory.read(0) & InstructionSpec.OPCODE_MASK,
                "Code is present in data memory");
        Checks.equal(44, memory.read(200), "LOAD");
    }

    /** Verifies invalid machine code and out-of-range addresses fail. */
    private static void checkBadPrograms() {
        Checks.rejects(() -> execute(List.of("LOAD 0, 7", "LOAD 1, 100")),
                "Write to future opcode is visible to the instruction fetch");
        Checks.rejects(() -> execute(List.of("LOAD 262143, 300",
                "READ 400, 300, 1")), "Read overflow");
        Checks.rejects(() -> execute(List.of("LOAD 262143, 300",
                "WRITE 1, 400, 300")), "Write overflow");
        Checks.rejects(() -> new VirtualMachine(
                HexFormat.of().parseHex("33")).execute(), "Truncated command");
        Checks.rejects(() -> new VirtualMachine(
                HexFormat.of().parseHex("00")).execute(), "Unknown opcode");
        Checks.rejects(() -> MemoryDump.validateRange(3, 2), "Reversed range");
        Checks.rejects(() -> MemoryDump.validateRange(0, Memory.CAPACITY),
                "Address outside memory");
    }

    /** Assembles a list of source lines and executes the binary. */
    static Memory execute(List<String> lines) {
        byte[] code = MachineCode.encodeProgram(AssemblyParser.parse(lines));
        return new VirtualMachine(code).execute();
    }
}
