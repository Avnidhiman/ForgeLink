package com.forgelink.model;

/**
 * Represents a registered Seller user — extends User with seller-specific attributes.
 * A Seller can manage machinery, materials, scrap listings, enquiries, and sales.
 * Syllabus: Unit 1A - Inheritance (extends User), Encapsulation, super() constructor chaining.
 */
public class Seller extends User {

    private static final long serialVersionUID = 1003L;

    private String city;
    private String contactPhone;

    /**
     * Constructor used by AuthenticationService when accountTypeChoice == 2.
     * Calls super() to initialise all User fields, then adds seller-specific fields.
     */
    public Seller(String userId, String fullName, String companyName,
                  String email, String username, String passwordHash,
                  String city, String contactPhone) {
        super(userId, fullName, companyName, email, username, passwordHash,
              AccountType.SELLER);
        this.city         = city == null ? "" : city.trim();
        this.contactPhone = contactPhone == null ? "" : contactPhone.trim();
    }

    // ── Seller-specific getters ───────────────────────────────────────────
    public String getCity()         { return city; }
    public String getContactPhone() { return contactPhone; }

    /**
     * Override to include seller-specific fields in the profile summary.
     * Demonstrates method overriding (polymorphism).
     */
    @Override
    public String getProfileSummary() {
        return String.format(
                "Seller[%s | @%s | %s | City: %s | Phone: %s]",
                getUserId(), getUsername(), getCompanyName(),
                city.isEmpty() ? "N/A" : city,
                contactPhone.isEmpty() ? "N/A" : contactPhone);
    }
}
