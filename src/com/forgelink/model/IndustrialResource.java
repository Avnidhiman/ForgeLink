package com.forgelink.model;

import com.forgelink.contract.Reportable;
import com.forgelink.contract.StatusTrackable;
import com.forgelink.contract.Valuable;
import com.forgelink.exception.InvalidStateTransitionException;

/**
 * Abstract base class representing any industrial resource tracked in ForgeLink.
 * Syllabus: Unit 1A - Abstract Class, Encapsulation, Constructors, 'this', 'static', Inheritance.
 */
public abstract class IndustrialResource implements Valuable, Reportable, StatusTrackable {
    private static int totalResourcesCreated = 0;

    private String resourceId;
    private String name;
    private String category;
    private String status;
    private String createdDate;
    private String storageLocation;
    private String sellerId;

    static {
        totalResourcesCreated = 0;
    }

    public IndustrialResource(String resourceId, String name, String category) {
        this(resourceId, name, category, "READY", "2026-11-25", "Main Factory Yard", "SEL-001");
    }

    public IndustrialResource(String resourceId, String name, String category,
                              String status, String createdDate, String storageLocation, String sellerId) {
        this.resourceId = resourceId;
        this.name = name;
        this.category = category;
        this.status = status;
        this.createdDate = createdDate;
        this.storageLocation = storageLocation;
        this.sellerId = sellerId;
        totalResourcesCreated++;
    }

    public static int getTotalResourcesCreated() {
        return totalResourcesCreated;
    }

    @Override
    public abstract double calculateEstimatedValue();

    @Override
    public String getValuationSummary() {
        return String.format("%s (%s) -> Estimated Value: Rs. %.2f",
                name, resourceId, calculateEstimatedValue());
    }

    @Override
    public String getStatus() {
        return status;
    }

    @Override
    public void updateStatus(String newStatus) {
        if ("DISPATCHED".equalsIgnoreCase(this.status) && !"DISPATCHED".equalsIgnoreCase(newStatus)) {
            throw new InvalidStateTransitionException(this.status, newStatus);
        }
        this.status = newStatus.trim().toUpperCase();
    }

    public String getResourceId() {
        return resourceId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getCreatedDate() {
        return createdDate;
    }

    public String getStorageLocation() {
        return storageLocation;
    }

    public void setStorageLocation(String storageLocation) {
        this.storageLocation = storageLocation;
    }

    public String getSellerId() {
        return sellerId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }
}
