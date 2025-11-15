package com.mcbc.tmb.bulkpay.parser;

import com.mcbc.tmb.bulkpay.file.BulkPayFileSysValExcept;
import com.mcbc.tmb.bulkpay.model.BulkPayFile;
import com.mcbc.tmb.bulkpay.model.BulkPayHeader;
import com.mcbc.tmb.bulkpay.model.BulkPayTrailer;
import com.mcbc.tmb.bulkpay.util.BulkPaymentConstants;

import java.util.ArrayList;
import java.util.List;

/**
 * Title: MultiEntryParser.java
 * Author: Refactored from BulkPaymentFileProcessService
 * Date Created: 14/11/2025
 * 
 * Purpose:
 * Parser for MULTI entry bulk payment files.
 * MULTI files contain multiple payment detail records between header and trailer.
 * 
 * File Structure:
 * Line 1: Header (H|...)
 * Line 2-N: Detail records (one per payment transaction)
 * Line N+1: Trailer (T|)
 * 
 * Responsibilities:
 * - Detect MULTI format files
 * - Parse header line into BulkPaymentHeader object
 * - Extract all detail lines for later processing
 * - Parse trailer line into BulkPaymentTrailer object
 * 
 * Modification History:
 * Date        | Developer   | Ticket/CR | Description
 * ------------|-------------|-----------|----------------------------------
 * 14/11/2025  | Refactor    | REVIEW-03 | Extracted from main service class
 */
public class MultiEntryParser implements FileFormatParser {
    
    // ============================================================================
    // CONSTANTS
    // ============================================================================
    
    /** Field delimiter for pipe-delimited format */
    private static final String DELIMITER = BulkPaymentConstants.DELIMITER;
    
    // ============================================================================
    // FORMAT DETECTION
    // ============================================================================
    
    /**
     * Checks if this parser can handle the given file content.
     * Returns true if the header indicates MULTI entry type.
     * 
     * @param pFileContent Raw file content
     * @return true if this is a MULTI format file
     */
    @Override
    public boolean canParse(String pFileContent) {
        
        if (pFileContent == null || pFileContent.trim().isEmpty()) {
            return false;
        }
        
        String[] lines = pFileContent.split(System.lineSeparator());
        
        if (lines.length < BulkPaymentConstants.MINIMUM_FILE_LINES) {
            return false;
        }
        
        // Check header line for MULTI indicator
        String[] headerFields = lines[0].split(DELIMITER);
        
        if (headerFields.length <= BulkPaymentConstants.MULTI_SINGLE_ENTRY_INDEX) {
            return false;
        }
        
        String entryType = headerFields[BulkPaymentConstants.MULTI_SINGLE_ENTRY_INDEX];
        return BulkPaymentConstants.TYPE_MULTI.equals(entryType);
    }
    
    // ============================================================================
    // PARSING
    // ============================================================================
    
    /**
     * Parses MULTI format file into structured BulkPaymentFile object.
     * 
     * @param pFileContent Raw file content
     * @return Parsed payment file
     * @throws BulkPayFileSysValExcept if parsing fails
     */
    @Override
    public BulkPayFile parse(String pFileContent) 
            throws BulkPayFileSysValExcept {
        
        String[] lines = pFileContent.split(System.lineSeparator());
        
        if (lines.length < BulkPaymentConstants.MINIMUM_FILE_LINES) {
            throw new BulkPayFileSysValExcept(
                "File has insufficient lines for MULTI format");
        }
        
        // Parse header (first line)
        BulkPayHeader header = parseHeader(lines[0]);
        
        // Parse trailer (last line)
        BulkPayTrailer trailer = parseTrailer(lines[lines.length - 1]);
        
        // Extract detail lines (all lines between header and trailer)
        List<String> detailLines = new ArrayList<>();
        for (int i = 1; i < lines.length - 1; i++) {
            // Skip empty lines
            if (lines[i] != null && !lines[i].trim().isEmpty()) {
                detailLines.add(lines[i]);
            }
        }
        
        return new BulkPayFile(header, detailLines, trailer);
    }
    
    // ============================================================================
    // PRIVATE PARSING METHODS
    // ============================================================================
    
    /**
     * Parses header line into BulkPaymentHeader object.
     * 
     * @param pHeaderLine First line of file
     * @return Parsed header
     * @throws BulkPayFileSysValExcept if header format is invalid
     */
    private BulkPayHeader parseHeader(String pHeaderLine) 
            throws BulkPayFileSysValExcept {
        
        String[] fields = pHeaderLine.split(DELIMITER);
        
        if (fields.length < BulkPaymentConstants.MINIMUM_FIELDS) {
            throw new BulkPayFileSysValExcept(
                "Header has insufficient fields: expected " + 
                BulkPaymentConstants.MINIMUM_FIELDS + ", found " + fields.length);
        }
        
        BulkPayHeader header = new BulkPayHeader();
        
        try {
            header.header = fields[BulkPaymentConstants.HEADER_INDEX];
            header.paymentType = fields[BulkPaymentConstants.PAYMENT_TYPE_INDEX];
            header.customerId = fields[BulkPaymentConstants.CUSTOMER_ID_INDEX];
            header.accountNumber = fields[BulkPaymentConstants.ACCOUNT_NUMBER_INDEX];
            header.currency = fields[BulkPaymentConstants.CURRENCY_INDEX];
            header.bulkCreditDebit = fields[BulkPaymentConstants.BULK_CREDIT_DEBIT_INDEX];
            header.washAccount = fields[BulkPaymentConstants.WASH_ACCOUNT_INDEX];
            header.multiSingleEntry = fields[BulkPaymentConstants.MULTI_SINGLE_ENTRY_INDEX];
            header.narrative = fields[BulkPaymentConstants.NARRATIVE_INDEX];
            header.numSerieOp = fields[BulkPaymentConstants.NUM_SERIE_OP_INDEX];
            header.receiverBic = fields[BulkPaymentConstants.RECEIVER_BIC_INDEX];
            header.totalCount = fields[BulkPaymentConstants.TOTAL_COUNT_INDEX];
            header.totalAmount = fields[BulkPaymentConstants.TOTAL_AMOUNT_INDEX];
            
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new BulkPayFileSysValExcept(
                "Error parsing header: field index out of bounds", e);
        }
        
        return header;
    }
    
    /**
     * Parses trailer line into BulkPaymentTrailer object.
     * 
     * @param pTrailerLine Last line of file
     * @return Parsed trailer
     * @throws BulkPayFileSysValExcept if trailer format is invalid
     */
    private BulkPayTrailer parseTrailer(String pTrailerLine) 
            throws BulkPayFileSysValExcept {
        
        String[] fields = pTrailerLine.split(DELIMITER);
        
        if (fields.length == 0) {
            throw new BulkPayFileSysValExcept("Trailer line is empty");
        }
        
        BulkPayTrailer trailer = new BulkPayTrailer();
        trailer.trailer = fields[BulkPaymentConstants.TRAILER_INDEX];
        
        return trailer;
    }
}
