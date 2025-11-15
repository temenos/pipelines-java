package com.mcbc.tmb.bulkpay.file;

import com.mcbc.tmb.bulkpay.util.BulkPaymentLogger;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Title: BulkPaymentFileReader.java
 * Author: t.kpohraror
 * Date Created: 14/11/2025
 * 
 * Purpose:
 * Reads bulk payment files from file system.
 * 
 * IMPORTANT: This is a framework-independent helper class.
 * NO T24 API imports allowed. All T24 interaction happens in the ServiceLifecycle hook.
 * 
 * T24 CSD Compliance:
 * - Helper classes must be framework-independent
 * - Only ServiceLifecycle implementation should import com.temenos.*
 * - Uses standard Java exceptions, not T24IOException
 * 
 * Modification History:
 * Date        | Developer   | Ticket/CR | Description
 * ------------|-------------|-----------|----------------------------------
 * 14/11/2025  | Refactor    | REVIEW-04 | Framework-independent refactoring
 */
public class BulkPayFileSysReader {
    
    // ============================================================================
    // MEMBER VARIABLES
    // ============================================================================
    
    /** Logger for this class */
    private final BulkPaymentLogger mLogger;
    
    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================
    
    /**
     * Constructs a BulkPaymentFileReader.
     * 
     * @param pLogger Logger instance
     */
    public BulkPayFileSysReader(BulkPaymentLogger pLogger) {
        this.mLogger = pLogger;
    }
    
    // ============================================================================
    // FILE READING
    // ============================================================================
    
    /**
     * Reads entire file content into a string.
     * 
     * NOTE: Throws standard IOException, not T24IOException.
     * The ServiceLifecycle hook will catch and convert to T24CoreException.
     * 
     * @param pDirectoryPath Directory containing the file
     * @param pFileId File name
     * @return File contents as string with line separators preserved
     * @throws IOException if file cannot be read
     */
    public String readFile(String pDirectoryPath, String pFileId) 
            throws IOException {
        
        Path filePath = Paths.get(pDirectoryPath, pFileId);
        
        // Validate file exists
        if (!Files.exists(filePath)) {
            String errorMsg = "File not found: " + pFileId + " in " + pDirectoryPath;
            mLogger.error(errorMsg);
            throw new IOException(errorMsg);
        }
        
        // Validate it's a regular file
        if (!Files.isRegularFile(filePath)) {
            String errorMsg = "Path is not a regular file: " + pFileId;
            mLogger.error(errorMsg);
            throw new IOException(errorMsg);
        }
        
        // Read file content
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            
            StringBuilder content = new StringBuilder();
            String line;
            
            while ((line = reader.readLine()) != null) {
                content.append(line).append(System.lineSeparator());
            }
            
            String fileContent = content.toString();
            mLogger.info("Successfully read file: " + pFileId + 
                " (" + fileContent.length() + " characters)");
            
            return fileContent;
            
        } catch (IOException e) {
            String errorMsg = "Failed to read file: " + pFileId;
            mLogger.error(errorMsg, e);
            throw new IOException(errorMsg, e);
        }
    }
    
    /**
     * Reads file and returns as array of lines.
     * Convenience method for line-by-line processing.
     * 
     * @param pDirectoryPath Directory containing the file
     * @param pFileId File name
     * @return Array of lines from the file
     * @throws IOException if file cannot be read
     */
    public String[] readFileLines(String pDirectoryPath, String pFileId) 
            throws IOException {
        
        String content = readFile(pDirectoryPath, pFileId);
        return content.split(System.lineSeparator());
    }
    
    /**
     * Counts the number of lines in a file without reading entire content.
     * Useful for validation before full read.
     * 
     * @param pDirectoryPath Directory containing the file
     * @param pFileId File name
     * @return Number of lines in file
     * @throws IOException if file cannot be accessed
     */
    public long countLines(String pDirectoryPath, String pFileId) 
            throws IOException {
        
        Path filePath = Paths.get(pDirectoryPath, pFileId);
        
        if (!Files.exists(filePath)) {
            String errorMsg = "File not found: " + pFileId;
            mLogger.error(errorMsg);
            throw new IOException(errorMsg);
        }
        
        try {
            long lineCount = Files.lines(filePath).count();
            mLogger.debug("File " + pFileId + " contains " + lineCount + " lines");
            return lineCount;
            
        } catch (IOException e) {
            String errorMsg = "Failed to count lines in file: " + pFileId;
            mLogger.error(errorMsg, e);
            throw new IOException(errorMsg, e);
        }
    }
}
