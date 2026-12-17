package uvm;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

/** Encodes and decodes the little-endian bit fields of variant 27. */
public final class MachineCode {
    private static final int EMPTY_INSTRUCTION_LENGTH = 0;
    private static final long RESERVED_BITS_VALUE = 0L;
    private static final int BYTE_BITS = Byte.SIZE;
    private static final long BYTE_MASK = 0xFFL;

    private MachineCode() {
    }

    /** Packs an instruction into its exact six- or seven-byte representation. */
    public static byte[] encode(Instruction instruction) {
        InstructionSpec spec = instruction.spec();
        long word = spec.opcode();
        int shift = InstructionSpec.OPCODE_BITS;
        for (int index = 0; index < spec.operandCount(); index++) {
            word |= (long) instruction.operand(index) << shift;
            shift += spec.width(index);
        }
        byte[] bytes = new byte[spec.byteCount()];
        for (int index = 0; index < bytes.length; index++) {
            bytes[index] = (byte) (word >>> (index * BYTE_BITS));
        }
        return bytes;
    }

    /** Combines the encoded instructions without headers or padding. */
    public static byte[] encodeProgram(List<Instruction> instructions) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        for (Instruction instruction : instructions) {
            output.writeBytes(encode(instruction));
        }
        return output.toByteArray();
    }

    /** Decodes exactly one command and checks its length and unused bits. */
    public static Instruction decode(byte[] bytes) {
        if (bytes.length == EMPTY_INSTRUCTION_LENGTH) {
            throw new IllegalArgumentException("Empty instruction");
        }
        InstructionSpec spec = InstructionSpec.fromOpcode(
                bytes[0] & InstructionSpec.OPCODE_MASK);
        if (bytes.length != spec.byteCount()) {
            throw new IllegalArgumentException("Wrong instruction length");
        }
        long word = readWord(bytes);
        List<Integer> operands = new ArrayList<>();
        int shift = InstructionSpec.OPCODE_BITS;
        for (int index = 0; index < spec.operandCount(); index++) {
            int width = spec.width(index);
            long mask = (1L << width) - 1;
            operands.add((int) ((word >>> shift) & mask));
            shift += width;
        }
        if ((word >>> shift) != RESERVED_BITS_VALUE) {
            throw new IllegalArgumentException("Nonzero unused bits");
        }
        return new Instruction(spec, operands);
    }

    /** Reconstructs an unsigned little-endian word. */
    private static long readWord(byte[] bytes) {
        long word = 0;
        for (int index = 0; index < bytes.length; index++) {
            word |= (bytes[index] & BYTE_MASK) << (index * BYTE_BITS);
        }
        return word;
    }

    /** Formats a byte array in the reference notation 0x00, 0xFF. */
    public static String formatBytes(byte[] bytes) {
        StringJoiner result = new StringJoiner(", ");
        for (byte value : bytes) {
            result.add(String.format("0x%02X", Byte.toUnsignedInt(value)));
        }
        return result.toString();
    }
}
