/*
 * capturePOBlockSuccessLine.groovy
 * Mirrors captureSuccessLine.groovy exactly, for the new PO-org block
 * PATCH call. Produces its own <AuditRecord>, tagged Stage=
 * PURCHASING_ORG_BLOCK so it is never confused with the company-code
 * block's own record for the same vendor.
 */
import com.sap.it.script.v2.api.Message

def Message processData(Message message) {
    // ===== BEGIN CHANGE 2026-10-08 =====
    String s    = message.getProperty("patchSupplier") ?: ""
    String c    = message.getProperty("patchCompanyCode") ?: ""
    String bt   = message.getProperty("patchBlockType") ?: ""
    String http = message.getHeader("CamelHttpResponseCode") ?: "204"

    String xml = "<AuditRecord><Supplier>${s}</Supplier><CompanyCode>${c}</CompanyCode><BlockType>${bt}</BlockType><Stage>PURCHASING_ORG_BLOCK</Stage><Result>BLOCKED</Result><HTTP>${http}</HTTP></AuditRecord>"
    message.setBody(xml)
    // ===== END CHANGE 2026-10-08 =====
    return message
}