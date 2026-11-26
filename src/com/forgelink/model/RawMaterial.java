package com.forgelink.model;

import com.forgelink.contract.Reportable;
import com.forgelink.contract.Valuable;
import com.forgelink.exception.InsufficientQuantityException;

/**
 * Represents incoming raw material stock procured before manufacturing.
 * Syllabus: Unit 1A - Encapsulation, Interfaces; Unit 2A - Exception Throwing.
 */
public class RawMaterial implements Valuable, Reportable {
    private String materialId;
    private String materialName;
    private String category;
    private double initialQuantityKg;
    private double remainingQuantityKg;
    private double purchaseCostPerKg;
    private String supplierName;
    private String receivedDate;

    public RawMaterial(String materialId, String materialName, String category,
                       double initialQuantityKg, double purchaseCostPerKg,
                       String supplierName, String receivedDate) {
        this.materialId = materialId;
        this.materialName = materialName;
        this.category = category;
        this.initialQuantityKg = initialQuantityKg;
        this.remainingQuantityKg = initialQuantityKg;
        this.purchaseCostPerKg = purchaseCostPerKg;
        this.supplierName = supplierName;
        this.receivedDate = receivedDate;
    }

    public void consumeMaterial(double quantityToConsumeKg) throws InsufficientQuantityException {
        if (quantityToConsumeKg <= 0 || quantityToConsumeKg > remainingQuantityKg) {
            throw new InsufficientQuantityException(materialName + " (" + materialId + ")",
                    remainingQuantityKg, quantityToConsumeKg);
        }
        this.remainingQuantityKg -= quantityToConsumeKg;
    }

    public double getConsumedQuantityKg() {
        return initialQuantityKg - remainingQuantityKg;
    }

    @Override
    public double calculateEstimatedValue() {
        return remainingQuantityKg * purchaseCostPerKg;
    }

    @Override
    public String getValuationSummary() {
        return String.format("%s (%s): %.2f kg remaining worth Rs. %.2f",
                materialName, materialId, remainingQuantityKg, calculateEstimatedValue());
    }

    @Override
    public String toReportRow() {
        return String.format("%-8s | %-20s | %-12s | %9.1f | %9.1f | %9.1f | Rs.%7.2f",
                materialId,
                truncate(materialName, 20),
                truncate(category, 12),
                initialQuantityKg,
                getConsumedQuantityKg(),
                remainingQuantityKg,
                purchaseCostPerKg);
    }

    @Override
    public String toDetailedCard() {
        return String.format("RawMaterial[%s | %s | Cat: %s | Initial: %.1f kg | Remaining: %.1f kg | Cost: Rs. %.2f/kg | Supplier: %s]",
                materialId, materialName, category, initialQuantityKg, remainingQuantityKg, purchaseCostPerKg, supplierName);
    }

    private String truncate(String text, int maxLen) {
        return text.length() <= maxLen ? text : text.substring(0, maxLen - 3) + "...";
    }

    public String getMaterialId() {
        return materialId;
    }

    public String getMaterialName() {
        return materialName;
    }

    public String getCategory() {
        return category;
    }

    public double getInitialQuantityKg() {
        return initialQuantityKg;
    }

    public double getRemainingQuantityKg() {
        return remainingQuantityKg;
    }

    public double getPurchaseCostPerKg() {
        return purchaseCostPerKg;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public String getReceivedDate() {
        return receivedDate;
    }
}
