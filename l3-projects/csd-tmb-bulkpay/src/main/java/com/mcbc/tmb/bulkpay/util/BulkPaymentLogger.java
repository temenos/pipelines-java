package com.mcbc.tmb.bulkpay.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Title: BulkPaymentLogger.java
 * Author: Refactored from BulkPaymentFileProcessService
 * Date Created: 14/11/2025
 * 
 * Purpose:
 * Custom logger for TMB bulk payment service.
 * Provides logging functionality with separate log files per class.
 * Log files are created daily in the configured log directory.
 * 
 * Design Decision:
 * This is NOT a Singleton. Each service instance gets its own logger instance
 * to support multi-threaded batch processing and maintain thread safety.
 * 
 * Modification History:
 * Date        | Developer   | Ticket/CR | Description
 * ------------|-------------|-----------|----------------------------------
 * 14/11/2025  | Refactor    | REVIEW-03 | Extracted from main service class
 */
public class BulkPaymentLogger {
    
    // ============================================================================
    // CONSTANTS
    // ============================================================================
    
    /** Base path for log files, defaults to JBoss log directory */
    private static final String LOG_BASE_PATH = System.getenv("JBOSS_HOME") != null 
        ? System.getenv("JBOSS_HOME") + "/jboss.web/log"
        : "/opt/jboss.web/log";
    
    /** Date-time formatter for log timestamps */
    private static final DateTimeFormatter FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    
    // ============================================================================
    // MEMBER VARIABLES
    // ============================================================================
    
    /** Full path to the log file */
    private final String mLogFilePath;
    
    /** Name of the class being logged */
    private final String mClassName;
    
    // ============================================================================
    // CONSTRUCTOR
    // ============================================================================
    
    /**
     * Creates a logger for the specified class.
     * Log file name format: ClassName_yyyy-MM-dd.log
     * 
     * @param pClass The class for which logger is created
     */
    public BulkPaymentLogger(Class<?> pClass) {
        this.mClassName = pClass.getSimpleName();
        this.mLogFilePath = LOG_BASE_PATH + "/" + mClassName + "_" 
            + LocalDate.now() + ".log";
    }
    
    // ============================================================================
    // PUBLIC LOGGING METHODS
    // ============================================================================
    
    /**
     * Logs an informational message.
     * Use for normal operational messages.
     * 
     * @param pMessage The message to log
     */
    public void info(String pMessage) {
        log("INFO", pMessage);
    }
    
    /**
     * Logs a debug message.
     * Use for detailed diagnostic information.
     * 
     * @param pMessage The message to log
     */
    public void debug(String pMessage) {
        log("DEBUG", pMessage);
    }
    
    /**
     * Logs a warning message.
     * Use for potentially harmful situations.
     * 
     * @param pMessage The message to log
     */
    public void warn(String pMessage) {
        log("WARN", pMessage);
    }
    
    /**
     * Logs an error message.
     * Use for error events.
     * 
     * @param pMessage The message to log
     */
    public void error(String pMessage) {
        log("ERROR", pMessage);
    }
    
    /**
     * Logs an error message with exception details.
     * Use for error events with associated exceptions.
     * 
     * @param pMessage The message to log
     * @param pThrowable The exception
     */
    public void error(String pMessage, Throwable pThrowable) {
        String fullMessage = pMessage + " | Exception: " + pThrowable.getClass().getName() 
            + " - " + pThrowable.getMessage();
        log("ERROR", fullMessage);
    }
    
    // ============================================================================
    // PRIVATE METHODS
    // ============================================================================
    
    /**
     * Internal logging method that writes to file.
     * Thread-safe using synchronized block.
     * 
     * Format: [timestamp] [level] [className] message
     * 
     * @param pLevel Log level (INFO, DEBUG, WARN, ERROR)
     * @param pMessage Message to log
     */
    private synchronized void log(String pLevel, String pMessage) {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(new File(mLogFilePath), true))) {
            
            String timestamp = LocalDateTime.now().format(FORMATTER);
            String logEntry = String.format("[%s] [%s] [%s] %s", 
                timestamp, pLevel, mClassName, pMessage);
            
            writer.write(logEntry);
            writer.newLine();
            
        } catch (IOException e) {
            // Fallback to console if file logging fails
            System.err.println("Logging failed: " + e.getMessage());
            System.err.println("Original message: " + pMessage);
        }
    }
    
    // ============================================================================
    // UTILITY METHODS
    // ============================================================================
    
    /**
     * Returns the log file path for this logger.
     * Useful for debugging or testing.
     * 
     * @return Full path to the log file
     */
    public String getLogFilePath() {
        return mLogFilePath;
    }
    
    /**
     * Returns the class name being logged.
     * 
     * @return Simple class name
     */
    public String getClassName() {
        return mClassName;
    }
}
