package com.forgelink.service;

import com.forgelink.exception.DuplicateRecordException;
import com.forgelink.exception.ResourceNotFoundException;
import com.forgelink.model.MachineryAsset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Module 1: Industrial Asset Management Service.
 * Manages finished machinery, ageing analysis, status transitions, and unsold valuation.
 * Syllabus: Unit 2B - HashMap (O(1) lookup), ArrayList (ordered inventory),
 *           TreeSet (sorted unique categories), TreeMap (sorted ageing buckets);
 *           Unit 2A - DuplicateRecordException (unchecked) & ResourceNotFoundException (checked).
 */
public class AssetManager {
    private HashMap<String, MachineryAsset> assetMap;
    private ArrayList<MachineryAsset> assetList;
    private TreeSet<String> sortedCategories;
    private AuditLogService auditLog;

    public AssetManager(AuditLogService auditLog) {
        this.assetMap = new HashMap<String, MachineryAsset>();
        this.assetList = new ArrayList<MachineryAsset>();
        this.sortedCategories = new TreeSet<String>();
        this.auditLog = auditLog;
    }

    public void registerMachine(MachineryAsset machine) {
        String key = machine.getResourceId().trim().toUpperCase();
        if (assetMap.containsKey(key)) {
            auditLog.logError("ASSET", "Duplicate machine ID attempted: " + key);
            throw new DuplicateRecordException("MachineryAsset", key);
        }
        assetMap.put(key, machine);
        assetList.add(machine);
        sortedCategories.add(machine.getCategory().trim());
        auditLog.logEvent("ASSET", "Registered machine " + key + " (" + machine.getName() + ")");
    }

    public MachineryAsset findMachineById(String machineId) throws ResourceNotFoundException {
        String key = machineId == null ? "" : machineId.trim().toUpperCase();
        MachineryAsset asset = assetMap.get(key);
        if (asset == null) {
            throw new ResourceNotFoundException("ASSET", machineId);
        }
        return asset;
    }

    public void updateMachineStatus(String machineId, String newStatus) throws ResourceNotFoundException {
        MachineryAsset asset = findMachineById(machineId);
        String oldStatus = asset.getStatus();
        asset.updateStatus(newStatus);
        auditLog.logEvent("ASSET", "Machine " + machineId + " status: " + oldStatus + " -> " + asset.getStatus());
    }

    public ArrayList<MachineryAsset> getAllMachines() {
        return assetList;
    }

    public ArrayList<MachineryAsset> getUnsoldMachines() {
        ArrayList<MachineryAsset> unsold = new ArrayList<MachineryAsset>();
        for (int i = 0; i < assetList.size(); i++) {
            MachineryAsset m = assetList.get(i);
            if (!MachineryAsset.STATUS_SOLD.equals(m.getStatus())
                    && !MachineryAsset.STATUS_DISPATCHED.equals(m.getStatus())) {
                unsold.add(m);
            }
        }
        return unsold;
    }

    public ArrayList<MachineryAsset> getAgeingMachines(int minDaysUnsold) {
        ArrayList<MachineryAsset> aged = new ArrayList<MachineryAsset>();
        for (int i = 0; i < assetList.size(); i++) {
            MachineryAsset m = assetList.get(i);
            if (m.isAvailableForSale() && m.getDaysUnsold() >= minDaysUnsold) {
                aged.add(m);
            }
        }
        return aged;
    }

    public double calculateTotalUnsoldValue() {
        double total = 0.0;
        ArrayList<MachineryAsset> unsold = getUnsoldMachines();
        for (int i = 0; i < unsold.size(); i++) {
            total += unsold.get(i).calculateEstimatedValue();
        }
        return total;
    }

    public TreeMap<String, Integer> getAgeingBucketCounts() {
        TreeMap<String, Integer> buckets = new TreeMap<String, Integer>();
        buckets.put("1. 0-30 Days (Fresh)", 0);
        buckets.put("2. 31-90 Days (Moderate)", 0);
        buckets.put("3. 91+ Days (Long-Standing)", 0);

        ArrayList<MachineryAsset> unsold = getUnsoldMachines();
        for (int i = 0; i < unsold.size(); i++) {
            int days = unsold.get(i).getDaysUnsold();
            String bucketKey;
            if (days <= 30) {
                bucketKey = "1. 0-30 Days (Fresh)";
            } else if (days <= 90) {
                bucketKey = "2. 31-90 Days (Moderate)";
            } else {
                bucketKey = "3. 91+ Days (Long-Standing)";
            }
            buckets.put(bucketKey, buckets.get(bucketKey) + 1);
        }
        return buckets;
    }

    public TreeSet<String> getSortedCategories() {
        return sortedCategories;
    }
}
