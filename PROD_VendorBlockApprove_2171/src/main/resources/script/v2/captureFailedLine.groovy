import com.sap.it.script.v2.api.Message

def Message processData(Message message) {
    String s  = message.getProperty("patchSupplier") ?: "UNKNOWN"
    String c  = message.getProperty("patchCompanyCode") ?: ""
    String bt = message.getProperty("patchBlockType") ?: ""
    
    def ex = message.getProperty("CamelExceptionCaught")
    String err = ex ? ex.toString().replace("<", "").replace(">", "").take(100) : "Unknown Error"

    String xml = "<AuditRecord><Supplier>${s}</Supplier><CompanyCode>${c}</CompanyCode><BlockType>${bt}</BlockType><Result>FAILED</Result><HTTP>${err}</HTTP></AuditRecord>"
    message.setBody(xml)
    return message
}