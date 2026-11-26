package com.forgelink.model;

import com.forgelink.contract.Reportable;

/**
 * Represents a confirmed commercial sale order, dispatch tracking, and formatted invoice slip.
 * Syllabus: Unit 1B - StringBuilder & String Formatting.
 */
public class SaleTransaction implements Reportable {
    private String transactionId;
    private String enquiryId;
    private String buyerId;
    private String sellerId;
    private String resourceId;
    private String resourceType;
    private double quantitySold;
    private double finalAmount;
    private String transactionDate;
    private String dispatchStatus;
    private String trackingReference;

    public SaleTransaction(String transactionId, String enquiryId, String buyerId, String sellerId,
                           String resourceId, String resourceType, double quantitySold,
                           double finalAmount, String transactionDate,
                           String dispatchStatus, String trackingReference) {
        this.transactionId = transactionId;
        this.enquiryId = enquiryId;
        this.buyerId = buyerId;
        this.sellerId = sellerId;
        this.resourceId = resourceId;
        this.resourceType = resourceType;
        this.quantitySold = quantitySold;
        this.finalAmount = finalAmount;
        this.transactionDate = transactionDate;
        this.dispatchStatus = dispatchStatus;
        this.trackingReference = trackingReference;
    }

    public String generateInvoiceSlip(String buyerName, String sellerName) {
        StringBuilder invoice = new StringBuilder();
        invoice.append("============================================================\n");
        invoice.append("               FORGELINK COMMERCIAL INVOICE SLIP           \n");
        invoice.append("============================================================\n");
        invoice.append(String.format("Invoice / Txn ID : %-15s   Date: %s\n", transactionId, transactionDate));
        invoice.append(String.format("Linked Enquiry   : %-15s   Type: %s\n", enquiryId, resourceType));
        invoice.append("------------------------------------------------------------\n");
        invoice.append(String.format("Seller           : %s (%s)\n", sellerName, sellerId));
        invoice.append(String.format("Buyer            : %s (%s)\n", buyerName, buyerId));
        invoice.append("------------------------------------------------------------\n");
        invoice.append(String.format("Resource ID      : %s\n", resourceId));
        invoice.append(String.format("Quantity / Units : %.2f\n", quantitySold));
        invoice.append(String.format("Settlement Value : Rs. %.2f\n", finalAmount));
        invoice.append(String.format("Dispatch Status  : %s\n", dispatchStatus));
        invoice.append(String.format("Dispatch Ref     : %s\n", trackingReference));
        invoice.append("============================================================");
        return invoice.toString();
    }

    @Override
    public String toReportRow() {
        return String.format("%-8s | %-8s | %-8s | %-8s | %-8s | %7.1f | Rs.%10.2f | %-14s",
                transactionId, enquiryId, buyerId, resourceId, resourceType,
                quantitySold, finalAmount, dispatchStatus);
    }

    @Override
    public String toDetailedCard() {
        return generateInvoiceSlip(buyerId, sellerId);
    }

    public String getTransactionId() {
        return transactionId;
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

    public String getResourceType() {
        return resourceType;
    }

    public double getQuantitySold() {
        return quantitySold;
    }

    public double getFinalAmount() {
        return finalAmount;
    }

    public String getTransactionDate() {
        return transactionDate;
    }

    public String getDispatchStatus() {
        return dispatchStatus;
    }

    public void setDispatchStatus(String dispatchStatus) {
        this.dispatchStatus = dispatchStatus;
    }

    public String getTrackingReference() {
        return trackingReference;
    }

    public void setTrackingReference(String trackingReference) {
        this.trackingReference = trackingReference;
    }
}
