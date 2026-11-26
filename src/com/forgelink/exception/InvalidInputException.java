package com.forgelink.exception;

/**
 * Checked exception thrown when console or domain input fails validation rules.
 * Syllabus: Unit 2A - Checked Custom Exceptions, Input Validation, throw/throws.
 */
public class InvalidInputException extends ForgeLinkException {

    public InvalidInputException(String message) {
        super("FL-VAL-01", "VALIDATION", message);
    }

    public InvalidInputException(String fieldName, String reason) {
        super("FL-VAL-02", "VALIDATION", "Invalid '" + fieldName + "': " + reason);
    }
}
