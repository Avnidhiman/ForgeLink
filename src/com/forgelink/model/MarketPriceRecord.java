package com.forgelink.model;

import com.forgelink.contract.Reportable;

/**
 * Holds current market rate for an industrial material and distinguishes live vs manual/indicative sources.
 * Syllabus: Unit 1A - Encapsulation, Constructors; Unit 1B - String Formatting & Wrapper Classes.
 */
public class MarketPriceRecord implements Reportable {
    public static final String DATA_TYPE_LIVE = "LIVE REFERENCE";
    public static final String DATA_TYPE_MANUAL = "MANUAL ENTRY";
    public static final String DATA_TYPE_INDICATIVE = "INDICATIVE";

    private String materialType;
    private double pricePerKg;
    private double previousPricePerKg;
    private String unit;
    private String sourceName;
    private String lastUpdated;
    private String dataNature;

    public MarketPriceRecord(String materialType, double pricePerKg, double previousPricePerKg,
                             String unit, String sourceName, String lastUpdated, String dataNature) {
        this.materialType = materialType.trim().toUpperCase();
        this.pricePerKg = pricePerKg;
        this.previousPricePerKg = previousPricePerKg;
        this.unit = unit;
        this.sourceName = sourceName;
        this.lastUpdated = lastUpdated;
        this.dataNature = dataNature;
    }

    public void updateRate(double newPricePerKg, String sourceName, String updatedTimestamp, String dataNature) {
        this.previousPricePerKg = this.pricePerKg;
        this.pricePerKg = newPricePerKg;
        this.sourceName = sourceName;
        this.lastUpdated = updatedTimestamp;
        this.dataNature = dataNature;
    }

    public double getChangePercent() {
        if (previousPricePerKg <= 0) {
            return 0.0;
        }
        return ((pricePerKg - previousPricePerKg) / previousPricePerKg) * 100.0;
    }

    @Override
    public String toReportRow() {
        double change = getChangePercent();
        String trend = change > 0 ? String.format("+%.2f%%", change) : String.format("%.2f%%", change);
        return String.format("%-16s | Rs.%8.2f/%-3s | %-8s | %-15s | %-20s | %-16s",
                materialType,
                pricePerKg,
                unit,
                trend,
                dataNature,
                sourceName.length() > 20 ? sourceName.substring(0, 17) + "..." : sourceName,
                lastUpdated);
    }

    @Override
    public String toDetailedCard() {
        return String.format("%s: Rs. %.2f/%s (%s | Source: %s | Updated: %s)",
                materialType, pricePerKg, unit, dataNature, sourceName, lastUpdated);
    }

    public String getMaterialType() {
        return materialType;
    }

    public double getPricePerKg() {
        return pricePerKg;
    }

    public double getPreviousPricePerKg() {
        return previousPricePerKg;
    }

    public String getUnit() {
        return unit;
    }

    public String getSourceName() {
        return sourceName;
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    public String getDataNature() {
        return dataNature;
    }
}
