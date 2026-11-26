package com.forgelink.service;

import com.forgelink.exception.DuplicateRecordException;
import com.forgelink.exception.ResourceNotFoundException;
import com.forgelink.model.BuyerProfile;
import com.forgelink.model.BuyerRequirement;
import com.forgelink.model.MachineryAsset;
import com.forgelink.model.ScrapMaterial;
import com.forgelink.model.SellerProfile;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.TreeSet;

/**
 * Module 5: Buyer and Seller Marketplace Service.
 * Connects registered sellers/manufacturers with industrial buyers and procurement requirements.
 * Syllabus: Unit 2B - HashMap, ArrayList, TreeSet (sorted marketplace cities).
 */
public class MarketplaceService {
    private HashMap<String, SellerProfile> sellerMap;
    private HashMap<String, BuyerProfile> buyerMap;
    private HashMap<String, BuyerRequirement> requirementMap;
    private ArrayList<BuyerRequirement> requirementList;
    private TreeSet<String> activeMarketplaceCities;
    private AuditLogService auditLog;

    public MarketplaceService(AuditLogService auditLog) {
        this.sellerMap = new HashMap<String, SellerProfile>();
        this.buyerMap = new HashMap<String, BuyerProfile>();
        this.requirementMap = new HashMap<String, BuyerRequirement>();
        this.requirementList = new ArrayList<BuyerRequirement>();
        this.activeMarketplaceCities = new TreeSet<String>();
        this.auditLog = auditLog;
    }

    public void registerSeller(SellerProfile seller) {
        String key = seller.getSellerId().trim().toUpperCase();
        if (sellerMap.containsKey(key)) {
            throw new DuplicateRecordException("SellerProfile", key);
        }
        sellerMap.put(key, seller);
        activeMarketplaceCities.add(seller.getCity().trim());
        auditLog.logEvent("MARKETPLACE", "Registered seller " + key + " (" + seller.getCompanyName() + ")");
    }

    public void registerBuyer(BuyerProfile buyer) {
        String key = buyer.getBuyerId().trim().toUpperCase();
        if (buyerMap.containsKey(key)) {
            throw new DuplicateRecordException("BuyerProfile", key);
        }
        buyerMap.put(key, buyer);
        activeMarketplaceCities.add(buyer.getCity().trim());
        auditLog.logEvent("MARKETPLACE", "Registered buyer " + key + " (" + buyer.getCompanyName() + ")");
    }

    public void postRequirement(BuyerRequirement req) throws ResourceNotFoundException {
        findBuyerById(req.getBuyerId());
        String key = req.getRequirementId().trim().toUpperCase();
        if (requirementMap.containsKey(key)) {
            throw new DuplicateRecordException("BuyerRequirement", key);
        }
        requirementMap.put(key, req);
        requirementList.add(req);
        auditLog.logEvent("MARKETPLACE", "Posted requirement " + key + " for buyer " + req.getBuyerId());
    }

    public SellerProfile findSellerById(String sellerId) throws ResourceNotFoundException {
        String key = sellerId == null ? "" : sellerId.trim().toUpperCase();
        SellerProfile seller = sellerMap.get(key);
        if (seller == null) {
            throw new ResourceNotFoundException("SELLER", sellerId);
        }
        return seller;
    }

    public BuyerProfile findBuyerById(String buyerId) throws ResourceNotFoundException {
        String key = buyerId == null ? "" : buyerId.trim().toUpperCase();
        BuyerProfile buyer = buyerMap.get(key);
        if (buyer == null) {
            throw new ResourceNotFoundException("BUYER", buyerId);
        }
        return buyer;
    }

    public BuyerRequirement findRequirementById(String requirementId) throws ResourceNotFoundException {
        String key = requirementId == null ? "" : requirementId.trim().toUpperCase();
        BuyerRequirement req = requirementMap.get(key);
        if (req == null) {
            throw new ResourceNotFoundException("REQUIREMENT", requirementId);
        }
        return req;
    }

    public ArrayList<MachineryAsset> searchAvailableMachines(String keyword, AssetManager assetManager) {
        String search = keyword == null ? "" : keyword.trim().toLowerCase();
        ArrayList<MachineryAsset> results = new ArrayList<MachineryAsset>();
        ArrayList<MachineryAsset> all = assetManager.getAllMachines();
        for (int i = 0; i < all.size(); i++) {
            MachineryAsset m = all.get(i);
            if (m.isAvailableForSale()) {
                boolean matches = search.isEmpty()
                        || m.getName().toLowerCase().contains(search)
                        || m.getCategory().toLowerCase().contains(search)
                        || m.getModelNumber().toLowerCase().contains(search);
                if (matches) {
                    results.add(m);
                }
            }
        }
        return results;
    }

    public ArrayList<ScrapMaterial> searchAvailableScrap(String materialKeyword, double minWeightKg, ScrapManager scrapManager) {
        String search = materialKeyword == null ? "" : materialKeyword.trim().toLowerCase();
        ArrayList<ScrapMaterial> results = new ArrayList<ScrapMaterial>();
        ArrayList<ScrapMaterial> all = scrapManager.getAllScrap();
        for (int i = 0; i < all.size(); i++) {
            ScrapMaterial s = all.get(i);
            if (s.isAvailableForSale() && s.getWeightKg() >= minWeightKg) {
                boolean matches = search.isEmpty()
                        || s.getCategory().toLowerCase().contains(search)
                        || s.getName().toLowerCase().contains(search);
                if (matches) {
                    results.add(s);
                }
            }
        }
        return results;
    }

    public ArrayList<SellerProfile> getAllSellers() {
        return new ArrayList<SellerProfile>(sellerMap.values());
    }

    public ArrayList<BuyerProfile> getAllBuyers() {
        return new ArrayList<BuyerProfile>(buyerMap.values());
    }

    public ArrayList<BuyerRequirement> getAllRequirements() {
        return requirementList;
    }

    public TreeSet<String> getActiveMarketplaceCities() {
        return activeMarketplaceCities;
    }
}
