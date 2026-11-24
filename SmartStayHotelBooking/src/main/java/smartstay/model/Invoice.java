package smartstay.model;

import smartstay.enums.RoomType;

/**
 * The bill for one reservation. All amounts are worked out once, in the
 * constructor, following the calculation order given in the brief.
 */
public class Invoice {

    private static final int DISCOUNT_MIN_NIGHTS = 5;
    private static final double DISCOUNT_RATE = 0.12;
    private static final int WIDTH = 65;

    private final Reservation reservation;
    private final int nights;
    private final double baseRoomCharge;
    private final int extraGuests;
    private final double extraGuestCharge;
    private final double discount;
    private final double taxRate;
    private final double tax;
    private final double totalBeforeAdvance;
    private final double advanceDeducted;
    private final double finalPayable;
    private final double refundDue;

    public Invoice(Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation is required.");
        }
        if (!reservation.isActive()) {
            throw new IllegalArgumentException("Cannot create an invoice for a cancelled reservation.");
        }

        Room room = reservation.getRoom();
        RoomType type = room.getRoomType();
        this.reservation = reservation;
        this.nights = reservation.getNights();

        // 1. base room charge = daily rate x nights
        this.baseRoomCharge = room.getDailyRate() * nights;

        // 2. extra guest charge, only for guests above the room capacity
        this.extraGuests = Math.max(0, reservation.getNumberOfGuests() - type.getCapacity());
        this.extraGuestCharge = extraGuests * type.getExtraGuestCharge() * nights;

        // 3. 12% discount on the base room charge for 5 or more nights
        this.discount = nights >= DISCOUNT_MIN_NIGHTS ? round2(baseRoomCharge * DISCOUNT_RATE) : 0;

        // 4. tax on what is left after the discount
        double taxableAmount = baseRoomCharge + extraGuestCharge - discount;
        this.taxRate = type.getTaxRate();
        this.tax = round2(taxableAmount * taxRate);
        this.totalBeforeAdvance = round2(taxableAmount + tax);

        // 5. take off the advance already paid; if it was more than the bill, the guest gets a refund
        this.advanceDeducted = Reservation.ADVANCE_AMOUNT;
        this.finalPayable = round2(Math.max(0, totalBeforeAdvance - advanceDeducted));
        this.refundDue = round2(Math.max(0, advanceDeducted - totalBeforeAdvance));
    }

    // keeps amounts to 2 decimals so tiny double errors never show up
    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public Reservation getReservation()   { return reservation; }
    public int getNights()                { return nights; }
    public double getBaseRoomCharge()     { return baseRoomCharge; }
    public int getExtraGuests()           { return extraGuests; }
    public double getExtraGuestCharge()   { return extraGuestCharge; }
    public double getDiscount()           { return discount; }
    public double getTax()                { return tax; }
    public double getTotalBeforeAdvance() { return totalBeforeAdvance; }
    public double getAdvanceDeducted()    { return advanceDeducted; }
    public double getFinalPayable()       { return finalPayable; }
    public double getRefundDue()          { return refundDue; }

    private static String info(String label, String value) {
        return String.format("  %-14s: %s%n", label, value);
    }

    private static String row(String label, double amount) {
        return String.format("  %-46s LKR %,12.2f%n", label, amount);
    }

    /** The full invoice, ready to print on the console. */
    @Override
    public String toString() {
        Guest guest = reservation.getGuest();
        Room room = reservation.getRoom();
        RoomType type = room.getRoomType();
        String nl = System.lineSeparator();

        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(WIDTH)).append(nl);
        sb.append("                    SMARTSTAY HOTEL - INVOICE").append(nl);
        sb.append("=".repeat(WIDTH)).append(nl);
        sb.append(info("Booking ID", reservation.getBookingId()));

        sb.append(nl).append("  GUEST DETAILS").append(nl);
        sb.append(info("Name", guest.getFullName()));
        sb.append(info("NIC/Passport", guest.getNicOrPassport()));
        sb.append(info("Contact", guest.getContactNumber()));
        sb.append(info("Email", guest.getEmail()));

        sb.append(nl).append("  ROOM DETAILS").append(nl);
        sb.append(info("Room ID", room.getRoomId()));
        sb.append(info("Room type", type.getDisplayName()));
        sb.append(info("Bed type", room.getBedType().getDisplayName()));
        sb.append(info("Daily rate", String.format("LKR %,.2f", room.getDailyRate())));
        sb.append(info("Breakfast", type.isBreakfastIncluded() ? "Complimentary" : "Not included"));

        sb.append(nl).append("  STAY DETAILS").append(nl);
        sb.append(info("Check-in", reservation.getCheckIn().toString()));
        sb.append(info("Check-out", reservation.getCheckOut().toString()));
        sb.append(info("Nights", String.valueOf(nights)));
        sb.append(info("Guests", String.valueOf(reservation.getNumberOfGuests())));

        sb.append("-".repeat(WIDTH)).append(nl);
        sb.append(row(String.format("Base room charge (%,.2f x %d nights)",
                room.getDailyRate(), nights), baseRoomCharge));
        sb.append(row(String.format("Extra guest charge (%d x %,.2f x %d nights)",
                extraGuests, type.getExtraGuestCharge(), nights), extraGuestCharge));
        sb.append(row(discount > 0 ? "Less: discount (12% for 5+ nights)"
                                   : "Less: discount (not applicable)", discount));
        sb.append(row(String.format("Add: tax (%.0f%%)", taxRate * 100), tax));
        sb.append("-".repeat(WIDTH)).append(nl);
        sb.append(row("Total before advance", totalBeforeAdvance));
        sb.append(row("Less: booking advance", advanceDeducted));
        sb.append("=".repeat(WIDTH)).append(nl);
        sb.append(row("FINAL PAYABLE AMOUNT", finalPayable));
        if (refundDue > 0) {
            sb.append(row("Refund due to guest", refundDue));
        }
        sb.append("=".repeat(WIDTH)).append(nl);
        return sb.toString();
    }
}