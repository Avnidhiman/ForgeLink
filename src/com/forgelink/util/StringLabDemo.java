package com.forgelink.util;

/**
 * Interactive demonstration & viva diagnostic for Unit 1B concepts within the ForgeLink domain.
 * Demonstrates: String Immutability, String Pool, String Comparison/Searching/Manipulation,
 *               String Formatting, StringBuilder vs StringBuffer, and Wrapper Classes.
 * Syllabus: Unit 1B (Complete Coverage).
 */
public class StringLabDemo {

    public static String runUnit1BDemonstration() {
        StringBuilder out = new StringBuilder();
        out.append("======================================================================\n");
        out.append("   FORGELINK UNIT 1B DIAGNOSTIC: STRINGS, BUILDERS & WRAPPERS         \n");
        out.append("======================================================================\n");

        // 1. String Immutability
        String originalStatus = "READY";
        String modifiedStatus = originalStatus.concat(" FOR SALE");
        out.append("1. String Immutability:\n");
        out.append("   originalStatus           = \"").append(originalStatus).append("\"\n");
        out.append("   originalStatus.concat()  = \"").append(modifiedStatus).append("\"\n");
        out.append("   originalStatus unchanged = ").append("READY".equals(originalStatus)).append("\n\n");

        // 2. String Pool vs Heap object (== vs .equals vs .intern)
        String poolTag1 = "IRON SCRAP";
        String poolTag2 = "IRON SCRAP";
        String heapTag = new String("IRON SCRAP");
        String internedTag = heapTag.intern();
        out.append("2. String Pool Reference Comparison:\n");
        out.append("   poolTag1 == poolTag2          : ").append(poolTag1 == poolTag2).append(" (same String Pool entry)\n");
        out.append("   poolTag1 == heapTag           : ").append(poolTag1 == heapTag).append(" (new String() is on heap)\n");
        out.append("   poolTag1.equals(heapTag)      : ").append(poolTag1.equals(heapTag)).append(" (content comparison)\n");
        out.append("   poolTag1 == heapTag.intern()  : ").append(poolTag1 == internedTag).append(" (intern() points to pool)\n\n");

        // 3. String Searching, Comparison & Manipulation on SKU/Batch codes
        String skuCode = "  FL-MC-2026-CNC-01  ".trim();
        String[] parts = skuCode.split("-");
        out.append("3. String Searching & Manipulation:\n");
        out.append("   Trimmed SKU       : ").append(skuCode).append("\n");
        out.append("   startsWith(\"FL\")  : ").append(skuCode.startsWith("FL")).append("\n");
        out.append("   contains(\"CNC\")   : ").append(skuCode.contains("CNC")).append("\n");
        out.append("   indexOf(\"2026\")   : ").append(skuCode.indexOf("2026")).append("\n");
        out.append("   substring(6, 10)  : ").append(skuCode.substring(6, 10)).append("\n");
        out.append("   replace('-', '/') : ").append(skuCode.replace('-', '/')).append("\n");
        out.append("   split('-') count  : ").append(parts.length).append(" tokens\n");
        out.append("   compareTo(\"FL-AA\"): ").append(skuCode.compareTo("FL-AA")).append("\n\n");

        // 4. StringBuilder vs StringBuffer
        StringBuilder sbReport = new StringBuilder("Batch-Trace");
        sbReport.append(" -> ").append("RM-101").append(" -> ").append("MC-201");
        StringBuffer threadSafeAudit = new StringBuffer("Audit-Buffer");
        threadSafeAudit.append(" | Event Verified");
        out.append("4. StringBuilder & StringBuffer:\n");
        out.append("   StringBuilder (fast mutable)       : ").append(sbReport.toString()).append("\n");
        out.append("   StringBuffer (synchronized mutable): ").append(threadSafeAudit.toString()).append("\n\n");

        // 5. Wrapper Classes (Autoboxing, Unboxing, Parsing, Character checks)
        Integer boxAge = 125; // autoboxing int -> Integer
        int unboxedAge = boxAge; // unboxing Integer -> int
        Double rateWrapper = Double.valueOf("35.75");
        int cmp = Double.compare(rateWrapper.doubleValue(), 35.00);
        out.append("5. Wrapper Classes:\n");
        out.append("   Integer autobox/unbox : ").append(boxAge).append(" / ").append(unboxedAge).append("\n");
        out.append("   Double.valueOf(\"35.75\"): ").append(rateWrapper).append(" (compare to 35.00 -> ").append(cmp).append(")\n");
        out.append("   Character.isDigit('9'): ").append(Character.isDigit('9')).append("\n");
        out.append("======================================================================");
        return out.toString();
    }
}
