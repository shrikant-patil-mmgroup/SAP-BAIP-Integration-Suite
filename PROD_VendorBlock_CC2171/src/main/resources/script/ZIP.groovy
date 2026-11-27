import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper

def Message processData(Message message) {

    def body    = message.getBody(String)
    def json    = new JsonSlurper().parseText(body)
    def results = json?.d?.results ?: []

    if (results.isEmpty()) {
        throw new Exception("No active vendors returned from A_SupplierCompany")
    }

    // Filter by company codes if provided
    def codesFilter = message.getProperty("companyCodesInput")
    def allowedCodes = codesFilter ? codesFilter.split("\\|").toList() : []

    // Build ALL set: key = "VENDOR|COMPANYCODE"
    def allVendors = [] as Set

    // Also keep full metadata for CSV later
    def vendorMeta = [:] // key -> [vendor, companyCode]

    results.each { r ->
        def vendor  = r.Supplier?.trim()
        def coCode  = r.CompanyCode?.trim()
        if (!vendor || !coCode) return
        if (allowedCodes && !allowedCodes.contains(coCode)) return

        def key = "${vendor}|${coCode}"
        allVendors << key
        vendorMeta[key] = [vendor: vendor, companyCode: coCode]
    }

    // Serialize for cross-script use via exchange properties
    // Store as newline-delimited keys
    message.setProperty("SET_ALL",        allVendors.join("\n"))
    message.setProperty("VENDOR_META_RAW", vendorMeta.collect { k, v ->
        "${k}|${v.vendor}|${v.companyCode}"
    }.join("\n"))
    message.setProperty("vendorCount", allVendors.size())

    message.setBody("")
    return message
}