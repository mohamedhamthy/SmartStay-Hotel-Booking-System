package smartstay.service;

import smartstay.model.Guest;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Guest registration and search.
 * Guests are kept in a LinkedHashMap (NIC/Passport -> Guest), so the same
 * ID can't be registered twice and lookups by ID are fast.
 */
public class GuestService {

    private final Map<String, Guest> guests = new LinkedHashMap<>();

    public void registerGuest(Guest guest) {
        if (guest == null) {
            throw new IllegalArgumentException("Guest cannot be null.");
        }
        if (guests.containsKey(guest.getNicOrPassport())) {
            throw new IllegalArgumentException(
                    "Guest " + guest.getNicOrPassport() + " is already registered.");
        }
        guests.put(guest.getNicOrPassport(), guest);
    }

    /** True if a guest with this NIC/Passport is already registered. */
    public boolean isRegistered(String nicOrPassport) {
        String key = nicOrPassport == null ? "" : nicOrPassport.trim().toUpperCase();
        return guests.containsKey(key);
    }

    public Guest getGuest(String nicOrPassport) {
        String key = nicOrPassport == null ? "" : nicOrPassport.trim().toUpperCase();
        Guest guest = guests.get(key);
        if (guest == null) {
            throw new IllegalArgumentException("Guest " + key + " not found.");
        }
        return guest;
    }

    /** Partial, case-insensitive match: "per" finds "Nimal Perera". */
    public List<Guest> searchByName(String name) {
        List<Guest> matches = new ArrayList<>();
        String text = name == null ? "" : name.trim().toLowerCase();
        for (Guest guest : guests.values()) {
            if (guest.getFullName().toLowerCase().contains(text)) {
                matches.add(guest);
            }
        }
        return matches;
    }

    /** Returns a copy so other classes can't change our map. */
    public List<Guest> getAllGuests() {
        return new ArrayList<>(guests.values());
    }
}