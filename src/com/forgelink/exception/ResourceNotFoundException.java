package com.forgelink.exception;

/**
 * Checked exception thrown when a requested asset, batch, scrap, buyer, seller, or enquiry is not found.
 * Syllabus: Unit 2A - Checked Custom Exceptions, Exception Propagation.
 */
public class ResourceNotFoundException extends ForgeLinkException {
    private String resourceId;

    public ResourceNotFoundException(String moduleName, String resourceId) {
        super("FL-NF-404", moduleName, "Record with ID '" + resourceId + "' was not found.");
        this.resourceId = resourceId;
    }

    public String getResourceId() {
        return resourceId;
    }
}
