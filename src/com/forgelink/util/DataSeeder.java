package com.forgelink.util;

import com.forgelink.exception.ForgeLinkException;
import com.forgelink.model.BuyerProfile;
import com.forgelink.model.BuyerRequirement;
import com.forgelink.model.Enquiry;
import com.forgelink.model.MachineryAsset;
import com.forgelink.model.MarketPriceRecord;
import com.forgelink.model.ProductionBatch;
import com.forgelink.model.RawMaterial;
import com.forgelink.model.ScrapMaterial;
import com.forgelink.model.SellerProfile;
import com.forgelink.service.AssetManager;
import com.forgelink.service.MarketIntelligenceService;
import com.forgelink.service.MarketplaceService;
import com.forgelink.service.ProductionTracker;
import com.forgelink.service.SalesTransactionService;
import com.forgelink.service.ScrapManager;

/**
 * Populates realistic industrial sample records across all 8 ForgeLink modules at startup.
 * Syllabus: Unit 1A - Object Instantiation & Constructors; Unit 2A - Exception Handling during seeding.
 */
public class DataSeeder {

    public static void seedAll(
            AssetManager assetManager,
            ProductionTracker productionTracker,
            ScrapManager scrapManager,
            MarketIntelligenceService marketService,
            MarketplaceService marketplaceService,
            SalesTransactionService salesService) {

        try {
            // 1. Seed Market Intelligence Prices (distinguishing Live Reference vs Manual vs Indicative)
            marketService.registerInitialRate(new MarketPriceRecord(
                    "IRON SCRAP", 35.00, 33.50, "kg",
                    "National Metal Index", "2026-11-25 10:00", MarketPriceRecord.DATA_TYPE_LIVE));
            marketService.registerInitialRate(new MarketPriceRecord(
                    "MILD STEEL", 50.00, 48.20, "kg",
                    "SteelBench India", "2026-11-25 10:00", MarketPriceRecord.DATA_TYPE_LIVE));
            marketService.registerInitialRate(new MarketPriceRecord(
                    "STAINLESS STEEL", 149.00, 145.50, "kg",
                    "AlloyWatch Feed", "2026-11-25 09:45", MarketPriceRecord.DATA_TYPE_LIVE));
            marketService.registerInitialRate(new MarketPriceRecord(
                    "ALUMINIUM SCRAP", 174.00, 170.00, "kg",
                    "Plant Procurement Desk", "2026-11-24 17:30", MarketPriceRecord.DATA_TYPE_MANUAL));
            marketService.registerInitialRate(new MarketPriceRecord(
                    "COPPER SCRAP", 740.00, 725.00, "kg",
                    "Regional Scrap Guild", "2026-11-24 16:00", MarketPriceRecord.DATA_TYPE_INDICATIVE));

            // 2. Seed Sellers & Buyers
            SellerProfile sel1 = new SellerProfile("SEL-101", "Bharat Forge & Works", "Pune", "Rajesh Kulkarni", "9822011223");
            SellerProfile sel2 = new SellerProfile("SEL-102", "Kaveri Heavy Machines", "Coimbatore", "Meena Sundaram", "9842233445");
            marketplaceService.registerSeller(sel1);
            marketplaceService.registerSeller(sel2);

            BuyerProfile buy1 = new BuyerProfile("BUY-201", "Shakti Auto Components", "Chennai", "AUTOMOTIVE PARTS", "procure@shaktiauto.in");
            buy1.addPreferredCategory("CNC LATHE");
            buy1.addPreferredCategory("ALUMINIUM SCRAP");

            BuyerProfile buy2 = new BuyerProfile("BUY-202", "Deccan Steel Rolling", "Nagpur", "HEAVY ENGINEERING", "buying@deccanrolling.in");
            buy2.addPreferredCategory("ROLLING MACHINE");
            buy2.addPreferredCategory("IRON SCRAP");

            BuyerProfile buy3 = new BuyerProfile("BUY-203", "Vindhya Foundries Ltd", "Indore", "FOUNDRY & CASTING", "supply@vindhyafoundry.in");
            buy3.addPreferredCategory("IRON SCRAP");
            buy3.addPreferredCategory("MILD STEEL");

            marketplaceService.registerBuyer(buy1);
            marketplaceService.registerBuyer(buy2);
            marketplaceService.registerBuyer(buy3);

            // 3. Seed Raw Materials & Production Batches
            productionTracker.addRawMaterial(new RawMaterial(
                    "RM-101", "CRCA Mild Steel Sheets", "MILD STEEL",
                    5000.0, 62.0, "Tata Steel Depot", "2026-10-05"));
            productionTracker.addRawMaterial(new RawMaterial(
                    "RM-102", "Cast Iron Billets", "IRON",
                    4200.0, 48.0, "JSW Raw Metals", "2026-10-12"));
            productionTracker.addRawMaterial(new RawMaterial(
                    "RM-103", "6061 Aluminium Plates", "ALUMINIUM",
                    1500.0, 225.0, "Hindalco Industrial", "2026-11-01"));

            ProductionBatch b1 = new ProductionBatch("BATCH-01", "Rolling Mill Frame Line", "2026-10-10", "COMPLETED");
            ProductionBatch b2 = new ProductionBatch("BATCH-02", "Hydraulic Press Assembly", "2026-11-03", "COMPLETED");
            productionTracker.createBatch(b1);
            productionTracker.createBatch(b2);

            productionTracker.recordConsumption("BATCH-01", "RM-101", 2100.0);
            productionTracker.recordConsumption("BATCH-01", "RM-102", 1400.0);
            productionTracker.recordConsumption("BATCH-02", "RM-103", 650.0);

            // 4. Seed Finished Machinery Assets
            MachineryAsset m1 = new MachineryAsset(
                    "MC-101", "Industrial Rolling Machine", "Rolling Machine", "RM-450X",
                    45.0, "TPH", 820000.0, 1050000.0,
                    "2026-07-15", "2026-07-20", 132, "Bay-A2", "BATCH-01", "SEL-101");
            MachineryAsset m2 = new MachineryAsset(
                    "MC-102", "Hydraulic Forging Press", "Hydraulic Press", "HP-200T",
                    200.0, "Tons", 640000.0, 815000.0,
                    "2026-09-20", "2026-09-24", 66, "Bay-B1", "BATCH-02", "SEL-101");
            MachineryAsset m3 = new MachineryAsset(
                    "MC-103", "Precision CNC Lathe", "CNC Lathe", "CL-320Pro",
                    320.0, "mm", 490000.0, 625000.0,
                    "2026-11-08", "2026-11-10", 17, "Bay-C4", "BATCH-02", "SEL-102");
            MachineryAsset m4 = new MachineryAsset(
                    "MC-104", "Heavy Plate Shearing Unit", "Shearing Machine", "PS-12MM",
                    12.0, "mm", 310000.0, 395000.0,
                    "2026-11-18", "2026-11-22", 7, "Inspection Zone", "BATCH-01", "SEL-102",
                    MachineryAsset.STATUS_QUALITY_INSPECTION);

            assetManager.registerMachine(m1);
            assetManager.registerMachine(m2);
            assetManager.registerMachine(m3);
            assetManager.registerMachine(m4);

            b1.linkProducedMachine("MC-101");
            b1.linkProducedMachine("MC-104");
            b2.linkProducedMachine("MC-102");
            b2.linkProducedMachine("MC-103");
            sel1.addListedResource("MC-101");
            sel1.addListedResource("MC-102");
            sel2.addListedResource("MC-103");

            // 5. Seed Scrap & Surplus Material Lots
            ScrapMaterial s1 = new ScrapMaterial(
                    "SC-101", "Heavy Iron Boring & Turnings", "IRON SCRAP",
                    1200.0, 250.0, 35.00, "2026-10-18", "BATCH-01",
                    ScrapMaterial.MODE_RESALE, "Scrap Yard North", "SEL-101");
            ScrapMaterial s2 = new ScrapMaterial(
                    "SC-102", "CRCA Steel Sheet Offcuts", "MILD STEEL",
                    780.0, 400.0, 50.00, "2026-10-22", "BATCH-01",
                    ScrapMaterial.MODE_REUSE, "Remnant Rack 3", "SEL-101");
            ScrapMaterial s3 = new ScrapMaterial(
                    "SC-103", "6061 Aluminium Milling Chips", "ALUMINIUM SCRAP",
                    340.0, 90.0, 174.00, "2026-11-05", "BATCH-02",
                    ScrapMaterial.MODE_RESALE, "Non-Ferrous Bin 2", "SEL-102");

            scrapManager.registerScrap(s1);
            scrapManager.registerScrap(s2);
            scrapManager.registerScrap(s3);

            b1.linkGeneratedScrap("SC-101", 1200.0);
            b1.linkGeneratedScrap("SC-102", 780.0);
            b2.linkGeneratedScrap("SC-103", 340.0);
            sel1.addListedResource("SC-101");
            sel1.addListedResource("SC-102");
            sel2.addListedResource("SC-103");

            // 6. Seed Buyer Requirements & Initial Enquiry
            marketplaceService.postRequirement(new BuyerRequirement(
                    "REQ-101", "BUY-202", BuyerRequirement.TYPE_MACHINE,
                    "Rolling Machine", 42.0, 1100000.0, "HIGH"));
            marketplaceService.postRequirement(new BuyerRequirement(
                    "REQ-102", "BUY-203", BuyerRequirement.TYPE_SCRAP,
                    "IRON SCRAP", 1000.0, 38000.0, "MEDIUM"));
            marketplaceService.postRequirement(new BuyerRequirement(
                    "REQ-103", "BUY-201", BuyerRequirement.TYPE_MACHINE,
                    "CNC Lathe", 300.0, 650000.0, "HIGH"));

            Enquiry enq1 = new Enquiry(
                    "ENQ-101", "BUY-202", "SEL-101", "MC-101",
                    1.0, 1025000.0, "2026-11-23", "Requested 45 TPH rolling trial video.");
            enq1.updateStatus(Enquiry.STATUS_QUOTED);
            salesService.submitEnquiry(enq1);

        } catch (ForgeLinkException e) {
            System.out.println("Seeding error: " + e.getFormattedError());
        }
    }
}
