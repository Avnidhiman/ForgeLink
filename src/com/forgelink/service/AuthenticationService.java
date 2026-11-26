package com.forgelink.service;

import com.forgelink.exception.DuplicateRecordException;
import com.forgelink.exception.InvalidInputException;
import com.forgelink.model.Buyer;
import com.forgelink.model.Seller;
import com.forgelink.model.User;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Handles all authentication operations: registration, login, credential verification,
 * input validation, and logout.  Authentication logic is kept separate from the UI.
 *
 * Syllabus: Unit 1A - Encapsulation, Static methods (hashPassword);
 *           Unit 1B - String manipulation, StringBuilder (hex encoding), Wrapper classes;
 *           Unit 2A - Checked exceptions (InvalidInputException), Unchecked (DuplicateRecordException),
 *                     throw / throws, input validation.
 *
 * Password security: SHA-256 via java.security.MessageDigest.
 * Passwords are NEVER stored in plain text anywhere in the system.
 */
public class AuthenticationService {

    private UserRepository userRepo;
    private User           currentUser;   // null = no active session

    public AuthenticationService(UserRepository userRepo) {
        this.userRepo    = userRepo;
        this.currentUser = null;
    }

    // ── Registration ──────────────────────────────────────────────────────

    /**
     * Validate all fields, check for duplicates, hash the password, create the
     * appropriate User / Buyer / Seller object, and persist it via UserRepository.
     *
     * @param accountTypeChoice  1=Buyer, 2=Seller, 3=Buyer & Seller
     * @param city               city (used for Buyer/Seller)
     * @param extra              preferred category (Buyer) or phone (Seller)
     */
    public User register(String fullName, String companyName, String email,
                         String username, String password,
                         int accountTypeChoice, String city, String extra)
            throws InvalidInputException, DuplicateRecordException {

        // ── Field validation ──────────────────────────────────────────────
        validateNonBlank(fullName,    "Full Name");
        validateNonBlank(companyName, "Company Name");
        validateEmail(email);
        validateUsername(username);
        validatePassword(password);

        // ── Duplicate checks (before hashing to avoid unnecessary work) ───
        if (userRepo.existsByUsername(username)) {
            throw new DuplicateRecordException("Username", username.trim());
        }
        if (userRepo.existsByEmail(email)) {
            throw new DuplicateRecordException("Email", email.trim());
        }

        // ── Build and persist user ────────────────────────────────────────
        String hash   = hashPassword(password);
        String userId = userRepo.nextUserId();
        String safeCity  = (city  == null) ? "" : city.trim();
        String safeExtra = (extra == null) ? "" : extra.trim();

        User user;
        if (accountTypeChoice == 1) {
            user = new Buyer(userId, fullName, companyName, email, username, hash,
                             safeCity, safeExtra);
        } else if (accountTypeChoice == 2) {
            user = new Seller(userId, fullName, companyName, email, username, hash,
                              safeCity, safeExtra);
        } else {
            user = new User(userId, fullName, companyName, email, username, hash,
                            User.AccountType.BUYER_AND_SELLER);
        }

        userRepo.saveUser(user);  // persists immediately to users.dat
        return user;
    }

    // ── Login ─────────────────────────────────────────────────────────────

    /**
     * Find user by username, verify SHA-256 password hash, and start session.
     *
     * @throws InvalidInputException if credentials are blank or incorrect.
     */
    public User login(String username, String password) throws InvalidInputException {
        if (username == null || username.trim().isEmpty()) {
            throw new InvalidInputException("Username", "Username cannot be blank.");
        }
        if (password == null || password.isEmpty()) {
            throw new InvalidInputException("Password", "Password cannot be blank.");
        }

        User user = userRepo.findByUsername(username.trim());
        if (user == null) {
            throw new InvalidInputException("Credentials",
                    "No account found for username '" + username.trim() + "'.");
        }

        if (!hashPassword(password).equals(user.getPasswordHash())) {
            throw new InvalidInputException("Credentials",
                    "Incorrect password. Please try again.");
        }

        this.currentUser = user;
        return user;
    }

    // ── Session Management ────────────────────────────────────────────────

    public void logout() {
        this.currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public int getRegisteredUserCount() {
        return userRepo.getAllUsers().size();
    }

    // ── Validation helpers ────────────────────────────────────────────────

    private void validateNonBlank(String value, String fieldName)
            throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName, fieldName + " cannot be blank.");
        }
    }

    /**
     * Basic structural email check: requires at least one '@', a domain segment,
     * and a '.' after '@'.
     */
    private void validateEmail(String email) throws InvalidInputException {
        if (email == null || email.trim().isEmpty()) {
            throw new InvalidInputException("Email", "Email cannot be blank.");
        }
        String e = email.trim();
        int atIdx = e.indexOf('@');
        if (atIdx <= 0 || atIdx >= e.length() - 1) {
            throw new InvalidInputException("Email",
                    "Invalid email format. Example: user@domain.com");
        }
        int dotIdx = e.indexOf('.', atIdx + 1);
        if (dotIdx <= atIdx + 1 || dotIdx >= e.length() - 1) {
            throw new InvalidInputException("Email",
                    "Invalid email format. Example: user@domain.com");
        }
    }

    /**
     * Username: 4-20 characters, letters/digits/underscore only.
     * Uses Character wrapper class (Unit 1B) for character-level checks.
     */
    private void validateUsername(String username) throws InvalidInputException {
        if (username == null || username.trim().isEmpty()) {
            throw new InvalidInputException("Username", "Username cannot be blank.");
        }
        String u = username.trim();
        if (u.length() < 4 || u.length() > 20) {
            throw new InvalidInputException("Username",
                    "Username must be 4-20 characters long.");
        }
        for (int i = 0; i < u.length(); i++) {
            char ch = u.charAt(i);
            if (!Character.isLetterOrDigit(ch) && ch != '_') {
                throw new InvalidInputException("Username",
                        "Username may only contain letters, digits, and underscores (_).");
            }
        }
    }

    private void validatePassword(String password) throws InvalidInputException {
        if (password == null || password.length() < 6) {
            throw new InvalidInputException("Password",
                    "Password must be at least 6 characters long.");
        }
    }

    // ── Password Hashing ──────────────────────────────────────────────────

    /**
     * SHA-256 hash using java.security.MessageDigest.
     * Returns a 64-character lowercase hexadecimal string.
     * Demonstrates: Unit 1B String / StringBuilder manipulation (hex encoding).
     * Passwords are NEVER stored in plain text.
     */
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes());
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < bytes.length; i++) {
                String h = Integer.toHexString(0xff & bytes[i]);
                if (h.length() == 1) {
                    hex.append('0');   // zero-pad single hex digit
                }
                hex.append(h);
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed by Java spec; this branch is unreachable
            return String.valueOf(password.hashCode());
        }
    }
}
