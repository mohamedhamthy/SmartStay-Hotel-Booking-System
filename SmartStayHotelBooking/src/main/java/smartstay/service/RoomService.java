package smartstay.service;

import smartstay.enums.BedType;
import smartstay.enums.RoomStatus;
import smartstay.enums.RoomType;
import smartstay.model.Room;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Admin room operations: add, view, update, remove and change status.
 * Rooms are kept in a LinkedHashMap (room ID -> Room) so lookups are fast,
 * IDs can't repeat, and rooms stay in the order they were added.
 */
public class RoomService {

    private final Map<String, Room> rooms = new LinkedHashMap<>();

    public void addRoom(Room room) {
        if (room == null) {
            throw new IllegalArgumentException("Room cannot be null.");
        }
        if (rooms.containsKey(room.getRoomId())) {
            throw new IllegalArgumentException("Room ID " + room.getRoomId() + " already exists.");
        }
        rooms.put(room.getRoomId(), room);
    }

    public Room getRoom(String roomId) {
        return findRoomOrThrow(roomId);
    }

    /** Returns a copy so other classes can't change our map. */
    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms.values());
    }

    public void updateRoom(String roomId, RoomType newType, BedType newBedType) {
        Room room = findRoomOrThrow(roomId);
        room.setRoomType(newType);
        room.setBedType(newBedType);
    }

    public void updateStatus(String roomId, RoomStatus newStatus) {
        findRoomOrThrow(roomId).setStatus(newStatus);
    }

    // TODO: block removal if the room has an active reservation (after the booking module)
    public void removeRoom(String roomId) {
        Room room = findRoomOrThrow(roomId);
        rooms.remove(room.getRoomId());
    }

    /** Looks up a room by ID, or throws if it isn't there. */
    private Room findRoomOrThrow(String roomId) {
        if (roomId == null || roomId.isBlank()) {
            throw new IllegalArgumentException("Room ID cannot be empty.");
        }
        String key = roomId.trim().toUpperCase();
        Room room = rooms.get(key);
        if (room == null) {
            throw new IllegalArgumentException("Room " + key + " not found.");
        }
        return room;
    }
}