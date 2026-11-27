import com.sap.it.script.v2.api.Message
import groovy.xml.XmlSlurper
import groovy.json.JsonOutput

def Message processData(Message message) {
    def reader = message.getBody(java.io.Reader)
    String runDate = (message.getProperty("runDate") ?: new Date().format("yyyy-MM-dd")).toString()

    // ===== BEGIN CHANGE 2026-10-08 =====
    // Redesigned audit report: ONE row per vendor instead of one row per
    // PATCH call. Each vendor can produce up to two <AuditRecord> entries
    // upstream (CompanyCodeBlock always; PurchasingOrgBlock only for
    // FULL_BLOCK vendors, via the router). Instead of printing those as
    // two separate lines, we group them by vendor key (Supplier+CompanyCode)
    // and show both outcomes as two status columns side by side, with any
    // error text collected into a single Details column. This also fixes
    // the old "Total Processed" count, which used to double for FULL_BLOCK
    // vendors because it counted PATCH calls, not vendors.
    //
    // vendors: "Supplier|CompanyCode" -> [blockType: ..., stages: [stageName: [result, detail]]]
    def vendors = [:]

    if (reader != null) {
        def root = new XmlSlurper().parse(reader)
        root.'**'.findAll { it.name() == 'AuditRecord' }.each { node ->
            String s     = node.Supplier.text()
            String c     = node.CompanyCode.text()
            String bt    = node.BlockType.text()
            // Older records (if any are still in flight during a redeploy)
            // won't have a Stage tag — default them to the company-code
            // stage, which is what this script always captured before.
            String stage = node.Stage.text() ?: "COMPANY_CODE_BLOCK"
            String res   = node.Result.text()
            String http  = node.HTTP.text()

            String key = "${s}|${c}"
            def v = vendors.get(key)
            if (v == null) {
                v = [blockType: bt, stages: [:]]
                vendors[key] = v
            }
            v.stages[stage] = [result: res, detail: http]
        }
    }

    int ok = 0
    int fail = 0
    def csv = new StringBuilder("Supplier;CompanyCode;BlockType;CompanyCodeBlock;PurchasingOrgBlock;Details\n")

    // Sorted for stable, predictable output (same vendor order every run).
    vendors.keySet().sort().each { key ->
        def v = vendors[key]
        def parts = key.split("\\|")
        String s = parts[0]
        String c = parts[1]
        String bt = v.blockType

        def ccStage = v.stages['COMPANY_CODE_BLOCK']
        def poStage = v.stages['PURCHASING_ORG_BLOCK']

        // A stage that never ran for this vendor (e.g. PurchasingOrgBlock
        // for a PAY_BLOCK vendor, which the router skips by design) is
        // N/A — never counted as a failure.
        String ccStatus = ccStage ? (ccStage.result == 'BLOCKED' ? 'SUCCESS' : 'FAILED') : 'N/A'
        String poStatus = poStage ? (poStage.result == 'BLOCKED' ? 'SUCCESS' : 'FAILED') : 'N/A'

        // Only failed stages contribute to Details — a fully successful
        // vendor gets an empty Details column.
        def details = []
        if (ccStatus == 'FAILED') details << "CompanyCodeBlock: ${ccStage.detail}"
        if (poStatus == 'FAILED') details << "PurchasingOrgBlock: ${poStage.detail}"
        // Guard against the error text itself containing a ';', which would
        // otherwise shift the CSV columns.
        String detailText = details.join(' | ').replace(';', ',')

        if (ccStatus == 'FAILED' || poStatus == 'FAILED') fail++ else ok++

        csv.append("${s};${c};${bt};${ccStatus};${poStatus};${detailText}\n")
    }
    // ===== END CHANGE 2026-10-08 =====

    int total = ok + fail
    message.setProperty("auditCsv", csv.toString())
    message.setProperty("auditFile", "AuditReport_${runDate}.csv")

    String email = "Vendor Blocking execution Company Code 2171 is complete for ${runDate}.\n\nPlease find the detailed audit report attached."
    message.setProperty("auditEmailBody", email)

    def resp = [ status: fail > 0 ? "COMPLETED_WITH_ERRORS" : "SUCCESS", total: total, blocked: ok, failed: fail ]
    message.setBody(JsonOutput.toJson(resp))
    message.setHeader("Content-Type", "application/json")

    return message
}