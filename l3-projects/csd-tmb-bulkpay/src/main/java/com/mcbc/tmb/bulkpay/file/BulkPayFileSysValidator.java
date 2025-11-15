package com.mcbc.tmb.bulkpay.file;

import com.mcbc.tmb.bulkpay.model.BulkPayFile;
import com.mcbc.tmb.bulkpay.model.BulkPayHeader;
import com.mcbc.tmb.bulkpay.model.BulkPayTrailer;
import com.mcbc.tmb.bulkpay.util.BulkPaymentConstants;
import com.mcbc.tmb.bulkpay.util.BulkPaymentLogger;

/**
 * Title: BulkPaymentFileValidator.java
 * Author: Refactored from BulkPaymentFileProcessService
 * Date Created: 14/11/2025
 * 
 * Purpose:
 * Validates bulk payment files for structural and business rule compliance.
 * 
 * Validation Types:
 * 1. Structural Validation - file format, minimum lines, required fields
 * 2. Business Rule Validation - header/trailer markers, entry types, counts
 * 
 * Responsibilities:
 * - Validate file is not empty
 * - Validate minimum file structure (header + trailer)
 * - Validate header and trailer markers
 * - Validate entry type (MULTI/SINGLE)
 * - Validate record counts match
 * 
 * Modification History:
 * Date        | Developer   | Ticket/CR | Description
 * ------------|-------------|-----------|----------------------------------
 * 14/11/2025  | Refactor    | REVIEW-03 | Extracted from main service class
 */
public class BulkPayFileSysValidator {
    
    // ============================================================================
    // MEMBER VARIABLES
    // ============================================================================
    
    /** Logger for this class */
    private final BulkPaymentLogger mLogger;
    
    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================
    
    /**
     * Constructs a BulkPaymentFileValidator.
     * 
     * @param pLogger Logger instance
     */
    public BulkPayFileSysValidator(BulkPaymentLogger pLogger) {
        this.mLogger = pLogger;
    }
    
    // ============================================================================
    // STRUCTURAL VALIDATION
    // ============================================================================
    
    /**
     * Validates basic file structure (not empty, minimum lines).
     * 
     * @param pFileContent File content as string
     * @param pFileId File identifier for logging
     * @throws BulkPayFileSysValExcept if validation fails
     */
    public void validateFileStructure(String pFileContent, String pFileId) 
            throws BulkPayFileSysValExcept {
        
        // Check file is not empty
        if (pFileContent == null || pFileContent.trim().isEmpty()) {
            String errorMsg = "File is empty: " + pFileId;
            mLogger.error(errorMsg);
            throw new BulkPayFileSysValExcept(errorMsg);
        }
        
        // Split into lines
        String[] lines = pFileContent.split(System.lineSeparator());
        
        // Check minimum lines (header + trailer)
        if (lines.length < BulkPaymentConstants.MINIMUM_FILE_LINES) {
            String errorMsg = String.format(
                "File must contain at least %d lines (header + trailer): %s",
                BulkPaymentConstants.MINIMUM_FILE_LINES, pFileId);
            mLogger.error(errorMsg);
            throw new BulkPayFileSysValExcept(errorMsg);
        }
        
        mLogger.debug("File structure validation passed: " + pFileId + 
            " (" + lines.length + " lines)");
    }
    
    // ============================================================================
    // BUSINESS RULE VALIDATION
    // ============================================================================
    
    /**
     * Validates business rules for parsed file.
     * 
     * @param pPaymentFile Parsed payment file
     * @throws BulkPayFileSysValExcept if validation fails
     */
    public void validateBusinessRules(BulkPayFile pPaymentFile) 
            throws BulkPayFileSysValExcept {
        
        if (pPaymentFile == null) {
            throw new BulkPayFileSysValExcept("Payment file is null");
        }
        
        BulkPayHeader header = pPaymentFile.getHeader();
        BulkPayTrailer trailer = pPaymentFile.getTrailer();
        
        // Validate header exists and is valid
        validateHeader(header);
        
        // Validate trailer exists and is valid
        validateTrailer(trailer);
        
        // Validate entry type
        validateEntryType(header, pPaymentFile);
        
        // Validate record counts
        validateRecordCount(header, pPaymentFile);
        
        mLogger.info("Business rule validation passed");
    }
    
    /**
     * Validates header information.
     * 
     * @param pHeader Header to validate
     * @throws BulkPayFileSysValExcept if header is invalid
     */
    private void validateHeader(BulkPayHeader pHeader) 
            throws BulkPayFileSysValExcept {
        
        if (pHeader == null) {
            throw new BulkPayFileSysValExcept("Header is missing");
        }
        
        // Validate header marker
        if (!BulkPaymentConstants.HEADER_MARKER.equals(pHeader.header)) {
            String errorMsg = "Invalid header marker: expected '" + 
                BulkPaymentConstants.HEADER_MARKER + "', found '" + 
                pHeader.header + "'";
            mLogger.error(errorMsg);
            throw new BulkPayFileSysValExcept(errorMsg);
        }
        
        // Validate required fields are populated
        if (!pHeader.isValid()) {
            throw new BulkPayFileSysValExcept(
                "Header is missing required fields");
        }
        
        mLogger.debug("Header validation passed");
    }
    
    /**
     * Validates trailer information.
     * 
     * @param pTrailer Trailer to validate
     * @throws BulkPayFileSysValExcept if trailer is invalid
     */
    private void validateTrailer(BulkPayTrailer pTrailer) 
            throws BulkPayFileSysValExcept {
        
        if (pTrailer == null) {
            throw new BulkPayFileSysValExcept("Trailer is missing");
        }
        
        // Validate trailer marker
        if (!BulkPaymentConstants.TRAILER_MARKER.equals(pTrailer.trailer)) {
            String errorMsg = "Invalid trailer marker: expected '" + 
                BulkPaymentConstants.TRAILER_MARKER + "', found '" + 
                pTrailer.trailer + "'";
            mLogger.error(errorMsg);
            throw new BulkPayFileSysValExcept(errorMsg);
        }
        
        mLogger.debug("Trailer validation passed");
    }
    
    /**
     * Validates entry type is either MULTI or SINGLE.
     * 
     * @param pHeader Header containing entry type
     * @param pPaymentFile Complete payment file
     * @throws BulkPayFileSysValExcept if entry type is invalid
     */
    private void validateEntryType(BulkPayHeader pHeader, 
                                     BulkPayFile pPaymentFile) 
            throws BulkPayFileSysValExcept {
        
        String entryType = pHeader.multiSingleEntry;
        
        // Validate entry type is recognized
        if (!BulkPaymentConstants.TYPE_MULTI.equals(entryType) && 
            !BulkPaymentConstants.TYPE_SINGLE.equals(entryType)) {
            String errorMsg = "Invalid entry type: " + entryType + 
                " (must be MULTI or SINGLE)";
            mLogger.error(errorMsg);
            throw new BulkPayFileSysValExcept(errorMsg);
        }
        
        // Validate MULTI type has detail lines
        if (BulkPaymentConstants.TYPE_MULTI.equals(entryType)) {
            if (pPaymentFile.getDetailLines().isEmpty()) {
                String errorMsg = 
                    "MULTI entry type must have at least one detail record";
                mLogger.error(errorMsg);
                throw new BulkPayFileSysValExcept(errorMsg);
            }
        }
        
        // Validate SINGLE type has no detail lines
        if (BulkPaymentConstants.TYPE_SINGLE.equals(entryType)) {
            if (!pPaymentFile.getDetailLines().isEmpty()) {
                mLogger.warn("SINGLE entry type should not have detail records, " +
                    "but found " + pPaymentFile.getDetailLines().size() + 
                    " detail line(s)");
            }
        }
        
        mLogger.debug("Entry type validation passed: " + entryType);
    }
    
    /**
     * Validates record count matches header specification.
     * 
     * @param pHeader Header containing expected count
     * @param pPaymentFile Complete payment file
     * @throws BulkPayFileSysValExcept if counts don't match
     */
    private void validateRecordCount(BulkPayHeader pHeader, 
                                       BulkPayFile pPaymentFile) 
            throws BulkPayFileSysValExcept {
        
        // Only validate count for MULTI entry type
        if (!BulkPaymentConstants.TYPE_MULTI.equals(pHeader.multiSingleEntry)) {
            return;
        }
        
        try {
            int expectedCount = Integer.parseInt(pHeader.totalCount);
            int actualCount = pPaymentFile.getDetailLineCount();
            
            if (expectedCount != actualCount) {
                String errorMsg = String.format(
                    "Record count mismatch: header specifies %d but found %d detail records",
                    expectedCount, actualCount);
                mLogger.error(errorMsg);
                throw new BulkPayFileSysValExcept(errorMsg);
            }
            
            mLogger.debug("Record count validation passed: " + actualCount + " records");
            
        } catch (NumberFormatException e) {
            String errorMsg = "Invalid total count in header: " + pHeader.totalCount;
            mLogger.error(errorMsg, e);
            throw new BulkPayFileSysValExcept(errorMsg, e);
        }
    }
    
    // ============================================================================
    // UTILITY METHODS
    // ============================================================================
    
    /**
     * Performs complete validation (structure + business rules).
     * Convenience method that combines all validations.
     * 
     * @param pFileContent Raw file content
     * @param pPaymentFile Parsed payment file
     * @param pFileId File identifier
     * @throws BulkPayFileSysValExcept if any validation fails
     */
    public void validateComplete(String pFileContent, 
                                   BulkPayFile pPaymentFile,
                                   String pFileId) 
            throws BulkPayFileSysValExcept {
        
        validateFileStructure(pFileContent, pFileId);
        validateBusinessRules(pPaymentFile);
        
        mLogger.info("Complete validation passed for file: " + pFileId);
    }
}
