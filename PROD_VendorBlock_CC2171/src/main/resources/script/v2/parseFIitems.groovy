import groovy.json.JsonSlurper
import java.time.LocalDate
import java.time.format.DateTimeFormatter

def processData(def message) {

    def reader = message.getBody(java.io.Reader)
    if (reader == null) throw new Exception("Null body from FI Items")

    def bodyStr = reader.text
    def json    = new JsonSlurper().parseText(bodyStr)

    // Handle both JSON paths
    def results = []
    if (json?.d?.results) {
        results = json.d.results
    } else {
        def topKey   = json?.keySet()?.find { it.toString().contains("Acctg") ||
                                              it.toString().contains("Operational") }
        def innerKey = topKey ? json[topKey]?.keySet()?.find { it } : null
        results      = (topKey && innerKey) ? (json[topKey][innerKey] ?: []) : []
    }
    if (!(results instanceof List)) results = [results]

    def cutoffStr = message.getProperty("cutoffDateV4")
    def fmt       = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    def cutoff    = LocalDate.parse(cutoffStr, fmt)

    def turn24    = [] as Set
    def openItems = [] as Set

    results.each { r ->
        def vendor = r.Supplier?.toString()?.trim()
        def coCode = r.CompanyCode?.toString()?.trim()
        if (!vendor || !coCode) return

        def key        = "${vendor}|${coCode}"
        def isCleared  = r.IsCleared?.toString()?.trim() == "true"
        def isReversed = r.IsReversed?.toString()?.trim() == "true"
        def isReversal = r.IsReversal?.toString()?.trim() == "true"

        if (isCleared && !isReversed && !isReversal) {
            // Real cleared item — check ClearingDate within 24 months
            def clearingRaw = r.ClearingDate?.toString()?.trim()
            if (clearingRaw && clearingRaw != "null") {
                try {
                    def ms = clearingRaw.replaceAll(/[^\d]/, '')
                    if (ms) {
                        def clearDate = LocalDate.ofEpochDay(Long.parseLong(ms) / 86400000L)
                        if (!clearDate.isBefore(cutoff)) {
                            turn24 << key  // real turnover within 24 months
                        }
                    }
                } catch (Exception e) {
                    turn24 << key
                }
            }
        } else if (!isCleared) {
            // Open item = balance exists
            openItems << key
        }
        // isReversed=true OR isReversal=true → ignore, not real activity
    }

    message.setProperty("SET_TURN24",    turn24.join("\n"))
    message.setProperty("SET_OPENITEMS", openItems.join("\n"))

    // Pre-build PO query
    def cutoffV4 = message.getProperty("cutoffDateV4")
    def poQuery = '$select=Supplier,CompanyCode,CreationDate' +
              '&$filter=CreationDate ge ' + cutoffV4 +
              '&$top=5000'
message.setProperty("poQueryOptions", poQuery)

    message.setBody("")
    return message
}