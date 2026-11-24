package smartstay.model;

import java.util.regex.Pattern;

/**
 * A registered guest. All details are validated before they are stored.
 */
public class Guest {

    // NIC: 9 digits + V/X (old) or 12 digits (new). Passport: letter + 5 to 8 letters/digits.
    private static final Pattern ID_PATTERN =
            Pattern.compile("^(\\d{9}[VX]|\\d{12}|[A-Z][A-Z0-9]{5,8})$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z .'-]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?\\d{9,15}$");
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final String nicOrPassport;   // unique, never changes
    private String fullName;
    private String contactNumber;
    private String email;

    public Guest(String nicOrPassport, String fullName, String contactNumber, String email) {
        this.nicOrPassport = cleanId(nicOrPassport);
        this.fullName = cleanName(fullName);
        this.contactNumber = cleanContact(contactNumber);
        this.email = cleanEmail(email);
    }

    public String getNicOrPassport() { return nicOrPassport; }
    public String getFullName()      { return fullName; }
    public String getContactNumber() { return contactNumber; }
    public String getEmail()         { return email; }

    // No setter for nicOrPassport on purpose.

    public void setFullName(String fullName) {
        this.fullName = cleanName(fullName);
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = cleanContact(contactNumber);
    }

    public void setEmail(String email) {
        this.email = cleanEmail(email);
    }

    // ---------- validation helpers: return the cleaned value or throw ----------

    public static String cleanId(String value) {
        String id = value == null ? "" : value.trim().toUpperCase();
        if (!ID_PATTERN.matcher(id).matches()) {
            throw new IllegalArgumentException(
                    "Invalid NIC/Passport. Use a 9-digit NIC with V/X, a 12-digit NIC, or a passport number.");
        }
        return id;
    }

    public static String cleanName(String value) {
        String name = value == null ? "" : value.trim();
        if (!NAME_PATTERN.matcher(name).matches()) {
            throw new IllegalArgumentException("Invalid name. Use letters and spaces only.");
        }
        return name;
    }

    public static String cleanContact(String value) {
        // spaces and dashes are allowed when typing, "077 123-4567" becomes "0771234567"
        String phone = value == null ? "" : value.replaceAll("[\\s-]", "");
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new IllegalArgumentException("Invalid contact number. Use 9 to 15 digits.");
        }
        return phone;
    }

    public static String cleanEmail(String value) {
        String mail = value == null ? "" : value.trim();
        if (!EMAIL_PATTERN.matcher(mail).matches()) {
            throw new IllegalArgumentException("Invalid email address.");
        }
        return mail;
    }

    @Override
    public String toString() {
        return String.format("%-12s | %s | %s | %s",
                nicOrPassport, fullName, contactNumber, email);
    }
}