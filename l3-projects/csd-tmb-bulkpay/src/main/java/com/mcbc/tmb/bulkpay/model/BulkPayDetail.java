package com.mcbc.tmb.bulkpay.model;

/**
 * Title: BulkPaymentDetail.java
 * Author: Refactored from BulkPaymentFileProcessService
 * Date Created: 14/11/2025
 * 
 * Purpose:
 * Represents payment detail information from bulk payment file.
 * Used for individual payment records in MULTI entry files.
 * 
 * File Format (Detail Line):
 * CreditAcct|DebitAcct|Currency|Amount|OrderingCustomer|Narrative|
 * BeneficiaryName|BeneficiaryAddr|LicenseNo|
 * 
 * Modification History:
 * Date        | Developer   | Ticket/CR | Description
 * ------------|-------------|-----------|----------------------------------
 * 14/11/2025  | Refactor    | REVIEW-03 | Extracted from main service class
 */
public class BulkPayDetail {
    
    // ============================================================================
    // MEMBER VARIABLES
    // ============================================================================
    
    /** Header content for this detail record */
    public String headerContent;
    
    /** Record content for this detail */
    public String recordContent;
    
    /** Credit account number */
    public String creditAccount;
    
    /** Debit account number */
    public String debitAccount;
    
    /** Currency code */
    public String currency;
    
    /** Transaction amount */
    public String amount;
    
    /** Ordering customer reference */
    public String orderingCustomer;
    
    /** Payment narrative/description */
    public String paymentNarrative;
    
    /** Beneficiary name */
    public String beneficiaryName;
    
    /** Beneficiary address */
    public String beneficiaryAddress;
    
    /** License number */
    public String licenseNumber;
    
    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================
    
    /**
     * Default constructor.
     */
    public BulkPayDetail() {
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
        return currency != null && !currency.trim().isEmpty()
            && amount != null && !amount.trim().isEmpty()
            && (creditAccount != null || debitAccount != null);
    }
    
    /**
     * Returns string representation for debugging.
     * 
     * @return String representation of detail
     */
    @Override
    public String toString() {
        return String.format("BulkPaymentDetail[credit=%s, debit=%s, " +
            "currency=%s, amount=%s, beneficiary=%s]",
            creditAccount, debitAccount, currency, amount, beneficiaryName);
    }
}
