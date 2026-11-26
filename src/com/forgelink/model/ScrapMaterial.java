package com.forgelink.model;

import com.forgelink.contract.Matchable;
import com.forgelink.exception.InsufficientQuantityException;

/**
 * Represents industrial scrap or reusable leftover material generated from production.
 * Syllabus: Unit 1A - Inheritance, Polymorphism, Method Overriding; Unit 2A - throws Checked Exception.
 */
public class ScrapMaterial extends IndustrialResource implements Matchable {
    public static final String MODE_REUSE = "REUSE";
    public static final String MODE_RESALE = "RESALE";
    public static final String MODE_DISPOSAL = "DISPOSAL";

    public static final String STATUS_AVAILABLE = "AVAILABLE";
    public static final String STATUS_SOLD = "SOLD";
    public static final String STATUS_REUSED = "REUSED";
    public static final String STATUS_DISPOSED = "DISPOSED";

    private double weightKg;
    private double reusableWeightKg;
    private double ratePerKg;
    private String sourceBatchId;
    private String disposalMode;
    private boolean reusable;

    public ScrapMaterial(String resourceId, String name, String materialCategory,
                         double weightKg, double reusableWeightKg, double ratePerKg,
                         String createdDate, String sourceBatchId, String disposalMode,
                         String storageLocation, String sellerId) {
        super(resourceId, name, materialCategory, STATUS_AVAILABLE, createdDate, storageLocation, sellerId);
        this.weightKg = weightKg;
        this.reusableWeightKg = reusableWeightKg;
        this.ratePerKg = ratePerKg;
        this.sourceBatchId = sourceBatchId;
        this.disposalMode = disposalMode.trim().toUpperCase();
        this.reusable = reusableWeightKg > 0;
    }

    @Override
    public double calculateEstimatedValue() {
        double standardScrapWeight = weightKg - reusableWeightKg;
        if (standardScrapWeight < 0) {
            standardScrapWeight = 0;
        }
        // Reusable remnants carry a 25% higher internal recovery premium over base scrap rate
        double standardValue = standardScrapWeight * ratePerKg;
        double reusableValue = reusableWeightKg * ratePerKg * 1.25;
        return standardValue + reusableValue;
    }

    public double calculateValueAtRate(double marketRatePerKg) {
        return this.weightKg * marketRatePerKg;
    }

    public void reduceWeightOnSaleOrReuse(double requestedKg, String newMode) throws InsufficientQuantityException {
        if (requestedKg <= 0 || requestedKg > this.weightKg) {
            throw new InsufficientQuantityException(getName() + " (" + getResourceId() + ")", this.weightKg, requestedKg);
        }
        this.weightKg = this.weightKg - requestedKg;
        if (this.reusableWeightKg > this.weightKg) {
            this.reusableWeightKg = this.weightKg;
        }
        if (this.weightKg == 0.0) {
            if (MODE_REUSE.equalsIgnoreCase(newMode)) {
                updateStatus(STATUS_REUSED);
            } else if (MODE_DISPOSAL.equalsIgnoreCase(newMode)) {
                updateStatus(STATUS_DISPOSED);
            } else {
                updateStatus(STATUS_SOLD);
            }
        }
    }

    @Override
    public boolean isAvailableForSale() {
        return STATUS_AVAILABLE.equals(getStatus()) && weightKg > 0;
    }

    @Override
    public int calculateMatchScore(String targetCategory, double targetQuantityKg, double maxBudget) {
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

        if (targetQuantityKg > 0) {
            if (this.weightKg >= targetQuantityKg) {
                score += 35;
            } else if (this.weightKg >= targetQuantityKg * 0.65) {
                score += 20;
            }
        } else {
            score += 20;
        }

        double estCostForTarget = (targetQuantityKg > 0 ? Math.min(targetQuantityKg, this.weightKg) : this.weightKg) * ratePerKg;
        if (maxBudget > 0) {
            if (estCostForTarget <= maxBudget) {
                score += 20;
            } else if (estCostForTarget <= maxBudget * 1.15) {
                score += 10;
            }
        }
        return score;
    }

    @Override
    public String getListingSummary() {
        return String.format("[%s] %s (%s) | Wt: %.1f kg | Rate: Rs. %.2f/kg | Mode: %s",
                getResourceId(), getName(), getCategory(), weightKg, ratePerKg, disposalMode);
    }

    @Override
    public String toReportRow() {
        return String.format("%-8s | %-20s | %-12s | %8.1f kg | %7.1f kg | Rs.%6.2f | Rs.%10.2f | %-10s",
                getResourceId(),
                truncate(getName(), 20),
                truncate(getCategory(), 12),
                weightKg,
                reusableWeightKg,
                ratePerKg,
                calculateEstimatedValue(),
                getStatus());
    }

    @Override
    public String toDetailedCard() {
        StringBuilder sb = new StringBuilder();
        sb.append("+----------------------------------------------------------+\n");
        sb.append(String.format("| SCRAP LOT: %-45s |\n", getResourceId() + " - " + truncate(getName(), 34)));
        sb.append("+----------------------------------------------------------+\n");
        sb.append(String.format("| Material Category: %-37s |\n", getCategory()));
        sb.append(String.format("| Total Weight     : %-37s |\n", String.format("%.2f kg", weightKg)));
        sb.append(String.format("| Reusable Remnant : %-37s |\n", String.format("%.2f kg (%s)", reusableWeightKg, reusable ? "Yes" : "No")));
        sb.append(String.format("| Applied Rate     : Rs. %-33.2f |\n", ratePerKg));
        sb.append(String.format("| Estimated Value  : Rs. %-33.2f |\n", calculateEstimatedValue()));
        sb.append(String.format("| Disposal Mode    : %-37s |\n", disposalMode));
        sb.append(String.format("| Batch / Generated: %-37s |\n", sourceBatchId + " / " + getCreatedDate()));
        sb.append(String.format("| Status / Yard    : %-37s |\n", getStatus() + " / " + getStorageLocation()));
        sb.append("+----------------------------------------------------------+");
        return sb.toString();
    }

    private String truncate(String text, int maxLen) {
        if (text == null) {
            return "";
        }
        return text.length() <= maxLen ? text : text.substring(0, maxLen - 3) + "...";
    }

    public double getWeightKg() {
        return weightKg;
    }

    public double getReusableWeightKg() {
        return reusableWeightKg;
    }

    public double getRatePerKg() {
        return ratePerKg;
    }

    public void setRatePerKg(double ratePerKg) {
        this.ratePerKg = ratePerKg;
    }

    public String getSourceBatchId() {
        return sourceBatchId;
    }

    public String getDisposalMode() {
        return disposalMode;
    }

    public void setDisposalMode(String disposalMode) {
        this.disposalMode = disposalMode.trim().toUpperCase();
    }

    public boolean isReusable() {
        return reusable;
    }
}
