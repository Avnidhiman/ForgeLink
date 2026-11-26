package com.forgelink.util;

import com.forgelink.exception.DuplicateRecordException;
import com.forgelink.exception.InsufficientQuantityException;
import com.forgelink.exception.InvalidInputException;
import com.forgelink.exception.InvalidStateTransitionException;
import com.forgelink.exception.ResourceNotFoundException;
import com.forgelink.model.BuyerRequirement;
import com.forgelink.model.Enquiry;
import com.forgelink.model.MachineryAsset;
import com.forgelink.model.MatchResult;
import com.forgelink.model.SaleTransaction;
import com.forgelink.model.ScrapMaterial;
import com.forgelink.service.AssetManager;
import com.forgelink.service.AuditLogService;
import com.forgelink.service.MarketIntelligenceService;
import com.forgelink.service.MarketplaceService;
import com.forgelink.service.ProductionTracker;
import com.forgelink.service.ReportService;
import com.forgelink.service.SalesTransactionService;
import com.forgelink.service.ScrapManager;
import com.forgelink.service.SmartMatchingEngine;
import java.util.ArrayList;

/**
 * Self-contained Unit 2A Test Suite verifying domain logic, exceptions, collections, and Unit 1B Strings.
 * Can be invoked directly via main() or from the main console menu.
 * Syllabus: Unit 2A - Test Cases, Exception Handling, Multi-catch, Debugging.
 */
public class ForgeLinkTestSuite {
    private static int passedCount = 0;
    private static int failedCount = 0;

    public static void main(String[] args) {
        System.out.println(runAllTests());
    }

    public static String runAllTests() {
        passedCount = 0;
        failedCount = 0;
        StringBuilder report = new StringBuilder();
        report.append("======================================================================\n");
        report.append("             FORGELINK AUTOMATED TEST SUITE (UNIT 2A)                 \n");
        report.append("======================================================================\n");

        AuditLogService audit = new AuditLogService();
        AssetManager assets = new AssetManager(audit);
        ProductionTracker prod = new ProductionTracker(audit);
        ScrapManager scrap = new ScrapManager(audit);
        MarketIntelligenceService market = new MarketIntelligenceService(audit);
        MarketplaceService marketplace = new MarketplaceService(audit);
        SmartMatchingEngine matcher = new SmartMatchingEngine(audit);
        SalesTransactionService sales = new SalesTransactionService(audit);
        ReportService reports = new ReportService();

        DataSeeder.seedAll(assets, prod, scrap, market, marketplace, sales);

        // Test 1: Unsold Machinery Valuation & Ageing (Polymorphism & Overloading)
        try {
            MachineryAsset m1 = assets.findMachineById("MC-101");
            double agedVal = m1.calculateEstimatedValue(); // 132 days -> 6% depreciation
            assertCondition(Math.abs(agedVal - (1050000.0 * 0.94)) < 0.01,
                    "T01: Machinery ageing depreciation calculation", report);
            m1.applyDiscount(10.0);
            assertCondition(Math.abs(m1.getAskingPrice() - 945000.0) < 0.01,
                    "T02: Machinery overloaded applyDiscount(percent)", report);
        } catch (ResourceNotFoundException e) {
            failTest("T01/T02: Unexpected ResourceNotFoundException - " + e.getMessage(), report);
        }

        // Test 2: Checked InsufficientQuantityException on RawMaterial consumption
        try {
            prod.recordConsumption("BATCH-01", "RM-101", 999999.0);
            failTest("T03: Expected InsufficientQuantityException was not thrown", report);
        } catch (InsufficientQuantityException e) {
            assertCondition(e.getRequestedQuantity() == 999999.0,
                    "T03: Checked InsufficientQuantityException thrown & propagated", report);
        } catch (ResourceNotFoundException e) {
            failTest("T03: Wrong exception type - " + e.getMessage(), report);
        }

        // Test 3: Checked ResourceNotFoundException
        try {
            assets.findMachineById("MC-9999");
            failTest("T04: Expected ResourceNotFoundException for MC-9999", report);
        } catch (ResourceNotFoundException e) {
            assertCondition("MC-9999".equals(e.getResourceId()),
                    "T04: Checked ResourceNotFoundException caught properly", report);
        }

        // Test 4: Unchecked DuplicateRecordException
        try {
            MachineryAsset dup = new MachineryAsset(
                    "MC-101", "Dup Machine", "Lathe", "X1", 10, "mm",
                    1000, 2000, "2026-11-25", "2026-11-25", 1, "Bay-1", "BATCH-01", "SEL-101");
            assets.registerMachine(dup);
            failTest("T05: Expected DuplicateRecordException was not thrown", report);
        } catch (DuplicateRecordException e) {
            assertCondition(e.getDuplicateId().equals("MC-101"),
                    "T05: Unchecked DuplicateRecordException thrown on duplicate ID", report);
        }

        // Test 5: Unchecked InvalidStateTransitionException
        try {
            MachineryAsset m2 = assets.findMachineById("MC-102");
            m2.updateStatus(MachineryAsset.STATUS_SOLD);
            m2.updateStatus(MachineryAsset.STATUS_READY_FOR_SALE);
            failTest("T06: Expected InvalidStateTransitionException", report);
        } catch (InvalidStateTransitionException e) {
            assertCondition(MachineryAsset.STATUS_SOLD.equals(e.getCurrentState()),
                    "T06: Unchecked InvalidStateTransitionException blocked SOLD->READY", report);
        } catch (ResourceNotFoundException e) {
            failTest("T06: Unexpected lookup failure", report);
        }

        // Test 6: Market Intelligence Valuation (500 kg iron scrap * Rs. 35 = Rs. 17,500)
        try {
            double estVal = market.calculateMaterialValuation("IRON SCRAP", 500.0);
            assertCondition(Math.abs(estVal - 17500.0) < 0.01,
                    "T07: Market valuation 500 kg Iron Scrap @ Rs. 35 = Rs. 17,500", report);
        } catch (ResourceNotFoundException | InvalidInputException e) {
            failTest("T07: Multi-catch unexpected error - " + e.getMessage(), report);
        }

        // Test 7: Smart Matching Engine with 2D Sector Affinity Matrix
        try {
            BuyerRequirement req = marketplace.findRequirementById("REQ-102");
            ArrayList<MatchResult> matches = matcher.findMatchesForRequirement(req, marketplace, assets, scrap);
            assertCondition(!matches.isEmpty() && "SC-101".equals(matches.get(0).getResourceId()),
                    "T08: SmartMatchingEngine matched REQ-102 (1000kg Iron) -> SC-101", report);
        } catch (ResourceNotFoundException e) {
            failTest("T08: Matching failed - " + e.getMessage(), report);
        }

        // Test 8: Sales Confirmation & Scrap Inventory Deduction + Invoice StringBuilder
        try {
            Enquiry scrapEnq = new Enquiry("ENQ-TEST", "BUY-203", "SEL-101", "SC-101",
                    200.0, 7000.0, "2026-11-25", "Test scrap purchase");
            sales.submitEnquiry(scrapEnq);
            SaleTransaction txn = sales.confirmOrderFromEnquiry(
                    "ENQ-TEST", "2026-11-25", "TRK-9901", assets, scrap);
            ScrapMaterial sc101 = scrap.findScrapById("SC-101");
            assertCondition(Math.abs(sc101.getWeightKg() - 1000.0) < 0.01
                            && txn.generateInvoiceSlip("Vindhya", "Bharat").contains("FORGELINK COMMERCIAL INVOICE"),
                    "T09: Sales confirmation deducted 200kg scrap & generated StringBuilder invoice", report);
        } catch (ResourceNotFoundException | InsufficientQuantityException | InvalidInputException e) {
            failTest("T09: Sales test failed - " + e.getMessage(), report);
        }

        // Test 9: InputValidator & String Pool checks
        try {
            InputValidator validator = new InputValidator(new java.util.Scanner(System.in));
            String validDate = validator.validateDateFormat("2026-11-25");
            assertCondition("2026-11-25".equals(validDate),
                    "T10: InputValidator date validation & Wrapper Character.isDigit", report);
            try {
                validator.validateDateFormat("25/11/2026");
                failTest("T11: Invalid date format should throw InvalidInputException", report);
            } catch (InvalidInputException expected) {
                assertCondition(true, "T11: InputValidator threw checked InvalidInputException", report);
            }
        } catch (InvalidInputException e) {
            failTest("T10: Valid date failed", report);
        }

        // Test 10: Collections & Reporting verification
        String dashboard = reports.buildExecutiveDashboard(assets, prod, scrap, marketplace, sales);
        String ageing = reports.buildInventoryAgeingReport(assets);
        assertCondition(dashboard.contains("FORGELINK EXECUTIVE") && ageing.contains("1. 0-30 Days"),
                "T12: ReportService dashboard & TreeMap ageing report generation", report);

        String unit1b = StringLabDemo.runUnit1BDemonstration();
        assertCondition(unit1b.contains("poolTag1 == heapTag           : false"),
                "T13: String Pool == vs .equals() diagnostic verified", report);

        report.append("----------------------------------------------------------------------\n");
        report.append(String.format("TOTAL TESTS: %d | PASSED: %d | FAILED: %d\n",
                passedCount + failedCount, passedCount, failedCount));
        report.append("======================================================================");
        return report.toString();
    }

    private static void assertCondition(boolean condition, String testName, StringBuilder report) {
        if (condition) {
            passedCount++;
            report.append("  [PASS] ").append(testName).append("\n");
        } else {
            failedCount++;
            report.append("  [FAIL] ").append(testName).append("\n");
        }
    }

    private static void failTest(String testName, StringBuilder report) {
        failedCount++;
        report.append("  [FAIL] ").append(testName).append("\n");
    }
}
