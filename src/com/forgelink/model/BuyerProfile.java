package com.forgelink.model;

import com.forgelink.contract.Reportable;
import java.util.HashSet;

/**
 * Represents a registered B2B industrial buyer.
 * Syllabus: Unit 2B - HashSet for fast unique preferred categories lookup.
 */
public class BuyerProfile implements Reportable {
    private String buyerId;
    private String companyName;
    private String city;
    private String industrySector;
    private String contactEmail;
    private HashSet<String> preferredCategories;

    public BuyerProfile(String buyerId, String companyName, String city,
                        String industrySector, String contactEmail) {
        this.buyerId = buyerId;
        this.companyName = companyName;
        this.city = city;
        this.industrySector = industrySector;
        this.contactEmail = contactEmail;
        this.preferredCategories = new HashSet<String>();
    }

    public void addPreferredCategory(String category) {
        if (category != null && !category.trim().isEmpty()) {
            preferredCategories.add(category.trim().toUpperCase());
        }
    }

    @Override
    public String toReportRow() {
        return String.format("%-8s | %-24s | %-12s | %-18s | %-24s",
                buyerId,
                companyName.length() > 24 ? companyName.substring(0, 21) + "..." : companyName,
                city,
                industrySector,
                contactEmail);
    }

    @Override
    public String toDetailedCard() {
        return String.format("Buyer %s: %s (%s) | Sector: %s | Email: %s | Preferences: %s",
                buyerId, companyName, city, industrySector, contactEmail, preferredCategories);
    }

    public String getBuyerId() {
        return buyerId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getCity() {
        return city;
    }

    public String getIndustrySector() {
        return industrySector;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public HashSet<String> getPreferredCategories() {
        return preferredCategories;
    }
}
