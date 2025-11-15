# CSD TMB Bulk Payment Processing

Temenos T24 ServiceLifecycle hook implementation for processing bulk payment files.

## Overview

This L3 project implements a file-based bulk payment processing system that:
- Processes multi-entry and single-entry payment files
- Validates funds for SINGLE CREDIT transactions
- Creates physical marker files for audit trails
- Extracts company ID from file headers

## T24 Configuration

### Hook Registration

Configure the following in T24:

```
EB.API: CSD.B.BULKPAYMENTFILE.TMB.LOAD.HOOK
  → BBulkPayFileProcessTmb.initialise()

EB.API: CSD.B.BULKPAYMENTFILE.TMB.SELECT.HOOK
  → BBulkPayFileProcessTmb.getIds()

EB.API: CSD.B.BULKPAYMENTFILE.TMB.HOOK
  → BBulkPayFileProcessTmb.updateRecord()
```

### Required T24 Tables

- `EB.INTERFACE.LOAD.TMB` - Configuration record
- `EB.BULKPAYMENT.CLEARING.TMB` - Transaction clearing records
- `EB.BULKPAYMENT.HDR.TRL.TMB` - Header/trailer records

## Building

```bash
cd l3-projects/csd-tmb-bulkpay
mvn clean package
```

## Testing

```bash
# Run tests
mvn test

# Generate coverage
mvn jacoco:report
# View: target/site/jacoco/index.html
```

## Deployment

1. Build the JAR:
   ```bash
   mvn clean package -DskipTests
   ```

2. Copy to T24:
   ```bash
   cp target/csd-tmb-bulkpay-*.jar $T24_HOME/bnk/local/
   ```

3. Restart T24 service or reload JARs

4. Verify in JEDI logs:
   ```bash
   tail -f $T24_HOME/logs/jedi.log | grep BulkPay
   ```

## Modification History

- **15/11/2025** - DRIFT-FIX-01: Restored funds validation
- **15/11/2025** - DRIFT-FIX-02: Restored marker file creation
- **15/11/2025** - DRIFT-FIX-03: Restored company ID extraction

## Support

For issues or questions, contact the CSD development team.
