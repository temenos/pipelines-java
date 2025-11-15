package com.mcbc.tmb.bulkpay.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Title: BulkPaymentFile.java
 * Author: Refactored from BulkPaymentFileProcessService
 * Date Created: 14/11/2025
 * 
 * Purpose:
 * Represents a complete bulk payment file with header, details, and trailer.
 * Immutable container for parsed file data.
 * 
 * File Structure:
 * - Header line (required)
 * - Detail lines (0 or more, depending on MULTI/SINGLE)
 * - Trailer line (required)
 * 
 * Modification History:
 * Date        | Developer   | Ticket/CR | Description
 * ------------|-------------|-----------|----------------------------------
 * 14/11/2025  | Refactor    | REVIEW-03 | Extracted from main service class
 */
public class BulkPayFile {
    
    // ============================================================================
    // MEMBER VARIABLES
    // ============================================================================
    
    /** Header information from the file */
    private final BulkPayHeader mHeader;
    
    /** Detail lines (raw strings, parsed later) */
    private final List<String> mDetailLines;
    
    /** Trailer information from the file */
    private final BulkPayTrailer mTrailer;
    
    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================
    
    /**
     * Constructs a BulkPaymentFile with all components.
     * 
     * @param pHeader Header information
     * @param pDetailLines List of detail line strings
     * @param pTrailer Trailer information
     */
    public BulkPayFile(BulkPayHeader pHeader, 
                           List<String> pDetailLines,
                           BulkPayTrailer pTrailer) {
        this.mHeader = pHeader;
        // Create defensive copy to maintain immutability
        this.mDetailLines = pDetailLines != null 
            ? new ArrayList<>(pDetailLines) 
            : new ArrayList<>();
        this.mTrailer = pTrailer;
    }
    
    // ============================================================================
    // GETTERS
    // ============================================================================
    
    /**
     * Returns the header information.
     * 
     * @return BulkPaymentHeader instance
     */
    public BulkPayHeader getHeader() {
        return mHeader;
    }
    
    /**
     * Returns unmodifiable list of detail lines.
     * 
     * @return Unmodifiable list of detail line strings
     */
    public List<String> getDetailLines() {
        return Collections.unmodifiableList(mDetailLines);
    }
    
    /**
     * Returns the trailer information.
     * 
     * @return BulkPaymentTrailer instance
     */
    public BulkPayTrailer getTrailer() {
        return mTrailer;
    }
    
    // ============================================================================
    // UTILITY METHODS
    // ============================================================================
    
    /**
     * Returns the number of detail lines in the file.
     * 
     * @return Count of detail lines
     */
    public int getDetailLineCount() {
        return mDetailLines.size();
    }
    
    /**
     * Checks if this is a MULTI entry file.
     * 
     * @return true if MULTI entry type
     */
    public boolean isMultiEntry() {
        return mHeader != null 
            && "MULTI".equals(mHeader.multiSingleEntry);
    }
    
    /**
     * Checks if this is a SINGLE entry file.
     * 
     * @return true if SINGLE entry type
     */
    public boolean isSingleEntry() {
        return mHeader != null 
            && "SINGLE".equals(mHeader.multiSingleEntry);
    }
    
    /**
     * Validates the file structure.
     * 
     * @return true if file structure is valid
     */
    public boolean isValid() {
        return mHeader != null && mHeader.isValid()
            && mTrailer != null && mTrailer.isValid();
    }
    
    /**
     * Returns string representation for debugging.
     * 
     * @return String representation of file
     */
    @Override
    public String toString() {
        return String.format("BulkPaymentFile[entryType=%s, detailCount=%d, " +
            "header=%s, trailer=%s]",
            mHeader != null ? mHeader.multiSingleEntry : "null",
            mDetailLines.size(),
            mHeader,
            mTrailer);
    }
}
