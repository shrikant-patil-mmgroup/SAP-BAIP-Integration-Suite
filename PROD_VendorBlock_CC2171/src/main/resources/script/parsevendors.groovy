import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper

def Message processData(Message message) {

    // ✅ Groovy 4.x compliant — stream Reader directly into JsonSlurper
    def reader  = message.getBody(java.io.Reader)
    if (reader == null) {
        throw new Exception("Null body received from A_SupplierCompany — check OData call")
    }

    def json    = new JsonSlurper().parse(reader)   // .parse(Reader) not .parseText(String)
    def results = json?.d?.results ?: []

    if (results.isEmpty()) {
        throw new Exception("No active vendors returned from A_SupplierCompany")
    }

    // Filter by company codes if provided
    def codesFilter  = message.getProperty("companyCodesInput")
    def allowedCodes = codesFilter ? codesFilter.split("\\|").toList() : []

    // Build ALL set: key = "VENDOR|COMPANYCODE"
    def allVendors = [] as Set
    def vendorMeta = [:]

    results.each { r ->
        def vendor = r.Supplier?.trim()
        def coCode = r.CompanyCode?.trim()
        if (!vendor || !coCode) return
        if (allowedCodes && !allowedCodes.contains(coCode)) return

        def key = "${vendor}|${coCode}"
        allVendors << key
        vendorMeta[key] = [vendor: vendor, companyCode: coCode]
    }

    message.setProperty("SET_ALL", allVendors.join("\n"))
    message.setProperty("VENDOR_META_RAW", vendorMeta.collect { k, v ->
        "${k}|${v.vendor}|${v.companyCode}"
    }.join("\n"))
    message.setProperty("vendorCount", allVendors.size())

    message.setBody("")
    return message
}