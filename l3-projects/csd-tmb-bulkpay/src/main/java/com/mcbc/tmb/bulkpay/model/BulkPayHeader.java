package com.mcbc.tmb.bulkpay.model;

/**
 * Title: BulkPaymentHeader.java
 * Author: Refactored from BulkPaymentFileProcessService
 * Date Created: 14/11/2025
 * 
 * Purpose:
 * Represents header information from bulk payment file.
 * Contains all metadata fields from the first line of the file.
 * 
 * File Format:
 * H|PaymentType|CustomerID|AccountNo|Currency|CreditDebit|WashAcct|MultiSingle|
 * Narrative|NumSerieOp|ReceiverBIC|TotalCount|TotalAmount|
 * 
 * Modification History:
 * Date        | Developer   | Ticket/CR | Description
 * ------------|-------------|-----------|----------------------------------
 * 14/11/2025  | Refactor    | REVIEW-03 | Extracted from main service class
 */
public class BulkPayHeader {
    
    // ============================================================================
    // MEMBER VARIABLES
    // ============================================================================
    
    /** Header marker (should be "H") */
    public String header;
    
    /** Payment type (e.g., PACS008) */
    public String paymentType;
    
    /** Customer ID making the bulk payment */
    public String customerId;
    
    /** Primary account number for the bulk payment */
    public String accountNumber;
    
    /** Currency code (e.g., USD, EUR, KES) */
    public String currency;
    
    /** Direction indicator (DEBIT or CREDIT) */
    public String bulkCreditDebit;
    
    /** Wash account for clearing */
    public String washAccount;
    
    /** Entry type (MULTI or SINGLE) */
    public String multiSingleEntry;
    
    /** Payment narrative/description */
    public String narrative;
    
    /** Number serie operation */
    public String numSerieOp;
    
    /** Receiver BIC code */
    public String receiverBic;
    
    /** Total count of payment transactions */
    public String totalCount;
    
    /** Total amount of all payments */
    public String totalAmount;
    
    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================
    
    /**
     * Default constructor.
     */
    public BulkPayHeader() {
        // Default constructor for parsing
    }
    
    // ============================================================================
    // UTILITY METHODS
    // ============================================================================
    
    /**
     * Validates that required fields are not null or empty.
     * 
     * @return true if all required fields are populated
     */
    public boolean isValid() {
        return header != null && !header.trim().isEmpty()
            && paymentType != null && !paymentType.trim().isEmpty()
            && customerId != null && !customerId.trim().isEmpty()
            && accountNumber != null && !accountNumber.trim().isEmpty()
            && currency != null && !currency.trim().isEmpty()
            && multiSingleEntry != null && !multiSingleEntry.trim().isEmpty();
    }
    
    /**
     * Returns string representation for debugging.
     * 
     * @return String representation of header
     */
    @Override
    public String toString() {
        return String.format("BulkPaymentHeader[type=%s, customer=%s, account=%s, " +
            "currency=%s, direction=%s, entryType=%s, count=%s, amount=%s]",
            paymentType, customerId, accountNumber, currency, bulkCreditDebit,
            multiSingleEntry, totalCount, totalAmount);
    }
}
