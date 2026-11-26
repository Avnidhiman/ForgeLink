package com.forgelink.model;

import com.forgelink.contract.Reportable;
import com.forgelink.contract.StatusTrackable;

/**
 * Represents a buyer enquiry and quotation negotiation record.
 * Syllabus: Unit 1A - Interfaces, Encapsulation; Unit 1B - String Manipulation.
 */
public class Enquiry implements Reportable, StatusTrackable {
    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_QUOTED = "QUOTED";
    public static final String STATUS_NEGOTIATING = "NEGOTIATING";
    public static final String STATUS_ACCEPTED = "ACCEPTED";
    public static final String STATUS_REJECTED = "REJECTED";

    private String enquiryId;
    private String buyerId;
    private String sellerId;
    private String resourceId;
    private double requestedQuantity;
    private double quotedPrice;
    private String negotiationStatus;
    private String enquiryDate;
    private String notes;

    public Enquiry(String enquiryId, String buyerId, String sellerId, String resourceId,
                   double requestedQuantity, double quotedPrice, String enquiryDate, String notes) {
        this.enquiryId = enquiryId;
        this.buyerId = buyerId;
        this.sellerId = sellerId;
        this.resourceId = resourceId;
        this.requestedQuantity = requestedQuantity;
        this.quotedPrice = quotedPrice;
        this.negotiationStatus = STATUS_OPEN;
        this.enquiryDate = enquiryDate;
        this.notes = notes;
    }

    @Override
    public String getStatus() {
        return negotiationStatus;
    }

    @Override
    public void updateStatus(String newStatus) {
        this.negotiationStatus = newStatus.trim().toUpperCase();
    }

    @Override
    public boolean isAvailableForSale() {
        return !STATUS_ACCEPTED.equals(negotiationStatus) && !STATUS_REJECTED.equals(negotiationStatus);
    }

    @Override
    public String toReportRow() {
        return String.format("%-8s | %-8s | %-8s | %-8s | %8.1f | Rs.%10.2f | %-12s | %-10s",
                enquiryId, buyerId, sellerId, resourceId,
                requestedQuantity, quotedPrice, negotiationStatus, enquiryDate);
    }

    @Override
    public String toDetailedCard() {
        return String.format("Enquiry %s: Buyer %s -> Seller %s | Item: %s | Qty: %.1f | Quote: Rs. %.2f | Status: %s | Note: %s",
                enquiryId, buyerId, sellerId, resourceId, requestedQuantity, quotedPrice, negotiationStatus, notes);
    }

    public String getEnquiryId() {
        return enquiryId;
    }

    public String getBuyerId() {
        return buyerId;
    }

    public String getSellerId() {
        return sellerId;
    }

    public String getResourceId() {
        return resourceId;
    }

    public double getRequestedQuantity() {
        return requestedQuantity;
    }

    public double getQuotedPrice() {
        return quotedPrice;
    }

    public void setQuotedPrice(double quotedPrice) {
        this.quotedPrice = quotedPrice;
    }

    public String getEnquiryDate() {
        return enquiryDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
