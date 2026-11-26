package com.forgelink.app;

import com.forgelink.exception.DuplicateRecordException;
import com.forgelink.exception.InvalidInputException;
import com.forgelink.model.User;
import com.forgelink.service.AssetManager;
import com.forgelink.service.AuditLogService;
import com.forgelink.service.AuthenticationService;
import com.forgelink.service.MarketIntelligenceService;
import com.forgelink.service.MarketplaceService;
import com.forgelink.service.ProductionTracker;
import com.forgelink.service.ReportService;
import com.forgelink.service.SalesTransactionService;
import com.forgelink.service.ScrapManager;
import com.forgelink.service.SmartMatchingEngine;
import com.forgelink.service.UserRepository;
import com.forgelink.util.ConsoleUI;
import com.forgelink.util.DataSeeder;
import com.forgelink.util.InputValidator;
import java.util.Scanner;

/**
 * Main entry point for the ForgeLink Console Application.
 *
 * Application flow (enhanced with authentication):
 *   Startup
 *     → Banner + all 8 service objects created + sample data seeded  (unchanged)
 *     → Authentication Menu  (NEW — login / register / guest / exit)
 *     → Successful login     → Dashboard.show()  → role-based submenu
 *     → Logout               → back to Authentication Menu
 *     → Guest access         → original full Main Menu (all 8 modules, unchanged)
 *     → Exit                 → scanner closed
 *
 * Syllabus:
 *   Unit 1A - Application entry point, Object Composition (all services wired here);
 *   Unit 2A - Top-level try-catch-finally (scanner.close()), Exception propagation;
 *   NEW: File Handling demonstration via UserRepository (Serialization / Deserialization).
 */
public class ForgeLinkApp {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        try {
            // ── Original 8-module services (completely unchanged) ─────────
            InputValidator validator = new InputValidator(scanner);
            AuditLogService auditLog = new AuditLogService();
            AssetManager assetManager = new AssetManager(auditLog);
            ProductionTracker productionTracker = new ProductionTracker(auditLog);
            ScrapManager scrapManager = new ScrapManager(auditLog);
            MarketIntelligenceService marketService = new MarketIntelligenceService(auditLog);
            MarketplaceService marketplaceService = new MarketplaceService(auditLog);
            SmartMatchingEngine matchingEngine = new SmartMatchingEngine(auditLog);
            SalesTransactionService salesService = new SalesTransactionService(auditLog);
            ReportService reportService = new ReportService();

            DataSeeder.seedAll(
                    assetManager, productionTracker, scrapManager,
                    marketService, marketplaceService, salesService);

            MenuController controller = new MenuController(
                    scanner, validator, auditLog,
                    assetManager, productionTracker, scrapManager,
                    marketService, marketplaceService, matchingEngine,
                    salesService, reportService);

            // ── NEW: Authentication services ──────────────────────────────
            UserRepository userRepo = new UserRepository();
            AuthenticationService authService = new AuthenticationService(userRepo);
            Dashboard dashboard = new Dashboard(controller, authService, scanner, validator);

            // ── Banner (unchanged) ────────────────────────────────────────
            ConsoleUI.printBanner();

            // ── Authentication loop ───────────────────────────────────────
            boolean appRunning = true;
            while (appRunning) {
                printAuthMenu(authService.getRegisteredUserCount());
                int choice = validator.readIntInRange("Enter choice (0-3): ", 0, 3);
                switch (choice) {
                    case 1:
                        handleLogin(scanner, validator, authService, dashboard);
                        break;
                    case 2:
                        handleRegister(scanner, validator, authService);
                        break;
                    case 3:
                        // Guest / Admin access — original full Main Menu (all 8 modules)
                        runGuestMenu(controller, validator, scanner);
                        break;
                    case 0:
                        appRunning = false;
                        System.out.println("\nThank you for using ForgeLink. Exiting safely...");
                        break;
                    default:
                        break;
                }
            }

        } catch (Exception unexpected) {
            System.out.println("Unexpected application error: " + unexpected.getMessage());
        } finally {
            scanner.close();   // always released — demonstrates try-catch-finally (Unit 2A)
        }
    }

    // ── Authentication Menu ───────────────────────────────────────────────

    private static void printAuthMenu(int registeredCount) {
        ConsoleUI.printSectionHeader("FORGELINK  —  AUTHENTICATION GATEWAY");
        System.out.println("  Registered Accounts : " + registeredCount);
        System.out.println(ConsoleUI.LINE_SINGLE);
        System.out.println("  1. Login to Your Account");
        System.out.println("  2. Register New Account  (Buyer / Seller / Buyer & Seller)");
        System.out.println("  3. Continue as Guest  (Full System Access — no login required)");
        System.out.println("  0. Exit Application");
        System.out.println(ConsoleUI.LINE_SINGLE);
    }

    // ── Login Flow ────────────────────────────────────────────────────────

    private static void handleLogin(Scanner scanner, InputValidator validator,
                                    AuthenticationService authService,
                                    Dashboard dashboard) {
        ConsoleUI.printSectionHeader("USER LOGIN");
        try {
            System.out.print("  Username : ");
            String username = scanner.nextLine().trim();
            System.out.print("  Password : ");
            String password = scanner.nextLine();   // read raw (not trimmed — spaces valid in passwords)

            User user = authService.login(username, password);
            System.out.println();
            ConsoleUI.printSuccess("Welcome back, " + user.getFullName()
                    + "!  Logged in as: " + user.getRoleLabel().toUpperCase());
            System.out.println("  " + user.getProfileSummary());
            System.out.println();

            // ── Active session: show role-based dashboard until user logs out ──
            dashboard.show();

            // Dashboard returned (user chose Logout) — clear server-side session
            authService.logout();
            System.out.println();
            ConsoleUI.printSuccess("You have been logged out successfully. See you again!");

        } catch (InvalidInputException e) {
            ConsoleUI.printError("Login failed: " + e.getMessage());
        }
        ConsoleUI.pause(scanner);
    }

    // ── Registration Flow ─────────────────────────────────────────────────

    private static void handleRegister(Scanner scanner, InputValidator validator,
                                        AuthenticationService authService) {
        ConsoleUI.printSectionHeader("NEW ACCOUNT REGISTRATION");
        try {
            System.out.print("  Full Name                        : ");
            String fullName = scanner.nextLine().trim();

            System.out.print("  Company / Organisation Name      : ");
            String companyName = scanner.nextLine().trim();

            System.out.print("  Email Address                    : ");
            String email = scanner.nextLine().trim();

            System.out.print("  Username  (4-20 chars, a-z/0-9/_): ");
            String username = scanner.nextLine().trim();

            System.out.print("  Password  (min 6 characters)     : ");
            String password = scanner.nextLine();     // not trimmed — allow spaces

            System.out.print("  City / Location                  : ");
            String city = scanner.nextLine().trim();

            // Account type selection
            System.out.println();
            System.out.println("  Select Account Type:");
            System.out.println("    1. Buyer        — browse marketplace, send enquiries");
            System.out.println("    2. Seller       — manage inventory, listings, and sales");
            System.out.println("    3. Buyer & Seller — full access to all modules");
            int typeChoice = validator.readIntInRange("  Your choice (1-3): ", 1, 3);

            String extra = "";
            if (typeChoice == 1) {
                System.out.print("  Preferred Category (e.g. CNC LATHE / IRON SCRAP, or press ENTER to skip): ");
                extra = scanner.nextLine().trim();
            } else if (typeChoice == 2) {
                System.out.print("  Contact Phone Number             : ");
                extra = scanner.nextLine().trim();
            }
            // typeChoice == 3: no extra field needed

            User newUser = authService.register(
                    fullName, companyName, email, username,
                    password, typeChoice, city, extra);

            System.out.println();
            ConsoleUI.printSuccess("Account created successfully!");
            System.out.println("  " + newUser.getProfileSummary());
            System.out.println("  Your credentials are saved. You can now log in.");

        } catch (InvalidInputException e) {
            ConsoleUI.printError("Registration failed: " + e.getMessage());
        } catch (DuplicateRecordException e) {
            ConsoleUI.printError("Registration failed: " + e.getMessage());
        }
        ConsoleUI.pause(scanner);
    }

    // ── Guest / Admin Full Menu (original 8-module menu — completely unchanged) ──

    /**
     * The original ForgeLink Main Menu, now accessible via "Guest" mode.
     * Zero changes to this menu or any module handler — all 8 modules work identically.
     */
    private static void runGuestMenu(MenuController controller,
                                      InputValidator validator,
                                      Scanner scanner) {
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = validator.readIntInRange("Enter your choice (0-9): ", 0, 9);
            switch (choice) {
                case 1: controller.handleAssetMenu();                  break;
                case 2: controller.handleProductionMenu();             break;
                case 3: controller.handleScrapMenu();                  break;
                case 4: controller.handleMarketMenu();                 break;
                case 5: controller.handleMarketplaceAndMatchingMenu(); break;
                case 6: controller.handleSalesMenu();                  break;
                case 7: controller.handleReportsMenu();                break;
                case 8: controller.handleDiagnosticsAndAuditMenu();   break;
                case 9: controller.handleTestSuiteRun();               break;
                case 0: running = false;                               break;
                default: break;
            }
        }
    }

    /** Original Main Menu text — preserved verbatim. */
    private static void printMainMenu() {
        ConsoleUI.printSectionHeader("FORGELINK MAIN MENU  (GUEST / ADMIN ACCESS)");
        System.out.println("  1. Module 1: Industrial Asset Management (Finished Machinery)");
        System.out.println("  2. Module 2: Production & Material Tracking (Raw Stock & Batches)");
        System.out.println("  3. Module 3: Scrap & Surplus Management (Reuse / Resale)");
        System.out.println("  4. Module 4: Material Market Intelligence (Rates, Matrix & Charts)");
        System.out.println("  5. Modules 5 & 6: B2B Marketplace & Smart Matching Engine");
        System.out.println("  6. Module 7: Sales, Enquiries & Transaction Invoicing");
        System.out.println("  7. Module 8: Business Intelligence & Value Recovery Reports");
        System.out.println("  8. Unit 1B String/Wrapper Diagnostics & Audit Log");
        System.out.println("  9. Run Automated Self-Test Suite (Unit 2A Test Cases)");
        System.out.println("  0. Back to Authentication Menu");
        System.out.println(ConsoleUI.LINE_SINGLE);
    }
}
