package com.forgelink.contract;

/**
 * Contract for resources and enquiries whose lifecycle status can be tracked and updated.
 * Syllabus: Unit 1A - Interfaces.
 */
public interface StatusTrackable {
    String getStatus();

    void updateStatus(String newStatus);

    boolean isAvailableForSale();
}
