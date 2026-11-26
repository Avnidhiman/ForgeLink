package com.forgelink.service;

import com.forgelink.exception.InvalidInputException;
import com.forgelink.exception.ResourceNotFoundException;
import com.forgelink.model.MarketPriceRecord;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Module 4: Material Market Intelligence Service.
 * Tracks live reference vs manual/indicative rates, price history, 2D quarterly trends, and valuation.
 * Syllabus: Unit 1B - Multi-dimensional Arrays (double[][] quarterlyPriceMatrix), StringBuilder;
 *           Unit 2B - LinkedHashMap (ordered rate board) & TreeMap (sorted price history).
 */
public class MarketIntelligenceService {
    private static final String[] QUARTERS = { "Q1-2026", "Q2-2026", "Q3-2026", "Q4-2026" };
    private static final String[] TRACKED_MATRIX_MATERIALS = {
        "IRON SCRAP", "MILD STEEL", "STAINLESS STEEL", "ALUMINIUM SCRAP", "COPPER SCRAP"
    };

    // 2D Array: rows = materials, cols = quarterly average prices (Rs./kg)
    private double[][] quarterlyPriceMatrix = {
        { 31.50, 33.00, 34.20, 35.00 },
        { 46.00, 48.50, 47.80, 50.00 },
        { 138.00, 142.00, 145.50, 149.00 },
        { 165.00, 170.00, 168.50, 174.00 },
        { 685.00, 710.00, 725.00, 740.00 }
    };

    private LinkedHashMap<String, MarketPriceRecord> currentRatesBoard;
    private TreeMap<String, ArrayList<Double>> priceHistoryMap;
    private AuditLogService auditLog;

    public MarketIntelligenceService(AuditLogService auditLog) {
        this.currentRatesBoard = new LinkedHashMap<String, MarketPriceRecord>();
        this.priceHistoryMap = new TreeMap<String, ArrayList<Double>>();
        this.auditLog = auditLog;
    }

    public void registerInitialRate(MarketPriceRecord record) {
        String key = record.getMaterialType().trim().toUpperCase();
        currentRatesBoard.put(key, record);
        ArrayList<Double> history = new ArrayList<Double>();
        history.add(record.getPreviousPricePerKg());
        history.add(record.getPricePerKg());
        priceHistoryMap.put(key, history);
    }

    public void updateMarketRate(String materialType, double newPricePerKg,
                                 String sourceName, String timestamp, boolean isLiveFeed)
            throws ResourceNotFoundException, InvalidInputException {
        if (newPricePerKg <= 0) {
            throw new InvalidInputException("pricePerKg", "Rate must be greater than 0.");
        }
        String key = materialType.trim().toUpperCase();
        MarketPriceRecord record = currentRatesBoard.get(key);
        if (record == null) {
            throw new ResourceNotFoundException("MARKET_RATE", materialType);
        }
        String nature = isLiveFeed ? MarketPriceRecord.DATA_TYPE_LIVE : MarketPriceRecord.DATA_TYPE_MANUAL;
        record.updateRate(newPricePerKg, sourceName, timestamp, nature);

        ArrayList<Double> hist = priceHistoryMap.get(key);
        if (hist == null) {
            hist = new ArrayList<Double>();
            priceHistoryMap.put(key, hist);
        }
        hist.add(newPricePerKg);

        // Also update Q4 column in 2D matrix if this material is tracked in the matrix
        for (int i = 0; i < TRACKED_MATRIX_MATERIALS.length; i++) {
            if (TRACKED_MATRIX_MATERIALS[i].equals(key)) {
                quarterlyPriceMatrix[i][3] = newPricePerKg;
                break;
            }
        }
        auditLog.logEvent("MARKET", String.format("Updated %s rate to Rs. %.2f/kg [%s - %s]",
                key, newPricePerKg, nature, sourceName));
    }

    public MarketPriceRecord getRateRecord(String materialType) throws ResourceNotFoundException {
        String key = materialType == null ? "" : materialType.trim().toUpperCase();
        MarketPriceRecord rec = currentRatesBoard.get(key);
        if (rec == null) {
            throw new ResourceNotFoundException("MARKET_RATE", materialType);
        }
        return rec;
    }

    public double calculateMaterialValuation(String materialType, double weightKg)
            throws ResourceNotFoundException, InvalidInputException {
        if (weightKg < 0) {
            throw new InvalidInputException("weightKg", "Weight cannot be negative.");
        }
        MarketPriceRecord rec = getRateRecord(materialType);
        return weightKg * rec.getPricePerKg();
    }

    public String buildQuarterlyMatrixReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("----------------------------------------------------------------------\n");
        sb.append(String.format("%-18s | %-10s | %-10s | %-10s | %-10s\n",
                "MATERIAL", QUARTERS[0], QUARTERS[1], QUARTERS[2], QUARTERS[3]));
        sb.append("----------------------------------------------------------------------\n");
        for (int r = 0; r < quarterlyPriceMatrix.length; r++) {
            sb.append(String.format("%-18s", TRACKED_MATRIX_MATERIALS[r]));
            for (int c = 0; c < quarterlyPriceMatrix[r].length; c++) {
                sb.append(String.format(" | Rs.%7.2f", quarterlyPriceMatrix[r][c]));
            }
            sb.append("\n");
        }
        sb.append("----------------------------------------------------------------------");
        return sb.toString();
    }

    public String buildAsciiPriceChart(String materialType) throws ResourceNotFoundException {
        String key = materialType.trim().toUpperCase();
        ArrayList<Double> history = priceHistoryMap.get(key);
        if (history == null) {
            throw new ResourceNotFoundException("PRICE_HISTORY", materialType);
        }
        double maxPrice = 1.0;
        for (int i = 0; i < history.size(); i++) {
            if (history.get(i) > maxPrice) {
                maxPrice = history.get(i);
            }
        }
        StringBuilder chart = new StringBuilder();
        chart.append("Price Movement Chart for ").append(key).append(" (Rs./kg):\n");
        for (int i = 0; i < history.size(); i++) {
            double val = history.get(i);
            int barLength = (int) Math.round((val / maxPrice) * 30.0);
            if (barLength < 1) {
                barLength = 1;
            }
            chart.append(String.format("  T%d | ", i + 1));
            for (int b = 0; b < barLength; b++) {
                chart.append('#');
            }
            chart.append(String.format(" Rs. %.2f\n", val));
        }
        return chart.toString();
    }

    public ArrayList<MarketPriceRecord> getAllRates() {
        return new ArrayList<MarketPriceRecord>(currentRatesBoard.values());
    }

    public TreeMap<String, ArrayList<Double>> getPriceHistoryMap() {
        return priceHistoryMap;
    }

    public double[][] getQuarterlyPriceMatrix() {
        return quarterlyPriceMatrix;
    }
}
