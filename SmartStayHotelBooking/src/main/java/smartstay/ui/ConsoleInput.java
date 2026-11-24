package smartstay.ui;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/**
 * Reads keyboard input for the menus. Each method keeps asking until the
 * input is valid, so wrong typing never crashes the program.
 * Typing 0 (or 'back') at any prompt cancels the current operation.
 */
public class ConsoleInput {

    public static final String CANCEL_HINT = "(Type 0 at any prompt to cancel and go back.)";
    private static final String BACK_KEY = "0";
    private static final String BACK_WORD = "back";

    // only one Scanner for System.in, more than one causes problems
    private final Scanner scanner = new Scanner(System.in);

    /**
     * Shows the prompt and reads one line.
     * A cancellable prompt shows "0. Back" on its own line under the question,
     * the same way the menus show it, so the user always sees the way out.
     */
    private String readLine(String prompt, boolean cancellable, boolean showBackLine) {
        if (cancellable && showBackLine) {
            String text = prompt.stripTrailing();
            if (text.endsWith(":")) {
                text = text.substring(0, text.length() - 1);
            }
            System.out.println(text + ":");
            System.out.println("  0. Back");
            System.out.print("> ");
        } else {
            System.out.print(prompt);
        }

        String line = scanner.nextLine().trim();
        if (cancellable && (line.equals(BACK_KEY) || line.equalsIgnoreCase(BACK_WORD))) {
            throw new InputCancelledException();
        }
        return line;
    }

    public String readText(String prompt) {
        while (true) {
            String line = readLine(prompt, true, true);
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("  Input cannot be empty. Please try again.");
        }
    }

    /** A number inside the range. The user can cancel with 0. */
    public int readInt(String prompt, int min, int max) {
        return readNumber(prompt, min, max, true, true);
    }

    /** Used for menu choices. Here 0 is a normal menu option (Back), so it is not treated as cancel. */
    public int readMenuChoice(String prompt, int min, int max) {
        return readNumber(prompt, min, max, false, false);
    }

    private int readNumber(String prompt, int min, int max, boolean cancellable, boolean showBackLine) {
        while (true) {
            String line = readLine(prompt, cancellable, showBackLine);
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("  Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  Invalid number. Please enter digits only.");
            }
        }
    }

    /** Reads a date typed as yyyy-mm-dd, e.g. 2026-12-01. */
    public LocalDate readDate(String prompt) {
        while (true) {
            String line = readLine(prompt, true, true);
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                System.out.println("  Invalid date. Use yyyy-mm-dd, for example 2026-12-01.");
            }
        }
    }

    /**
     * Keeps asking until the cleaner accepts the text. The cleaner throws
     * IllegalArgumentException with a message when the text is not valid.
     */
    public String readValidated(String prompt, UnaryOperator<String> cleaner) {
        while (true) {
            String line = readLine(prompt, true, true);
            try {
                return cleaner.apply(line);
            } catch (IllegalArgumentException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    /** Shows a numbered list with "0. Back" at the end and returns the option the user picks. */
    public <T> T readChoice(String title, T[] options, Function<T, String> label) {
        System.out.println(title);
        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ". " + label.apply(options[i]));
        }
        System.out.println("  0. Back");
        int choice = readNumber("Enter choice: ", 1, options.length, true, false);
        return options[choice - 1];
    }
}