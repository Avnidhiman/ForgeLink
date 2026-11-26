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

## 2. Exact Syllabus Topic Mapping (Viva Reference)

### Unit 1A – Object-Oriented Programming and Java Fundamentals

| Syllabus Topic | Class(es) | Method(s) / Construct(s) |
| :--- | :--- | :--- |
| **OOP Concepts & Encapsulation** | `IndustrialResource`, `MachineryAsset`, `RawMaterial`, `Enquiry` | Private fields with public getters/setters and controlled mutation methods (`consumeMaterial()`, `applyDiscount()`). |
| **Classes and Objects** | All 38 classes across `model`, `service`, `util`, `app` | Object instantiation in `DataSeeder.seedAll()` and `ForgeLinkApp.main()`. |
| **Methods & Constructors (Overloading)** | `IndustrialResource`, `MachineryAsset` | Overloaded constructors in `IndustrialResource(...)` (3-arg & 7-arg) and `MachineryAsset(...)` (14-arg & 15-arg). |
| **`this` and `static` Keywords** | `IndustrialResource`, `ConsoleUI`, `MarketIntelligenceService` | `this(...)` constructor chaining, `this.field = field`, `static int totalResourcesCreated`, `static { ... }` block, `static` helper methods. |
| **Inheritance** | `MachineryAsset`, `ScrapMaterial`, `InvalidInputException`, `ResourceNotFoundException` | `extends IndustrialResource` using `super(...)` and `super.updateStatus(...)`; custom exceptions extending `ForgeLinkException` / `RuntimeException`. |
| **Polymorphism (Method Overloading)** | `MachineryAsset` | `applyDiscount(double discountPercent)` and `applyDiscount(double flatReduction, String reason)`. |
| **Polymorphism (Method Overriding)** | `MachineryAsset`, `ScrapMaterial`, `ReportService` | Overriding `calculateEstimatedValue()`, `toReportRow()`, `toDetailedCard()`, `calculateMatchScore()`. `ReportService.buildPolymorphicValuationAudit()` dispatches uniformly via `Valuable`. |
| **Abstraction and Interfaces** | `IndustrialResource`, `Valuable`, `Matchable`, `Reportable`, `StatusTrackable` | `abstract class IndustrialResource` with `abstract double calculateEstimatedValue()`; 4 clean interfaces in `com.forgelink.contract`. |
| **Object-Modelling** | `ProductionBatch`, `BuyerRequirement`, `Enquiry`, `SaleTransaction` | Real-world industrial relationships linking batches -> machines/scrap -> enquiries -> confirmed transactions. |

### Unit 1B – Arrays, Strings and Wrapper Classes

| Syllabus Topic | Class(es) | Method(s) / Construct(s) |
| :--- | :--- | :--- |
| **Multi-dimensional Arrays** | `MarketIntelligenceService`, `SmartMatchingEngine` | `double[][] quarterlyPriceMatrix` (`buildQuarterlyMatrixReport()`); `int[][] sectorAffinityMatrix` (`getAffinityBonus()`, `formatAffinityMatrix()`). |
| **String Immutability & String Pool** | `StringLabDemo` | `runUnit1BDemonstration()` demonstrates `concat()` immutability, `==` vs `.equals()` vs `.intern()` between literal pool strings and `new String(...)`. |
| **String Comparison, Searching & Manipulation** | `StringLabDemo`, `MachineryAsset`, `MarketplaceService`, `InputValidator` | `.equals()`, `.equalsIgnoreCase()`, `.compareTo()`, `.contains()`, `.indexOf()`, `.startsWith()`, `.substring()`, `.trim()`, `.toUpperCase()`, `.replace()`, `.split()`. |
| **String Formatting** | `MachineryAsset`, `MarketPriceRecord`, `ReportService`, `SaleTransaction` | `String.format(...)` tabular alignment and `System.out.printf(...)` in `MenuController`. |
| **`StringBuilder` and `StringBuffer`** | `SaleTransaction`, `ReportService`, `MarketIntelligenceService`, `AuditLogService` | `StringBuilder` in `generateInvoiceSlip()`, `buildExecutiveDashboard()`, `buildAsciiPriceChart()`; synchronized `StringBuffer` in `AuditLogService.logEvent()`. |
| **Wrapper Classes** | `InputValidator`, `StringLabDemo` | `Integer.valueOf`, `Integer.parseInt`, `Double.valueOf`, `Double.parseDouble`, `Double.compare`, `Boolean.TRUE/FALSE`, `Character.isDigit()`, `Character.isLetterOrDigit()`, autoboxing/unboxing. |

### Unit 2A – Exception Handling, Validation, Debugging & Testing

| Syllabus Topic | Class(es) | Method(s) / Construct(s) |
| :--- | :--- | :--- |
| **Checked Exceptions** | `ForgeLinkException`, `InvalidInputException`, `ResourceNotFoundException`, `InsufficientQuantityException` | Subclasses of `java.lang.Exception` enforcing compile-time handling. |
| **Unchecked Exceptions** | `DuplicateRecordException`, `InvalidStateTransitionException` | Subclasses of `java.lang.RuntimeException` for invariant violations. |
| **`try`, `catch`, `finally` & Multi-catch** | `ForgeLinkApp`, `MenuController`, `InputValidator`, `ForgeLinkTestSuite` | Top-level `try-catch-finally` (`scanner.close()`) in `ForgeLinkApp.main()`; multi-catch `catch (NumberFormatException \| InvalidInputException e)` in `InputValidator` and `catch (ResourceNotFoundException \| DuplicateRecordException \| ... e)` in `MenuController`. |
| **Exception Propagation (`throw` / `throws`)** | `RawMaterial`, `ProductionTracker`, `SalesTransactionService`, `MenuController` | `RawMaterial.consumeMaterial()` uses `throw`, `ProductionTracker.recordConsumption()` declares `throws` to propagate to `MenuController`. |
| **Input Validation** | `InputValidator` | `readIntInRange()`, `readPositiveDouble()`, `validateDateFormat()`, `readAlphanumericCode()`, `readYesNo()`. |
| **Debugging** | `AuditLogService`, `MenuController` | `AuditLogService.logEvent()` / `logError()` / `getRecentEvents()` inspected via Main Menu Option 8. |
| **Test Cases** | `ForgeLinkTestSuite` | `runAllTests()` executes 13 automated test assertions (T01–T13) covering every module, exception, collection, and String diagnostic. |

### Unit 2B – Collections Framework

| Collection | Class(es) | Why Chosen Here |
| :--- | :--- | :--- |
| **`ArrayList`** | `AssetManager`, `ProductionTracker`, `ScrapManager`, `SmartMatchingEngine`, `SalesTransactionService` | Fast indexed traversal and dynamic growth for machinery lists, scrap lots, matches, and transaction history. |
| **`LinkedList`** | `SalesTransactionService`, `AuditLogService` | O(1) FIFO queue operations (`addLast()`, `peekFirst()`, `remove()`) for `pendingEnquiryQueue`, and bounded `addFirst()`/`removeLast()` for recent audit logs. |
| **`HashSet`** | `ScrapManager`, `BuyerProfile` | Fast O(1) deduplication of tracked scrap material categories and buyer preferred categories. |
| **`LinkedHashSet`** | `SellerProfile` | Stores unique listed resource IDs per seller while preserving exact listing insertion order. |
| **`TreeSet`** | `AssetManager`, `MarketplaceService` | Automatically maintains alphabetically sorted unique machinery categories (`sortedCategories`) and active marketplace cities (`activeMarketplaceCities`). |
| **`HashMap`** | `AssetManager`, `ProductionTracker`, `ScrapManager`, `MarketplaceService`, `SalesTransactionService` | O(1) primary-key lookup by ID (`MC-101`, `RM-101`, `SC-101`, `BUY-201`, `ENQ-101`). |
| **`LinkedHashMap`** | `ProductionTracker`, `MarketIntelligenceService` | Preserves chronological insertion order of production batches (`batchMap`) and ordered display of the market price board (`currentRatesBoard`). |
| **`TreeMap`** | `AssetManager`, `ScrapManager`, `MarketIntelligenceService` | Keeps ageing buckets (`getAgeingBucketCounts()`), category-wise scrap weights (`getCategoryWiseWeightSummary()`), and price histories (`priceHistoryMap`) sorted by key. |

---

## 3. Package & File Structure (38 Classes)

```text
ForgeLinkOOP/
├── compile.bat
├── run.bat
├── test.bat
├── README.md
└── src/com/forgelink/
    ├── exception/   (6 classes: ForgeLinkException, InvalidInputException, ResourceNotFoundException,
    │                           InsufficientQuantityException, DuplicateRecordException, InvalidStateTransitionException)
    ├── contract/    (4 interfaces: Valuable, Matchable, Reportable, StatusTrackable)
    ├── model/       (12 classes: IndustrialResource, MachineryAsset, ScrapMaterial, RawMaterial, ProductionBatch,
    │                             MarketPriceRecord, SellerProfile, BuyerProfile, BuyerRequirement,
    │                             MatchResult, Enquiry, SaleTransaction)
    ├── service/     (9 classes: AuditLogService, AssetManager, ProductionTracker, ScrapManager,
    │                            MarketIntelligenceService, MarketplaceService, SmartMatchingEngine,
    │                            SalesTransactionService, ReportService)
    ├── util/        (5 classes: InputValidator, ConsoleUI, StringLabDemo, DataSeeder, ForgeLinkTestSuite)
    └── app/         (2 classes: MenuController, ForgeLinkApp)
```

---

## 4. How to Compile, Test, and Run

### Windows Batch Scripts
- **Run Interactive Application:** Double-click `run.bat` (or run `run.bat` in terminal).
- **Run Automated Test Suite (Unit 2A):** Double-click `test.bat` (or run `test.bat` in terminal).

### Manual Terminal Commands
```cmd
cd ForgeLinkOOP
compile.bat
java -cp bin com.forgelink.util.ForgeLinkTestSuite
java -cp bin com.forgelink.app.ForgeLinkApp
```
