package com.mcbc.tmb.bulkpay.file;

/**
 * Title: FileValidationException.java
 * Author: Refactored from BulkPaymentFileProcessService
 * Date Created: 14/11/2025
 * 
 * Purpose:
 * Custom exception for bulk payment file validation failures.
 * This is a checked exception to force explicit handling of validation errors.
 * 
 * Usage:
 * Thrown when file structure or business rule validation fails.
 * Caught by the main service to move files to error directory.
 * 
 * Modification History:
 * Date        | Developer   | Ticket/CR | Description
 * ------------|-------------|-----------|----------------------------------
 * 14/11/2025  | Refactor    | REVIEW-03 | Extracted from main service class
 */
public class BulkPayFileSysValExcept extends Exception {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Constructs a new FileValidationException with the specified detail message.
     * 
     * @param pMessage The detail message explaining the validation failure
     */
    public BulkPayFileSysValExcept(String pMessage) {
        super(pMessage);
    }
    
    /**
     * Constructs a new FileValidationException with the specified detail message
     * and cause.
     * 
     * @param pMessage The detail message explaining the validation failure
     * @param pCause The cause of the validation failure
     */
    public BulkPayFileSysValExcept(String pMessage, Throwable pCause) {
        super(pMessage, pCause);
    }
}
