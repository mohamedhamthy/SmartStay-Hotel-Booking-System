package smartstay.ui;

/**
 * The first screen. The user picks the admin menu or the guest menu.
 */
public class MainMenu extends Menu {

    // both are stored as Menu, so MainMenu doesn't care which kind of menu it is
    private final Menu adminMenu;
    private final Menu guestMenu;

    public MainMenu(Menu adminMenu, Menu guestMenu, ConsoleInput input) {
        super(input);
        this.adminMenu = adminMenu;
        this.guestMenu = guestMenu;
    }

    /** Prints the welcome banner, runs the main menu, then says goodbye. */
    public void start() {
        System.out.println("=============================================");
        System.out.println("     WELCOME TO SMARTSTAY HOTEL BOOKING");
        System.out.println("=============================================");
        show();
        System.out.println("Thank you for using SmartStay. Goodbye!");
    }

    /** Keeps showing the main menu until the user chooses 0 (Exit). */
    @Override
    public void show() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("============== MAIN MENU ==============");
            System.out.println("  1. Administrator");
            System.out.println("  2. Guest");
            System.out.println("  0. Exit");

            int choice = input.readMenuChoice("Enter choice: ", 0, 2);
            switch (choice) {
                case 1 -> adminMenu.show();   // runs AdminMenu.show()
                case 2 -> guestMenu.show();   // runs GuestMenu.show()
                case 0 -> running = false;
            }
        }
    }
}