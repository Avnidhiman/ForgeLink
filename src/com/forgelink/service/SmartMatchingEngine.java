package com.forgelink.service;

import com.forgelink.exception.ResourceNotFoundException;
import com.forgelink.model.BuyerProfile;
import com.forgelink.model.BuyerRequirement;
import com.forgelink.model.MachineryAsset;
import com.forgelink.model.MatchResult;
import com.forgelink.model.ScrapMaterial;
import java.util.ArrayList;

/**
 * Module 6: Smart Matching and Recommendation Engine.
 * Uses rule-based scoring + a 2D industry-resource affinity matrix to rank buyer-seller opportunities.
 * Syllabus: Unit 1A - Polymorphism via Matchable interface; Unit 1B - 2D int[][] Matrix;
 *           Unit 2B - ArrayList sorting with basic loops.
 */
public class SmartMatchingEngine {
    private static final String[] BUYER_SECTORS = {
        "METAL FABRICATION", "AUTOMOTIVE PARTS", "FOUNDRY & CASTING", "HEAVY ENGINEERING"
    };
    private static final String[] RESOURCE_BUCKETS = {
        "MACHINERY", "IRON/STEEL SCRAP", "NON-FERROUS SCRAP"
    };

    // 2D Affinity Matrix: bonus compatibility points (0-15) by Buyer Sector x Resource Bucket
    private int[][] sectorAffinityMatrix = {
        { 12, 10, 8 },  // METAL FABRICATION
        { 15, 8, 12 },  // AUTOMOTIVE PARTS
        { 5, 15, 14 },  // FOUNDRY & CASTING
        { 15, 12, 6 }   // HEAVY ENGINEERING
    };

    private AuditLogService auditLog;

    public SmartMatchingEngine(AuditLogService auditLog) {
        this.auditLog = auditLog;
    }

    public ArrayList<MatchResult> findMatchesForRequirement(
            BuyerRequirement req,
            MarketplaceService marketplace,
            AssetManager assetManager,
            ScrapManager scrapManager) throws ResourceNotFoundException {

        BuyerProfile buyer = marketplace.findBuyerById(req.getBuyerId());
        ArrayList<MatchResult> matches = new ArrayList<MatchResult>();

        if (BuyerRequirement.TYPE_MACHINE.equalsIgnoreCase(req.getRequirementType())) {
            ArrayList<MachineryAsset> machines = assetManager.getAllMachines();
            for (int i = 0; i < machines.size(); i++) {
                MachineryAsset m = machines.get(i);
                int baseScore = m.calculateMatchScore(
                        req.getTargetCategory(),
                        req.getRequiredCapacityOrQty(),
                        req.getMaxBudget());

                if (baseScore >= 40) {
                    int bonus = getAffinityBonus(buyer.getIndustrySector(), "MACHINERY");
                    int finalScore = Math.min(100, baseScore + bonus);
                    String reason = String.format("Cap %.1f %s | Base %d + Sector +%d",
                            m.getCapacityValue(), m.getCapacityUnit(), baseScore, bonus);
                    matches.add(new MatchResult(
                            req.getRequirementId(), buyer.getBuyerId(),
                            m.getResourceId(), m.getName(), m.getSellerId(),
                            finalScore, reason, m.getAskingPrice()));
                }
            }
        } else {
            ArrayList<ScrapMaterial> scrapLots = scrapManager.getAllScrap();
            for (int i = 0; i < scrapLots.size(); i++) {
                ScrapMaterial s = scrapLots.get(i);
                int baseScore = s.calculateMatchScore(
                        req.getTargetCategory(),
                        req.getRequiredCapacityOrQty(),
                        req.getMaxBudget());

                if (baseScore >= 40) {
                    String bucket = (s.getCategory().toUpperCase().contains("IRON")
                            || s.getCategory().toUpperCase().contains("STEEL"))
                            ? "IRON/STEEL SCRAP"
                            : "NON-FERROUS SCRAP";
                    int bonus = getAffinityBonus(buyer.getIndustrySector(), bucket);
                    int finalScore = Math.min(100, baseScore + bonus);
                    double dealQty = Math.min(req.getRequiredCapacityOrQty(), s.getWeightKg());
                    double estDeal = dealQty * s.getRatePerKg();
                    String reason = String.format("Wt %.1f kg | Base %d + Sector +%d",
                            s.getWeightKg(), baseScore, bonus);
                    matches.add(new MatchResult(
                            req.getRequirementId(), buyer.getBuyerId(),
                            s.getResourceId(), s.getName(), s.getSellerId(),
                            finalScore, reason, estDeal));
                }
            }
        }

        sortMatchesDescending(matches);
        auditLog.logEvent("MATCHING", "Found " + matches.size() + " matches for requirement " + req.getRequirementId());
        return matches;
    }

    public ArrayList<MatchResult> runGlobalMatchScan(
            MarketplaceService marketplace,
            AssetManager assetManager,
            ScrapManager scrapManager) throws ResourceNotFoundException {
        ArrayList<MatchResult> allMatches = new ArrayList<MatchResult>();
        ArrayList<BuyerRequirement> reqs = marketplace.getAllRequirements();
        for (int i = 0; i < reqs.size(); i++) {
            BuyerRequirement req = reqs.get(i);
            if ("OPEN".equalsIgnoreCase(req.getStatus())) {
                ArrayList<MatchResult> found = findMatchesForRequirement(req, marketplace, assetManager, scrapManager);
                for (int j = 0; j < found.size(); j++) {
                    allMatches.add(found.get(j));
                }
            }
        }
        sortMatchesDescending(allMatches);
        return allMatches;
    }

    private int getAffinityBonus(String sector, String resourceBucket) {
        int rIndex = -1;
        int cIndex = -1;
        for (int r = 0; r < BUYER_SECTORS.length; r++) {
            if (BUYER_SECTORS[r].equalsIgnoreCase(sector.trim())) {
                rIndex = r;
                break;
            }
        }
        for (int c = 0; c < RESOURCE_BUCKETS.length; c++) {
            if (RESOURCE_BUCKETS[c].equalsIgnoreCase(resourceBucket.trim())) {
                cIndex = c;
                break;
            }
        }
        if (rIndex >= 0 && cIndex >= 0) {
            return sectorAffinityMatrix[rIndex][cIndex];
        }
        return 5;
    }

    // Simple beginner-friendly bubble sort descending by compatibilityScore
    private void sortMatchesDescending(ArrayList<MatchResult> list) {
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = 0; j < list.size() - 1 - i; j++) {
                if (list.get(j).getCompatibilityScore() < list.get(j + 1).getCompatibilityScore()) {
                    MatchResult temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }
    }

    public int[][] getSectorAffinityMatrix() {
        return sectorAffinityMatrix;
    }

    public String formatAffinityMatrix() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-20s | %-10s | %-16s | %-17s\n",
                "BUYER SECTOR", RESOURCE_BUCKETS[0], RESOURCE_BUCKETS[1], RESOURCE_BUCKETS[2]));
        sb.append("----------------------------------------------------------------------\n");
        for (int r = 0; r < sectorAffinityMatrix.length; r++) {
            sb.append(String.format("%-20s | %10d | %16d | %17d\n",
                    BUYER_SECTORS[r],
                    sectorAffinityMatrix[r][0],
                    sectorAffinityMatrix[r][1],
                    sectorAffinityMatrix[r][2]));
        }
        return sb.toString();
    }
}
