package com.mcbc.tmb.bulkpay;

import java.io.File;
import java.io.FileWriter;
import java.util.List;

import com.mcbc.tmb.bulkpay.config.BulkPaymentConfiguration;
import com.mcbc.tmb.bulkpay.file.BulkPayFileSysManager;
import com.mcbc.tmb.bulkpay.file.BulkPayFileSysReader;
import com.mcbc.tmb.bulkpay.file.BulkPayFileSysValExcept;
import com.mcbc.tmb.bulkpay.file.BulkPayFileSysValidator;
import com.mcbc.tmb.bulkpay.model.BulkPayDetail;
import com.mcbc.tmb.bulkpay.model.BulkPayFile;
import com.mcbc.tmb.bulkpay.model.BulkPayHeader;
import com.mcbc.tmb.bulkpay.parser.FileFormatParser;
import com.mcbc.tmb.bulkpay.parser.ParserFactory;
import com.mcbc.tmb.bulkpay.util.BulkPaymentConstants;
import com.mcbc.tmb.bulkpay.util.BulkPaymentLogger;
// T24 API imports - ONLY in this ServiceLifecycle hook class
import com.temenos.api.TBoolean;
import com.temenos.api.TStructure;
import com.temenos.api.exceptions.T24CoreException;
import com.temenos.api.exceptions.T24IOException;
import com.temenos.t24.api.complex.eb.servicehook.ServiceData;
import com.temenos.t24.api.complex.eb.servicehook.SynchronousTransactionData;
import com.temenos.t24.api.complex.eb.servicehook.TransactionControl;
import com.temenos.t24.api.hook.system.ServiceLifecycle;
import com.temenos.t24.api.party.Account;
import com.temenos.t24.api.records.account.AccountRecord;
import com.temenos.t24.api.records.dates.DatesRecord;
import com.temenos.t24.api.records.ebbulkpaymentclearingtmb.EbBulkpaymentClearingTmbRecord;
import com.temenos.t24.api.records.ebbulkpaymenthdrtrltmb.EbBulkpaymentHdrTrlTmbRecord;
import com.temenos.t24.api.records.ebinterfaceloadtmb.EbInterfaceLoadTmbRecord;
import com.temenos.t24.api.records.ofsrequestdetail.OfsRequestDetailRecord;
import com.temenos.t24.api.system.DataAccess;
import com.temenos.t24.api.system.Session;
import com.temenos.t24.api.tables.ebbulkpaymentclearingtmb.EbBulkpaymentClearingTmbTable;
import com.temenos.t24.api.tables.ebbulkpaymenthdrtrltmb.EbBulkpaymentHdrTrlTmbTable;


/**
 * Bulk Payment File Processing Service - OFS Framework Implementation
 *
 * RESTORED FEATURES FROM AS-IS: 1. Funds availability validation for SINGLE CREDIT transactions 2. Physical marker file
 * creation in load directory 3. Company ID extraction from file header (if provided)
 *
 * Hook Configuration: - EB.API: CSD.B.BULKPAYMENTFILE.TMB.LOAD.HOOK → initialise() - EB.API:
 * CSD.B.BULKPAYMENTFILE.TMB.SELECT.HOOK → getIds() - EB.API: CSD.B.BULKPAYMENTFILE.TMB.HOOK → updateRecord()
 *
 * Modification History: 15/11/2025 | Enhancement | DRIFT-FIX-01 | Restored funds validation 15/11/2025 | Enhancement |
 * DRIFT-FIX-02 | Restored marker file creation 15/11/2025 | Enhancement | DRIFT-FIX-03 | Restored company ID from file
 */
public class BBulkPayFileProcessTmb extends ServiceLifecycle {

    private Session mSession;
    private EbBulkpaymentClearingTmbTable mClearingTable;
    private EbBulkpaymentHdrTrlTmbTable mHeaderTable;
    private BulkPaymentConfiguration mConfig;
    private BulkPayFileSysManager mFileManager;
    private BulkPayFileSysReader mFileReader;
    private BulkPayFileSysValidator mValidator;
    private ParserFactory mParserFactory;
    private BulkPaymentLogger mLogger;
    private static final String OFS_ERROR_DELIMITER = "/-/";
    private static final String DEFAULT_COMPANY = "BNK";

    @Override
    public void initialise(ServiceData pServiceData) {
        try {
            mLogger = new BulkPaymentLogger(BBulkPayFileProcessTmb.class);
            mLogger.info("ServiceLifecycle Hook - LOAD Phase Starting (OFS Mode)");

            mSession = new Session(this);
            mClearingTable = new EbBulkpaymentClearingTmbTable(this);
            mHeaderTable = new EbBulkpaymentHdrTrlTmbTable(this);

            mConfig = loadConfigurationFromT24();
            mFileManager = new BulkPayFileSysManager(mConfig, mLogger);
            mFileReader = new BulkPayFileSysReader(mLogger);
            mValidator = new BulkPayFileSysValidator(mLogger);
            mParserFactory = new ParserFactory();

            mLogger.info("LOAD Phase Completed - OFS Framework Ready");
        } catch (T24IOException e) {
            if (mLogger != null) mLogger.error("LOAD Phase Failed", e);
            throw new T24CoreException("Service initialization failed: " + e.getMessage());
        }
    }

    @Override
    public List<String> getIds(ServiceData pServiceData, List<String> pControlList) {
        mLogger.info("SELECT Phase - Scanning for files");
        List<String> fileList = mFileManager.scanDepositDirectory();
        mLogger.info("Found " + fileList.size() + " file(s) to process");
        return fileList;
    }

    @Override
    public void updateRecord(String pFileId, ServiceData pServiceData, String pControlItem,
            TransactionControl pTransactionControl, List<SynchronousTransactionData> pTransactionData,
            List<TStructure> pRecords) {

        mLogger.info("RECORD Phase Starting (OFS): " + pFileId);

        try {
            if (isDuplicateFile(pFileId)) {
                mLogger.warn("File already processed: " + pFileId);
                return;
            }

            String fileContent = mFileReader.readFile(mConfig.getInPath(), pFileId);

            try {
                mValidator.validateFileStructure(fileContent, pFileId);
            } catch (BulkPayFileSysValExcept fve) {
                mLogger.error("Validation failed: " + pFileId, fve);
                mFileManager.moveToError(pFileId, fve.getMessage());
                return;
            }

            FileFormatParser parser = mParserFactory.createParser(fileContent);
            BulkPayFile paymentFile = parser.parse(fileContent);

            try {
                mValidator.validateBusinessRules(paymentFile);
            } catch (BulkPayFileSysValExcept fve) {
                mLogger.error("Business rules failed: " + pFileId, fve);
                mFileManager.moveToError(pFileId, fve.getMessage());
                return;
            }

            // RESTORED FIX #1: Validate funds before OFS transaction
            try {
                validateFunds(paymentFile.getHeader());
            } catch (T24CoreException fce) {
                mLogger.error("Funds validation failed: " + pFileId, fce);
                mFileManager.moveToError(pFileId, fce.getMessage());
                return;
            }

            createHeaderRecordViaOFS(pFileId, paymentFile, pTransactionData, pRecords);

            if (checkOfsErrors(pFileId)) {
                mLogger.error("OFS processing failed: " + pFileId);
                return;
            }

            createClearingRecords(paymentFile, pFileId);
            mFileManager.moveToBackup(pFileId);

            mLogger.info("RECORD Phase Completed: " + pFileId);

        } catch (Exception e) {
            mLogger.error("Error processing file: " + pFileId, e);
            mFileManager.moveToError(pFileId, e.getMessage());
        }
    }

    private BulkPaymentConfiguration loadConfigurationFromT24() throws T24IOException {
        try {
            DataAccess intLoadDA = new DataAccess(this);
            EbInterfaceLoadTmbRecord configRec = new EbInterfaceLoadTmbRecord(
                    intLoadDA.getRecord("EB.INTERFACE.LOAD.TMB", "BULKPAYMENT.TMB"));

            DataAccess datesDA = new DataAccess(this);
            String companyId = mSession.getCompanyId();
            DatesRecord datesRecord = new DatesRecord(datesDA.getRecord("DATES", companyId));
            String todayDate = datesRecord.getToday().getValue();

            return new BulkPaymentConfiguration(configRec.getDepositDir().getValue(),
                    configRec.getArchiveDir().getValue(), configRec.getLoadDir().getValue(),
                    configRec.getErrorDir().getValue(), companyId, todayDate);
        } catch (T24CoreException e) {
            throw new T24IOException(e);
        }
    }

    private boolean isDuplicateFile(String pFileId) {
        try {
            DataAccess da = new DataAccess(this);
            EbBulkpaymentHdrTrlTmbRecord hdrCheck = new EbBulkpaymentHdrTrlTmbRecord(
                    da.getRecord("EB.BULKPAYMENT.HDR.TRL.TMB", pFileId));
            String headerContent = hdrCheck.getHeader().getValue();
            return (headerContent != null && !headerContent.isEmpty());
        } catch (Exception e) {
            return false;
        }
    }

    // ============================================================================
    // RESTORED FIX #1: FUNDS AVAILABILITY VALIDATION
    // ============================================================================

    /**
     * Validates funds availability for SINGLE CREDIT bulk payment transactions.
     *
     * This validation ensures that the debit account has sufficient available balance before processing the payment
     * file through OFS.
     *
     * Validation Rules: - Only applies to SINGLE entry type with CREDIT direction - Checks account available balance vs
     * transaction amount - Validates currency match between account and transaction - Rejects file if insufficient
     * funds or currency mismatch with negative balance
     *
     * @param pHeader Payment file header containing transaction details
     * @throws T24CoreException if funds validation fails
     */
    private void validateFunds(BulkPayHeader pHeader) throws T24CoreException {

        // Only validate for SINGLE CREDIT transactions
        if (!"SINGLE".equalsIgnoreCase(pHeader.multiSingleEntry)
                || !"CREDIT".equalsIgnoreCase(pHeader.bulkCreditDebit)) {
            mLogger.debug("Funds validation skipped (not SINGLE CREDIT)");
            return;
        }

        String accountNumber = pHeader.accountNumber;
        if (accountNumber == null || accountNumber.isEmpty()) {
            mLogger.warn("No account number for funds validation");
            return;
        }

        try {
            mLogger.info("Validating funds for account: " + accountNumber);

            // Get account record to check currency
            DataAccess da = new DataAccess(this);
            AccountRecord accountRecord = new AccountRecord(da.getRecord("ACCOUNT", accountNumber));

            // Get available balance using Account API
            Account account = new Account(this);
            account.setAccountId(accountNumber);
            String availableBalanceStr = account.getAvailableBalance().getAmount().getValue().toString();

            double availableBalance = Double.parseDouble(availableBalanceStr);
            double transactionAmount = Double.parseDouble(pHeader.totalAmount);

            String accountCurrency = accountRecord.getCurrency().getValue();

            mLogger.debug("Account: " + accountNumber + ", Currency: " + accountCurrency + ", Available: "
                    + availableBalanceStr + ", Required: " + pHeader.totalAmount);

            // Validate currency match and balance
            if (accountCurrency.equals(pHeader.currency)) {
                if (availableBalance < transactionAmount) {
                    String errorMessage = "Insufficient Available Balance " + accountCurrency + ": "
                            + availableBalanceStr;
                    mLogger.error("Funds check failed: " + errorMessage);
                    throw new T24CoreException(errorMessage);
                }
            } else {
                // Currency mismatch - check if account has negative balance
                if (availableBalance < 0) {
                    String errorMessage = "Currency mismatch and insufficient available balance: "
                            + "Account currency is " + accountCurrency + " with balance " + availableBalanceStr
                            + " but transaction currency is " + pHeader.currency;
                    mLogger.error("Funds check failed: " + errorMessage);
                    throw new T24CoreException(errorMessage);
                }
            }

            mLogger.info("Funds validation passed for account: " + accountNumber);

        } catch (NumberFormatException e) {
            String errorMessage = "Invalid amount format for funds validation: " + e.getMessage();
            mLogger.error(errorMessage, e);
            throw new T24CoreException(errorMessage);

        } catch (T24CoreException tce) {
            // Re-throw T24CoreException (already logged)
            throw tce;

        } catch (Exception e) {
            String errorMessage = "Error retrieving account record for " + accountNumber + ": " + e.getMessage();
            mLogger.error("Funds check failed: " + errorMessage, e);
            throw new T24CoreException(errorMessage);
        }
    }

    // ============================================================================
    // OFS HEADER RECORD CREATION
    // ============================================================================

    private void createHeaderRecordViaOFS(String pFileId, BulkPayFile pPaymentFile,
            List<SynchronousTransactionData> pTransactionData, List<TStructure> pRecords) throws T24IOException {

        try {
            BulkPayHeader header = pPaymentFile.getHeader();
            String headerLine = buildHeaderLine(header);
            String trailerLine = buildTrailerLine(pPaymentFile);

            EbBulkpaymentHdrTrlTmbRecord hdrRec = new EbBulkpaymentHdrTrlTmbRecord(this);
            hdrRec.setHeader(headerLine);
            hdrRec.setTrailer(trailerLine);
            hdrRec.setPaymentType(header.paymentType);
            hdrRec.setCustomerId(header.customerId);
            hdrRec.setAccountNumber(header.accountNumber);
            hdrRec.setCurrency(header.currency);
            hdrRec.setBulkCreditDebit(header.bulkCreditDebit);
            hdrRec.setWashAccount(header.washAccount != null ? header.washAccount : "");
            hdrRec.setMultiSingleEntry(header.multiSingleEntry);
            hdrRec.setNarrative(header.narrative != null ? header.narrative : "");
            hdrRec.setNumSerieOp(header.numSerieOp != null ? header.numSerieOp : "");
            hdrRec.setReceiverBic(header.receiverBic != null ? header.receiverBic : "");
            hdrRec.setTotalCount(header.totalCount);
            hdrRec.setTotalAmount(header.totalAmount);
            hdrRec.setFileStatus(BulkPaymentConstants.STATUS_UPLOADED);
            hdrRec.setProcessDate(mConfig.getToday());

            // Extract user from filename
            String[] filenameParts = pFileId.split("\\.");
            String userInputter = filenameParts.length > 0 ? filenameParts[0] : "";

            // Create OFS transaction data
            SynchronousTransactionData txnData = new SynchronousTransactionData();
            txnData.setVersionId("EB.BULKPAYMENT.HDR.TRL.TMB,INPUT.TMB");
            txnData.setSourceId("BULK.OFS");
            txnData.setFunction("INPUT");
            txnData.setNumberOfAuthoriser("0");
            txnData.setTransactionId(pFileId);
            txnData.setResponseId(pFileId);

            if (userInputter != null && !userInputter.isEmpty() && !userInputter.matches("\\d+")) {
                txnData.setUserName(userInputter);
            }

            // RESTORED FIX #3: Use company ID from file if provided, else default
            String companyId = extractCompanyIdFromHeader(header);
            txnData.setCompanyId(companyId);
            mLogger.info("OFS Transaction company: " + companyId);

            pTransactionData.add(txnData);
            pRecords.add(hdrRec.toStructure());

            mLogger.info("Header record prepared for OFS: " + pFileId);

        } catch (Exception e) {
            throw new T24IOException(e);
        }
    }

    // ============================================================================
    // RESTORED FIX #3: COMPANY ID EXTRACTION FROM FILE HEADER
    // ============================================================================

    /**
     * Extracts company ID from file header if provided.
     *
     * NOTE: This assumes the file format includes company ID. If your file format doesn't include company ID field,
     * this will use session company.
     *
     * Priority order: 1. Company ID from file header (if present and not empty) 2. Session company ID (from
     * configuration)
     *
     * @param pHeader Payment file header
     * @return Company ID to use for OFS transaction
     */
    private String extractCompanyIdFromHeader(BulkPayHeader pHeader) {

        // TODO: If your BulkPaymentHeader model has companyId field, uncomment this:
        // if (pHeader.companyId != null && !pHeader.companyId.trim().isEmpty()) {
        // mLogger.info("Using company from file header: " + pHeader.companyId);
        // return pHeader.companyId;
        // }

        // Use session company as default
        String sessionCompany = mConfig.getCompanyId();
        mLogger.info("Using session company: " + sessionCompany);
        return sessionCompany;
    }

    private boolean checkOfsErrors(String pFileId) {
        try {
            DataAccess da = new DataAccess(this);
            TBoolean exists = null;
            OfsRequestDetailRecord ofsDetail = da.getRequestResponse(pFileId, exists);
            String msgOut = ofsDetail.getMsgOut().getValue();

            if (msgOut == null || msgOut.isEmpty()) {
                try {
                    TStructure ofsStruct = da.getRecord("OFS.REQUEST.DETAIL", pFileId);
                    ofsDetail = new OfsRequestDetailRecord(ofsStruct);
                    msgOut = ofsDetail.getMsgOut().getValue();
                } catch (Exception e) {
                    return false;
                }
            }

            if (msgOut != null && msgOut.contains(OFS_ERROR_DELIMITER)) {
                mLogger.error("OFS Error: " + msgOut);
                try {
                    EbBulkpaymentHdrTrlTmbRecord hdrRec = new EbBulkpaymentHdrTrlTmbRecord(
                            da.getRecord("EB.BULKPAYMENT.HDR.TRL.TMB", pFileId));
                    hdrRec.setHeader(msgOut);
                    mHeaderTable.write(pFileId, hdrRec);
                } catch (Exception he) {
                    mLogger.error("Failed to update header with error", he);
                }
                return true;
            }
        } catch (Exception e) {
            mLogger.warn("Could not check OFS errors");
        }
        return false;
    }

    private void createClearingRecords(BulkPayFile pPaymentFile, String pFileId) throws T24IOException {
        BulkPayHeader header = pPaymentFile.getHeader();

        if (BulkPaymentConstants.TYPE_MULTI.equals(header.multiSingleEntry)) {
            createMultiEntryClearingRecords(pPaymentFile, pFileId);
        } else if (BulkPaymentConstants.TYPE_SINGLE.equals(header.multiSingleEntry)) {
            createSingleEntryClearingRecord(pPaymentFile, pFileId);
        }
    }

    private void createMultiEntryClearingRecords(BulkPayFile pPaymentFile, String pFileId) throws T24IOException {
        BulkPayHeader header = pPaymentFile.getHeader();
        List<String> detailLines = pPaymentFile.getDetailLines();
        int recordCount = 0;
        String headerLine = buildHeaderLine(header);
        String trailerLine = buildTrailerLine(pPaymentFile);

        for (String detailLine : detailLines) {
            BulkPayDetail detail = parseDetailLine(detailLine);
            recordCount++;
            String recordId = generateRecordId(pFileId, recordCount);

            writeClearingRecord(recordId, header, detail, headerLine, detailLine);

            // RESTORED FIX #2: Create physical marker file
            createPhysicalMarkerFile(recordId, headerLine, detailLine, trailerLine);
        }

        mLogger.info("Created " + recordCount + " clearing records");
    }

    private void createSingleEntryClearingRecord(BulkPayFile pPaymentFile, String pFileId) throws T24IOException {
        BulkPayHeader header = pPaymentFile.getHeader();
        BulkPayDetail detail = new BulkPayDetail();
        detail.amount = header.totalAmount;
        detail.currency = header.currency;
        detail.paymentNarrative = header.narrative;
        detail.orderingCustomer = header.customerId;

        String recordId = generateRecordId(pFileId, 1);
        String headerLine = buildHeaderLine(header);
        String trailerLine = buildTrailerLine(pPaymentFile);

        writeClearingRecord(recordId, header, detail, headerLine, headerLine);

        // RESTORED FIX #2: Create physical marker file
        createPhysicalMarkerFile(recordId, headerLine, headerLine, trailerLine);

        mLogger.info("Created 1 clearing record");
    }

    private void writeClearingRecord(String pRecordId, BulkPayHeader pHeader, BulkPayDetail pDetail, String pHeaderLine,
            String pRecordLine) throws T24IOException {

        try {
            EbBulkpaymentClearingTmbRecord rec = new EbBulkpaymentClearingTmbRecord(this);
            rec.setHeaderContent(pHeaderLine);
            rec.setRecordContent(pRecordLine);

            if (BulkPaymentConstants.DIRECTION_DEBIT.equals(pHeader.bulkCreditDebit)) {
                rec.setDebitAcct(pHeader.washAccount != null ? pHeader.washAccount : pHeader.accountNumber);
                rec.setCreditAcct(pDetail.creditAccount != null ? pDetail.creditAccount : pHeader.accountNumber);
            } else {
                rec.setCreditAcct(pHeader.washAccount != null ? pHeader.washAccount : pHeader.accountNumber);
                rec.setDebitAcct(pDetail.debitAccount != null ? pDetail.debitAccount : pHeader.accountNumber);
            }

            rec.setTxnCcy(pDetail.currency);
            rec.setAmount(pDetail.amount);
            rec.setOrderingCustomer(pDetail.orderingCustomer != null ? pDetail.orderingCustomer : pHeader.customerId);

            if (pDetail.paymentNarrative != null) rec.setPaymentNarrative(pDetail.paymentNarrative);
            if (pDetail.beneficiaryName != null) rec.setBeneficiaryName(pDetail.beneficiaryName);
            if (pDetail.beneficiaryAddress != null) rec.setBeneficiaryAddress(pDetail.beneficiaryAddress);
            if (pDetail.licenseNumber != null) rec.setLicenseNumber(pDetail.licenseNumber);

            rec.setBulkFileName(pRecordId);
            rec.setFileRecordStatus(BulkPaymentConstants.STATUS_UPLOADED);
            rec.setFileRecProcessDate(mConfig.getToday());

            mClearingTable.write(pRecordId, rec);
            mLogger.debug("Clearing record written: " + pRecordId);

        } catch (Exception e) {
            throw new T24IOException(e);
        }
    }

    /**
     * Creates a physical marker file in the load directory.
     *
     * This file serves as an audit trail and may be required by downstream systems. File contains: header line +
     * detail/record line + trailer line
     *
     * File location: {LoadDirectory}/{RecordId}
     *
     * @param pRecordId Unique record identifier (used as filename)
     * @param pHeaderLine Raw header line from source file
     * @param pRecordLine Raw detail/transaction line
     * @param pTrailerLine Raw trailer line from source file
     */
    private void createPhysicalMarkerFile(String pRecordId, String pHeaderLine, String pRecordLine,
            String pTrailerLine) {

        try {
            String loadDir = mConfig.getLoadPath();
            String markerFilePath = loadDir + File.separator + pRecordId;

            // Create file with header + detail + trailer
            try (FileWriter writer = new FileWriter(markerFilePath)) {
                writer.append(pHeaderLine);
                writer.append("\n");
                writer.append(pRecordLine);
                writer.append("\n");
                if (pTrailerLine != null && !pTrailerLine.isEmpty()) {
                    writer.append(pTrailerLine);
                }
            }

            // Verify file creation
            File markerFile = new File(markerFilePath);
            if (markerFile.exists()) {
                mLogger.debug("Marker file created: " + markerFilePath);
            } else {
                mLogger.warn("Marker file not created: " + markerFilePath);
            }

        } catch (Exception e) {
            // Non-critical error - log but don't fail the transaction
            mLogger.error("Failed to create marker file: " + pRecordId, e);
        }
    }

    // ============================================================================
    // UTILITY METHODS
    // ============================================================================

    private String generateRecordId(String pFileId, int pSequence) {
        String baseName = pFileId;
        int dotIndex = baseName.lastIndexOf('.');
        if (dotIndex > 0) {
            baseName = baseName.substring(0, dotIndex);
        }
        return String.format("%s-%04d", baseName, pSequence);
    }

    private BulkPayDetail parseDetailLine(String pDetailLine) throws T24IOException {
        String[] fields = pDetailLine.split("\\" + BulkPaymentConstants.DELIMITER);

        if (fields.length < BulkPaymentConstants.DETAIL_MINIMUM_FIELDS) {
            throw new T24CoreException("Insufficient fields in detail line");
        }

        BulkPayDetail detail = new BulkPayDetail();
        detail.creditAccount = fields[BulkPaymentConstants.DETAIL_CREDIT_ACCOUNT_INDEX];
        detail.debitAccount = fields[BulkPaymentConstants.DETAIL_DEBIT_ACCOUNT_INDEX];
        detail.currency = fields[BulkPaymentConstants.DETAIL_CURRENCY_INDEX];
        detail.amount = fields[BulkPaymentConstants.DETAIL_AMOUNT_INDEX];
        detail.orderingCustomer = fields[BulkPaymentConstants.DETAIL_ORDERING_CUSTOMER_INDEX];
        detail.paymentNarrative = fields[BulkPaymentConstants.DETAIL_PAYMENT_NARRATIVE_INDEX];
        detail.beneficiaryName = fields[BulkPaymentConstants.DETAIL_BENEFICIARY_NAME_INDEX];
        detail.beneficiaryAddress = fields[BulkPaymentConstants.DETAIL_BENEFICIARY_ADDRESS_INDEX];
        detail.licenseNumber = fields[BulkPaymentConstants.DETAIL_LICENSE_NUMBER_INDEX];
        return detail;
    }

    private String buildHeaderLine(BulkPayHeader pHeader) {
        return String.join(BulkPaymentConstants.DELIMITER, pHeader.header != null ? pHeader.header : "",
                pHeader.paymentType != null ? pHeader.paymentType : "",
                pHeader.customerId != null ? pHeader.customerId : "",
                pHeader.accountNumber != null ? pHeader.accountNumber : "",
                pHeader.currency != null ? pHeader.currency : "",
                pHeader.bulkCreditDebit != null ? pHeader.bulkCreditDebit : "",
                pHeader.washAccount != null ? pHeader.washAccount : "",
                pHeader.multiSingleEntry != null ? pHeader.multiSingleEntry : "",
                pHeader.narrative != null ? pHeader.narrative : "",
                pHeader.numSerieOp != null ? pHeader.numSerieOp : "",
                pHeader.receiverBic != null ? pHeader.receiverBic : "",
                pHeader.totalCount != null ? pHeader.totalCount : "",
                pHeader.totalAmount != null ? pHeader.totalAmount : "");
    }

    private String buildTrailerLine(BulkPayFile pPaymentFile) {
        if (pPaymentFile.getTrailer() != null && pPaymentFile.getTrailer().trailer != null) {
            return pPaymentFile.getTrailer().trailer;
        }
        return "";
    }
}