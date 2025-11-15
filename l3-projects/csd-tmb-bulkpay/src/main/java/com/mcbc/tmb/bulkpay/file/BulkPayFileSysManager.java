package com.mcbc.tmb.bulkpay.file;

import com.mcbc.tmb.bulkpay.config.BulkPaymentConfiguration;
import com.mcbc.tmb.bulkpay.util.BulkPaymentLogger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Title: FileSystemManager.java
 * Author: Refactored from BulkPaymentFileProcessService
 * Date Created: 14/11/2025
 * 
 * Purpose:
 * Manages file system operations for bulk payment processing.
 * Handles file movement, directory scanning, and error logging.
 * 
 * Responsibilities:
 * - Scan deposit directory for files to process
 * - Move successfully processed files to backup directory
 * - Move failed files to error directory with error logs
 * - Validate directory existence
 * 
 * Modification History:
 * Date        | Developer   | Ticket/CR | Description
 * ------------|-------------|-----------|----------------------------------
 * 14/11/2025  | Refactor    | REVIEW-03 | Extracted from main service class
 */
public class BulkPayFileSysManager {
    
    // ============================================================================
    // MEMBER VARIABLES
    // ============================================================================
    
    /** Configuration containing directory paths */
    private final BulkPaymentConfiguration mConfig;
    
    /** Logger for this class */
    private final BulkPaymentLogger mLogger;
    
    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================
    
    /**
     * Constructs a FileSystemManager.
     * 
     * @param pConfig Configuration with directory paths
     * @param pLogger Logger instance
     */
    public BulkPayFileSysManager(BulkPaymentConfiguration pConfig, 
                             BulkPaymentLogger pLogger) {
        this.mConfig = pConfig;
        this.mLogger = pLogger;
        validateDirectories();
    }
    
    // ============================================================================
    // DIRECTORY OPERATIONS
    // ============================================================================
    
    /**
     * Validates that all required directories exist and are accessible.
     * Logs warnings if directories do not exist but does not throw exceptions.
     */
    private void validateDirectories() {
        validateDirectory(mConfig.getInPath(), "Deposit directory");
        validateDirectory(mConfig.getBackupPath(), "Backup directory");
        validateDirectory(mConfig.getErrorPath(), "Error directory");
    }
    
    /**
     * Validates a single directory path.
     * 
     * @param pPath Directory path to validate
     * @param pDescription Description for logging
     */
    private void validateDirectory(String pPath, String pDescription) {
        
        if (pPath == null || pPath.trim().isEmpty()) {
            mLogger.warn(pDescription + " path is not configured");
            return;
        }
        
        Path path = Paths.get(pPath);
        
        if (!Files.exists(path)) {
            mLogger.warn(pDescription + " does not exist: " + pPath);
        } else if (!Files.isDirectory(path)) {
            mLogger.warn(pDescription + " is not a directory: " + pPath);
        } else {
            mLogger.debug(pDescription + " validated: " + pPath);
        }
    }
    
    // ============================================================================
    // FILE SCANNING
    // ============================================================================
    
    /**
     * Scans the deposit directory and returns list of files to process.
     * 
     * @return List of file names found in deposit directory
     */
    public List<String> scanDepositDirectory() {
        
        Path directoryPath = Paths.get(mConfig.getInPath());
        
        // Validate directory exists
        if (!Files.exists(directoryPath) || !Files.isDirectory(directoryPath)) {
            mLogger.error("Deposit directory invalid: " + mConfig.getInPath());
            return new ArrayList<>();
        }
        
        // List files in directory
        String[] fileNames = directoryPath.toFile().list();
        
        if (fileNames == null || fileNames.length == 0) {
            mLogger.info("No files found in deposit directory");
            return new ArrayList<>();
        }
        
        List<String> fileList = Arrays.asList(fileNames);
        mLogger.info("Found " + fileList.size() + " file(s) to process");
        
        // Log each file found
        for (String fileName : fileList) {
            mLogger.debug("  - " + fileName);
        }
        
        return fileList;
    }
    
    // ============================================================================
    // FILE MOVEMENT
    // ============================================================================
    
    /**
     * Moves file to backup directory after successful processing.
     * 
     * @param pFileId File identifier (name)
     */
    public void moveToBackup(String pFileId) {
        
        Path sourcePath = Paths.get(mConfig.getInPath(), pFileId);
        Path destPath = Paths.get(mConfig.getBackupPath(), pFileId);
        
        try {
            Files.move(sourcePath, destPath, StandardCopyOption.REPLACE_EXISTING);
            mLogger.info("Moved file to backup: " + pFileId);
            
        } catch (IOException e) {
            mLogger.error("Failed to move file to backup: " + pFileId, e);
        }
    }
    
    /**
     * Moves file to error directory and creates error log file.
     * 
     * @param pFileId File identifier (name)
     * @param pErrorMessage Error message describing the failure
     */
    public void moveToError(String pFileId, String pErrorMessage) {
        
        Path sourcePath = Paths.get(mConfig.getInPath(), pFileId);
        Path destPath = Paths.get(mConfig.getErrorPath(), pFileId);
        
        try {
            // Create error log file with details
            createErrorLog(pFileId, pErrorMessage);
            
            // Move file to error directory
            Files.move(sourcePath, destPath, StandardCopyOption.REPLACE_EXISTING);
            mLogger.warn("Moved file to error directory: " + pFileId);
            
        } catch (IOException e) {
            mLogger.error("Failed to move file to error directory: " + pFileId, e);
        }
    }
    
    /**
     * Creates an error log file with failure details.
     * 
     * @param pFileId File identifier
     * @param pErrorMessage Error message
     */
    private void createErrorLog(String pFileId, String pErrorMessage) {
        
        Path errorLogPath = Paths.get(mConfig.getErrorPath(), pFileId + ".error");
        
        try {
            List<String> errorLines = Arrays.asList(
                "================================================================================",
                "Error processing file: " + pFileId,
                "Date: " + mConfig.getToday(),
                "Company: " + mConfig.getCompanyId(),
                "Error: " + pErrorMessage,
                "================================================================================",
                "",
                "Please check the file format and content, then resubmit to the deposit directory."
            );
            
            Files.write(errorLogPath, errorLines);
            mLogger.debug("Created error log: " + errorLogPath);
            
        } catch (IOException e) {
            mLogger.error("Failed to create error log for: " + pFileId, e);
        }
    }
    
    // ============================================================================
    // UTILITY METHODS
    // ============================================================================
    
    /**
     * Checks if a file exists in the deposit directory.
     * 
     * @param pFileId File identifier
     * @return true if file exists
     */
    public boolean fileExists(String pFileId) {
        Path filePath = Paths.get(mConfig.getInPath(), pFileId);
        return Files.exists(filePath);
    }
    
    /**
     * Returns the full path to a file in the deposit directory.
     * 
     * @param pFileId File identifier
     * @return Full file path
     */
    public String getFullPath(String pFileId) {
        return Paths.get(mConfig.getInPath(), pFileId).toString();
    }
}
