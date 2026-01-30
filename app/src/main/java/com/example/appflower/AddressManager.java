package com.example.appflower;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

/**
 * Centralized Address Management System
 * Manages all saved addresses across the app (Delivery Details and Settings)
 */
public class AddressManager {
    private static final String PREFS_NAME = "AddressPrefs";
    private static final String KEY_ADDRESSES = "saved_addresses";
    private static final String KEY_DEFAULT_ADDRESS_ID = "default_address_id";

    public static class Address {
        private String id;
        private String name;
        private String phone;
        private String houseNumber;
        private String street;
        private String city;
        private String pincode;
        private String label; // "Home", "Work", "Other"
        private boolean isDefault;

        public Address(String id, String name, String phone, String houseNumber, 
                      String street, String city, String pincode, String label, boolean isDefault) {
            this.id = id;
            this.name = name;
            this.phone = phone;
            this.houseNumber = houseNumber;
            this.street = street;
            this.city = city;
            this.pincode = pincode;
            this.label = label;
            this.isDefault = isDefault;
        }

        // Getters
        public String getId() { return id; }
        public String getName() { return name; }
        public String getPhone() { return phone; }
        public String getHouseNumber() { return houseNumber; }
        public String getStreet() { return street; }
        public String getCity() { return city; }
        public String getPincode() { return pincode; }
        public String getLabel() { return label; }
        public boolean isDefault() { return isDefault; }

        // Setters
        public void setDefault(boolean isDefault) { this.isDefault = isDefault; }
        public void setLabel(String label) { this.label = label; }

        // Get formatted full address
        public String getFullAddress() {
            return houseNumber + ", " + street + ", " + city + " - " + pincode;
        }

        // Get formatted address with name and phone
        public String getFullAddressWithContact() {
            return name + ", " + getFullAddress() + " (Phone: " + phone + ")";
        }

        // Convert to JSON
        public JSONObject toJSON() throws JSONException {
            JSONObject json = new JSONObject();
            json.put("id", id);
            json.put("name", name);
            json.put("phone", phone);
            json.put("houseNumber", houseNumber);
            json.put("street", street);
            json.put("city", city);
            json.put("pincode", pincode);
            json.put("label", label);
            json.put("isDefault", isDefault);
            return json;
        }

        // Create from JSON
        public static Address fromJSON(JSONObject json) throws JSONException {
            return new Address(
                json.getString("id"),
                json.getString("name"),
                json.getString("phone"),
                json.getString("houseNumber"),
                json.getString("street"),
                json.getString("city"),
                json.getString("pincode"),
                json.getString("label"),
                json.getBoolean("isDefault")
            );
        }
    }

    /**
     * Save a new address (or update existing if ID matches)
     */
    public static void saveAddress(Context context, Address address) {
        List<Address> addresses = getAllAddresses(context);
        
        // Check if we are updating an existing address
        boolean found = false;
        for (int i = 0; i < addresses.size(); i++) {
            if (addresses.get(i).getId().equals(address.getId())) {
                addresses.set(i, address);
                found = true;
                break;
            }
        }
        
        if (!found) {
            addresses.add(address);
        }
        
        // If this is the only address, make it default
        if (addresses.size() == 1) {
            addresses.get(0).setDefault(true);
        }
        
        // If this address is set as default, unset all others
        if (address.isDefault()) {
            for (Address addr : addresses) {
                if (!addr.getId().equals(address.getId())) {
                    addr.setDefault(false);
                }
            }
        }
        
        saveAllAddresses(context, addresses);
    }

    /**
     * Get all saved addresses
     */
    public static List<Address> getAllAddresses(Context context) {
        List<Address> addresses = new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String jsonString = prefs.getString(KEY_ADDRESSES, null);
        
        if (jsonString == null || jsonString.isEmpty() || jsonString.equals("[]")) {
            // First time use or empty: Pre-populate with default addresses if really empty
            if (jsonString == null) {
                addresses.add(new Address("default_home", "Jane Doe", "1234567890", "123", "Blossom Lane", "Floral City", "90210", "Home", true));
                addresses.add(new Address("default_work", "Jane Doe", "1234567890", "456", "Petal Place", "Gardenia Town", "90211", "Work", false));
                saveAllAddresses(context, addresses);
                return addresses;
            }
            return addresses; // Return empty list if it was explicitly cleared to []
        }

        try {
            JSONArray jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                addresses.add(Address.fromJSON(jsonArray.getJSONObject(i)));
            }
        } catch (JSONException e) {
            e.printStackTrace();
            // If parsing fails, try to return whatever we managed to parse
        }
        
        return addresses;
    }

    /**
     * Save all addresses
     */
    private static void saveAllAddresses(Context context, List<Address> addresses) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        JSONArray jsonArray = new JSONArray();
        
        for (Address address : addresses) {
            try {
                jsonArray.put(address.toJSON());
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        
        // Use commit() for synchronous write to ensure data is saved before activity finishes
        prefs.edit().putString(KEY_ADDRESSES, jsonArray.toString()).commit();
    }

    /**
     * Get default address
     */
    public static Address getDefaultAddress(Context context) {
        List<Address> addresses = getAllAddresses(context);
        for (Address address : addresses) {
            if (address.isDefault()) {
                return address;
            }
        }
        return addresses.isEmpty() ? null : addresses.get(0);
    }

    /**
     * Set an address as default
     */
    public static void setDefaultAddress(Context context, String addressId) {
        List<Address> addresses = getAllAddresses(context);
        for (Address address : addresses) {
            address.setDefault(address.getId().equals(addressId));
        }
        saveAllAddresses(context, addresses);
    }

    /**
     * Delete an address
     */
    public static void deleteAddress(Context context, String addressId) {
        List<Address> addresses = getAllAddresses(context);
        Address toRemove = null;
        boolean wasDefault = false;
        
        for (Address address : addresses) {
            if (address.getId().equals(addressId)) {
                toRemove = address;
                wasDefault = address.isDefault();
                break;
            }
        }
        
        if (toRemove != null) {
            addresses.remove(toRemove);
            
            // If we deleted the default address, make the first one default
            if (wasDefault && !addresses.isEmpty()) {
                addresses.get(0).setDefault(true);
            }
            
            saveAllAddresses(context, addresses);
        }
    }

    /**
     * Get address by ID
     */
    public static Address getAddressById(Context context, String addressId) {
        List<Address> addresses = getAllAddresses(context);
        for (Address address : addresses) {
            if (address.getId().equals(addressId)) {
                return address;
            }
        }
        return null;
    }

    /**
     * Generate a unique ID for new address
     */
    public static String generateAddressId() {
        return "addr_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
    }

    /**
     * Clear all addresses (for testing/logout)
     */
    public static void clearAllAddresses(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
    }
}

