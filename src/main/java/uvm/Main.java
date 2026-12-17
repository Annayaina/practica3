package uvm;

import java.util.Arrays;

/** Entry point for the project launcher. */
public final class Main {
    private static final int NO_ARGUMENTS = 0;

    private Main() {
    }

    /** Dispatches a subcommand and forwards its arguments. */
    public static void main(String[] args) {
        if (args.length == NO_ARGUMENTS) {
            System.out.println("Usage: asm source.asm output.bin [--test]");
            System.out.println("       vm program.bin dump.xml start end");
            System.out.println("       demo");
            return;
        }
        String[] parameters = Arrays.copyOfRange(args, 1, args.length);
        switch (args[0]) {
            case "asm" -> Assembler.main(parameters);
            case "vm" -> Interpreter.main(parameters);
            case "demo" -> Demo.main(parameters);
            default -> {
                System.err.println("Unknown command: " + args[0]);
                System.exit(1);
            }
        }
    }
}
