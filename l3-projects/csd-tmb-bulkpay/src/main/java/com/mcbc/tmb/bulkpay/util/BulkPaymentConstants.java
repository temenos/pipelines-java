package com.mcbc.tmb.bulkpay.util;

/**
 * Title: BulkPaymentConstants.java
 * Author: Refactored from BulkPaymentFileProcessService
 * Date Created: 14/11/2025
 * 
 * Purpose:
 * Centralized constants for bulk payment file processing.
 * Contains all configuration values, field indices, and error codes.
 * 
 * Modification History:
 * Date        | Developer   | Ticket/CR | Description
 * ------------|-------------|-----------|----------------------------------
 * 14/11/2025  | Refactor    | REVIEW-03 | Extracted from main service class
 */
public final class BulkPaymentConstants {
    
    // Prevent instantiation
    private BulkPaymentConstants() {
        throw new AssertionError("Cannot instantiate constants class");
    }
    
    // ============================================================================
    // CONFIGURATION CONSTANTS
    // ============================================================================
    
    /** Record name in EB.INTERFACE.LOAD.TMB */
    public static final String RECORD_NAME = "BULKPAYMENT.TMB";
    
    /** Field delimiter in pipe-delimited format */
    public static final String DELIMITER = "\\|";
    
    // ============================================================================
    // FILE FORMAT MARKERS
    // ============================================================================
    
    /** Header record marker */
    public static final String HEADER_MARKER = "H";
    
    /** Trailer record marker */
    public static final String TRAILER_MARKER = "T";
    
    // ============================================================================
    // STATUS VALUES
    // ============================================================================
    
    /** Status for newly uploaded files */
    public static final String STATUS_UPLOADED = "UPLOADED";
    
    // ============================================================================
    // ENTRY TYPES
    // ============================================================================
    
    /** Multiple payment transactions per file */
    public static final String TYPE_MULTI = "MULTI";
    
    /** Single consolidated payment per file */
    public static final String TYPE_SINGLE = "SINGLE";
    
    // ============================================================================
    // DIRECTION TYPES
    // ============================================================================
    
    /** Debit transaction direction */
    public static final String DIRECTION_DEBIT = "DEBIT";
    
    /** Credit transaction direction */
    public static final String DIRECTION_CREDIT = "CREDIT";
    
    // ============================================================================
    // FIELD POSITION CONSTANTS (Pipe-Delimited Format)
    // ============================================================================
    
    /** Position of header marker in header line */
    public static final int HEADER_INDEX = 0;
    
    /** Position of trailer marker in trailer line */
    public static final int TRAILER_INDEX = 13;
    
    /** Position of payment type in header */
    public static final int PAYMENT_TYPE_INDEX = 1;
    
    /** Position of customer ID in header */
    public static final int CUSTOMER_ID_INDEX = 2;
    
    /** Position of account number in header */
    public static final int ACCOUNT_NUMBER_INDEX = 3;
    
    /** Position of currency in header */
    public static final int CURRENCY_INDEX = 4;
    
    /** Position of bulk credit/debit indicator in header */
    public static final int BULK_CREDIT_DEBIT_INDEX = 5;
    
    /** Position of wash account in header */
    public static final int WASH_ACCOUNT_INDEX = 6;
    
    /** Position of multi/single entry indicator in header */
    public static final int MULTI_SINGLE_ENTRY_INDEX = 7;
    
    /** Position of narrative in header */
    public static final int NARRATIVE_INDEX = 8;
    
    /** Position of num serie op in header */
    public static final int NUM_SERIE_OP_INDEX = 9;
    
    /** Position of receiver BIC in header */
    public static final int RECEIVER_BIC_INDEX = 10;
    
    /** Position of total count in header */
    public static final int TOTAL_COUNT_INDEX = 11;
    
    /** Position of total amount in header */
    public static final int TOTAL_AMOUNT_INDEX = 12;
    
    // ============================================================================
    // VALIDATION CONSTANTS
    // ============================================================================
    
    /** Minimum number of fields required in header line */
    public static final int MINIMUM_FIELDS = 14;
    
    /** Minimum number of lines in a valid file (header + trailer) */
    public static final int MINIMUM_FILE_LINES = 2;
    
    // ============================================================================
    // ERROR MESSAGE IDS
    // ============================================================================
    
    /** Configuration record not found in EB.INTERFACE.LOAD.TMB */
    public static final String ERR_CONFIG_NOT_FOUND = "EB-CSD.BULKPAY.CONFIG.NOT.FOUND";
    
    /** File not found in deposit directory */
    public static final String ERR_FILE_NOT_FOUND = "EB-CSD.BULKPAY.FILE.NOT.FOUND";
    
    /** Invalid file format detected */
    public static final String ERR_INVALID_FORMAT = "EB-CSD.BULKPAY.INVALID.FORMAT";
    
    /** Header/trailer mismatch or validation failure */
    public static final String ERR_HEADER_MISMATCH = "EB-CSD.BULKPAY.HEADER.MISMATCH";
    
    /** Failed to write T24 record */
    public static final String ERR_WRITE_FAILED = "EB-CSD.BULKPAY.WRITE.FAILED";
    
    /** Failed to move file to backup/error directory */
    public static final String ERR_FILE_MOVE_FAILED = "EB-CSD.BULKPAY.FILE.MOVE.FAILED";
    
    /** Invalid filename format */
    public static final String ERR_INVALID_FILENAME = "EB-CSD.BULKPAY.INVALID.FILENAME";
    
    // ============================================================================
    // DETAIL LINE FIELD POSITIONS
    // ============================================================================
    
    /** Position of credit account in detail line */
    public static final int DETAIL_CREDIT_ACCOUNT_INDEX = 0;
    
    /** Position of debit account in detail line */
    public static final int DETAIL_DEBIT_ACCOUNT_INDEX = 1;
    
    /** Position of currency in detail line */
    public static final int DETAIL_CURRENCY_INDEX = 2;
    
    /** Position of amount in detail line */
    public static final int DETAIL_AMOUNT_INDEX = 3;
    
    /** Position of ordering customer in detail line */
    public static final int DETAIL_ORDERING_CUSTOMER_INDEX = 4;
    
    /** Position of payment narrative in detail line */
    public static final int DETAIL_PAYMENT_NARRATIVE_INDEX = 5;
    
    /** Position of beneficiary name in detail line */
    public static final int DETAIL_BENEFICIARY_NAME_INDEX = 6;
    
    /** Position of beneficiary address in detail line */
    public static final int DETAIL_BENEFICIARY_ADDRESS_INDEX = 7;
    
    /** Position of license number in detail line */
    public static final int DETAIL_LICENSE_NUMBER_INDEX = 8;
    
    /** Minimum fields required in detail line */
    public static final int DETAIL_MINIMUM_FIELDS = 9;
}
