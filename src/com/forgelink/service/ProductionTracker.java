package com.forgelink.service;

import com.forgelink.exception.DuplicateRecordException;
import com.forgelink.exception.InsufficientQuantityException;
import com.forgelink.exception.ResourceNotFoundException;
import com.forgelink.model.ProductionBatch;
import com.forgelink.model.RawMaterial;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * Module 2: Production and Material Tracking Service.
 * Tracks raw material intake, batch consumption, and production-to-scrap traceability.
 * Syllabus: Unit 2B - HashMap & LinkedHashMap (batch insertion order preservation);
 *           Unit 2A - Exception Propagation (throws InsufficientQuantityException & ResourceNotFoundException).
 */
public class ProductionTracker {
    private HashMap<String, RawMaterial> rawMaterialMap;
    private ArrayList<RawMaterial> rawMaterialList;
    private LinkedHashMap<String, ProductionBatch> batchMap;
    private AuditLogService auditLog;

    public ProductionTracker(AuditLogService auditLog) {
        this.rawMaterialMap = new HashMap<String, RawMaterial>();
        this.rawMaterialList = new ArrayList<RawMaterial>();
        this.batchMap = new LinkedHashMap<String, ProductionBatch>();
        this.auditLog = auditLog;
    }

    public void addRawMaterial(RawMaterial material) {
        String key = material.getMaterialId().trim().toUpperCase();
        if (rawMaterialMap.containsKey(key)) {
            throw new DuplicateRecordException("RawMaterial", key);
        }
        rawMaterialMap.put(key, material);
        rawMaterialList.add(material);
        auditLog.logEvent("PRODUCTION", "Added raw material " + key + " (" + material.getInitialQuantityKg() + " kg)");
    }

    public void createBatch(ProductionBatch batch) {
        String key = batch.getBatchId().trim().toUpperCase();
        if (batchMap.containsKey(key)) {
            throw new DuplicateRecordException("ProductionBatch", key);
        }
        batchMap.put(key, batch);
        auditLog.logEvent("PRODUCTION", "Created production batch " + key + " - " + batch.getBatchName());
    }

    public RawMaterial findRawMaterialById(String materialId) throws ResourceNotFoundException {
        String key = materialId == null ? "" : materialId.trim().toUpperCase();
        RawMaterial rm = rawMaterialMap.get(key);
        if (rm == null) {
            throw new ResourceNotFoundException("RAW_MATERIAL", materialId);
        }
        return rm;
    }

    public ProductionBatch findBatchById(String batchId) throws ResourceNotFoundException {
        String key = batchId == null ? "" : batchId.trim().toUpperCase();
        ProductionBatch batch = batchMap.get(key);
        if (batch == null) {
            throw new ResourceNotFoundException("PRODUCTION_BATCH", batchId);
        }
        return batch;
    }

    public void recordConsumption(String batchId, String materialId, double quantityKg)
            throws ResourceNotFoundException, InsufficientQuantityException {
        ProductionBatch batch = findBatchById(batchId);
        RawMaterial material = findRawMaterialById(materialId);
        material.consumeMaterial(quantityKg);
        batch.addConsumedMaterial(material.getMaterialId(), quantityKg);
        auditLog.logEvent("PRODUCTION", String.format("Consumed %.1f kg of %s in batch %s",
                quantityKg, materialId, batchId));
    }

    public double calculateRemainingRawStockValue() {
        double total = 0.0;
        for (int i = 0; i < rawMaterialList.size(); i++) {
            total += rawMaterialList.get(i).calculateEstimatedValue();
        }
        return total;
    }

    public ArrayList<RawMaterial> getAllRawMaterials() {
        return rawMaterialList;
    }

    public ArrayList<ProductionBatch> getAllBatches() {
        return new ArrayList<ProductionBatch>(batchMap.values());
    }
}
