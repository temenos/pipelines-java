package com.mcbc.tmb.bulkpay.parser;

import com.mcbc.tmb.bulkpay.file.BulkPayFileSysValExcept;
import com.mcbc.tmb.bulkpay.model.BulkPayFile;

/**
 * Title: FileFormatParser.java
 * Author: Refactored from BulkPaymentFileProcessService
 * Date Created: 14/11/2025
 * 
 * Purpose:
 * Interface for parsing bulk payment files.
 * Implementations handle specific file formats (MULTI, SINGLE).
 * 
 * Design Pattern:
 * Strategy pattern - different parsers for different file formats.
 * ParserFactory selects appropriate parser based on file content.
 * 
 * Responsibilities:
 * - Define contract for file parsing
 * - Determine if parser can handle specific format
 * - Parse file content into structured BulkPaymentFile object
 * 
 * Modification History:
 * Date        | Developer   | Ticket/CR | Description
 * ------------|-------------|-----------|----------------------------------
 * 14/11/2025  | Refactor    | REVIEW-03 | Extracted from main service class
 */
public interface FileFormatParser {
    
    /**
     * Checks if this parser can handle the given file content.
     * 
     * @param pFileContent Raw file content
     * @return true if parser can handle this format
     */
    boolean canParse(String pFileContent);
    
    /**
     * Parses file content into structured format.
     * 
     * @param pFileContent Raw file content
     * @return Parsed payment file with header, details, and trailer
     * @throws BulkPayFileSysValExcept if parsing fails
     */
    BulkPayFile parse(String pFileContent) throws BulkPayFileSysValExcept;
}
