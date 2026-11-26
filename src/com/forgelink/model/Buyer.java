package com.forgelink.model;

/**
 * Represents a registered Buyer user — extends User with buyer-specific attributes.
 * A Buyer can browse the marketplace, send enquiries, and view transactions.
 * Syllabus: Unit 1A - Inheritance (extends User), Encapsulation, super() constructor chaining.
 */
public class Buyer extends User {

    private static final long serialVersionUID = 1002L;

    private String city;
    private String preferredCategory;   // e.g. "CNC LATHE" or "IRON SCRAP"

    /**
     * Constructor used by AuthenticationService when accountTypeChoice == 1.
     * Calls super() to initialise all User fields, then adds buyer-specific fields.
     */
    public Buyer(String userId, String fullName, String companyName,
                 String email, String username, String passwordHash,
                 String city, String preferredCategory) {
        super(userId, fullName, companyName, email, username, passwordHash,
              AccountType.BUYER);
        this.city              = city == null ? "" : city.trim();
        this.preferredCategory = preferredCategory == null ? "" : preferredCategory.trim().toUpperCase();
    }

    // ── Buyer-specific getters ────────────────────────────────────────────
    public String getCity()              { return city; }
    public String getPreferredCategory() { return preferredCategory; }

    /**
     * Override to include buyer-specific fields in the profile summary.
     * Demonstrates method overriding (polymorphism).
     */
    @Override
    public String getProfileSummary() {
        return String.format(
                "Buyer[%s | @%s | %s | City: %s | Pref Category: %s]",
                getUserId(), getUsername(), getCompanyName(),
                city.isEmpty() ? "N/A" : city,
                preferredCategory.isEmpty() ? "Any" : preferredCategory);
    }
}
