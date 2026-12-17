package uvm;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Verifies the unary operation and the corresponding XML dump. */
final class SwapTest {
    private SwapTest() {
    }

    /** Tests byte order, signed bit patterns and in-place operation. */
    static void run() throws Exception {
        checkExample();
        Memory memory = MemoryTest.execute(List.of(
                "LOAD 0x01020304, 500", "BSWAP 500, 500",
                "BSWAP 500, 501", "BSWAP 502, 502"));
        Checks.equal(0x04030201, memory.read(500), "In-place swap");
        Checks.equal(0x01020304, memory.read(501), "Swap twice");
        Checks.equal(0, memory.read(502), "Zero swap");
    }

    /** Assembles and executes the stage 4 example through both CLIs. */
    private static void checkExample() throws Exception {
        Path directory = Files.createTempDirectory("uvm-swap-");
        Path binary = directory.resolve("swap.bin");
        Path dump = directory.resolve("swap.xml");
        try {
            Assembler.run(new String[]{
                    "examples/bswap.asm", binary.toString()});
            Memory memory = Interpreter.run(new String[]{
                    binary.toString(), dump.toString(), "600", "603"});
            long[] expected = {
                    0x04030201L, 0xFF000000L, 0xFFFFFF1FL, 0x01020304L};
            DumpChecks.matches(dump, 600, expected);
            Checks.equal(0x01020304, memory.read(500), "Separate source");
            Checks.equal(0x000000FF, memory.read(501), "Byte source");
            Checks.equal(0x1FFFFFFF, memory.read(502), "Maximum constant");
        } finally {
            Files.deleteIfExists(dump);
            Files.deleteIfExists(binary);
            Files.deleteIfExists(directory);
        }
    }
}
