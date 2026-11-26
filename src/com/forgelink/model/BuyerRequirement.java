package com.forgelink.model;

import com.forgelink.contract.Reportable;

/**
 * Represents a buyer's specific procurement requirement for machinery or scrap material.
 * Syllabus: Unit 1A - Classes, Constructors, Encapsulation.
 */
public class BuyerRequirement implements Reportable {
    public static final String TYPE_MACHINE = "MACHINE";
    public static final String TYPE_SCRAP = "SCRAP";

    private String requirementId;
    private String buyerId;
    private String requirementType;
    private String targetCategory;
    private double requiredCapacityOrQty;
    private double maxBudget;
    private String urgencyLevel;
    private String status;

    public BuyerRequirement(String requirementId, String buyerId, String requirementType,
                            String targetCategory, double requiredCapacityOrQty,
                            double maxBudget, String urgencyLevel) {
        this.requirementId = requirementId;
        this.buyerId = buyerId;
        this.requirementType = requirementType.trim().toUpperCase();
        this.targetCategory = targetCategory.trim();
        this.requiredCapacityOrQty = requiredCapacityOrQty;
        this.maxBudget = maxBudget;
        this.urgencyLevel = urgencyLevel.trim().toUpperCase();
        this.status = "OPEN";
    }

    @Override
    public String toReportRow() {
        String unit = TYPE_MACHINE.equals(requirementType) ? "cap" : "kg";
        return String.format("%-8s | %-8s | %-8s | %-18s | %8.1f %-3s | Rs.%10.2f | %-8s",
                requirementId, buyerId, requirementType,
                targetCategory.length() > 18 ? targetCategory.substring(0, 15) + "..." : targetCategory,
                requiredCapacityOrQty, unit, maxBudget, status);
    }

    @Override
    public String toDetailedCard() {
        return String.format("Requirement %s (Buyer %s): %s - %s | Target: %.1f | Max Budget: Rs. %.2f | Urgency: %s | %s",
                requirementId, buyerId, requirementType, targetCategory,
                requiredCapacityOrQty, maxBudget, urgencyLevel, status);
    }

    public String getRequirementId() {
        return requirementId;
    }

    public String getBuyerId() {
        return buyerId;
    }

    public String getRequirementType() {
        return requirementType;
    }

    public String getTargetCategory() {
        return targetCategory;
    }

    public double getRequiredCapacityOrQty() {
        return requiredCapacityOrQty;
    }

    public double getMaxBudget() {
        return maxBudget;
    }

    public String getUrgencyLevel() {
        return urgencyLevel;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
