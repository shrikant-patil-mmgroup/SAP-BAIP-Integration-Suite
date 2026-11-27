import com.sap.it.script.v2.api.Message

def Message processData(Message message) {
    String s  = message.getProperty("patchSupplier") ?: "UNKNOWN"
    String c  = message.getProperty("patchCompanyCode") ?: ""
    String bt = message.getProperty("patchBlockType") ?: ""

    def ex = message.getProperty("CamelExceptionCaught")
    String err = ex ? ex.toString().replace("<", "").replace(">", "").take(100) : "Unknown Error"

    String stage = message.getProperty("patchStage") ?: "COMPANY_CODE_BLOCK"
    String xml = "<AuditRecord><Supplier>${s}</Supplier><CompanyCode>${c}</CompanyCode><BlockType>${bt}</BlockType><Stage>${stage}</Stage><Result>FAILED</Result><HTTP>${err}</HTTP></AuditRecord>"

    String ccXml = (stage == "PURCHASING_ORG_BLOCK") ? (message.getProperty("auditRecordCC") ?: "") : ""

    // ===== BEGIN CHANGE 2026-10-08 =====
    // Same GStringImpl fix as capturePOBlockSuccessLine.groovy — force a
    // real String before setBody() so the Gather step can convert it to
    // InputStream without error.
    String finalBody = ccXml ? "<AuditRecords>${ccXml}${xml}</AuditRecords>".toString() : xml.toString()
    message.setBody(finalBody)
    // ===== END CHANGE 2026-10-08 =====
    return message
}