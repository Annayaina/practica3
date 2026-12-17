package uvm;

/** Executes variable-length instructions directly from shared memory. */
public final class VirtualMachine {
    private final Memory memory;
    private final int programLength;
    private int pc;

    /** Initializes zeroed data cells and loads code at address zero. */
    public VirtualMachine(byte[] program) {
        memory = new Memory(program);
        programLength = program.length;
    }

    /** Runs sequentially until the end of the loaded binary. */
    public Memory execute() {
        while (pc < programLength) {
            Instruction command = fetch();
            executeInstruction(command);
            pc += command.spec().byteCount();
        }
        return memory;
    }

    /** Fetches the command from the very same array used for data. */
    private Instruction fetch() {
        int opcode = memory.readCodeByte(pc) & InstructionSpec.OPCODE_MASK;
        InstructionSpec spec = InstructionSpec.fromOpcode(opcode);
        int size = spec.byteCount();
        if (pc + size > programLength) {
            throw new IllegalArgumentException("Truncated command at " + pc);
        }
        byte[] bytes = new byte[size];
        for (int index = 0; index < size; index++) {
            bytes[index] = memory.readCodeByte(pc + index);
        }
        return MachineCode.decode(bytes);
    }

    /** Dispatches the instruction according to its opcode. */
    private void executeInstruction(Instruction command) {
        int b = command.operand(0);
        int c = command.operand(1);
        switch (command.spec()) {
            case LOAD -> memory.write(c, b);
            case READ -> read(b, c, command.operand(2));
            case WRITE -> write(b, c, command.operand(2));
            case BSWAP -> swap(b, c);
        }
    }

    /** Implements M[B] = M[M[C] + D]. */
    private void read(int destination, int pointer, int offset) {
        long source = memory.effectiveAddress(pointer, offset);
        memory.write(destination, memory.read(source));
    }

    /** Implements M[M[D] + B] = M[C]. */
    private void write(int offset, int source, int pointer) {
        long destination = memory.effectiveAddress(pointer, offset);
        memory.write(destination, memory.read(source));
    }

    /** Implements M[C] = bswap32(M[B]) using all four bytes. */
    private void swap(int source, int destination) {
        memory.write(destination, Integer.reverseBytes(memory.read(source)));
    }
}
