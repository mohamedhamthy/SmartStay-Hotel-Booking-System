package smartstay.ui;

import smartstay.enums.RoomType;
import smartstay.model.Guest;
import smartstay.model.Invoice;
import smartstay.model.Reservation;
import smartstay.model.Room;
import smartstay.service.GuestService;
import smartstay.service.ReservationService;

import java.time.LocalDate;
import java.util.List;

/**
 * Menu for guests: register, search rooms, book, search and cancel
 * reservations, and view the invoice. It only talks to the user; the
 * booking rules are checked in the service classes.
 */
public class GuestMenu extends Menu {

    private final GuestService guestService;
    private final ReservationService reservationService;

    public GuestMenu(GuestService guestService, ReservationService reservationService,
                     ConsoleInput input) {
        super(input);
        this.guestService = guestService;
        this.reservationService = reservationService;
    }

    /** Keeps showing the guest menu until the guest chooses 0 (Back). */
    @Override
    public void show() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("============== GUEST MENU ==============");
            System.out.println("  1. Register as customer");
            System.out.println("  2. Search available rooms");
            System.out.println("  3. Make a reservation");
            System.out.println("  4. Search reservations");
            System.out.println("  5. View reservations by check-in date");
            System.out.println("  6. Cancel a reservation");
            System.out.println("  7. View invoice");
            System.out.println("  0. Back");

            int choice = input.readMenuChoice("Enter choice: ", 0, 7);
            switch (choice) {
                case 1 -> runAction(this::registerGuest);
                case 2 -> runAction(this::searchRooms);
                case 3 -> runAction(this::makeReservation);
                case 4 -> runAction(this::searchReservations);
                case 5 -> runAction(this::viewByCheckIn);
                case 6 -> runAction(this::cancelReservation);
                case 7 -> runAction(this::viewInvoice);
                case 0 -> running = false;
            }
        }
    }

    /** Reads the guest details field by field and registers the guest. */
    private void registerGuest() {
        System.out.println("\n--- Register Guest ---");
        // each field is checked on its own, so only the wrong one is typed again
        String id = input.readValidated("NIC/Passport: ", Guest::cleanId);

        // stop right away if this guest is already registered
        if (guestService.isRegistered(id)) {
            System.out.println("This NIC/Passport is already registered. No need to register again.");
            return;
        }

        String name = input.readValidated("Full name: ", Guest::cleanName);
        String phone = input.readValidated("Contact number: ", Guest::cleanContact);
        String email = input.readValidated("Email: ", Guest::cleanEmail);

        try {
            guestService.registerGuest(new Guest(id, name, phone, email));
            System.out.println("Registered successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not register: " + e.getMessage());
        }
    }

    /** Shows the rooms of one type that are free for the chosen dates. */
    private void searchRooms() {
        System.out.println("\n--- Search Available Rooms ---");
        RoomType type = input.readChoice("Select room type:", RoomType.values(), RoomType::getDisplayName);
        LocalDate checkIn = input.readDate("Check-in date (yyyy-mm-dd): ");
        LocalDate checkOut = input.readDate("Check-out date (yyyy-mm-dd): ");

        try {
            // refuse past or too-early dates before searching
            reservationService.validateBookingDates(checkIn, checkOut, LocalDate.now());
            List<Room> rooms = reservationService.findAvailableRooms(type, checkIn, checkOut);
            if (rooms.isEmpty()) {
                System.out.println("No " + type.getDisplayName() + " rooms available for these dates.");
            } else {
                printRooms(rooms);
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Could not search: " + e.getMessage());
        }
    }

    /** Books a room for a registered guest. The service checks all booking rules. */
    private void makeReservation() {
        System.out.println("\n--- Make Reservation ---");
        Guest guest;
        try {
            guest = guestService.getGuest(input.readText("Guest NIC/Passport: "));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage() + " Please register first.");
            return;
        }

        RoomType type = input.readChoice("Select room type:", RoomType.values(), RoomType::getDisplayName);
        LocalDate checkIn = input.readDate("Check-in date (yyyy-mm-dd): ");
        LocalDate checkOut = input.readDate("Check-out date (yyyy-mm-dd): ");
        int guests = input.readInt("Number of guests (1-10): ", 1, 10);

        try {
            // check the dates first, so we don't show rooms for a booking that can't be made
            reservationService.validateBookingDates(checkIn, checkOut, LocalDate.now());

            List<Room> available = reservationService.findAvailableRooms(type, checkIn, checkOut);
            if (available.isEmpty()) {
                System.out.println("No " + type.getDisplayName() + " rooms available for these dates.");
                return;
            }
            printRooms(available);

            // the guest may only pick a room from the list shown above
            String roomId = input.readText("Enter the room ID to book: ");
            boolean listed = available.stream()
                    .anyMatch(room -> room.getRoomId().equalsIgnoreCase(roomId));
            if (!listed) {
                System.out.println("Room " + roomId.toUpperCase() + " is not in the list above.");
                return;
            }

            Reservation reservation = reservationService.makeReservation(
                    guest, roomId, checkIn, checkOut, guests, LocalDate.now());
            System.out.println("Reservation confirmed. Booking ID: " + reservation.getBookingId());
            System.out.printf("A refundable advance of LKR %,.2f is charged now.%n",
                    Reservation.ADVANCE_AMOUNT);
        } catch (IllegalArgumentException e) {
            System.out.println("Could not make reservation: " + e.getMessage());
        }
    }

    /** Finds reservations by guest name or by booking ID. */
    private void searchReservations() {
        System.out.println("\n--- Search Reservations ---");
        int mode = input.readInt("Search by: 1. Guest name   2. Booking ID: ", 1, 2);

        if (mode == 1) {
            String name = input.readText("Guest name (full or part): ");
            printReservations(reservationService.searchByGuestName(name));
        } else {
            try {
                Reservation reservation = reservationService.getReservation(input.readText("Booking ID: "));
                printReservations(List.of(reservation));
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /** Lists all reservations that check in on the given date. */
    private void viewByCheckIn() {
        System.out.println("\n--- Reservations by Check-in Date ---");
        LocalDate date = input.readDate("Check-in date (yyyy-mm-dd): ");
        printReservations(reservationService.getReservationsByCheckIn(date));
    }

    /** Cancels a reservation. Not allowed within 24 hours of check-in. */
    private void cancelReservation() {
        System.out.println("\n--- Cancel Reservation ---");
        String id = input.readText("Booking ID: ");
        try {
            reservationService.cancelReservation(id, LocalDate.now());
            System.out.println("Reservation cancelled. The advance will be refunded.");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not cancel: " + e.getMessage());
        }
    }

    /** Prints the invoice for a booking. */
    private void viewInvoice() {
        System.out.println("\n--- Invoice ---");
        try {
            Reservation reservation = reservationService.getReservation(input.readText("Booking ID: "));
            System.out.println(new Invoice(reservation));
        } catch (IllegalArgumentException e) {
            System.out.println("Could not create invoice: " + e.getMessage());
        }
    }

    /** Prints rooms as a table with a header row. */
    private void printRooms(List<Room> rooms) {
        System.out.println(String.format("%-6s | %-12s | %-6s | %-14s | %s",
                "ID", "Type", "Bed", "Daily Rate", "Status"));
        System.out.println("-".repeat(60));
        rooms.forEach(System.out::println);
    }

    /** Prints reservations one per line, or a message if the list is empty. */
    private void printReservations(List<Reservation> reservations) {
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
            return;
        }
        reservations.forEach(System.out::println);
        System.out.println("Total: " + reservations.size());
    }
}