import groovy.json.JsonSlurper
def processData(def message) {
    def reader = message.getBody(java.io.Reader)
    def bodyStr = reader != null ? reader.text : ""

    // ===== DEBUG =====
    message.setProperty("DBG_PO_BODY_LEN", (bodyStr?.length() ?: 0).toString())
    message.setProperty("DBG_PO_BODY_HEAD", bodyStr?.take(500) ?: "EMPTY")
    // =================

    if (!bodyStr || bodyStr.trim().isEmpty()) {
        message.setProperty("DBG_PO_STATUS", "EMPTY BODY")
        message.setProperty("SET_PO24", message.getProperty("SET_PO24") ?: "")
        message.setBody("")
        return message
    }

    def json = new JsonSlurper().parseText(bodyStr)
    def results = []
    if (json?.value instanceof List) {
        results = json.value
        message.setProperty("DBG_PO_STRUCT", "value")
    } else if (json?.PurchaseOrder) {
        def innerKey = json.PurchaseOrder?.keySet()?.find { it }
        results = innerKey ? (json.PurchaseOrder[innerKey] ?: []) : []
        message.setProperty("DBG_PO_STRUCT", "PurchaseOrder.${innerKey}")
    } else {
        message.setProperty("DBG_PO_STRUCT", "UNKNOWN keys=${json?.keySet()}")
    }
    if (!(results instanceof List)) results = [results]

    message.setProperty("DBG_PO_RESULT_COUNT", results.size().toString())

    def existingProp = message.getProperty("SET_PO24") ?: ""
    def po24 = existingProp ? existingProp.split("\\r?\\n").findAll { it.trim() } as Set : [] as Set
    results.each { r ->
        def rawVendor = r.Supplier?.toString()?.trim()
        if (!rawVendor) return
        def vendor = rawVendor.replaceFirst("^0+", "")
        if (!vendor.isNumber() || vendor.length() < 4) return
        def coCode = r.CompanyCode?.toString()?.trim()
        if (!coCode) return
        po24 << "${vendor}|${coCode}"
    }
    message.setProperty("SET_PO24", po24.join("\n"))
    message.setProperty("DBG_PO_STATUS", "OK")
    message.setBody("")
    return message
}