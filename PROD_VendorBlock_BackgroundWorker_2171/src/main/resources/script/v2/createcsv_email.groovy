// This is Groovy Flowstep Version 2.x, running with Groovy runtime 4, Downgrade the script if older behaviour needed.

package script.v2

import com.sap.it.script.v2.api.Message
import com.sap.it.script.v2.api.attachment.DefaultAttachment
import javax.mail.util.ByteArrayDataSource

def Message processData(Message message) {
    def props = message.getProperties()
    String csvText  = (props.get("auditCsv") ?: "").toString()
    String fileName = (props.get("auditFile") ?: "AuditReport.csv").toString()

    // Create the Data Source
    def ds = new ByteArrayDataSource(csvText.getBytes("UTF-8"), "text/csv; charset=UTF-8")
    
    // Wrap it in the V1 AttachmentWrapper
    def attachment = new DefaultAttachment(ds)

    // Add it to the message
    message.addAttachmentObject(fileName, attachment)

    // Set the email body payload
    message.setBody((props.get("auditEmailBody") ?: "Report attached.").toString())
    message.setHeader("Content-Type", "text/plain") 

    return message
}
