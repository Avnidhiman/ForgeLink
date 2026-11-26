package com.forgelink.service;

import java.util.LinkedList;

/**
 * Maintains an internal debug and operation audit trail for troubleshooting and evaluation.
 * Syllabus: Unit 1B - StringBuffer (thread-safe mutable string buffer);
 *           Unit 2A - Debugging support; Unit 2B - LinkedList (FIFO/LIFO recent log queue).
 */
public class AuditLogService {
    private static final int MAX_RECENT_LOGS = 25;
    private StringBuffer sessionBuffer;
    private LinkedList<String> recentEvents;
    private int eventCounter;

    public AuditLogService() {
        this.sessionBuffer = new StringBuffer();
        this.recentEvents = new LinkedList<String>();
        this.eventCounter = 0;
        logEvent("SYSTEM", "ForgeLink AuditLogService initialized.");
    }

    public void logEvent(String module, String message) {
        eventCounter++;
        String entry = String.format("[%03d][%-11s] %s", eventCounter, module, message);
        sessionBuffer.append(entry).append("\n");

        recentEvents.addFirst(entry);
        if (recentEvents.size() > MAX_RECENT_LOGS) {
            recentEvents.removeLast();
        }
    }

    public void logError(String module, String errorDetails) {
        logEvent("ERR-" + module, errorDetails);
    }

    public LinkedList<String> getRecentEvents() {
        return recentEvents;
    }

    public String getFullAuditTrail() {
        return sessionBuffer.toString();
    }

    public int getEventCount() {
        return eventCounter;
    }
}
