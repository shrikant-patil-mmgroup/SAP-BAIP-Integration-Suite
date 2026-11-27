/*
 * parseSupplier.groovy
 * Parses the A_Supplier response (supplier names + creation dates).
 * Enriches VENDOR_META_RAW with the supplier name (existing behaviour),
 * and separately builds CREATED_META_RAW + SET_NEW_VENDORS for the
 * creation-date column and the new-vendor grace period.
 *
 * Prerequisite: the Supplier Details OData adapter's Query Options must
 * include CreationDate, e.g.:
 *   $select=Supplier,SupplierName,CreationDate&$top=10000
 */
import groovy.json.JsonSlurper
def processData(def message) {
    def reader  = message.getBody(java.io.Reader)
    def bodyStr = reader.text
    if (!bodyStr?.trim()) return message
    def json    = new JsonSlurper().parseText(bodyStr)
    def results = json?.A_Supplier?.A_SupplierType ?: []
    if (!(results instanceof List)) results = [results]

    // ===== BEGIN CHANGE 2026-08-27 =====
    def newVendorCutoff = message.getProperty("newVendorCutoffDate")  // format: yyyy-MM-dd
    def newVendors  = [] as Set
    def createdList = []   // collects "vendor|createdDate" lines for CREATED_META_RAW
    // ===== END CHANGE 2026-08-27 =====

    def supplierMap = [:]
    results.each { r ->
        def rawVendor = r.Supplier?.toString()?.trim()
        if (!rawVendor) return
        def vendor = rawVendor.replaceFirst("^0+", "")
        def name = r.SupplierName?.toString()?.trim()?.replace(";", " ") ?: ""
        supplierMap[vendor] = name

        // ===== BEGIN CHANGE 2026-08-27 =====
        // CreationDate arrives as an ISO datetime, e.g. "2024-03-07T00:00:00".
        // Only the first 10 characters (the date part) are needed.
        def createdRaw  = r.CreationDate?.toString()?.trim()
        def createdDate = (createdRaw && createdRaw.length() >= 10) ? createdRaw.substring(0, 10) : ""

        createdList << "${vendor}|${createdDate}"

        if (createdDate && createdDate >= newVendorCutoff) {
            newVendors << vendor
        }
        // ===== END CHANGE 2026-08-27 =====
    }

    // Existing behaviour — unchanged.
    def metaRaw = message.getProperty("VENDOR_META_RAW") ?: ""
    def updatedMeta = metaRaw.split("\\r?\\n").findAll { it.trim() }.collect { line ->
        def parts = line.split("\\|", -1)
        def name  = supplierMap[parts[0]] ?: ""
        "${parts[0]}|${parts[1]}|${name}|${parts.size() >= 3 ? parts[2] : ''}"
    }.join("\n")
    message.setProperty("VENDOR_META_RAW", updatedMeta)

    // ===== BEGIN CHANGE 2026-08-27 =====
    // CREATED_META_RAW: vendor|coCode|createdDate — read by generateCSVs.groovy
    // to populate the SupplierCreationDate column. Built by joining the
    // vendor-created lookup against every "vendor|coCode" key already in
    // VENDOR_META_RAW, so company code is included consistently.
    def createdMap = createdList.collectEntries { line ->
        def p = line.split("\\|", -1)
        [(p[0]): p[1]]
    }
    def createdMeta = updatedMeta.split("\\r?\\n").findAll { it.trim() }.collect { line ->
        def parts = line.split("\\|", -1)
        def vendor  = parts[0]
        def coCode  = parts[1]
        def created = createdMap[vendor] ?: ""
        "${vendor}|${coCode}|${created}"
    }.join("\n")
    message.setProperty("CREATED_META_RAW", createdMeta)

    // Bare vendor numbers (no company code) — consumed by setLogic to
    // exclude grace-period vendors from the evaluated pool.
    message.setProperty("SET_NEW_VENDORS", newVendors.join("\n"))
    // ===== END CHANGE 2026-08-27 =====

    message.setBody("")
    return message
}