package smartstay;

import smartstay.enums.BedType;
import smartstay.enums.RoomStatus;
import smartstay.enums.RoomType;
import smartstay.model.Room;
import smartstay.service.GuestService;
import smartstay.service.ReservationService;
import smartstay.service.RoomService;
import smartstay.ui.AdminMenu;
import smartstay.ui.ConsoleInput;
import smartstay.ui.GuestMenu;
import smartstay.ui.MainMenu;

/**
 * Entry point of the SmartStay Hotel Booking System.
 * It creates the services and menus, then starts the main menu.
 */
public class SmartStayHotelBooking {

    public static void main(String[] args) {
        RoomService roomService = new RoomService();
        GuestService guestService = new GuestService();
        ReservationService reservationService = new ReservationService(roomService);
        ConsoleInput input = new ConsoleInput();

        addSampleRooms(roomService);

        AdminMenu adminMenu = new AdminMenu(roomService, input);
        GuestMenu guestMenu = new GuestMenu(guestService, reservationService, input);
        new MainMenu(adminMenu, guestMenu, input).start();
    }

    /** Adds a few rooms so the system can be tried straight away. */
    private static void addSampleRooms(RoomService roomService) {
        roomService.addRoom(new Room("R101", RoomType.STANDARD, BedType.SINGLE, RoomStatus.AVAILABLE));
        roomService.addRoom(new Room("R102", RoomType.STANDARD, BedType.DOUBLE, RoomStatus.AVAILABLE));
        roomService.addRoom(new Room("R201", RoomType.DELUXE, BedType.QUEEN, RoomStatus.AVAILABLE));
        roomService.addRoom(new Room("R202", RoomType.DELUXE, BedType.KING, RoomStatus.AVAILABLE));
        roomService.addRoom(new Room("R301", RoomType.SUITE, BedType.KING, RoomStatus.AVAILABLE));
        roomService.addRoom(new Room("R302", RoomType.SUITE, BedType.QUEEN, RoomStatus.UNDER_MAINTENANCE));
        roomService.addRoom(new Room("R401", RoomType.FAMILY_SUITE, BedType.KING, RoomStatus.AVAILABLE));
        roomService.addRoom(new Room("R402", RoomType.FAMILY_SUITE, BedType.DOUBLE, RoomStatus.AVAILABLE));
    }
}