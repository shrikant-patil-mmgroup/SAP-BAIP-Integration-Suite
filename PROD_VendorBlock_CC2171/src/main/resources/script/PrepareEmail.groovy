import com.sap.it.api.msglog.MessageLogFactory
import com.sap.gateway.ip.core.customdev.util.Message

def processData(def message) {
    def fullCsv   = message.getProperty("CSV_FULL_BLOCK") ?: ""
    def payCsv    = message.getProperty("CSV_PAY_BLOCK")  ?: ""
    def fullFile  = message.getProperty("FILE_FULL_BLOCK") ?: "FULL_BLOCK.csv"
    def payFile   = message.getProperty("FILE_PAY_BLOCK")  ?: "PAY_BLOCK.csv"
    def runDate   = message.getProperty("runDate")         ?: ""
    def fullCount = message.getProperty("fullBlockCount")  ?: "0"
    def payCount  = message.getProperty("payBlockCount")   ?: "0"
    def token     = message.getProperty("approvalToken")   ?: ""

    def baseUrl   = "https://mmdeveuff-krj57mtt.it-cpi026.cfapps.eu10-002.hana.ondemand.com"

    def emailBody = """Dear MDM Team,

Vendor Blocking Analysis is complete for ${runDate}.

Summary:
  Full Block vendors: ${fullCount}
  Pay Block vendors:  ${payCount}

Please review the attached CSV files and click one of the links below:

APPROVE BLOCKING:
${baseUrl}/http/VendorBlockApprove?token=${token}

REJECT BLOCKING:
${baseUrl}/http/VendorBlockReject?token=${token}

This link expires in 7 days.

Regards,
SAP Integration Suite"""

    // Set email body
    message.setBody(emailBody)

    // Add attachments properly using SAP attachment API
    def attachments = message.getAttachments()
    attachments.clear()

    // Add FULL_BLOCK CSV as attachment
    def fullBytes = fullCsv.getBytes("UTF-8")
    message.addAttachment(fullFile, "text/plain", new ByteArrayInputStream(fullBytes))

    // Add PAY_BLOCK CSV as attachment
    def payBytes = payCsv.getBytes("UTF-8")
    message.addAttachment(payFile, "text/plain", new ByteArrayInputStream(payBytes))

    return message
}