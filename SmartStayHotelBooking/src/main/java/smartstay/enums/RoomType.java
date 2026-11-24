package smartstay.enums;

/**
 * Room categories with the package details from Table 1.
 */
public enum RoomType {

    //             name,           rate,  breakfast, extra guest, tax,  capacity
    STANDARD      ("Standard",      6000, false,     1000,        0.10, 2),
    DELUXE        ("Deluxe",        9000, true,      1500,        0.12, 3),
    SUITE         ("Suite",        14000, true,      2000,        0.15, 4),
    FAMILY_SUITE  ("Family Suite", 18000, true,      2500,        0.15, 5);

    private final String displayName;
    private final double dailyRate;
    private final boolean breakfastIncluded;
    private final double extraGuestCharge;
    private final double taxRate;          // 0.10 means 10%
    private final int capacity;            // assumed, the brief doesn't give it

    RoomType(String displayName, double dailyRate, boolean breakfastIncluded,
             double extraGuestCharge, double taxRate, int capacity) {
        this.displayName = displayName;
        this.dailyRate = dailyRate;
        this.breakfastIncluded = breakfastIncluded;
        this.extraGuestCharge = extraGuestCharge;
        this.taxRate = taxRate;
        this.capacity = capacity;
    }

    public String getDisplayName()       { return displayName; }
    public double getDailyRate()         { return dailyRate; }
    public boolean isBreakfastIncluded() { return breakfastIncluded; }
    public double getExtraGuestCharge()  { return extraGuestCharge; }
    public double getTaxRate()           { return taxRate; }
    public int getCapacity()             { return capacity; }
}