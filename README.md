# FORGELINK – Industrial Asset, Material Exchange & Market Intelligence System

**Course:** Java Object-Oriented Programming (Unit 1 & Unit 2 Syllabus Edition)  
**Application Type:** Menu-Driven Pure Console Application (Zero SQL, Zero GUI, Zero External Frameworks)  
**Total Java Classes/Interfaces:** 38 meaningful classes across 6 packages  

---

## 1. Project Overview & Core Modules

ForgeLink unifies factory inventory, scrap recovery, market price intelligence, and B2B buyer-seller matching into one object-oriented console workflow:

1. **Module 1 – Industrial Asset Management (`AssetManager`, `MachineryAsset`):** Register finished machinery, track lifecycle states (`UNDER PRODUCTION`, `QUALITY INSPECTION`, `READY FOR SALE`, `RESERVED`, `SOLD`, `DISPATCHED`), monitor unsold ageing buckets, apply discounts, and value unsold machinery.
2. **Module 2 – Production & Material Tracking (`ProductionTracker`, `RawMaterial`, `ProductionBatch`):** Record incoming raw metals, track batch material consumption, and maintain production-to-machinery-to-scrap traceability.
3. **Module 3 – Scrap & Surplus Management (`ScrapManager`, `ScrapMaterial`):** Register metal scrap and reusable remnants, track `REUSE` / `RESALE` / `DISPOSAL` modes, sync with market rates, and calculate scrap recovery value.
4. **Module 4 – Material Market Intelligence (`MarketIntelligenceService`, `MarketPriceRecord`):** Display latest iron, steel, aluminium, and copper prices; distinguish `LIVE REFERENCE` vs `MANUAL ENTRY` vs `INDICATIVE` rates; display 2D quarterly trend matrices and ASCII price movement charts.
5. **Module 5 – Buyer & Seller Marketplace (`MarketplaceService`, `SellerProfile`, `BuyerProfile`, `BuyerRequirement`):** Manage seller/buyer directories, active cities, and procurement requirements, and search live machinery/scrap listings.
6. **Module 6 – Smart Matching & Recommendation Engine (`SmartMatchingEngine`, `MatchResult`):** Rule-based scoring using `Matchable` + a 2D `sectorAffinityMatrix` to rank compatible buyer-resource opportunities.
7. **Module 7 – Sales & Transaction Management (`SalesTransactionService`, `Enquiry`, `SaleTransaction`):** FIFO enquiry queue (`LinkedList`), quotation updates, order confirmation with automatic inventory/scrap deduction, dispatch tracking, and `StringBuilder` commercial invoice slips.
8. **Module 8 – Business Intelligence & Reports (`ReportService`):** Executive dashboard, inventory ageing report, material/scrap recovery summary, and polymorphic `Valuable` valuation audit.

---


compile.bat
java -cp bin com.forgelink.util.ForgeLinkTestSuite
java -cp bin com.forgelink.app.ForgeLinkApp
```
