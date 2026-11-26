package com.forgelink.contract;

/**
 * Contract for surplus listings that can be scored against buyer requirements.
 * Syllabus: Unit 1A - Abstraction and Interfaces, Polymorphism.
 */
public interface Matchable {
    int calculateMatchScore(String targetCategory, double targetCapacityOrQty, double maxBudget);

    String getListingSummary();
}
