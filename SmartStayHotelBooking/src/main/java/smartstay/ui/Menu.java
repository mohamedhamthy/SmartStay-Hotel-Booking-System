package smartstay.ui;

/**
 * Parent class of all console menus. It keeps the shared input reader
 * and makes every menu write its own show() method.
 */
public abstract class Menu {

    // protected so the child menus can use it directly
    protected final ConsoleInput input;

    protected Menu(ConsoleInput input) {
        this.input = input;
    }

    /** Every menu decides how it shows its options and handles the choices. */
    public abstract void show();

    /** Runs one menu action. If the user cancels, we just go back to the menu. */
    protected void runAction(Runnable action) {
        System.out.println("  " + ConsoleInput.CANCEL_HINT);
        try {
            action.run();
        } catch (InputCancelledException e) {
            System.out.println("  Cancelled. Back to the menu.");
        }
    }
}