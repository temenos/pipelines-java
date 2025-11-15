package com.mcbc.tmb.bulkpay.config;

/**
 * Title: BulkPaymentConfiguration.java
 * Author: t.kpohraror
 * Date Created: 14/11/2025
 * 
 * Purpose:
 * Configuration value object for bulk payment file processing.
 * 
 * IMPORTANT: This is a framework-independent helper class.
 * NO T24 API imports allowed. All T24 interaction happens in the ServiceLifecycle hook.
 * 
 * T24 CSD Compliance:
 * - Helper classes must be framework-independent
 * - Only ServiceLifecycle implementation should import com.temenos.*
 * - This enables reusability and testability
 * 
 * Modification History:
 * Date        | Developer   | Ticket/CR | Description
 * ------------|-------------|-----------|----------------------------------
 * 14/11/2025  | t.kpohraror | REVIEW-04 | Framework-independent refactoring
 */
public class BulkPaymentConfiguration {
    
    // ============================================================================
    // MEMBER VARIABLES
    // ============================================================================
    
    /** Deposit directory path where files are placed */
    private final String mInPath;
    
    /** Backup directory path for successfully processed files */
    private final String mBackupPath;
    
    /** Load directory path (if needed) */
    private final String mLoadPath;
    
    /** Error directory path for failed files */
    private final String mErrorPath;
    
    /** Current company ID */
    private final String mCompanyId;
    
    /** Today's date in T24 format */
    private final String mToday;
    
    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================
    
    /**
     * Constructs configuration value object.
     * 
     * NOTE: All T24-specific loading happens in the ServiceLifecycle hook.
     * This class is just a data container (Plain Old Java Object).
     * 
     * @param pInPath Deposit directory path
     * @param pBackupPath Backup directory path
     * @param pLoadPath Load directory path
     * @param pErrorPath Error directory path
     * @param pCompanyId Company ID
     * @param pToday Today's date
     */
    public BulkPaymentConfiguration(String pInPath, String pBackupPath, 
                                     String pLoadPath, String pErrorPath,
                                     String pCompanyId, String pToday) {
        this.mInPath = pInPath;
        this.mBackupPath = pBackupPath;
        this.mLoadPath = pLoadPath;
        this.mErrorPath = pErrorPath;
        this.mCompanyId = pCompanyId;
        this.mToday = pToday;
    }
    
    // ============================================================================
    // GETTERS
    // ============================================================================
    
    /**
     * Returns the deposit directory path.
     * 
     * @return IN.PATH value
     */
    public String getInPath() {
        return mInPath;
    }
    
    /**
     * Returns the backup directory path.
     * 
     * @return BACKUP.PATH value
     */
    public String getBackupPath() {
        return mBackupPath;
    }
    
    /**
     * Returns the load directory path.
     * 
     * @return LOAD.PATH value
     */
    public String getLoadPath() {
        return mLoadPath;
    }
    
    /**
     * Returns the error directory path.
     * 
     * @return ERROR.PATH value
     */
    public String getErrorPath() {
        return mErrorPath;
    }
    
    /**
     * Returns the current company ID.
     * 
     * @return Company ID
     */
    public String getCompanyId() {
        return mCompanyId;
    }
    
    /**
     * Returns today's date.
     * 
     * @return Today's date in T24 format
     */
    public String getToday() {
        return mToday;
    }
    
    // ============================================================================
    // UTILITY METHODS
    // ============================================================================
    
    /**
     * Returns string representation for debugging.
     * 
     * @return String representation of configuration
     */
    @Override
    public String toString() {
        return String.format("BulkPaymentConfiguration[company=%s, date=%s, " +
            "inPath=%s, backupPath=%s, errorPath=%s]",
            mCompanyId, mToday, mInPath, mBackupPath, mErrorPath);
    }
}
