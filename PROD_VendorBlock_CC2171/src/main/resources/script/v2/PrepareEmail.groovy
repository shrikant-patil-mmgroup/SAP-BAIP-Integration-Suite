
def processData(def message) {
    def csvCombined  = message.getProperty("CSV_COMBINED")   ?: ""
    def fileCombined = message.getProperty("FILE_COMBINED")  ?: "VendorBlock_2171.csv"
    def runDate      = message.getProperty("runDate")        ?: ""
    def fullCount    = message.getProperty("fullBlockCount") ?: "0"
    def payCount     = message.getProperty("payBlockCount")  ?: "0"
    def token        = message.getProperty("approvalToken")  ?: ""
//    def baseUrl = "https://mmdeveuff-krj57mtt.it-cpi026-rt.cfapps.eu10-002.hana.ondemand.com"

    def emailBody =
    "Dear MDM Team,\n\n" +
    "Please find attached the Supplier Blocking Analysis Report Company Code 2171 for " + runDate + ", generated via SAP S/4HANA.\n\n" +
    "========================================\n" +
    "SUMMARY\n" +
    "========================================\n" +
    "  Full Block suppliers : " + fullCount + "\n" +
    "  Pay Block suppliers  : " + payCount  + "\n\n" +
    "========================================\n" +
    "FULL BLOCK - Definition & Action\n" +
    "========================================\n" +
    "Suppliers with NO business activity for more than 24 months:\n" +
    "  - No FI documents posted in the last 24 months\n" +
    "  - No open or unpaid invoices\n" +
    "  - No purchase orders raised in the last 24 months\n\n" +
    "System Action:\n" +
    "  - Deletion Indicator will be set\n" +
    "  - Posting Block will be set (block for posting)\n" +
    "  - Payment Block 'A' (Locked for payment) will be applied\n" +
    "  - Sets purchasing block for the supplier at Purchasing Organization level\n\n" +
    "========================================\n" +
    "PAY BLOCK - Definition & Action\n" +
    "========================================\n" +
    "Suppliers with NO recent activity for more than 24 months\n" +
    "but still have outstanding unpaid invoices:\n" +
    "  - No FI documents posted in the last 24 months\n" +
    "  - No purchase orders raised in the last 24 months\n" +
    "  - Outstanding unpaid invoices exist\n\n" +
    "System Action:\n" +
    "  - Payment Block 'A' will be applied\n\n" +
    "========================================\n" +
    "NEXT STEPS\n" +
    "========================================\n" +
    "1. Review the attached CSV file\n" +
    "2. Use the BlockType column to distinguish FULL_BLOCK vs PAY_BLOCK\n" +
    "3. Access the Supplier Block Portal via the link below to submit your decision (Approve or Reject):\n\n" +
    "  >> REVIEW & ACTION REQUEST:\n" +

    " " + "https://dev-tenant.test03.apimanagement.eu10.hana.ondemand.com:443/public/prodvendorblocklandingpage2171" + "?token=" + token + "\n\n" +
    
    "========================================\n" +
    "IMPORTANT\n" +
    "========================================\n" +
    "  - Approval links expire after 7 days\n" +
    "  - This process runs as per GOG 9a - Payment Transaction Policy\n" 

    message.setProperty("EMAIL_BODY",    emailBody)
    message.setProperty("CSV_FOR_EMAIL", csvCombined)// This stores the CSV content
    message.setProperty("CSV_FILENAME",  fileCombined.toString())
    
    // IMPORTANT: Set the body to the CSV here so the "Send" step 
// can pick it up as the 'Body' of the attachment.
message.setBody(csvCombined)
    
    return message
}
