package com.forgelink.service;

import com.forgelink.exception.DuplicateRecordException;
import com.forgelink.exception.InsufficientQuantityException;
import com.forgelink.exception.ResourceNotFoundException;
import com.forgelink.model.ScrapMaterial;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.TreeMap;

/**
 * Module 3: Scrap and Surplus Management Service.
 * Manages industrial scrap lots, reusable remnants, and market-linked valuations.
 * Syllabus: Unit 2B - HashMap, ArrayList, HashSet (unique material categories), TreeMap (sorted category summary).
 */
public class ScrapManager {
    private HashMap<String, ScrapMaterial> scrapMap;
    private ArrayList<ScrapMaterial> scrapList;
    private HashSet<String> uniqueMaterialTypes;
    private double totalSoldOrReusedWeightKg;
    private double totalRecoveredScrapValue;
    private AuditLogService auditLog;

    public ScrapManager(AuditLogService auditLog) {
        this.scrapMap = new HashMap<String, ScrapMaterial>();
        this.scrapList = new ArrayList<ScrapMaterial>();
        this.uniqueMaterialTypes = new HashSet<String>();
        this.totalSoldOrReusedWeightKg = 0.0;
        this.totalRecoveredScrapValue = 0.0;
        this.auditLog = auditLog;
    }

    public void registerScrap(ScrapMaterial scrap) {
        String key = scrap.getResourceId().trim().toUpperCase();
        if (scrapMap.containsKey(key)) {
            throw new DuplicateRecordException("ScrapMaterial", key);
        }
        scrapMap.put(key, scrap);
        scrapList.add(scrap);
        uniqueMaterialTypes.add(scrap.getCategory().trim().toUpperCase());
        auditLog.logEvent("SCRAP", "Registered scrap lot " + key + " (" + scrap.getWeightKg() + " kg " + scrap.getCategory() + ")");
    }

    public ScrapMaterial findScrapById(String scrapId) throws ResourceNotFoundException {
        String key = scrapId == null ? "" : scrapId.trim().toUpperCase();
        ScrapMaterial scrap = scrapMap.get(key);
        if (scrap == null) {
            throw new ResourceNotFoundException("SCRAP", scrapId);
        }
        return scrap;
    }

    public double processScrapSaleOrReuse(String scrapId, double weightKg, double ratePerKg, String mode)
            throws ResourceNotFoundException, InsufficientQuantityException {
        ScrapMaterial scrap = findScrapById(scrapId);
        scrap.reduceWeightOnSaleOrReuse(weightKg, mode);
        double value = weightKg * ratePerKg;
        totalSoldOrReusedWeightKg += weightKg;
        totalRecoveredScrapValue += value;
        auditLog.logEvent("SCRAP", String.format("%s %.1f kg from %s @ Rs. %.2f/kg = Rs. %.2f",
                mode.toUpperCase(), weightKg, scrapId, ratePerKg, value));
        return value;
    }

    public void syncRateWithMarket(String category, double newRatePerKg) {
        int updated = 0;
        for (int i = 0; i < scrapList.size(); i++) {
            ScrapMaterial s = scrapList.get(i);
            if (s.isAvailableForSale() && s.getCategory().equalsIgnoreCase(category)) {
                s.setRatePerKg(newRatePerKg);
                updated++;
            }
        }
        auditLog.logEvent("SCRAP", "Synced market rate Rs. " + newRatePerKg + "/kg across " + updated + " " + category + " lots.");
    }

    public TreeMap<String, Double> getCategoryWiseWeightSummary() {
        TreeMap<String, Double> summary = new TreeMap<String, Double>();
        for (int i = 0; i < scrapList.size(); i++) {
            ScrapMaterial s = scrapList.get(i);
            String cat = s.getCategory().toUpperCase();
            double existing = summary.containsKey(cat) ? summary.get(cat) : 0.0;
            summary.put(cat, existing + s.getWeightKg());
        }
        return summary;
    }

    public double getTotalAvailableScrapWeightKg() {
        double sum = 0.0;
        for (int i = 0; i < scrapList.size(); i++) {
            sum += scrapList.get(i).getWeightKg();
        }
        return sum;
    }

    public double getTotalReusableWeightKg() {
        double sum = 0.0;
        for (int i = 0; i < scrapList.size(); i++) {
            sum += scrapList.get(i).getReusableWeightKg();
        }
        return sum;
    }

    public double getTotalEstimatedScrapValue() {
        double sum = 0.0;
        for (int i = 0; i < scrapList.size(); i++) {
            sum += scrapList.get(i).calculateEstimatedValue();
        }
        return sum;
    }

    public ArrayList<ScrapMaterial> getAllScrap() {
        return scrapList;
    }

    public HashSet<String> getUniqueMaterialTypes() {
        return uniqueMaterialTypes;
    }

    public double getTotalSoldOrReusedWeightKg() {
        return totalSoldOrReusedWeightKg;
    }

    public double getTotalRecoveredScrapValue() {
        return totalRecoveredScrapValue;
    }
}
