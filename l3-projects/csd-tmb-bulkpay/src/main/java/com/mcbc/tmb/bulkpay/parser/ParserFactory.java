package com.mcbc.tmb.bulkpay.parser;

import java.util.ArrayList;
import java.util.List;

import com.mcbc.tmb.bulkpay.file.BulkPayFileSysValExcept;

/**
 * Title: ParserFactory.java
 * Author: Refactored from BulkPaymentFileProcessService
 * Date Created: 14/11/2025
 * 
 * Purpose:
 * Factory for creating appropriate file format parser.
 * Uses Strategy pattern to select parser based on file content.
 * 
 * Design Pattern:
 * Factory pattern combined with Strategy pattern.
 * - Factory: Creates the right parser instance
 * - Strategy: Each parser implements FileFormatParser interface
 * 
 * Extensibility:
 * To add a new file format:
 * 1. Create new class implementing FileFormatParser
 * 2. Add instance to mParsers list in constructor
 * No changes needed to existing parsers or service code.
 * 
 * Modification History:
 * Date        | Developer   | Ticket/CR | Description
 * ------------|-------------|-----------|----------------------------------
 * 14/11/2025  | Refactor    | REVIEW-03 | Extracted from main service class
 */
public class ParserFactory {
    
    // ============================================================================
    // MEMBER VARIABLES
    // ============================================================================
    
    /** List of available parsers */
    private final List<FileFormatParser> mParsers;
    
    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================
    
    /**
     * Constructs a ParserFactory with all available parsers.
     * Parsers are checked in order, first matching parser is used.
     */
    public ParserFactory() {
        mParsers = new ArrayList<>();
        
        // Add all available parsers
        mParsers.add(new MultiEntryParser());
        mParsers.add(new SingleEntryParser());
        
        // To add new parser: mParsers.add(new NewFormatParser());
    }
    
    // ============================================================================
    // FACTORY METHODS
    // ============================================================================
    
    /**
     * Creates appropriate parser based on file content analysis.
     * 
     * @param pFileContent Raw file content
     * @return Parser that can handle this file format
     * @throws BulkPayFileSysValExcept if no parser can handle the format
     */
    public FileFormatParser createParser(String pFileContent) 
            throws BulkPayFileSysValExcept {
        
        if (pFileContent == null || pFileContent.trim().isEmpty()) {
            throw new BulkPayFileSysValExcept("File content is empty");
        }
        
        // Try each parser until one can handle the file
        for (FileFormatParser parser : mParsers) {
            if (parser.canParse(pFileContent)) {
                return parser;
            }
        }
        
        // No parser found
        throw new BulkPayFileSysValExcept(
            "No parser found for file format. " +
            "File must be MULTI or SINGLE entry type.");
    }
    
    /**
     * Detects the file format without creating a parser.
     * Useful for logging or pre-validation.
     * 
     * @param pFileContent Raw file content
     * @return Format name (e.g., "MULTI", "SINGLE") or "UNKNOWN"
     */
    public String detectFormat(String pFileContent) {
        
        if (pFileContent == null || pFileContent.trim().isEmpty()) {
            return "UNKNOWN";
        }
        
        for (FileFormatParser parser : mParsers) {
            if (parser.canParse(pFileContent)) {
                return parser.getClass().getSimpleName().replace("Parser", "").toUpperCase();
            }
        }
        
        return "UNKNOWN";
    }
    
    /**
     * Returns the number of available parsers.
     * Useful for testing and diagnostics.
     * 
     * @return Number of registered parsers
     */
    public int getParserCount() {
        return mParsers.size();
    }
}
