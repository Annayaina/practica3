package uvm;

import java.util.Arrays;
import java.util.Locale;

/** Bit layout and opcode of each command in variant 27. */
public enum InstructionSpec {
    LOAD(51, 7, 29, 18),
    READ(8, 7, 18, 18, 8),
    WRITE(49, 7, 8, 18, 18),
    BSWAP(58, 6, 18, 18);

    public static final int OPCODE_BITS = 6;
    public static final int ADDRESS_BITS = 18;
    public static final int OPCODE_MASK = (1 << OPCODE_BITS) - 1;

    private final int opcode;
    private final int byteCount;
    private final int[] widths;

    InstructionSpec(int opcode, int byteCount, int... widths) {
        this.opcode = opcode;
        this.byteCount = byteCount;
        this.widths = widths;
    }

    /** Returns the value of field A. */
    public int opcode() {
        return opcode;
    }

    /** Returns the instruction length in bytes. */
    public int byteCount() {
        return byteCount;
    }

    /** Returns the number of fields after A. */
    public int operandCount() {
        return widths.length;
    }

    /** Returns the bit width of the indexed operand. */
    public int width(int index) {
        return widths[index];
    }

    /** Resolves a case-insensitive assembly mnemonic. */
    public static InstructionSpec fromMnemonic(String mnemonic) {
        return valueOf(mnemonic.toUpperCase(Locale.ROOT));
    }

    /** Resolves a machine opcode, rejecting unknown values. */
    public static InstructionSpec fromOpcode(int opcode) {
        return Arrays.stream(values())
                .filter(spec -> spec.opcode == opcode)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unknown opcode: " + opcode));
    }
}
