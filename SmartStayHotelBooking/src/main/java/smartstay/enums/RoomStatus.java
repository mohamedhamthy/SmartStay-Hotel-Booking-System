package smartstay.enums;

/**
 * Availability status of a room. Only AVAILABLE rooms can be booked.
 */
public enum RoomStatus {

    AVAILABLE("Available"),
    RESERVED("Reserved"),
    UNDER_MAINTENANCE("Under Maintenance");

    private final String displayName;

    RoomStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}