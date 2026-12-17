package uvm;

import java.util.List;
import java.util.StringJoiner;

/** Immutable intermediate representation with checked operand fields. */
public record Instruction(InstructionSpec spec, List<Integer> operands) {
    private static final char FIRST_OPERAND = 'B';
    private static final int MIN_OPERAND = 0;

    /** Checks the count and unsigned bit range of every operand. */
    public Instruction {
        operands = List.copyOf(operands);
        if (operands.size() != spec.operandCount()) {
            throw new IllegalArgumentException("Wrong operand count: " + spec);
        }
        for (int index = 0; index < operands.size(); index++) {
            int value = operands.get(index);
            int limit = 1 << spec.width(index);
            if (value < MIN_OPERAND || value >= limit) {
                throw new IllegalArgumentException(
                        "Field " + (char) (FIRST_OPERAND + index)
                                + " must be in range 0.." + (limit - 1));
            }
        }
    }

    /** Returns an operand by zero-based index (B=0, C=1, D=2). */
    public int operand(int index) {
        return operands.get(index);
    }

    /** Formats the fields exactly in the order used in the specification. */
    public String formatFields() {
        StringJoiner result = new StringJoiner(", ", "(", ")");
        result.add("A=" + spec.opcode());
        for (int index = 0; index < operands.size(); index++) {
            result.add((char) (FIRST_OPERAND + index)
                    + "=" + operands.get(index));
        }
        return result.toString();
    }
}
