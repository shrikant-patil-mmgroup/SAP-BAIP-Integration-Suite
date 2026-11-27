import com.sap.it.script.v2.api.Message
import groovy.xml.XmlSlurper
import groovy.json.JsonOutput

def Message processData(Message message) {
    def reader = message.getBody(java.io.Reader)
    String runDate = (message.getProperty("runDate") ?: new Date().format("yyyy-MM-dd")).toString()
    
    int ok = 0
    int fail = 0
    def csv = new StringBuilder("Supplier;CompanyCode;BlockType;Result;Details\n")

    if (reader != null) {
        def root = new XmlSlurper().parse(reader)
        root.'**'.findAll { it.name() == 'AuditRecord' }.each { node ->
            String s = node.Supplier.text()
            String c = node.CompanyCode.text()
            String bt = node.BlockType.text()
            String res = node.Result.text()
            String http = node.HTTP.text()

            if (res == "BLOCKED") ok++ else fail++
            csv.append("${s};${c};${bt};${res};${http}\n")
        }
    }

    int total = ok + fail
    message.setProperty("auditCsv", csv.toString())
    message.setProperty("auditFile", "AuditReport_${runDate}.csv")
    
    String email = "Vendor Blocking Execution Complete for ${runDate}.\n\nTotal Processed: ${total}\nSuccessfully Blocked: ${ok}\nFailed: ${fail}\n\nPlease find the detailed audit report attached."
    message.setProperty("auditEmailBody", email)

    def resp = [ status: fail > 0 ? "COMPLETED_WITH_ERRORS" : "SUCCESS", total: total, blocked: ok, failed: fail ]
    message.setBody(JsonOutput.toJson(resp))
    message.setHeader("Content-Type", "application/json")

    return message
}