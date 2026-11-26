package com.forgelink.app;

import com.forgelink.exception.DuplicateRecordException;
import com.forgelink.exception.InsufficientQuantityException;
import com.forgelink.exception.InvalidInputException;
import com.forgelink.exception.InvalidStateTransitionException;
import com.forgelink.exception.ResourceNotFoundException;
import com.forgelink.model.BuyerProfile;
import com.forgelink.model.BuyerRequirement;
import com.forgelink.model.Enquiry;
import com.forgelink.model.MachineryAsset;
import com.forgelink.model.MarketPriceRecord;
import com.forgelink.model.MatchResult;
import com.forgelink.model.ProductionBatch;
import com.forgelink.model.RawMaterial;
import com.forgelink.model.SaleTransaction;
import com.forgelink.model.ScrapMaterial;
import com.forgelink.model.SellerProfile;
import com.forgelink.service.AssetManager;
import com.forgelink.service.AuditLogService;
import com.forgelink.service.MarketIntelligenceService;
import com.forgelink.service.MarketplaceService;
import com.forgelink.service.ProductionTracker;
import com.forgelink.service.ReportService;
import com.forgelink.service.SalesTransactionService;
import com.forgelink.service.ScrapManager;
import com.forgelink.service.SmartMatchingEngine;
import com.forgelink.util.ConsoleUI;
import com.forgelink.util.ForgeLinkTestSuite;
import com.forgelink.util.InputValidator;
import com.forgelink.util.StringLabDemo;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Scanner;

/**
 * Interactive submenu controller dispatching operations across all 8 ForgeLink modules.
 * Syllabus: Unit 1A - Control statements, Polymorphism;
 *           Unit 2A - try-catch-finally, Multi-catch, Exception Handling;
 *           Unit 2B - Iterating Lists, Sets, Maps.
 */
public class MenuController {
    private Scanner scanner;
    private InputValidator validator;
    private AuditLogService auditLog;
    private AssetManager assetManager;
    private ProductionTracker productionTracker;
    private ScrapManager scrapManager;
    private MarketIntelligenceService marketService;
    private MarketplaceService marketplaceService;
    private SmartMatchingEngine matchingEngine;
    private SalesTransactionService salesService;
    private ReportService reportService;

    public MenuController(
            Scanner scanner,
            InputValidator validator,
            AuditLogService auditLog,
            AssetManager assetManager,
            ProductionTracker productionTracker,
            ScrapManager scrapManager,
            MarketIntelligenceService marketService,
            MarketplaceService marketplaceService,
            SmartMatchingEngine matchingEngine,
            SalesTransactionService salesService,
            ReportService reportService) {
        this.scanner = scanner;
        this.validator = validator;
        this.auditLog = auditLog;
        this.assetManager = assetManager;
        this.productionTracker = productionTracker;
        this.scrapManager = scrapManager;
        this.marketService = marketService;
        this.marketplaceService = marketplaceService;
        this.matchingEngine = matchingEngine;
        this.salesService = salesService;
        this.reportService = reportService;
    }

    // MODULE 1: Industrial Asset Management
    public void handleAssetMenu() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printSectionHeader("MODULE 1: INDUSTRIAL ASSET MANAGEMENT (MACHINERY)");
            System.out.println("  1. View All Machinery Inventory");
            System.out.println("  2. Register New Finished Machine");
            System.out.println("  3. Inspect Detailed Machine Card");
            System.out.println("  4. Update Machine Lifecycle Status");
            System.out.println("  5. View Ageing Machines (Unsold >= N Days)");
            System.out.println("  6. Apply Discount (Overloaded Methods Demo)");
            System.out.println("  0. Back to Main Menu");

            int choice = validator.readIntInRange("Select option: ", 0, 6);
            try {
                switch (choice) {
                    case 1:
                        ArrayList<MachineryAsset> list = assetManager.getAllMachines();
                        System.out.println(ConsoleUI.LINE_SINGLE);
                        System.out.println("ID       | NAME                   | CATEGORY       | CAPACITY      | AGE  | ASKING PRICE  | STATUS");
                        System.out.println(ConsoleUI.LINE_SINGLE);
                        for (int i = 0; i < list.size(); i++) {
                            System.out.println(list.get(i).toReportRow());
                        }
                        System.out.println(ConsoleUI.LINE_SINGLE);
                        System.out.println("Sorted Categories (TreeSet): " + assetManager.getSortedCategories());
                        System.out.printf("Total Unsold Machinery Value: Rs. %.2f%n", assetManager.calculateTotalUnsoldValue());
                        break;
                    case 2:
                        String id = validator.readAlphanumericCode("Machine ID (e.g., MC-105): ");
                        String name = validator.readNonEmptyString("Machine Name: ");
                        String cat = validator.readNonEmptyString("Category (e.g., CNC Lathe): ");
                        String model = validator.readNonEmptyString("Model Number: ");
                        double capVal = validator.readPositiveDouble("Capacity Value: ");
                        String capUnit = validator.readNonEmptyString("Capacity Unit (e.g., Tons/TPH/mm): ");
                        double cost = validator.readPositiveDouble("Manufacturing Cost (Rs.): ");
                        double price = validator.readPositiveDouble("Asking Price (Rs.): ");
                        String mfgDate = validator.readDateString("Manufacturing Date");
                        String inspDate = validator.readDateString("Inspection Date");
                        int days = validator.readIntInRange("Days Unsold so far: ", 0, 3650);
                        String loc = validator.readNonEmptyString("Storage Location: ");
                        String batchId = validator.readAlphanumericCode("Production Batch ID: ");
                        String sellerId = validator.readAlphanumericCode("Seller ID: ");

                        MachineryAsset newMachine = new MachineryAsset(
                                id, name, cat, model, capVal, capUnit, cost, price,
                                mfgDate, inspDate, days, loc, batchId, sellerId);
                        assetManager.registerMachine(newMachine);
                        ConsoleUI.printSuccess("Machine " + id + " registered successfully.");
                        break;
                    case 3:
                        String findId = validator.readAlphanumericCode("Enter Machine ID: ");
                        System.out.println(assetManager.findMachineById(findId).toDetailedCard());
                        break;
                    case 4:
                        String updId = validator.readAlphanumericCode("Enter Machine ID: ");
                        System.out.println("Allowed Statuses: UNDER PRODUCTION, QUALITY INSPECTION, READY FOR SALE, RESERVED, SOLD, DISPATCHED");
                        String st = validator.readNonEmptyString("New Status: ");
                        assetManager.updateMachineStatus(updId, st);
                        ConsoleUI.printSuccess("Status updated.");
                        break;
                    case 5:
                        int threshold = validator.readIntInRange("Minimum unsold days threshold: ", 0, 2000);
                        ArrayList<MachineryAsset> aged = assetManager.getAgeingMachines(threshold);
                        if (aged.isEmpty()) {
                            System.out.println("No available machines unsold for >= " + threshold + " days.");
                        } else {
                            for (int i = 0; i < aged.size(); i++) {
                                System.out.println(aged.get(i).toReportRow());
                            }
                        }
                        break;
                    case 6:
                        String discId = validator.readAlphanumericCode("Enter Machine ID: ");
                        MachineryAsset target = assetManager.findMachineById(discId);
                        int mode = validator.readIntInRange("1 = % Discount, 2 = Flat Discount with Reason: ", 1, 2);
                        if (mode == 1) {
                            double pct = validator.readPositiveDouble("Discount % (1-79): ");
                            target.applyDiscount(pct);
                            ConsoleUI.printSuccess(String.format("Updated asking price: Rs. %.2f", target.getAskingPrice()));
                        } else {
                            double flat = validator.readPositiveDouble("Flat Reduction (Rs.): ");
                            String reason = validator.readNonEmptyString("Reason: ");
                            ConsoleUI.printSuccess(target.applyDiscount(flat, reason));
                        }
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        break;
                }
            } catch (ResourceNotFoundException | DuplicateRecordException | InvalidStateTransitionException e) {
                auditLog.logError("ASSET-MENU", e.getMessage());
                ConsoleUI.printError(e.getMessage());
            }
            if (!back) {
                ConsoleUI.pause(scanner);
            }
        }
    }

    // MODULE 2: Production & Material Tracking
    public void handleProductionMenu() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printSectionHeader("MODULE 2: PRODUCTION & MATERIAL TRACKING");
            System.out.println("  1. View Raw Material Inventory");
            System.out.println("  2. Register Incoming Raw Material");
            System.out.println("  3. View Production Batches & Traceability");
            System.out.println("  4. Create New Production Batch");
            System.out.println("  5. Record Material Consumption for Batch");
            System.out.println("  0. Back to Main Menu");

            int choice = validator.readIntInRange("Select option: ", 0, 5);
            try {
                switch (choice) {
                    case 1:
                        ArrayList<RawMaterial> rms = productionTracker.getAllRawMaterials();
                        System.out.println("ID       | MATERIAL NAME        | CATEGORY     | INITIAL   | CONSUMED  | REMAINING | UNIT COST");
                        System.out.println(ConsoleUI.LINE_SINGLE);
                        for (int i = 0; i < rms.size(); i++) {
                            System.out.println(rms.get(i).toReportRow());
                        }
                        System.out.printf("Remaining Raw Stock Value: Rs. %.2f%n",
                                productionTracker.calculateRemainingRawStockValue());
                        break;
                    case 2:
                        String id = validator.readAlphanumericCode("Raw Material ID (e.g., RM-104): ");
                        String name = validator.readNonEmptyString("Material Name: ");
                        String cat = validator.readNonEmptyString("Category (e.g., MILD STEEL): ");
                        double qty = validator.readPositiveDouble("Quantity (kg): ");
                        double cost = validator.readPositiveDouble("Purchase Cost per kg (Rs.): ");
                        String sup = validator.readNonEmptyString("Supplier Name: ");
                        String date = validator.readDateString("Received Date");
                        productionTracker.addRawMaterial(new RawMaterial(id, name, cat, qty, cost, sup, date));
                        ConsoleUI.printSuccess("Raw material " + id + " registered.");
                        break;
                    case 3:
                        ArrayList<ProductionBatch> batches = productionTracker.getAllBatches();
                        for (int i = 0; i < batches.size(); i++) {
                            System.out.println(batches.get(i).toDetailedCard());
                            System.out.println(ConsoleUI.LINE_SINGLE);
                        }
                        break;
                    case 4:
                        String bId = validator.readAlphanumericCode("Batch ID (e.g., BATCH-03): ");
                        String bName = validator.readNonEmptyString("Batch Description: ");
                        String start = validator.readDateString("Start Date");
                        productionTracker.createBatch(new ProductionBatch(bId, bName, start, "ACTIVE"));
                        ConsoleUI.printSuccess("Production batch " + bId + " created.");
                        break;
                    case 5:
                        String batchId = validator.readAlphanumericCode("Batch ID: ");
                        String matId = validator.readAlphanumericCode("Raw Material ID: ");
                        double consKg = validator.readPositiveDouble("Quantity to Consume (kg): ");
                        productionTracker.recordConsumption(batchId, matId, consKg);
                        ConsoleUI.printSuccess("Recorded consumption of " + consKg + " kg from " + matId + " into " + batchId);
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        break;
                }
            } catch (ResourceNotFoundException | InsufficientQuantityException | DuplicateRecordException e) {
                auditLog.logError("PROD-MENU", e.getMessage());
                ConsoleUI.printError(e.getMessage());
            }
            if (!back) {
                ConsoleUI.pause(scanner);
            }
        }
    }

    // MODULE 3: Scrap & Surplus Management
    public void handleScrapMenu() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printSectionHeader("MODULE 3: SCRAP & SURPLUS MANAGEMENT");
            System.out.println("  1. View All Scrap & Remnant Lots");
            System.out.println("  2. Register Generated Scrap Lot");
            System.out.println("  3. Record Scrap Sale / Internal Reuse");
            System.out.println("  4. Sync Scrap Lot Rates with Current Market Rates");
            System.out.println("  5. View Category-Wise Scrap Report");
            System.out.println("  0. Back to Main Menu");

            int choice = validator.readIntInRange("Select option: ", 0, 5);
            try {
                switch (choice) {
                    case 1:
                        ArrayList<ScrapMaterial> list = scrapManager.getAllScrap();
                        System.out.println("ID       | SCRAP NAME           | CATEGORY     | TOTAL WT    | REUSABLE   | RATE/KG  | EST VALUE    | STATUS");
                        System.out.println(ConsoleUI.LINE_SINGLE);
                        for (int i = 0; i < list.size(); i++) {
                            System.out.println(list.get(i).toReportRow());
                        }
                        System.out.println("Tracked Material Categories (HashSet): " + scrapManager.getUniqueMaterialTypes());
                        break;
                    case 2:
                        String id = validator.readAlphanumericCode("Scrap Lot ID (e.g., SC-104): ");
                        String name = validator.readNonEmptyString("Scrap Description: ");
                        String cat = validator.readNonEmptyString("Material Category (e.g., IRON SCRAP): ");
                        double wt = validator.readPositiveDouble("Total Weight (kg): ");
                        double reuseWt = validator.readNonNegativeDouble("Reusable Remnant Weight (kg): ");
                        if (reuseWt > wt) {
                            reuseWt = wt;
                        }
                        double rate = validator.readPositiveDouble("Reference Rate per kg (Rs.): ");
                        String date = validator.readDateString("Generation Date");
                        String batchId = validator.readAlphanumericCode("Source Batch ID: ");
                        String mode = validator.readNonEmptyString("Intended Mode (REUSE/RESALE/DISPOSAL): ");
                        String yard = validator.readNonEmptyString("Storage Yard: ");
                        String sellerId = validator.readAlphanumericCode("Seller ID: ");

                        ScrapMaterial sc = new ScrapMaterial(id, name, cat, wt, reuseWt, rate, date, batchId, mode, yard, sellerId);
                        scrapManager.registerScrap(sc);
                        try {
                            productionTracker.findBatchById(batchId).linkGeneratedScrap(id, wt);
                        } catch (ResourceNotFoundException ignored) {
                            // Batch linking is optional if external scrap lot
                        }
                        ConsoleUI.printSuccess("Scrap lot " + id + " registered.");
                        break;
                    case 3:
                        String sId = validator.readAlphanumericCode("Scrap Lot ID: ");
                        double reqKg = validator.readPositiveDouble("Weight to Sell/Reuse (kg): ");
                        double saleRate = validator.readPositiveDouble("Rate per kg (Rs.): ");
                        String dispMode = validator.readNonEmptyString("Mode (REUSE / RESALE / DISPOSAL): ");
                        double recovered = scrapManager.processScrapSaleOrReuse(sId, reqKg, saleRate, dispMode);
                        ConsoleUI.printSuccess(String.format("Processed %.1f kg. Recovered Value: Rs. %.2f", reqKg, recovered));
                        break;
                    case 4:
                        ArrayList<MarketPriceRecord> rates = marketService.getAllRates();
                        for (int i = 0; i < rates.size(); i++) {
                            MarketPriceRecord r = rates.get(i);
                            scrapManager.syncRateWithMarket(r.getMaterialType(), r.getPricePerKg());
                        }
                        ConsoleUI.printSuccess("Scrap lot valuations synced with latest Market Intelligence rates.");
                        break;
                    case 5:
                        System.out.println(reportService.buildMaterialAndScrapReport(productionTracker, scrapManager));
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        break;
                }
            } catch (ResourceNotFoundException | InsufficientQuantityException | DuplicateRecordException e) {
                auditLog.logError("SCRAP-MENU", e.getMessage());
                ConsoleUI.printError(e.getMessage());
            }
            if (!back) {
                ConsoleUI.pause(scanner);
            }
        }
    }

    // MODULE 4: Material Market Intelligence
    public void handleMarketMenu() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printSectionHeader("MODULE 4: MATERIAL MARKET INTELLIGENCE");
            System.out.println("  1. View Latest Iron, Steel & Scrap Price Board");
            System.out.println("  2. Update Material Market Rate (Live vs Manual Entry)");
            System.out.println("  3. View 2D Quarterly Market Price Trend Matrix");
            System.out.println("  4. View ASCII Price Movement Chart");
            System.out.println("  5. Calculate Material Value Estimator");
            System.out.println("  0. Back to Main Menu");

            int choice = validator.readIntInRange("Select option: ", 0, 5);
            try {
                switch (choice) {
                    case 1:
                        ArrayList<MarketPriceRecord> rates = marketService.getAllRates();
                        System.out.println("MATERIAL         | RATE            | CHANGE   | DATA SOURCE TYPE | PROVIDER             | LAST UPDATED");
                        System.out.println(ConsoleUI.LINE_SINGLE);
                        for (int i = 0; i < rates.size(); i++) {
                            System.out.println(rates.get(i).toReportRow());
                        }
                        break;
                    case 2:
                        String mat = validator.readNonEmptyString("Material Name (e.g., IRON SCRAP): ");
                        double newRate = validator.readPositiveDouble("New Rate per kg (Rs.): ");
                        String src = validator.readNonEmptyString("Price Source Name: ");
                        String ts = validator.readNonEmptyString("Timestamp (e.g., 2026-11-25 14:30): ");
                        boolean isLive = validator.readYesNo("Is this from an authorized live feed?");
                        marketService.updateMarketRate(mat, newRate, src, ts, isLive);
                        ConsoleUI.printSuccess("Market rate updated for " + mat.toUpperCase());
                        break;
                    case 3:
                        System.out.println(marketService.buildQuarterlyMatrixReport());
                        break;
                    case 4:
                        String chartMat = validator.readNonEmptyString("Material Name for Chart (e.g., IRON SCRAP): ");
                        System.out.println(marketService.buildAsciiPriceChart(chartMat));
                        break;
                    case 5:
                        String evalMat = validator.readNonEmptyString("Material Name (e.g., IRON SCRAP): ");
                        double wt = validator.readPositiveDouble("Weight (kg): ");
                        MarketPriceRecord rec = marketService.getRateRecord(evalMat);
                        double val = marketService.calculateMaterialValuation(evalMat, wt);
                        System.out.printf("  %.2f kg of %s @ Rs. %.2f/kg [%s] = Rs. %.2f%n",
                                wt, rec.getMaterialType(), rec.getPricePerKg(), rec.getDataNature(), val);
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        break;
                }
            } catch (ResourceNotFoundException | InvalidInputException e) {
                auditLog.logError("MARKET-MENU", e.getMessage());
                ConsoleUI.printError(e.getMessage());
            }
            if (!back) {
                ConsoleUI.pause(scanner);
            }
        }
    }

    // MODULE 5 & 6: B2B Marketplace & Smart Matching Engine
    public void handleMarketplaceAndMatchingMenu() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printSectionHeader("MODULES 5 & 6: B2B MARKETPLACE & SMART MATCHING ENGINE");
            System.out.println("  1. View Registered Sellers & Buyers");
            System.out.println("  2. Register New Seller Profile");
            System.out.println("  3. Register New Buyer Profile");
            System.out.println("  4. Post Buyer Procurement Requirement");
            System.out.println("  5. Search Available Machines & Scrap Listings");
            System.out.println("  6. Run Smart Matching Engine (All Open Requirements)");
            System.out.println("  7. View 2D Sector-Resource Affinity Matrix");
            System.out.println("  0. Back to Main Menu");

            int choice = validator.readIntInRange("Select option: ", 0, 7);
            try {
                switch (choice) {
                    case 1:
                        ConsoleUI.printSubHeader("Registered Sellers");
                        ArrayList<SellerProfile> sellers = marketplaceService.getAllSellers();
                        for (int i = 0; i < sellers.size(); i++) {
                            System.out.println("  " + sellers.get(i).toReportRow());
                        }
                        ConsoleUI.printSubHeader("Registered Buyers");
                        ArrayList<BuyerProfile> buyers = marketplaceService.getAllBuyers();
                        for (int i = 0; i < buyers.size(); i++) {
                            System.out.println("  " + buyers.get(i).toReportRow());
                        }
                        System.out.println("\nActive Marketplace Cities (TreeSet): " + marketplaceService.getActiveMarketplaceCities());
                        break;
                    case 2:
                        String sId = validator.readAlphanumericCode("Seller ID (e.g., SEL-103): ");
                        String sName = validator.readNonEmptyString("Company Name: ");
                        String sCity = validator.readNonEmptyString("City: ");
                        String contact = validator.readNonEmptyString("Contact Person: ");
                        String phone = validator.readNonEmptyString("Phone: ");
                        marketplaceService.registerSeller(new SellerProfile(sId, sName, sCity, contact, phone));
                        ConsoleUI.printSuccess("Seller " + sId + " registered.");
                        break;
                    case 3:
                        String bId = validator.readAlphanumericCode("Buyer ID (e.g., BUY-204): ");
                        String bName = validator.readNonEmptyString("Company Name: ");
                        String bCity = validator.readNonEmptyString("City: ");
                        String sector = validator.readNonEmptyString("Sector (METAL FABRICATION / AUTOMOTIVE PARTS / FOUNDRY & CASTING / HEAVY ENGINEERING): ");
                        String email = validator.readNonEmptyString("Contact Email: ");
                        BuyerProfile bp = new BuyerProfile(bId, bName, bCity, sector, email);
                        String pref = validator.readNonEmptyString("Primary Preferred Category: ");
                        bp.addPreferredCategory(pref);
                        marketplaceService.registerBuyer(bp);
                        ConsoleUI.printSuccess("Buyer " + bId + " registered.");
                        break;
                    case 4:
                        String reqId = validator.readAlphanumericCode("Requirement ID (e.g., REQ-104): ");
                        String reqBuyer = validator.readAlphanumericCode("Registered Buyer ID: ");
                        String reqType = validator.readNonEmptyString("Type (MACHINE or SCRAP): ");
                        String targetCat = validator.readNonEmptyString("Required Machine/Material Category: ");
                        double qtyOrCap = validator.readPositiveDouble("Required Capacity or Weight (kg): ");
                        double budget = validator.readPositiveDouble("Maximum Budget (Rs.): ");
                        String urgency = validator.readNonEmptyString("Urgency (HIGH / MEDIUM / LOW): ");
                        marketplaceService.postRequirement(new BuyerRequirement(reqId, reqBuyer, reqType, targetCat, qtyOrCap, budget, urgency));
                        ConsoleUI.printSuccess("Requirement " + reqId + " posted.");
                        break;
                    case 5:
                        String kw = validator.readNonEmptyString("Enter keyword (or 'ALL'): ");
                        String search = "ALL".equalsIgnoreCase(kw) ? "" : kw;
                        ConsoleUI.printSubHeader("Matching Machinery Listings");
                        ArrayList<MachineryAsset> mHits = marketplaceService.searchAvailableMachines(search, assetManager);
                        for (int i = 0; i < mHits.size(); i++) {
                            System.out.println("  " + mHits.get(i).getListingSummary());
                        }
                        ConsoleUI.printSubHeader("Matching Scrap Listings");
                        ArrayList<ScrapMaterial> sHits = marketplaceService.searchAvailableScrap(search, 0.0, scrapManager);
                        for (int i = 0; i < sHits.size(); i++) {
                            System.out.println("  " + sHits.get(i).getListingSummary());
                        }
                        break;
                    case 6:
                        ArrayList<MatchResult> matches = matchingEngine.runGlobalMatchScan(marketplaceService, assetManager, scrapManager);
                        ConsoleUI.printSubHeader("Smart Match Recommendations (Ranked by Compatibility Score)");
                        if (matches.isEmpty()) {
                            System.out.println("  No matches exceeded minimum compatibility score.");
                        } else {
                            System.out.println("REQ ID   | BUYER    | RES ID   | RESOURCE TITLE         | SCORE | EST DEAL VALUE | REASON");
                            System.out.println(ConsoleUI.LINE_SINGLE);
                            for (int i = 0; i < matches.size(); i++) {
                                System.out.println(matches.get(i).toReportRow());
                            }
                        }
                        break;
                    case 7:
                        System.out.println(matchingEngine.formatAffinityMatrix());
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        break;
                }
            } catch (ResourceNotFoundException | DuplicateRecordException e) {
                auditLog.logError("MARKETPLACE", e.getMessage());
                ConsoleUI.printError(e.getMessage());
            }
            if (!back) {
                ConsoleUI.pause(scanner);
            }
        }
    }

    // MODULE 7: Sales & Transaction Management
    public void handleSalesMenu() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printSectionHeader("MODULE 7: SALES, ENQUIRIES & TRANSACTION MANAGEMENT");
            System.out.println("  1. View All Enquiries & Pending FIFO Queue");
            System.out.println("  2. Submit New Buyer Enquiry");
            System.out.println("  3. Update Quotation / Negotiation Status");
            System.out.println("  4. Confirm Order & Generate Invoice (Updates Inventory)");
            System.out.println("  5. View Confirmed Transactions & Update Dispatch");
            System.out.println("  0. Back to Main Menu");

            int choice = validator.readIntInRange("Select option: ", 0, 5);
            try {
                switch (choice) {
                    case 1:
                        ArrayList<Enquiry> all = salesService.getAllEnquiries();
                        System.out.println("ENQ ID   | BUYER    | SELLER   | RES ID   | QTY/UNIT | QUOTED PRICE  | STATUS       | DATE");
                        System.out.println(ConsoleUI.LINE_SINGLE);
                        for (int i = 0; i < all.size(); i++) {
                            System.out.println(all.get(i).toReportRow());
                        }
                        Enquiry next = salesService.peekNextPendingEnquiry();
                        System.out.println("Next in FIFO Queue (LinkedList): " + (next != null ? next.getEnquiryId() : "Queue Empty"));
                        break;
                    case 2:
                        String eId = validator.readAlphanumericCode("Enquiry ID (e.g., ENQ-102): ");
                        String buyerId = validator.readAlphanumericCode("Buyer ID: ");
                        marketplaceService.findBuyerById(buyerId);
                        String sellerId = validator.readAlphanumericCode("Seller ID: ");
                        marketplaceService.findSellerById(sellerId);
                        String resId = validator.readAlphanumericCode("Resource ID (MC-... or SC-...): ");
                        double qty = validator.readPositiveDouble("Requested Qty (1 for machine, kg for scrap): ");
                        double quote = validator.readPositiveDouble("Initial Proposed Price (Rs.): ");
                        String date = validator.readDateString("Enquiry Date");
                        String notes = validator.readNonEmptyString("Notes: ");
                        salesService.submitEnquiry(new Enquiry(eId, buyerId, sellerId, resId, qty, quote, date, notes));
                        ConsoleUI.printSuccess("Enquiry " + eId + " queued.");
                        break;
                    case 3:
                        String uId = validator.readAlphanumericCode("Enquiry ID: ");
                        double newQuote = validator.readPositiveDouble("Revised Quote (Rs.): ");
                        String newStatus = validator.readNonEmptyString("Status (QUOTED / NEGOTIATING / REJECTED): ");
                        String note = validator.readNonEmptyString("Negotiation Note: ");
                        salesService.updateQuotationAndStatus(uId, newQuote, newStatus, note);
                        ConsoleUI.printSuccess("Enquiry " + uId + " updated.");
                        break;
                    case 4:
                        String confId = validator.readAlphanumericCode("Enquiry ID to Confirm: ");
                        String tDate = validator.readDateString("Transaction Date");
                        String trk = validator.readNonEmptyString("Dispatch / Tracking Reference: ");
                        SaleTransaction txn = salesService.confirmOrderFromEnquiry(
                                confId, tDate, trk, assetManager, scrapManager);
                        String bName = marketplaceService.findBuyerById(txn.getBuyerId()).getCompanyName();
                        String sName = marketplaceService.findSellerById(txn.getSellerId()).getCompanyName();
                        System.out.println(txn.generateInvoiceSlip(bName, sName));
                        break;
                    case 5:
                        ArrayList<SaleTransaction> txns = salesService.getAllTransactions();
                        if (txns.isEmpty()) {
                            System.out.println("No confirmed sales transactions yet.");
                        } else {
                            for (int i = 0; i < txns.size(); i++) {
                                System.out.println(txns.get(i).toReportRow());
                            }
                            if (validator.readYesNo("Do you want to update dispatch status for a transaction?")) {
                                String tId = validator.readAlphanumericCode("Transaction ID: ");
                                String dStatus = validator.readNonEmptyString("New Dispatch Status (IN TRANSIT / DISPATCHED / DELIVERED): ");
                                String ref = validator.readNonEmptyString("Updated Tracking Ref: ");
                                salesService.updateDispatchStatus(tId, dStatus, ref, assetManager);
                                ConsoleUI.printSuccess("Dispatch updated for " + tId);
                            }
                        }
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        break;
                }
            } catch (ResourceNotFoundException | InsufficientQuantityException | InvalidInputException | DuplicateRecordException e) {
                auditLog.logError("SALES-MENU", e.getMessage());
                ConsoleUI.printError(e.getMessage());
            }
            if (!back) {
                ConsoleUI.pause(scanner);
            }
        }
    }

    // MODULE 8: Business Intelligence & Reports
    public void handleReportsMenu() {
        ConsoleUI.printSectionHeader("MODULE 8: BUSINESS INTELLIGENCE & VALUE RECOVERY REPORTS");
        System.out.println(reportService.buildExecutiveDashboard(
                assetManager, productionTracker, scrapManager, marketplaceService, salesService));
        System.out.println();
        System.out.println(reportService.buildInventoryAgeingReport(assetManager));
        System.out.println();
        System.out.println(reportService.buildPolymorphicValuationAudit(assetManager, productionTracker, scrapManager));
        ConsoleUI.pause(scanner);
    }

    // UNIT 1B & DEBUGGING DIAGNOSTICS
    public void handleDiagnosticsAndAuditMenu() {
        ConsoleUI.printSectionHeader("UNIT 1B STRING/WRAPPER LAB & AUDIT LOG");
        System.out.println(StringLabDemo.runUnit1BDemonstration());
        ConsoleUI.printSubHeader("Recent Audit Events (LinkedList + StringBuffer)");
        LinkedList<String> events = auditLog.getRecentEvents();
        for (int i = 0; i < events.size(); i++) {
            System.out.println("  " + events.get(i));
        }
        ConsoleUI.pause(scanner);
    }

    // UNIT 2A SELF-TEST RUNNER
    public void handleTestSuiteRun() {
        ConsoleUI.printSectionHeader("AUTOMATED SYSTEM TEST CASES (UNIT 2A)");
        System.out.println(ForgeLinkTestSuite.runAllTests());
        ConsoleUI.pause(scanner);
    }
}
