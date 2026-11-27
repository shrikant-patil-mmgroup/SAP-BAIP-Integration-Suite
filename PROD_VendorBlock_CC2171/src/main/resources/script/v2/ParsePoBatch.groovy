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

    def chunk = [] as Set
    results.each { r ->
        def raw = r.Supplier?.toString()?.trim()
        if (!raw) return
        def vendor = raw.replaceFirst("^0+", "")
        def coCode = r.CompanyCode?.toString()?.trim()
        if (!coCode) return
        chunk << "${vendor}|${coCode}".toString()
    }

    def index = (message.getProperty("PO_BATCH_INDEX") ?: "0").toInteger()
    message.setProperty("PO_CHUNK_${index}".toString(), chunk.join("\n"))

    def skip = (message.getProperty("PO_SKIP") ?: "0").toInteger()
    def top  = (message.getProperty("PO_PAGE_SIZE") ?: "1000").toInteger()
    message.setProperty("PO_SKIP", (skip + results.size()).toString())
    message.setProperty("PO_HAS_MORE", results.size() >= top ? "true" : "false")

    message.setProperty("PO_BATCH_INDEX", (index + 1).toString())
    message.setBody("")
    return message
}