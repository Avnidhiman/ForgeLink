package com.forgelink.model;

import com.forgelink.contract.Matchable;
import com.forgelink.exception.InvalidStateTransitionException;

/**
 * Represents a finished industrial machine managed in inventory and marketplace.
 * Syllabus: Unit 1A - Inheritance (extends), Polymorphism (Method Overloading & Overriding), super().
 */
public class MachineryAsset extends IndustrialResource implements Matchable {
    public static final String STATUS_UNDER_PRODUCTION = "UNDER PRODUCTION";
    public static final String STATUS_QUALITY_INSPECTION = "QUALITY INSPECTION";
    public static final String STATUS_READY_FOR_SALE = "READY FOR SALE";
    public static final String STATUS_RESERVED = "RESERVED";
    public static final String STATUS_SOLD = "SOLD";
    public static final String STATUS_DISPATCHED = "DISPATCHED";

    private String modelNumber;
    private double capacityValue;
    private String capacityUnit;
    private double manufacturingCost;
    private double askingPrice;
    private String inspectionDate;
    private int daysUnsold;
    private String productionBatchId;

    public MachineryAsset(String resourceId, String name, String category, String modelNumber,
                          double capacityValue, String capacityUnit, double manufacturingCost,
                          double askingPrice, String createdDate, String inspectionDate,
                          int daysUnsold, String storageLocation, String productionBatchId, String sellerId) {
        super(resourceId, name, category, STATUS_READY_FOR_SALE, createdDate, storageLocation, sellerId);
        this.modelNumber = modelNumber;
        this.capacityValue = capacityValue;
        this.capacityUnit = capacityUnit;
        this.manufacturingCost = manufacturingCost;
        this.askingPrice = askingPrice;
        this.inspectionDate = inspectionDate;
        this.daysUnsold = daysUnsold;
        this.productionBatchId = productionBatchId;
    }

    public MachineryAsset(String resourceId, String name, String category, String modelNumber,
                          double capacityValue, String capacityUnit, double manufacturingCost,
                          double askingPrice, String createdDate, String inspectionDate,
                          int daysUnsold, String storageLocation, String productionBatchId,
                          String sellerId, String initialStatus) {
        this(resourceId, name, category, modelNumber, capacityValue, capacityUnit,
                manufacturingCost, askingPrice, createdDate, inspectionDate,
                daysUnsold, storageLocation, productionBatchId, sellerId);
        super.updateStatus(initialStatus);
    }

    @Override
    public double calculateEstimatedValue() {
        // Apply mild ageing depreciation if unsold beyond 90 days
        if (daysUnsold > 180) {
            return askingPrice * 0.88;
        } else if (daysUnsold > 90) {
            return askingPrice * 0.94;
        }
        return askingPrice;
    }

    // Method Overloading #1: percentage discount
    public void applyDiscount(double discountPercent) {
        if (discountPercent > 0 && discountPercent < 80) {
            this.askingPrice = this.askingPrice * (1.0 - (discountPercent / 100.0));
        }
    }

    // Method Overloading #2: flat amount discount with reason note
    public String applyDiscount(double flatReduction, String reason) {
        if (flatReduction > 0 && flatReduction < this.askingPrice) {
            this.askingPrice = this.askingPrice - flatReduction;
        }
        return String.format("Price reduced by Rs. %.2f (%s). New Asking Price: Rs. %.2f",
                flatReduction, reason, this.askingPrice);
    }

    @Override
    public void updateStatus(String newStatus) {
        String normalized = newStatus.trim().toUpperCase();
        if (STATUS_SOLD.equals(getStatus()) && STATUS_READY_FOR_SALE.equals(normalized)) {
            throw new InvalidStateTransitionException(getStatus(), normalized);
        }
        super.updateStatus(normalized);
    }

    @Override
    public boolean isAvailableForSale() {
        return STATUS_READY_FOR_SALE.equals(getStatus()) || STATUS_RESERVED.equals(getStatus());
    }

    @Override
    public int calculateMatchScore(String targetCategory, double targetCapacity, double maxBudget) {
        if (!isAvailableForSale()) {
            return 0;
        }
        int score = 0;
        String myCat = getCategory().toLowerCase();
        String target = targetCategory.trim().toLowerCase();

        if (myCat.equals(target)) {
            score += 45;
        } else if (myCat.contains(target) || target.contains(myCat)) {
            score += 30;
        }

        if (targetCapacity > 0) {
            double diffRatio = Math.abs(this.capacityValue - targetCapacity) / targetCapacity;
            if (diffRatio <= 0.10) {
                score += 35;
            } else if (diffRatio <= 0.25) {
                score += 25;
            } else if (diffRatio <= 0.40) {
                score += 12;
            }
        } else {
            score += 20;
        }

        if (maxBudget > 0) {
            if (this.askingPrice <= maxBudget) {
                score += 20;
            } else if (this.askingPrice <= maxBudget * 1.15) {
                score += 10;
            }
        }
        return score;
    }

    @Override
    public String getListingSummary() {
        return String.format("[%s] %s (%s) | Cap: %.1f %s | Price: Rs. %.2f | Age: %dd | %s",
                getResourceId(), getName(), modelNumber, capacityValue, capacityUnit,
                askingPrice, daysUnsold, getStatus());
    }

    @Override
    public String toReportRow() {
        return String.format("%-8s | %-22s | %-14s | %7.1f %-5s | %4dd | Rs.%10.2f | %-18s",
                getResourceId(),
                truncate(getName(), 22),
                truncate(getCategory(), 14),
                capacityValue,
                truncate(capacityUnit, 5),
                daysUnsold,
                askingPrice,
                getStatus());
    }

    @Override
    public String toDetailedCard() {
        StringBuilder sb = new StringBuilder();
        sb.append("+----------------------------------------------------------+\n");
        sb.append(String.format("| MACHINE ASSET: %-41s |\n", getResourceId() + " - " + truncate(getName(), 30)));
        sb.append("+----------------------------------------------------------+\n");
        sb.append(String.format("| Category / Model : %-37s |\n", getCategory() + " / " + modelNumber));
        sb.append(String.format("| Capacity         : %-37s |\n", capacityValue + " " + capacityUnit));
        sb.append(String.format("| Mfg Cost         : Rs. %-33.2f |\n", manufacturingCost));
        sb.append(String.format("| Asking Price     : Rs. %-33.2f |\n", askingPrice));
        sb.append(String.format("| Estimated Value  : Rs. %-33.2f |\n", calculateEstimatedValue()));
        sb.append(String.format("| Mfg / Inspect    : %-37s |\n", getCreatedDate() + " / " + inspectionDate));
        sb.append(String.format("| Days Unsold      : %-37s |\n", daysUnsold + " days (" + getAgeBucket() + ")"));
        sb.append(String.format("| Batch / Seller   : %-37s |\n", productionBatchId + " / " + getSellerId()));
        sb.append(String.format("| Location         : %-37s |\n", getStorageLocation()));
        sb.append(String.format("| Status           : %-37s |\n", getStatus()));
        sb.append("+----------------------------------------------------------+");
        return sb.toString();
    }

    public String getAgeBucket() {
        if (daysUnsold <= 30) {
            return "0-30 Days (Fresh)";
        } else if (daysUnsold <= 90) {
            return "31-90 Days (Moderate)";
        } else {
            return "91+ Days (Ageing)";
        }
    }

    private String truncate(String text, int maxLen) {
        if (text == null) {
            return "";
        }
        return text.length() <= maxLen ? text : text.substring(0, maxLen - 3) + "...";
    }

    public String getModelNumber() {
        return modelNumber;
    }

    public double getCapacityValue() {
        return capacityValue;
    }

    public String getCapacityUnit() {
        return capacityUnit;
    }

    public double getManufacturingCost() {
        return manufacturingCost;
    }

    public double getAskingPrice() {
        return askingPrice;
    }

    public void setAskingPrice(double askingPrice) {
        this.askingPrice = askingPrice;
    }

    public String getInspectionDate() {
        return inspectionDate;
    }

    public int getDaysUnsold() {
        return daysUnsold;
    }

    public void setDaysUnsold(int daysUnsold) {
        this.daysUnsold = daysUnsold;
    }

    public String getProductionBatchId() {
        return productionBatchId;
    }
}
