package smartstay.model;

import smartstay.enums.BedType;
import smartstay.enums.RoomStatus;
import smartstay.enums.RoomType;

/**
 * A hotel room. The rate comes from RoomType so it always matches the category.
 */
public class Room {

    private final String roomId;   // final, an ID should never change
    private RoomType roomType;
    private BedType bedType;
    private RoomStatus status;

    public Room(String roomId, RoomType roomType, BedType bedType, RoomStatus status) {
        if (roomId == null || roomId.isBlank()) {
            throw new IllegalArgumentException("Room ID cannot be empty.");
        }
        if (roomType == null || bedType == null || status == null) {
            throw new IllegalArgumentException("Room type, bed type and status are required.");
        }
        this.roomId = roomId.trim().toUpperCase();   // "r101 " becomes "R101"
        this.roomType = roomType;
        this.bedType = bedType;
        this.status = status;
    }

    public String getRoomId()     { return roomId; }
    public RoomType getRoomType() { return roomType; }
    public BedType getBedType()   { return bedType; }
    public RoomStatus getStatus() { return status; }
    public double getDailyRate()  { return roomType.getDailyRate(); }

    // No setter for roomId on purpose.

    public void setRoomType(RoomType roomType) {
        if (roomType == null) {
            throw new IllegalArgumentException("Room type is required.");
        }
        this.roomType = roomType;
    }

    public void setBedType(BedType bedType) {
        if (bedType == null) {
            throw new IllegalArgumentException("Bed type is required.");
        }
        this.bedType = bedType;
    }

    public void setStatus(RoomStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status is required.");
        }
        this.status = status;
    }

    /** Only AVAILABLE rooms can be booked. */
    public boolean isAvailable() {
        return status == RoomStatus.AVAILABLE;
    }

    @Override
    public String toString() {
        return String.format("%-6s | %-12s | %-6s | LKR %,10.2f | %s",
                roomId,
                roomType.getDisplayName(),
                bedType.getDisplayName(),
                getDailyRate(),
                status.getDisplayName());
    }
}