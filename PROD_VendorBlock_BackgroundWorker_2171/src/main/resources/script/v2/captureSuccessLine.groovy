import com.sap.it.script.v2.api.Message
def Message processData(Message message) {
    String s  = message.getProperty("patchSupplier") ?: ""
    String c  = message.getProperty("patchCompanyCode") ?: ""
    String bt = message.getProperty("patchBlockType") ?: ""
    String http = message.getHeader("CamelHttpResponseCode") ?: "204"

    // ===== BEGIN CHANGE 2026-10-08 =====
    String stage = message.getProperty("patchStage") ?: "COMPANY_CODE_BLOCK"
    String xml = "<AuditRecord><Supplier>${s}</Supplier><CompanyCode>${c}</CompanyCode><BlockType>${bt}</BlockType><Stage>${stage}</Stage><Result>BLOCKED</Result><HTTP>${http}</HTTP></AuditRecord>"

    // Downstream steps on the FULL_BLOCK branch (Build Patch Payload
    // (Purchasing Org), the new Request-Reply PATCH) overwrite the message
    // BODY to carry their own request/response, so this record would be
    // lost by End 1 if it only lived in the body. Save it as a PROPERTY —
    // properties are untouched by setBody() — so capturePOBlockSuccessLine
    // / captureFailedLine can read it back later and combine it with their
    // own record.
    message.setProperty("auditRecordCC", xml)
    // ===== END CHANGE 2026-10-08 =====

    // For a PAY_BLOCK vendor this script is still the LAST step before
    // End 1 (router sends PAY_BLOCK straight there), so the body set here
    // is still the final output Gather 1 collects for that vendor.
    message.setBody(xml)
    return message
}