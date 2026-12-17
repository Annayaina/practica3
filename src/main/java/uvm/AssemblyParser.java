package uvm;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Parses textual assembly into checked instructions. */
public final class AssemblyParser {
    private static final int TOKEN_COUNT = 2;

    private AssemblyParser() {
    }

    /** Parses all source lines, reporting the line number on error. */
    public static List<Instruction> parse(List<String> lines) {
        List<Instruction> result = new ArrayList<>();
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index).split(";", -1)[0].strip();
            if (line.isEmpty()) {
                continue;
            }
            try {
                result.add(parseInstruction(line));
            } catch (IllegalArgumentException error) {
                throw new IllegalArgumentException(
                        "Line " + (index + 1) + ": " + error.getMessage(),
                        error);
            }
        }
        return List.copyOf(result);
    }

    /** Parses one mnemonic and its comma-separated operands. */
    public static Instruction parseInstruction(String line) {
        String[] parts = line.strip().split("\\s+", TOKEN_COUNT);
        InstructionSpec spec = InstructionSpec.fromMnemonic(parts[0]);
        if (parts.length != TOKEN_COUNT) {
            throw new IllegalArgumentException("Expected operands");
        }
        List<Integer> operands = Arrays.stream(parts[1].split(",", -1))
                .map(String::strip)
                .map(AssemblyParser::parseNumber)
                .toList();
        return new Instruction(spec, operands);
    }

    /** Parses a decimal or 0x-prefixed hexadecimal integer. */
    private static int parseNumber(String text) {
        if (text.startsWith("0x") || text.startsWith("0X")) {
            return Integer.parseInt(text.substring(2), 16);
        }
        return Integer.parseInt(text);
    }
}
