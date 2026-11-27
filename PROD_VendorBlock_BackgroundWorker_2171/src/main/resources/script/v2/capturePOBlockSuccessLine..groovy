import com.sap.it.script.v2.api.Message

def Message processData(Message message) {
    String ccXml = message.getProperty("auditRecordCC") ?: ""

    String s    = message.getProperty("patchSupplier") ?: ""
    String c    = message.getProperty("patchCompanyCode") ?: ""
    String bt   = message.getProperty("patchBlockType") ?: ""
    String http = message.getHeader("CamelHttpResponseCode") ?: "204"

    String poXml = "<AuditRecord><Supplier>${s}</Supplier><CompanyCode>${c}</CompanyCode><BlockType>${bt}</BlockType><Stage>PURCHASING_ORG_BLOCK</Stage><Result>BLOCKED</Result><HTTP>${http}</HTTP></AuditRecord>"

    // ===== BEGIN CHANGE 2026-10-08 =====
    // Must be a real java.lang.String, not a GStringImpl. "${a}${b}" inside
    // double quotes builds a GStringImpl, which the Gather step's InputStream
    // conversion has no type converter for — that's what threw
    // "No type converter available ... GStringImpl ... InputStream" even
    // though the iFlow otherwise ran fine. .toString() forces a plain
    // String, which Camel already knows how to convert to InputStream.
    message.setBody("<AuditRecords>${ccXml}${poXml}</AuditRecords>".toString())
    // ===== END CHANGE 2026-10-08 =====
    return message
}