package com.forgelink.app;

import com.forgelink.model.User;
import com.forgelink.service.AuthenticationService;
import com.forgelink.util.ConsoleUI;
import com.forgelink.util.InputValidator;
import java.util.Scanner;

/**
 * Role-Based Dashboard — displays a tailored menu for the authenticated user and
 * delegates every selected option to the matching MenuController handler.
 *
 * No business logic lives here; Dashboard is purely a presentation/routing layer.
 * All existing ForgeLink module functionality is preserved — Dashboard calls the
 * same MenuController methods that the original main menu called.
 *
 * Syllabus:
 *   Unit 1A - Polymorphism (switch on AccountType enum dispatches to different menu layouts);
 *             Encapsulation (all fields private);
 *             Composition (holds MenuController and AuthenticationService by reference).
 *   Unit 2A - User input validation delegated to InputValidator.
 */
public class Dashboard {

    private MenuController       menuController;
    private AuthenticationService authService;
    private Scanner              scanner;
    private InputValidator       validator;

    public Dashboard(MenuController menuController,
                     AuthenticationService authService,
                     Scanner scanner,
                     InputValidator validator) {
        this.menuController = menuController;
        this.authService    = authService;
        this.scanner        = scanner;
        this.validator      = validator;
    }

    /**
     * Entry point called after a successful login.
     * Dispatches to the correct role-specific dashboard based on AccountType.
     * Returns when the user selects Logout (option 0).
     */
    public void show() {
        User user = authService.getCurrentUser();
        if (user == null) { return; }

        switch (user.getAccountType()) {
            case BUYER:
                showBuyerDashboard(user);
                break;
            case SELLER:
                showSellerDashboard(user);
                break;
            case BUYER_AND_SELLER:
                showBuyerAndSellerDashboard(user);
                break;
            default:
                break;
        }
    }

    // ── Buyer Dashboard ───────────────────────────────────────────────────

    /**
     * Buyer-focused menu: marketplace search, enquiries, market rates, reports.
     * Production/Scrap/Asset management is intentionally hidden from buyers.
     */
    private void showBuyerDashboard(User user) {
        boolean active = true;
        while (active) {
            ConsoleUI.printSectionHeader(
                    "BUYER DASHBOARD  —  " + user.getFullName()
                    + "  |  " + user.getCompanyName());
            System.out.println("  1. Browse Marketplace & Run Smart Matching Engine");
            System.out.println("  2. Market Intelligence  (Live Rates, Trends & Charts)");
            System.out.println("  3. Sales, Enquiries & Transaction Management");
            System.out.println("  4. Business Intelligence & Value Recovery Reports");
            System.out.println("  5. String / Wrapper Diagnostics & Audit Log");
            System.out.println("  6. Run Automated Self-Test Suite");
            System.out.println("  0. Logout");
            System.out.println(ConsoleUI.LINE_SINGLE);

            int choice = validator.readIntInRange("Select option: ", 0, 6);
            switch (choice) {
                case 1: menuController.handleMarketplaceAndMatchingMenu(); break;
                case 2: menuController.handleMarketMenu();                 break;
                case 3: menuController.handleSalesMenu();                  break;
                case 4: menuController.handleReportsMenu();                break;
                case 5: menuController.handleDiagnosticsAndAuditMenu();   break;
                case 6: menuController.handleTestSuiteRun();               break;
                case 0: active = false;                                    break;
                default: break;
            }
        }
    }

    // ── Seller Dashboard ──────────────────────────────────────────────────

    /**
     * Seller-focused menu: full asset/production/scrap control, plus sales and market rates.
     */
    private void showSellerDashboard(User user) {
        boolean active = true;
        while (active) {
            ConsoleUI.printSectionHeader(
                    "SELLER DASHBOARD  —  " + user.getFullName()
                    + "  |  " + user.getCompanyName());
            System.out.println("  1. Industrial Asset Management  (Machinery Inventory)");
            System.out.println("  2. Production & Raw Material Tracking");
            System.out.println("  3. Scrap & Surplus Management  (Reuse / Resale)");
            System.out.println("  4. Material Market Intelligence  (Rates, Matrix & Charts)");
            System.out.println("  5. B2B Marketplace & Smart Matching Engine");
            System.out.println("  6. Sales, Enquiries & Transaction Management");
            System.out.println("  7. Business Intelligence & Reports");
            System.out.println("  8. Diagnostics & Audit Log");
            System.out.println("  9. Run Automated Self-Test Suite");
            System.out.println("  0. Logout");
            System.out.println(ConsoleUI.LINE_SINGLE);

            int choice = validator.readIntInRange("Select option: ", 0, 9);
            switch (choice) {
                case 1: menuController.handleAssetMenu();                 break;
                case 2: menuController.handleProductionMenu();            break;
                case 3: menuController.handleScrapMenu();                 break;
                case 4: menuController.handleMarketMenu();                break;
                case 5: menuController.handleMarketplaceAndMatchingMenu();break;
                case 6: menuController.handleSalesMenu();                 break;
                case 7: menuController.handleReportsMenu();               break;
                case 8: menuController.handleDiagnosticsAndAuditMenu();  break;
                case 9: menuController.handleTestSuiteRun();              break;
                case 0: active = false;                                   break;
                default: break;
            }
        }
    }

    // ── Buyer & Seller Dashboard ──────────────────────────────────────────

    /**
     * Combined role: full access to all 8 ForgeLink modules, clearly grouped.
     */
    private void showBuyerAndSellerDashboard(User user) {
        boolean active = true;
        while (active) {
            ConsoleUI.printSectionHeader(
                    "BUYER & SELLER DASHBOARD  —  " + user.getFullName()
                    + "  |  " + user.getCompanyName());
            System.out.println("  ─── SELLER MODULES ───────────────────────────────────");
            System.out.println("  1. Industrial Asset Management  (Machinery Inventory)");
            System.out.println("  2. Production & Raw Material Tracking");
            System.out.println("  3. Scrap & Surplus Management");
            System.out.println("  ─── BUYER MODULES ────────────────────────────────────");
            System.out.println("  4. Material Market Intelligence  (Rates, Trends & Charts)");
            System.out.println("  5. B2B Marketplace & Smart Matching Engine");
            System.out.println("  6. Sales, Enquiries & Transaction Management");
            System.out.println("  ─── SHARED ───────────────────────────────────────────");
            System.out.println("  7. Business Intelligence & Reports");
            System.out.println("  8. Diagnostics & Audit Log");
            System.out.println("  9. Run Automated Self-Test Suite");
            System.out.println("  0. Logout");
            System.out.println(ConsoleUI.LINE_SINGLE);

            int choice = validator.readIntInRange("Select option: ", 0, 9);
            switch (choice) {
                case 1: menuController.handleAssetMenu();                  break;
                case 2: menuController.handleProductionMenu();             break;
                case 3: menuController.handleScrapMenu();                  break;
                case 4: menuController.handleMarketMenu();                 break;
                case 5: menuController.handleMarketplaceAndMatchingMenu(); break;
                case 6: menuController.handleSalesMenu();                  break;
                case 7: menuController.handleReportsMenu();                break;
                case 8: menuController.handleDiagnosticsAndAuditMenu();   break;
                case 9: menuController.handleTestSuiteRun();               break;
                case 0: active = false;                                    break;
                default: break;
            }
        }
    }
}
