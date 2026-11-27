/*
 * parsevendors.groovy
 * Parses the A_SupplierCompany response (active vendors for company code 2171).
 * Builds SET_ALL (the full pool of vendors to evaluate) and the FI query
 * strings used by the next two OData calls (turnover, open items).
 */
import groovy.json.JsonSlurper
def processData(def message) {
    def reader  = message.getBody(java.io.Reader)
    def bodyStr = reader.text
    if (!bodyStr?.trim()) return message   // nothing to parse, pass through untouched

    def json    = new JsonSlurper().parseText(bodyStr)
    def results = json?.A_SupplierCompany?.A_SupplierCompanyType ?: []
    if (!(results instanceof List)) results = [results]   // single-record responses aren't wrapped in a list

    // ===== BEGIN CHANGE 2026-08-27 =====
    // Explicit list of technical / non-real vendors that must never be
    // evaluated for blocking, regardless of their activity status.
    def technicalVendors = ["12000067", "10004236"] as Set
    // ===== END CHANGE 2026-08-27 =====

    def allVendors = [] as Set
    def vendorMeta = [:]
    results.each { r ->
        def rawVendor = r.Supplier?.toString()?.trim()
        if (!rawVendor) return   // skip malformed records with no vendor number
        // Strip leading zeros so this vendor's key format matches the format
        // used by every other data source (FI, PO) later in the flow.
        def vendor = rawVendor.replaceFirst("^0+", "")
        def coCode = r.CompanyCode?.toString()?.trim()
        if (!coCode) return

        // ===== BEGIN CHANGE 2026-08-27 =====
        if (technicalVendors.contains(vendor)) return   // exclude technical vendors outright
        // ===== END CHANGE 2026-08-27 =====
        
        // ===== BEGIN CHANGE 2026-08-27 =====
        // Skip vendors already payment-blocked with reason 'A'. Without this,
        // a vendor blocked in a previous run keeps getting re-evaluated and
        // re-appearing in the output, even though no action is actually needed.
        def payBlockReason = r.PaymentBlockingReason?.toString()?.trim()
        if (payBlockReason == "A") return
        // ===== END CHANGE 2026-08-27 =====

        // Captured purely to populate the SupplierAccountGroup column in the
        // final CSV output — not used for any filtering decision.
        def accGroup = r.SupplierAccountGroup?.toString()?.trim()

        def key = "${vendor}|${coCode}"
        allVendors << key
        vendorMeta[key] = [
            supplierAccountGroup: accGroup ?: ""
        ]
    }

    // The full pool of vendors that will be checked for activity.
    message.setProperty("SET_ALL",     allVendors.join("\n"))
    message.setProperty("vendorCount", allVendors.size())
    // Metadata carried forward and enriched later (name, creation date) in parseSupplier.
    message.setProperty("VENDOR_META_RAW", vendorMeta.collect { k, v ->
        "${k}|${v.supplierAccountGroup}"
    }.join("\n"))

    def cutoffV2 = message.getProperty("cutoffDateV2")
    def ccFilter = " and CompanyCode eq '2171'"

    // Query for cleared FI items posted within the last 24 months (turnover).
    message.setProperty("fiQueryTurnover",
        '$select=Supplier,CompanyCode,IsReversed,IsReversal' +
        '&$filter=FinancialAccountType eq \'K\'' +
        ' and Supplier ne \'\'' +
        ' and PostingDate ge ' + cutoffV2 +
        ccFilter
    )
    // Query for currently open (uncleared) FI items — represents an outstanding balance.
    message.setProperty("fiQueryOpen",
        '$select=Supplier,CompanyCode,IsReversed,IsReversal' +
        '&$filter=FinancialAccountType eq \'K\'' +
        ' and Supplier ne \'\'' +
        ' and IsCleared eq false' +
        ccFilter
    )
    message.setBody("")
    return message
}