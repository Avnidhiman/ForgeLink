package com.forgelink.model;

import com.forgelink.contract.Reportable;
import java.util.LinkedHashSet;

/**
 * Represents a registered manufacturer or seller listing surplus assets and scrap.
 * Syllabus: Unit 2B - LinkedHashSet (preserves insertion order of unique listed resource IDs).
 */
public class SellerProfile implements Reportable {
    private String sellerId;
    private String companyName;
    private String city;
    private String contactPerson;
    private String phone;
    private LinkedHashSet<String> listedResourceIds;

    public SellerProfile(String sellerId, String companyName, String city, String contactPerson, String phone) {
        this.sellerId = sellerId;
        this.companyName = companyName;
        this.city = city;
        this.contactPerson = contactPerson;
        this.phone = phone;
        this.listedResourceIds = new LinkedHashSet<String>();
    }

    public void addListedResource(String resourceId) {
        listedResourceIds.add(resourceId);
    }

    @Override
    public String toReportRow() {
        return String.format("%-8s | %-24s | %-13s | %-16s | %-12s | %2d listings",
                sellerId,
                companyName.length() > 24 ? companyName.substring(0, 21) + "..." : companyName,
                city,
                contactPerson,
                phone,
                listedResourceIds.size());
    }

    @Override
    public String toDetailedCard() {
        return String.format("Seller %s: %s (%s) | Contact: %s (%s) | Listings: %s",
                sellerId, companyName, city, contactPerson, phone, listedResourceIds);
    }

    public String getSellerId() {
        return sellerId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getCity() {
        return city;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public String getPhone() {
        return phone;
    }

    public LinkedHashSet<String> getListedResourceIds() {
        return listedResourceIds;
    }
}
