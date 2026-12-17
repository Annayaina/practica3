package uvm;

/** Shared 32-bit cells for both instructions and data. */
public final class Memory {
    public static final int CAPACITY = 1 << InstructionSpec.ADDRESS_BITS;
    public static final int CELL_BITS = Integer.SIZE;
    private static final int MIN_ADDRESS = 0;
    private static final int MIN_BYTE = 0;
    private static final int MAX_BYTE = 0xFF;

    private final int[] cells = new int[CAPACITY];

    /** Loads bytes at addresses beginning with zero in the shared array. */
    public Memory(byte[] program) {
        if (program.length > CAPACITY) {
            throw new IllegalArgumentException("Program exceeds memory");
        }
        for (int address = 0; address < program.length; address++) {
            cells[address] = Byte.toUnsignedInt(program[address]);
        }
    }

    /** Reads a full 32-bit cell (int stores its bit pattern). */
    public int read(long address) {
        checkAddress(address);
        return cells[(int) address];
    }

    /** Writes a full 32-bit cell. */
    public void write(long address, int value) {
        checkAddress(address);
        cells[(int) address] = value;
    }

    /** Reads one instruction byte, rejecting values outside 0..255. */
    public byte readCodeByte(int address) {
        int value = read(address);
        if (value < MIN_BYTE || value > MAX_BYTE) {
            throw new IllegalArgumentException(
                    "Not an instruction byte at address " + address);
        }
        return (byte) value;
    }

    /** Reads a pointer from memory and adds its unsigned offset. */
    public long effectiveAddress(int pointerAddress, int offset) {
        long address = Integer.toUnsignedLong(read(pointerAddress)) + offset;
        checkAddress(address);
        return address;
    }

    /** Checks that an address belongs to the available memory. */
    public static void checkAddress(long address) {
        if (address < MIN_ADDRESS || address >= CAPACITY) {
            throw new IllegalArgumentException(
                    "Memory address out of range: " + address);
        }
    }
}
