package com.forgelink.contract;

/**
 * Contract for entities that can render a formatted console table row or detailed card.
 * Syllabus: Unit 1A - Abstraction and Interfaces; Unit 1B - String Formatting.
 */
public interface Reportable {
    String toReportRow();

    String toDetailedCard();
}
