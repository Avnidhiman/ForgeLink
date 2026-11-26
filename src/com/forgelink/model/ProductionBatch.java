package com.forgelink.model;

import com.forgelink.contract.Reportable;
import java.util.ArrayList;

/**
 * Links consumed raw materials to finished machinery and generated scrap for traceability.
 * Syllabus: Unit 1A - Object Modelling; Unit 2B - ArrayList usage inside domain model.
 */
public class ProductionBatch implements Reportable {
    private String batchId;
    private String batchName;
    private String startDate;
    private ArrayList<String> consumedMaterialEntries;
    private ArrayList<String> producedMachineIds;
    private ArrayList<String> generatedScrapIds;
    private double totalInputKg;
    private double totalScrapKg;
    private String status;

    public ProductionBatch(String batchId, String batchName, String startDate, String status) {
        this.batchId = batchId;
        this.batchName = batchName;
        this.startDate = startDate;
        this.status = status;
        this.consumedMaterialEntries = new ArrayList<String>();
        this.producedMachineIds = new ArrayList<String>();
        this.generatedScrapIds = new ArrayList<String>();
        this.totalInputKg = 0.0;
        this.totalScrapKg = 0.0;
    }

    public void addConsumedMaterial(String materialId, double kg) {
        this.consumedMaterialEntries.add(materialId + " (" + String.format("%.1f", kg) + " kg)");
        this.totalInputKg += kg;
    }

    public void linkProducedMachine(String machineId) {
        if (!producedMachineIds.contains(machineId)) {
            producedMachineIds.add(machineId);
        }
    }

    public void linkGeneratedScrap(String scrapId, double scrapKg) {
        if (!generatedScrapIds.contains(scrapId)) {
            generatedScrapIds.add(scrapId);
        }
        this.totalScrapKg += scrapKg;
    }

    public double getScrapRatioPercent() {
        if (totalInputKg <= 0) {
            return 0.0;
        }
        return (totalScrapKg / totalInputKg) * 100.0;
    }

    @Override
    public String toReportRow() {
        return String.format("%-9s | %-22s | %-10s | %8.1f kg | %3d m/c | %7.1f kg (%4.1f%%) | %-10s",
                batchId,
                batchName.length() > 22 ? batchName.substring(0, 19) + "..." : batchName,
                startDate,
                totalInputKg,
                producedMachineIds.size(),
                totalScrapKg,
                getScrapRatioPercent(),
                status);
    }

    @Override
    public String toDetailedCard() {
        StringBuilder sb = new StringBuilder();
        sb.append("Batch ").append(batchId).append(" - ").append(batchName)
          .append(" [").append(status).append("]\n");
        sb.append("  Start Date       : ").append(startDate).append("\n");
        sb.append("  Input Materials  : ").append(consumedMaterialEntries).append("\n");
        sb.append("  Finished Machines: ").append(producedMachineIds).append("\n");
        sb.append("  Generated Scrap  : ").append(generatedScrapIds)
          .append(" (Total: ").append(String.format("%.1f kg, %.1f%% yield loss", totalScrapKg, getScrapRatioPercent())).append(")");
        return sb.toString();
    }

    public String getBatchId() {
        return batchId;
    }

    public String getBatchName() {
        return batchName;
    }

    public String getStartDate() {
        return startDate;
    }

    public ArrayList<String> getConsumedMaterialEntries() {
        return consumedMaterialEntries;
    }

    public ArrayList<String> getProducedMachineIds() {
        return producedMachineIds;
    }

    public ArrayList<String> getGeneratedScrapIds() {
        return generatedScrapIds;
    }

    public double getTotalInputKg() {
        return totalInputKg;
    }

    public double getTotalScrapKg() {
        return totalScrapKg;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
