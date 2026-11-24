package smartstay.service;

import smartstay.enums.RoomType;
import smartstay.model.Guest;
import smartstay.model.Reservation;
import smartstay.model.Room;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Searches rooms by date, makes and cancels reservations, and searches
 * reservations. Reservations are kept in a LinkedHashMap (booking ID ->
 * Reservation) so a booking can be found quickly by its ID.
 */
public class ReservationService {

    private static final int MIN_DAYS_IN_ADVANCE = 2;

    private final RoomService roomService;
    private final Map<String, Reservation> reservations = new LinkedHashMap<>();
    private int nextNumber = 1;   // B001, B002, ...

    public ReservationService(RoomService roomService) {
        this.roomService = roomService;
    }

    /**
     * Checks the dates for a search or a booking: not in the past,
     * check-out after check-in, and at least 2 days in advance.
     * "today" is passed in so the rules can be tested with fixed dates.
     */
    public void validateBookingDates(LocalDate checkIn, LocalDate checkOut, LocalDate today) {
        if (checkIn == null || checkOut == null || today == null) {
            throw new IllegalArgumentException("Check-in and check-out dates are required.");
        }
        if (checkIn.isBefore(today)) {
            throw new IllegalArgumentException("Check-in date cannot be in the past.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out must be after check-in.");
        }
        if (checkIn.isBefore(today.plusDays(MIN_DAYS_IN_ADVANCE))) {
            throw new IllegalArgumentException(
                    "Reservations must be made at least " + MIN_DAYS_IN_ADVANCE + " days in advance.");
        }
    }

    /** Rooms of this type that are Available and not booked for any night in [from, to). */
    public List<Room> findAvailableRooms(RoomType type, LocalDate from, LocalDate to) {
        if (type == null || from == null || to == null) {
            throw new IllegalArgumentException("Room type and dates are required.");
        }
        if (!to.isAfter(from)) {
            throw new IllegalArgumentException("Check-out must be after check-in.");
        }
        List<Room> result = new ArrayList<>();
        for (Room room : roomService.getAllRooms()) {
            if (room.getRoomType() == type && room.isAvailable()
                    && isRoomFree(room.getRoomId(), from, to)) {
                result.add(room);
            }
        }
        return result;
    }

    /** Makes a reservation after checking all the booking rules. */
    public Reservation makeReservation(Guest guest, String roomId, LocalDate checkIn,
                                       LocalDate checkOut, int numberOfGuests, LocalDate today) {
        Room room = roomService.getRoom(roomId);
        validateBookingDates(checkIn, checkOut, today);

        if (!room.isAvailable()) {
            throw new IllegalArgumentException("Room " + room.getRoomId()
                    + " cannot be booked. Status: " + room.getStatus().getDisplayName());
        }

        // the Reservation constructor checks the guest and the number of guests
        String bookingId = String.format("B%03d", nextNumber);
        Reservation reservation =
                new Reservation(bookingId, guest, room, checkIn, checkOut, numberOfGuests);

        if (!isRoomFree(room.getRoomId(), checkIn, checkOut)) {
            throw new IllegalArgumentException(
                    "Room " + room.getRoomId() + " is already booked for these dates.");
        }

        reservations.put(reservation.getBookingId(), reservation);
        nextNumber++;   // only used when the booking succeeds
        return reservation;
    }

    /** Cancels a reservation unless it is already cancelled or within 24 hours of check-in. */
    public void cancelReservation(String bookingId, LocalDate today) {
        Reservation reservation = getReservation(bookingId);
        if (!reservation.isActive()) {
            throw new IllegalArgumentException(
                    "Reservation " + reservation.getBookingId() + " is already cancelled.");
        }
        if (!reservation.canBeCancelledOn(today)) {
            throw new IllegalArgumentException("Reservation " + reservation.getBookingId()
                    + " cannot be cancelled within 24 hours of check-in.");
        }
        reservation.cancel();
    }

    public Reservation getReservation(String bookingId) {
        String key = bookingId == null ? "" : bookingId.trim().toUpperCase();
        Reservation reservation = reservations.get(key);
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation " + key + " not found.");
        }
        return reservation;
    }

    /** Partial, case-insensitive match on the guest's name. */
    public List<Reservation> searchByGuestName(String name) {
        String text = name == null ? "" : name.trim().toLowerCase();
        List<Reservation> matches = new ArrayList<>();
        for (Reservation reservation : reservations.values()) {
            if (reservation.getGuest().getFullName().toLowerCase().contains(text)) {
                matches.add(reservation);
            }
        }
        return matches;
    }

    public List<Reservation> getReservationsByCheckIn(LocalDate date) {
        List<Reservation> matches = new ArrayList<>();
        for (Reservation reservation : reservations.values()) {
            if (reservation.getCheckIn().equals(date)) {
                matches.add(reservation);
            }
        }
        return matches;
    }

    public List<Reservation> getAllReservations() {
        return new ArrayList<>(reservations.values());
    }

    /** True if no active reservation of this room overlaps [from, to). */
    private boolean isRoomFree(String roomId, LocalDate from, LocalDate to) {
        for (Reservation reservation : reservations.values()) {
            if (reservation.getRoom().getRoomId().equals(roomId) && reservation.overlaps(from, to)) {
                return false;
            }
        }
        return true;
    }
} 