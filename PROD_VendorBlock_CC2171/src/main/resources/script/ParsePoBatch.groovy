import groovy.json.JsonSlurper
def processData(def message) {
    def bodyStr = message.getBody(java.io.Reader)?.text ?: ""

    def results = []
    if (bodyStr.trim()) {
        def json = new JsonSlurper().parseText(bodyStr)
        if (json?.value instanceof List) {
            results = json.value
        } else if (json?.PurchaseOrder) {
            def innerKey = json.PurchaseOrder?.keySet()?.find { it }
            results = innerKey ? (json.PurchaseOrder[innerKey] ?: []) : []
        }
    }
    if (!(results instanceof List)) results = [results]

    // Accumulate into SET_PO24
    def existing = message.getProperty("SET_PO24") ?: ""
    def po24 = existing ? existing.split("\\r?\\n").findAll { it.trim() } as Set : [] as Set

    results.each { r ->
        def raw = r.Supplier?.toString()?.trim()
        if (!raw) return
        def vendor = raw.replaceFirst("^0+", "")
        def coCode = r.CompanyCode?.toString()?.trim()
        if (!coCode) return
        po24 << "${vendor}|${coCode}"
    }
    message.setProperty("SET_PO24", po24.join("\n"))

    // Increment batch index
    def index = (message.getProperty("PO_BATCH_INDEX") ?: "0").toInteger()
    message.setProperty("PO_BATCH_INDEX", (index + 1).toString())

    message.setBody("")
    return message
}