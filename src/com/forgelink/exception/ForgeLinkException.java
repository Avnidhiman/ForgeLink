package com.forgelink.exception;

/**
 * Base checked exception for all recoverable business and validation errors in ForgeLink.
 * Syllabus: Unit 2A - Checked Exceptions, Custom Exceptions, Constructors, super keyword.
 */
public class ForgeLinkException extends Exception {
    private String errorCode;
    private String moduleName;

    public ForgeLinkException(String message) {
        super(message);
        this.errorCode = "FL-ERR";
        this.moduleName = "CORE";
    }

    public ForgeLinkException(String errorCode, String moduleName, String message) {
        super(message);
        this.errorCode = errorCode;
        this.moduleName = moduleName;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getModuleName() {
        return moduleName;
    }

    public String getFormattedError() {
        return "[" + errorCode + " | " + moduleName + "] " + getMessage();
    }
}
