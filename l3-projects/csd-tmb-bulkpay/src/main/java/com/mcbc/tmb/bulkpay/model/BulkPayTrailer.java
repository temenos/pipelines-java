package com.mcbc.tmb.bulkpay.model;

/**
 * Title: BulkPaymentTrailer.java
 * Author: Refactored from BulkPaymentFileProcessService
 * Date Created: 14/11/2025
 * 
 * Purpose:
 * Represents trailer information from bulk payment file.
 * Contains the last line of the file which marks the end of the file.
 * 
 * File Format:
 * T|
 * 
 * Modification History:
 * Date        | Developer   | Ticket/CR | Description
 * ------------|-------------|-----------|----------------------------------
 * 14/11/2025  | Refactor    | REVIEW-03 | Extracted from main service class
 */
public class BulkPayTrailer {
    
    // ============================================================================
    // MEMBER VARIABLES
    // ============================================================================
    
    /** Trailer marker (should be "T") */
    public String trailer;
    
    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================
    
    /**
     * Default constructor.
     */
    public BulkPayTrailer() {
        // Default constructor for parsing
    }
    
    /**
     * Constructor with trailer value.
     * 
     * @param pTrailer Trailer marker value
     */
    public BulkPayTrailer(String pTrailer) {
        this.trailer = pTrailer;
    }
    
    // ============================================================================
    // UTILITY METHODS
    // ============================================================================
    
    /**
     * Validates that the trailer marker is present.
     * 
     * @return true if trailer marker is populated
     */
    public boolean isValid() {
        return trailer != null && !trailer.trim().isEmpty();
    }
    
    /**
     * Returns string representation for debugging.
     * 
     * @return String representation of trailer
     */
    @Override
    public String toString() {
        return String.format("BulkPaymentTrailer[marker=%s]", trailer);
    }
}
