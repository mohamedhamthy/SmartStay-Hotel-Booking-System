package smartstay.model;

import smartstay.enums.ReservationStatus;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * A booking of one room by one guest for a range of dates.
 * Check-in and check-out are final, so a reservation can only be cancelled, not edited.
 */
public class Reservation {

    /** Refundable advance charged when the reservation is made (LKR). */
    public static final double ADVANCE_AMOUNT = 10000;

    private final String bookingId;
    private final Guest guest;
    private final Room room;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final int numberOfGuests;
    private ReservationStatus status = ReservationStatus.CONFIRMED;

    public Reservation(String bookingId, Guest guest, Room room,
                       LocalDate checkIn, LocalDate checkOut, int numberOfGuests) {
        if (bookingId == null || bookingId.isBlank()) {
            throw new IllegalArgumentException("Booking ID cannot be empty.");
        }
        if (guest == null || room == null || checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Guest, room and dates are required.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out must be after check-in.");
        }
        if (numberOfGuests < 1) {
            throw new IllegalArgumentException("At least 1 guest is required.");
        }
        this.bookingId = bookingId.trim().toUpperCase();
        this.guest = guest;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.numberOfGuests = numberOfGuests;
    }

    public String getBookingId()        { return bookingId; }
    public Guest getGuest()             { return guest; }
    public Room getRoom()               { return room; }
    public LocalDate getCheckIn()       { return checkIn; }
    public LocalDate getCheckOut()      { return checkOut; }
    public int getNumberOfGuests()      { return numberOfGuests; }
    public ReservationStatus getStatus() { return status; }

    public int getNights() {
        return (int) ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public boolean isActive() {
        return status == ReservationStatus.CONFIRMED;
    }

    /**
     * True if this booking uses the room during any night of [from, to).
     * The check-out day is free, so a stay ending on the 6th doesn't
     * clash with one starting on the 6th. Cancelled bookings never clash.
     */
    public boolean overlaps(LocalDate from, LocalDate to) {
        return isActive() && from.isBefore(checkOut) && to.isAfter(checkIn);
    }

    /**
     * Rule: no cancellation within 24 hours of check-in.
     * Assumption: check-in starts at the beginning of the check-in date,
     * so check-in today or tomorrow is "within 24 hours".
     */
    public boolean canBeCancelledOn(LocalDate today) {
        return isActive() && checkIn.isAfter(today.plusDays(1));
    }

    public void cancel() {
        if (!isActive()) {
            throw new IllegalStateException("Reservation " + bookingId + " is already cancelled.");
        }
        status = ReservationStatus.CANCELLED;
    }

    @Override
    public String toString() {
        return String.format("%-5s | %-12s | %-5s | %s to %s | %d nights | %d guests | %s",
                bookingId, guest.getNicOrPassport(), room.getRoomId(),
                checkIn, checkOut, getNights(), numberOfGuests, status.getDisplayName());
    }
}   