package com.forgelink.service;

import com.forgelink.exception.DuplicateRecordException;
import com.forgelink.exception.InsufficientQuantityException;
import com.forgelink.exception.InvalidInputException;
import com.forgelink.exception.ResourceNotFoundException;
import com.forgelink.model.Enquiry;
import com.forgelink.model.MachineryAsset;
import com.forgelink.model.SaleTransaction;
import com.forgelink.model.ScrapMaterial;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;

/**
 * Module 7: Sales and Transaction Management Service.
 * Manages buyer enquiries in a FIFO LinkedList queue, quotations, order confirmation,
 * inventory deduction, dispatch updates, and commercial invoice generation.
 * Syllabus: Unit 2B - LinkedList (FIFO enquiry processing queue), HashMap, ArrayList;
 *           Unit 2A - Checked & Unchecked Exceptions, Exception Propagation.
 */
public class SalesTransactionService {
    private LinkedList<Enquiry> pendingEnquiryQueue;
    private HashMap<String, Enquiry> enquiryMap;
    private ArrayList<Enquiry> allEnquiries;
    private ArrayList<SaleTransaction> transactions;
    private int transactionSequence;
    private AuditLogService auditLog;

    public SalesTransactionService(AuditLogService auditLog) {
        this.pendingEnquiryQueue = new LinkedList<Enquiry>();
        this.enquiryMap = new HashMap<String, Enquiry>();
        this.allEnquiries = new ArrayList<Enquiry>();
        this.transactions = new ArrayList<SaleTransaction>();
        this.transactionSequence = 100;
        this.auditLog = auditLog;
    }

    public void submitEnquiry(Enquiry enquiry) {
        String key = enquiry.getEnquiryId().trim().toUpperCase();
        if (enquiryMap.containsKey(key)) {
            throw new DuplicateRecordException("Enquiry", key);
        }
        enquiryMap.put(key, enquiry);
        allEnquiries.add(enquiry);
        if (enquiry.isAvailableForSale()) {
            pendingEnquiryQueue.addLast(enquiry);
        }
        auditLog.logEvent("SALES", "Submitted enquiry " + key + " for resource " + enquiry.getResourceId());
    }

    public Enquiry findEnquiryById(String enquiryId) throws ResourceNotFoundException {
        String key = enquiryId == null ? "" : enquiryId.trim().toUpperCase();
        Enquiry e = enquiryMap.get(key);
        if (e == null) {
            throw new ResourceNotFoundException("ENQUIRY", enquiryId);
        }
        return e;
    }

    public Enquiry peekNextPendingEnquiry() {
        return pendingEnquiryQueue.peekFirst();
    }

    public void updateQuotationAndStatus(String enquiryId, double newQuote, String newStatus, String notes)
            throws ResourceNotFoundException, InvalidInputException {
        if (newQuote <= 0) {
            throw new InvalidInputException("quotedPrice", "Quotation must be positive.");
        }
        Enquiry e = findEnquiryById(enquiryId);
        e.setQuotedPrice(newQuote);
        e.updateStatus(newStatus);
        if (notes != null && !notes.trim().isEmpty()) {
            e.setNotes(notes.trim());
        }
        auditLog.logEvent("SALES", "Updated enquiry " + enquiryId + " -> " + e.getStatus() + " @ Rs. " + newQuote);
    }

    public SaleTransaction confirmOrderFromEnquiry(
            String enquiryId,
            String transactionDate,
            String trackingRef,
            AssetManager assetManager,
            ScrapManager scrapManager)
            throws ResourceNotFoundException, InsufficientQuantityException, InvalidInputException {

        Enquiry enq = findEnquiryById(enquiryId);
        if (Enquiry.STATUS_ACCEPTED.equals(enq.getStatus())) {
            throw new InvalidInputException("enquiryId", "Enquiry " + enquiryId + " is already accepted and billed.");
        }
        if (Enquiry.STATUS_REJECTED.equals(enq.getStatus())) {
            throw new InvalidInputException("enquiryId", "Cannot confirm a rejected enquiry.");
        }

        String resId = enq.getResourceId().trim().toUpperCase();
        String resourceType;
        double finalAmount;

        if (resId.startsWith("MC-")) {
            MachineryAsset machine = assetManager.findMachineById(resId);
            if (!machine.isAvailableForSale()) {
                throw new InvalidInputException("resourceId", "Machine " + resId + " is no longer available (" + machine.getStatus() + ").");
            }
            machine.updateStatus(MachineryAsset.STATUS_SOLD);
            resourceType = "MACHINERY";
            finalAmount = enq.getQuotedPrice();
        } else {
            ScrapMaterial scrap = scrapManager.findScrapById(resId);
            double qty = enq.getRequestedQuantity();
            double unitRate = enq.getQuotedPrice() > 0 ? (enq.getQuotedPrice() / qty) : scrap.getRatePerKg();
            scrapManager.processScrapSaleOrReuse(resId, qty, unitRate, ScrapMaterial.MODE_RESALE);
            resourceType = "SCRAP";
            finalAmount = enq.getQuotedPrice();
        }

        enq.updateStatus(Enquiry.STATUS_ACCEPTED);
        pendingEnquiryQueue.remove(enq);

        transactionSequence++;
        String txnId = "TXN-" + transactionSequence;
        SaleTransaction txn = new SaleTransaction(
                txnId, enq.getEnquiryId(), enq.getBuyerId(), enq.getSellerId(),
                resId, resourceType, enq.getRequestedQuantity(), finalAmount,
                transactionDate, "DISPATCH SCHEDULED", trackingRef);
        transactions.add(txn);

        auditLog.logEvent("SALES", "Confirmed order " + txnId + " from enquiry " + enquiryId + " (Rs. " + finalAmount + ")");
        return txn;
    }

    public void updateDispatchStatus(String txnId, String dispatchStatus, String trackingRef, AssetManager assetManager)
            throws ResourceNotFoundException {
        SaleTransaction found = null;
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).getTransactionId().equalsIgnoreCase(txnId.trim())) {
                found = transactions.get(i);
                break;
            }
        }
        if (found == null) {
            throw new ResourceNotFoundException("TRANSACTION", txnId);
        }
        found.setDispatchStatus(dispatchStatus.trim().toUpperCase());
        found.setTrackingReference(trackingRef.trim());
        if ("DISPATCHED".equalsIgnoreCase(dispatchStatus.trim()) && "MACHINERY".equals(found.getResourceType())) {
            assetManager.updateMachineStatus(found.getResourceId(), MachineryAsset.STATUS_DISPATCHED);
        }
        auditLog.logEvent("DISPATCH", "Updated " + txnId + " -> " + found.getDispatchStatus() + " (" + trackingRef + ")");
    }

    public double calculateTotalSalesRevenue() {
        double sum = 0.0;
        for (int i = 0; i < transactions.size(); i++) {
            sum += transactions.get(i).getFinalAmount();
        }
        return sum;
    }

    public ArrayList<Enquiry> getAllEnquiries() {
        return allEnquiries;
    }

    public LinkedList<Enquiry> getPendingEnquiryQueue() {
        return pendingEnquiryQueue;
    }

    public ArrayList<SaleTransaction> getAllTransactions() {
        return transactions;
    }
}
