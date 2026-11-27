import com.sap.it.script.v2.api.Message
def Message processData(Message message) {
    String s  = message.getProperty("patchSupplier") ?: ""
    String c  = message.getProperty("patchCompanyCode") ?: ""
    String bt = message.getProperty("patchBlockType") ?: ""
    String http = message.getHeader("CamelHttpResponseCode") ?: "204"

    String xml = "<AuditRecord><Supplier>${s}</Supplier><CompanyCode>${c}</CompanyCode><BlockType>${bt}</BlockType><Result>BLOCKED</Result><HTTP>${http}</HTTP></AuditRecord>"
    message.setBody(xml)
    return message
}