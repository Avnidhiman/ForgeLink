package com.forgelink.exception;

/**
 * Checked exception thrown when stock or weight is insufficient for consumption or sale.
 * Syllabus: Unit 2A - Checked Custom Exceptions, Business Rule Enforcement.
 */
public class InsufficientQuantityException extends ForgeLinkException {
    private double availableQuantity;
    private double requestedQuantity;

    public InsufficientQuantityException(String itemName, double availableQuantity, double requestedQuantity) {
        super("FL-QTY-01", "INVENTORY",
                "Insufficient quantity for '" + itemName + "'. Available: "
                        + String.format("%.2f", availableQuantity)
                        + ", Requested: " + String.format("%.2f", requestedQuantity));
        this.availableQuantity = availableQuantity;
        this.requestedQuantity = requestedQuantity;
    }

    public double getAvailableQuantity() {
        return availableQuantity;
    }

    public double getRequestedQuantity() {
        return requestedQuantity;
    }
}
