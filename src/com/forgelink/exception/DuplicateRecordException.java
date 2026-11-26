package com.forgelink.exception;

/**
 * Unchecked exception thrown when registering a duplicate ID or duplicate key in ForgeLink.
 * Syllabus: Unit 2A - Unchecked Exceptions (extends RuntimeException).
 */
public class DuplicateRecordException extends RuntimeException {
    private String duplicateId;

    public DuplicateRecordException(String entityType, String duplicateId) {
        super("Duplicate " + entityType + " detected for ID: " + duplicateId);
        this.duplicateId = duplicateId;
    }

    public String getDuplicateId() {
        return duplicateId;
    }
}
