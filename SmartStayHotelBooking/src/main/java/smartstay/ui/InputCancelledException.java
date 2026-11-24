package smartstay.ui;

/**
 * Thrown when the user cancels the current operation (types 0 or 'back').
 * It extends RuntimeException (not IllegalArgumentException) so the
 * validation catch blocks in the menus don't swallow it by mistake.
 */
public class InputCancelledException extends RuntimeException {

    public InputCancelledException() {
        super("Operation cancelled by the user.");
    }
}