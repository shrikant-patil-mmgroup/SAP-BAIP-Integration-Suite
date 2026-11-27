import groovy.json.JsonSlurper
import java.time.LocalDate
import java.time.format.DateTimeFormatter

def processData(def message) {
    def reader  = message.getBody(java.io.Reader)
    if (reader == null) throw new Exception("Null body from A_Supplier")
    def bodyStr = reader.text
    if (!bodyStr?.trim()) throw new Exception("Empty body from A_Supplier")

    def json    = new JsonSlurper().parseText(bodyStr)

    // After XML→JSON: structure is json.A_Supplier.A_SupplierType
    def results = json?.A_Supplier?.A_SupplierType ?: []
    if (!(results instanceof List)) results = [results]

    def fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    def supplierMap = [:]
    results.each { r ->
        def supplier = r.Supplier?.toString()?.trim()
        if (!supplier) return

        def creationDate = ""
        def creationRaw  = r.CreationDate?.toString()?.trim() ?: ""
        if (creationRaw && creationRaw != "null") {
            try {
                def ms = creationRaw.replaceAll(/[^\d]/, '')
                if (ms) {
                    creationDate = LocalDate.ofEpochDay(
                        Long.parseLong(ms) / 86400000L
                    ).format(fmt)
                }
            } catch (Exception e) { }
        }

        supplierMap[supplier] = [
            supplierName: r.SupplierName?.toString()?.trim() ?: "",
            creationDate: creationDate
        ]
    }

    // Current VENDOR_META_RAW: vendor|coCode|supplierAccountGroup
    // Updated VENDOR_META_RAW: vendor|coCode|supplierName|creationDate|supplierAccountGroup
    def metaRaw     = message.getProperty("VENDOR_META_RAW") ?: ""
    def updatedMeta = metaRaw.split("\n").findAll { it.trim() }.collect { line ->
        def parts    = line.split("\\|", -1)
        def supplier = parts[0]
        def coCode   = parts[1]
        def accGroup = parts.size() >= 3 ? parts[2] : ""
        def info     = supplierMap[supplier] ?: [supplierName: "", creationDate: ""]
        return "${supplier}|${coCode}|${info.supplierName}|${info.creationDate}|${accGroup}"
    }.join("\n")

    message.setProperty("VENDOR_META_RAW", updatedMeta)
    message.setBody("")
    return message
}