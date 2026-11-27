import com.sap.gateway.ip.core.customdev.util.Message
import com.sap.gateway.ip.core.customdev.util.AttachmentWrapper
import javax.mail.util.ByteArrayDataSource

def Message processData(Message message) {
    def props = message.getProperties()
    String csvText  = (props.get("auditCsv") ?: "").toString()
    String fileName = (props.get("auditFile") ?: "AuditReport.csv").toString()

    // Create the Data Source
    def ds = new ByteArrayDataSource(csvText.getBytes("UTF-8"), "text/csv; charset=UTF-8")
    
    // Wrap it in the V1 AttachmentWrapper
    def attachment = new AttachmentWrapper(ds)

    // Add it to the message
    message.addAttachmentObject(fileName, attachment)

    // Set the email body payload
    message.setBody((props.get("auditEmailBody") ?: "Report attached.").toString())
    message.setHeader("Content-Type", "text/plain") 

    return message
}