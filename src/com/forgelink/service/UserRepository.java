package com.forgelink.service;

import com.forgelink.exception.DuplicateRecordException;
import com.forgelink.model.User;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Persistent user store — reads/writes user accounts to users.dat via Java Serialization.
 * Provides O(1) username/email lookup via HashMaps rebuilt from the serialized ArrayList on startup.
 *
 * Syllabus: Unit 2A - File Handling (FileInputStream, FileOutputStream, ObjectInputStream,
 *           ObjectOutputStream, Serialization/Deserialization);
 *           Unit 2B - HashMap (O(1) lookup), ArrayList (ordered user list).
 *
 * Data file: users.dat  (created in the application working directory, i.e. Forge-Link/)
 * Data persists across restarts — registered accounts survive application shutdown.
 */
public class UserRepository {

    private static final String DATA_FILE = "users.dat";

    // ── In-memory indexes (rebuilt from file on startup) ─────────────────
    private HashMap<String, User> byUsername;   // key = lowercase username
    private HashMap<String, User> byEmail;      // key = lowercase email
    private ArrayList<User>       allUsers;
    private int                   userSequence; // monotonically increasing for ID generation

    // ─────────────────────────────────────────────────────────────────────
    public UserRepository() {
        this.byUsername   = new HashMap<String, User>();
        this.byEmail      = new HashMap<String, User>();
        this.allUsers     = new ArrayList<User>();
        this.userSequence = 1000;
        loadFromFile();
    }

    // ── Write ─────────────────────────────────────────────────────────────

    /**
     * Persist a newly registered user.
     * Throws DuplicateRecordException (unchecked) if username or email already exists.
     */
    public void saveUser(User user) {
        String uKey = user.getUsername().toLowerCase();
        String eKey = user.getEmail().toLowerCase();

        if (byUsername.containsKey(uKey)) {
            throw new DuplicateRecordException("Username", user.getUsername());
        }
        if (byEmail.containsKey(eKey)) {
            throw new DuplicateRecordException("Email", user.getEmail());
        }

        byUsername.put(uKey, user);
        byEmail.put(eKey, user);
        allUsers.add(user);
        userSequence++;

        persistToFile();   // write-through on every new registration
    }

    // ── Read ──────────────────────────────────────────────────────────────

    public User findByUsername(String username) {
        if (username == null) { return null; }
        return byUsername.get(username.trim().toLowerCase());
    }

    public User findByEmail(String email) {
        if (email == null) { return null; }
        return byEmail.get(email.trim().toLowerCase());
    }

    public boolean existsByUsername(String username) {
        return username != null && byUsername.containsKey(username.trim().toLowerCase());
    }

    public boolean existsByEmail(String email) {
        return email != null && byEmail.containsKey(email.trim().toLowerCase());
    }

    public ArrayList<User> getAllUsers() {
        return allUsers;
    }

    /** Next available user ID string, e.g. "USR-1001". */
    public String nextUserId() {
        return "USR-" + (userSequence + 1);
    }

    // ── File I/O ──────────────────────────────────────────────────────────

    /**
     * Deserialize allUsers ArrayList from users.dat.
     * If the file does not exist or is corrupt, start with an empty store.
     * Demonstrates: Deserialization, ObjectInputStream, FileInputStream, try-finally resource cleanup.
     */
    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return;   // first run — no saved data yet
        }
        ObjectInputStream ois = null;
        try {
            ois = new ObjectInputStream(new FileInputStream(file));
            allUsers     = (ArrayList<User>) ois.readObject();
            userSequence = ois.readInt();

            // Rebuild in-memory lookup maps from deserialized list
            for (int i = 0; i < allUsers.size(); i++) {
                User u = allUsers.get(i);
                byUsername.put(u.getUsername().toLowerCase(), u);
                byEmail.put(u.getEmail().toLowerCase(), u);
            }
            System.out.println("  [Auth] Loaded " + allUsers.size()
                    + " registered user(s) from " + DATA_FILE + ".");
        } catch (Exception e) {
            System.out.println("  [Auth] Note: Could not load " + DATA_FILE
                    + " (" + e.getMessage() + "). Starting with empty user store.");
            allUsers     = new ArrayList<User>();
            userSequence = 1000;
        } finally {
            if (ois != null) {
                try { ois.close(); } catch (IOException ignored) {}
            }
        }
    }

    /**
     * Serialize allUsers ArrayList to users.dat.
     * Called after every successful registration.
     * Demonstrates: Serialization, ObjectOutputStream, FileOutputStream, try-finally.
     */
    private void persistToFile() {
        ObjectOutputStream oos = null;
        try {
            oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE));
            oos.writeObject(allUsers);
            oos.writeInt(userSequence);
        } catch (IOException e) {
            System.out.println("  [Auth] Warning: Could not save user data: " + e.getMessage());
        } finally {
            if (oos != null) {
                try { oos.close(); } catch (IOException ignored) {}
            }
        }
    }
}
