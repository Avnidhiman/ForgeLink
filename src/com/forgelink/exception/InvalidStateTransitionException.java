package com.forgelink.exception;

/**
 * Unchecked exception thrown when an illegal lifecycle status transition is attempted.
 * Syllabus: Unit 2A - Unchecked Custom Exceptions (extends RuntimeException).
 */
public class InvalidStateTransitionException extends RuntimeException {
    private String currentState;
    private String attemptedState;

    public InvalidStateTransitionException(String currentState, String attemptedState) {
        super("Cannot transition status from '" + currentState + "' to '" + attemptedState + "'.");
        this.currentState = currentState;
        this.attemptedState = attemptedState;
    }

    public String getCurrentState() {
        return currentState;
    }

    public String getAttemptedState() {
        return attemptedState;
    }
}
