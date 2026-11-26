package com.forgelink.service;

import com.forgelink.contract.Valuable;
import com.forgelink.model.MachineryAsset;
import com.forgelink.model.ProductionBatch;
import com.forgelink.model.RawMaterial;
import com.forgelink.model.ScrapMaterial;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

/**
 * Module 8: Business Intelligence and Reporting Service.
 * Generates executive summaries, inventory ageing reports, consumption reports, and value recovery metrics.
 * Syllabus: Unit 1A - Polymorphism (Valuable[] / ArrayList<Valuable>);
 *           Unit 1B - StringBuilder & String.format; Unit 2B - TreeMap iteration.
 */
public class ReportService {

    public String buildExecutiveDashboard(
            AssetManager assetManager,
            ProductionTracker productionTracker,
            ScrapManager scrapManager,
            MarketplaceService marketplaceService,
            SalesTransactionService salesService) {

        ArrayList<MachineryAsset> allMachines = assetManager.getAllMachines();
        ArrayList<MachineryAsset> unsoldMachines = assetManager.getUnsoldMachines();
        double unsoldMachineValue = assetManager.calculateTotalUnsoldValue();
        double rawStockValue = productionTracker.calculateRemainingRawStockValue();
        double availableScrapValue = scrapManager.getTotalEstimatedScrapValue();
        double totalSalesRevenue = salesService.calculateTotalSalesRevenue();
        double recoveredScrapValue = scrapManager.getTotalRecoveredScrapValue();

        StringBuilder sb = new StringBuilder();
        sb.append("======================================================================\n");
        sb.append("        FORGELINK EXECUTIVE BUSINESS INTELLIGENCE DASHBOARD           \n");
        sb.append("======================================================================\n");
        sb.append(String.format("Total Machines Registered      : %d (Unsold: %d)\n",
                allMachines.size(), unsoldMachines.size()));
        sb.append(String.format("Unsold Machinery Capital Tied  : Rs. %.2f\n", unsoldMachineValue));
        sb.append(String.format("Remaining Raw Material Value   : Rs. %.2f\n", rawStockValue));
        sb.append(String.format("Available Scrap Stock Weight   : %.2f kg (Reusable: %.2f kg)\n",
                scrapManager.getTotalAvailableScrapWeightKg(), scrapManager.getTotalReusableWeightKg()));
        sb.append(String.format("Estimated Unsold Scrap Value   : Rs. %.2f\n", availableScrapValue));
        sb.append("----------------------------------------------------------------------\n");
        sb.append(String.format("Marketplace Sellers / Buyers   : %d Sellers | %d Buyers | %d Reqs\n",
                marketplaceService.getAllSellers().size(),
                marketplaceService.getAllBuyers().size(),
                marketplaceService.getAllRequirements().size()));
        sb.append(String.format("Enquiries / Confirmed Orders   : %d Enquiries | %d Confirmed Sales\n",
                salesService.getAllEnquiries().size(),
                salesService.getAllTransactions().size()));
        sb.append(String.format("Confirmed Sales Revenue        : Rs. %.2f\n", totalSalesRevenue));
        sb.append(String.format("Scrap Reuse & Resale Recovery  : Rs. %.2f\n", recoveredScrapValue));
        sb.append(String.format("Total Potential Recoverable    : Rs. %.2f\n",
                unsoldMachineValue + availableScrapValue));
        sb.append("======================================================================\n");
        return sb.toString();
    }

    public String buildInventoryAgeingReport(AssetManager assetManager) {
        TreeMap<String, Integer> buckets = assetManager.getAgeingBucketCounts();
        StringBuilder sb = new StringBuilder();
        sb.append("----------------------------------------------------------------------\n");
        sb.append("                  MACHINERY INVENTORY AGEING REPORT                   \n");
        sb.append("----------------------------------------------------------------------\n");
        for (Map.Entry<String, Integer> entry : buckets.entrySet()) {
            sb.append(String.format("  %-32s : %d machine(s)\n", entry.getKey(), entry.getValue()));
        }
        sb.append("----------------------------------------------------------------------\n");
        sb.append("Long-Standing Machines (90+ Days Unsold):\n");
        ArrayList<MachineryAsset> aged = assetManager.getAgeingMachines(90);
        if (aged.isEmpty()) {
            sb.append("  None.\n");
        } else {
            for (int i = 0; i < aged.size(); i++) {
                sb.append("  ").append(aged.get(i).toReportRow()).append("\n");
            }
        }
        sb.append("----------------------------------------------------------------------");
        return sb.toString();
    }

    public String buildMaterialAndScrapReport(ProductionTracker tracker, ScrapManager scrapManager) {
        StringBuilder sb = new StringBuilder();
        sb.append("----------------------------------------------------------------------\n");
        sb.append("              PRODUCTION CONSUMPTION & SCRAP SUMMARY                  \n");
        sb.append("----------------------------------------------------------------------\n");
        ArrayList<RawMaterial> materials = tracker.getAllRawMaterials();
        for (int i = 0; i < materials.size(); i++) {
            sb.append("  ").append(materials.get(i).toReportRow()).append("\n");
        }
        sb.append("\nProduction Batches:\n");
        ArrayList<ProductionBatch> batches = tracker.getAllBatches();
        for (int i = 0; i < batches.size(); i++) {
            sb.append("  ").append(batches.get(i).toReportRow()).append("\n");
        }
        sb.append("\nScrap Weight by Material Category (Sorted via TreeMap):\n");
        TreeMap<String, Double> byCategory = scrapManager.getCategoryWiseWeightSummary();
        for (Map.Entry<String, Double> entry : byCategory.entrySet()) {
            sb.append(String.format("  %-20s : %8.2f kg\n", entry.getKey(), entry.getValue()));
        }
        sb.append("----------------------------------------------------------------------");
        return sb.toString();
    }

    public String buildPolymorphicValuationAudit(
            AssetManager assetManager,
            ProductionTracker tracker,
            ScrapManager scrapManager) {
        // Demonstrates Unit 1A Polymorphism: treating diverse subclasses uniformly through Valuable interface
        ArrayList<Valuable> valuables = new ArrayList<Valuable>();
        ArrayList<MachineryAsset> machines = assetManager.getUnsoldMachines();
        for (int i = 0; i < machines.size(); i++) {
            valuables.add(machines.get(i));
        }
        ArrayList<RawMaterial> raw = tracker.getAllRawMaterials();
        for (int i = 0; i < raw.size(); i++) {
            valuables.add(raw.get(i));
        }
        ArrayList<ScrapMaterial> scrap = scrapManager.getAllScrap();
        for (int i = 0; i < scrap.size(); i++) {
            if (scrap.get(i).isAvailableForSale()) {
                valuables.add(scrap.get(i));
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("----------------------------------------------------------------------\n");
        sb.append("       POLYMORPHIC VALUATION AUDIT (Via Valuable Interface)           \n");
        sb.append("----------------------------------------------------------------------\n");
        double grandTotal = 0.0;
        for (int i = 0; i < valuables.size(); i++) {
            Valuable v = valuables.get(i);
            grandTotal += v.calculateEstimatedValue();
            sb.append("  ").append(v.getValuationSummary()).append("\n");
        }
        sb.append("----------------------------------------------------------------------\n");
        sb.append(String.format("  GRAND TOTAL ASSET & MATERIAL VALUE: Rs. %.2f\n", grandTotal));
        sb.append("----------------------------------------------------------------------");
        return sb.toString();
    }
}
