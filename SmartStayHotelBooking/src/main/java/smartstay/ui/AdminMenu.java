package smartstay.ui;

import smartstay.enums.BedType;
import smartstay.enums.RoomStatus;
import smartstay.enums.RoomType;
import smartstay.model.Room;
import smartstay.service.RoomService;

import java.util.List;

/**
 * Menu where the admin manages rooms. It only reads input and prints
 * messages; RoomService does the real work.
 */
public class AdminMenu extends Menu {

    private final RoomService roomService;

    public AdminMenu(RoomService roomService, ConsoleInput input) {
        super(input);
        this.roomService = roomService;
    }

    /** Keeps showing the admin menu until the admin chooses 0 (Back). */
    @Override
    public void show() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("========== ADMIN - ROOM MANAGEMENT ==========");
            System.out.println("  1. Add room");
            System.out.println("  2. View all rooms");
            System.out.println("  3. Update room details");
            System.out.println("  4. Change room status");
            System.out.println("  5. Remove room");
            System.out.println("  0. Back");

            int choice = input.readMenuChoice("Enter choice: ", 0, 5);
            switch (choice) {
                case 1 -> runAction(this::addRoom);
                case 2 -> runAction(this::viewRooms);
                case 3 -> runAction(this::updateRoom);
                case 4 -> runAction(this::changeStatus);
                case 5 -> runAction(this::removeRoom);
                case 0 -> running = false;
            }
        }
    }

    /** Asks for the room details and adds the room. */
    private void addRoom() {
        System.out.println("\n--- Add Room ---");
        String id = input.readText("Room ID (e.g. R101): ");
        RoomType type = input.readChoice("Select room type:", RoomType.values(), RoomType::getDisplayName);
        BedType bed = input.readChoice("Select bed type:", BedType.values(), BedType::getDisplayName);

        try {
            // a new room always starts as Available
            roomService.addRoom(new Room(id, type, bed, RoomStatus.AVAILABLE));
            System.out.println("Room added successfully.");
        } catch (IllegalArgumentException e) {
            // for example: the room ID already exists
            System.out.println("Could not add room: " + e.getMessage());
        }
    }

    /** Prints all rooms as a table. */
    private void viewRooms() {
        System.out.println("\n--- All Rooms ---");
        List<Room> rooms = roomService.getAllRooms();
        if (rooms.isEmpty()) {
            System.out.println("No rooms found.");
            return;
        }
        System.out.println(String.format("%-6s | %-12s | %-6s | %-14s | %s",
                "ID", "Type", "Bed", "Daily Rate", "Status"));
        System.out.println("-".repeat(60));
        for (Room room : rooms) {
            System.out.println(room);
        }
        System.out.println("Total rooms: " + rooms.size());
    }

    /** Changes the room type and bed type of an existing room. */
    private void updateRoom() {
        System.out.println("\n--- Update Room ---");
        String id = input.readText("Room ID to update: ");

        try {
            roomService.getRoom(id);   // stops here if the room doesn't exist
        } catch (IllegalArgumentException e) {
            System.out.println("Could not update room: " + e.getMessage());
            return;
        }

        RoomType type = input.readChoice("Select new room type:", RoomType.values(), RoomType::getDisplayName);
        BedType bed = input.readChoice("Select new bed type:", BedType.values(), BedType::getDisplayName);
        roomService.updateRoom(id, type, bed);
        System.out.println("Room updated successfully.");
    }

    /** Changes the availability status (Available, Reserved, Under Maintenance). */
    private void changeStatus() {
        System.out.println("\n--- Change Room Status ---");
        String id = input.readText("Room ID: ");

        try {
            Room room = roomService.getRoom(id);
            System.out.println("Current status: " + room.getStatus().getDisplayName());
        } catch (IllegalArgumentException e) {
            System.out.println("Could not change status: " + e.getMessage());
            return;
        }

        RoomStatus status = input.readChoice("Select new status:", RoomStatus.values(), RoomStatus::getDisplayName);
        roomService.updateStatus(id, status);
        System.out.println("Status updated successfully.");
    }

    /** Removes a room, but only after the admin confirms with Y. */
    private void removeRoom() {
        System.out.println("\n--- Remove Room ---");
        String id = input.readText("Room ID to remove: ");

        try {
            roomService.getRoom(id);
        } catch (IllegalArgumentException e) {
            System.out.println("Could not remove room: " + e.getMessage());
            return;
        }

        // removing can't be undone, so ask first
        String answer = input.readText("Are you sure you want to remove " + id.toUpperCase() + "? (Y/N): ");
        if (answer.equalsIgnoreCase("Y")) {
            roomService.removeRoom(id);
            System.out.println("Room removed successfully.");
        } else {
            System.out.println("Removal cancelled.");
        }
    }
}