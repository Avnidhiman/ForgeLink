package com.forgelink.model;

import java.io.Serializable;

/**
 * Base class for all authenticated ForgeLink system users.
 * Stores identity, credentials (hashed), and account role.
 * Syllabus: Unit 1A - Encapsulation, Constructors, Inheritance (extended by Buyer/Seller);
 *           Unit 2A - Serializable for file persistence (UserRepository).
 */
public class User implements Serializable {

    private static final long serialVersionUID = 1001L;

    /**
     * Account role controls which Dashboard options are displayed.
     */
    public enum AccountType {
        BUYER, SELLER, BUYER_AND_SELLER
    }

    private String userId;
    private String fullName;
    private String companyName;
    private String email;
    private String username;
    private String passwordHash;   // SHA-256 hex — never stored in plain text
    private AccountType accountType;

    /**
     * Full constructor used by AuthenticationService during registration.
     */
    public User(String userId, String fullName, String companyName,
                String email, String username, String passwordHash,
                AccountType accountType) {
        this.userId      = userId;
        this.fullName    = fullName.trim();
        this.companyName = companyName.trim();
        this.email       = email.trim().toLowerCase();
        this.username    = username.trim().toLowerCase();
        this.passwordHash = passwordHash;
        this.accountType = accountType;
    }

    // ── Getters ───────────────────────────────────────────────────────────
    public String getUserId()       { return userId; }
    public String getFullName()     { return fullName; }
    public String getCompanyName()  { return companyName; }
    public String getEmail()        { return email; }
    public String getUsername()     { return username; }
    public String getPasswordHash() { return passwordHash; }
    public AccountType getAccountType() { return accountType; }

    /** Human-readable role label used in dashboard headers. */
    public String getRoleLabel() {
        switch (accountType) {
            case BUYER:            return "Buyer";
            case SELLER:           return "Seller";
            case BUYER_AND_SELLER: return "Buyer & Seller";
            default:               return "User";
        }
    }

    /** One-line profile summary shown after login / registration. */
    public String getProfileSummary() {
        return String.format("User[%s | @%s | %s | %s | Role: %s]",
                userId, username, fullName, companyName, getRoleLabel());
    }

    @Override
    public String toString() {
        return getProfileSummary();
    }
}
