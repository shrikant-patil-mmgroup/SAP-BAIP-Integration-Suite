import groovy.json.JsonSlurper

def processData(def message) {
    def reader = message.getBody(java.io.Reader)
    if (reader == null) throw new Exception("Null body from FI Open Items query")
    def bodyStr = reader.text
    if (!bodyStr || bodyStr.trim().isEmpty()) throw new Exception("Empty body from FI Open Items query")

    def json    = new JsonSlurper().parseText(bodyStr)
    def results = []

    if (json?.d?.results != null) {
        results = json.d.results
    } else {
        def topKey   = json?.keySet()?.find {
            it.toString().contains("Acctg") || it.toString().contains("Operational")
        }
        def innerKey = topKey ? json[topKey]?.keySet()?.find { it } : null
        results      = (topKey && innerKey) ? (json[topKey][innerKey] ?: []) : []
    }
    if (!(results instanceof List)) results = [results]

    def openItems = [] as Set

    results.each { r ->
        def vendor = r.Supplier?.toString()?.trim()
        def coCode = r.CompanyCode?.toString()?.trim()
        if (!vendor || !coCode) return

        def isReversed = r.IsReversed?.toString()?.trim() == "true"
        def isReversal = r.IsReversal?.toString()?.trim() == "true"

        // Skip reversals — not real business activity
        if (isReversed || isReversal) return

        // API already filtered IsCleared=false
        // so every row here is a real open item = vendor has balance
        openItems << "${vendor}|${coCode}"
    }

    message.setProperty("SET_OPENITEMS", openItems.join("\n"))

    // Build PO query with dynamic company code filter
    def codesFilter  = message.getProperty("companyCodesInput") ?: ""
    def allowedCodes = codesFilter ? codesFilter.split("\\|").toList() : []
    def ccFilter = ""
    if (allowedCodes) {
        ccFilter = " and (" + allowedCodes.collect {
            "CompanyCode eq '${it}'"
        }.join(" or ") + ")"
    }

    def cutoffV4 = message.getProperty("cutoffDateV4")
    def poQuery  = '$select=Supplier,CompanyCode,CreationDate' +
                   '&$filter=CreationDate ge ' + cutoffV4 +
                   ccFilter +
                   '&$top=50000'

    message.setProperty("poQueryOptions", poQuery)
    message.setBody("")
    return message
}