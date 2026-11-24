package smartstay.enums;

/**
 * Whether a reservation is still active or has been cancelled.
 */
public enum ReservationStatus {

    CONFIRMED("Confirmed"),
    CANCELLED("Cancelled");

    private final String displayName;

    ReservationStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}