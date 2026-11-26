package com.forgelink.contract;

/**
 * Contract for any industrial asset or material whose economic value can be calculated.
 * Syllabus: Unit 1A - Abstraction and Interfaces.
 */
public interface Valuable {
    double calculateEstimatedValue();

    String getValuationSummary();
}
