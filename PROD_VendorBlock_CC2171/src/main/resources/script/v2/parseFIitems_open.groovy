import groovy.json.JsonSlurper
def processData(def message) {
    def reader  = message.getBody(java.io.Reader)
    def bodyStr = reader.text
    if (!bodyStr?.trim()) return message
    def json    = new JsonSlurper().parseText(bodyStr)
    def results = []
    def entityWrapper = json?.A_OperationalAcctgDocItemCube
    if (entityWrapper instanceof Map) {
        def innerKey = entityWrapper.keySet().find { it }
        results      = entityWrapper[innerKey] ?: []
    } else if (entityWrapper instanceof List) {
        results = entityWrapper
    }
    if (!(results instanceof List)) results = [results]
    def openItems = [] as Set
    results.each { r ->
        if (r.IsReversed?.toString() == "true") return
        if (r.IsReversal?.toString() == "true") return
        def rawVendor = r.Supplier?.toString()?.trim()
        if (!rawVendor) return
        def vendor = rawVendor.replaceFirst("^0+", "")
        def coCode = r.CompanyCode?.toString()?.trim()
        if (vendor && coCode) openItems << "${vendor}|${coCode}"
    }
    message.setProperty("SET_OPENITEMS", openItems.join("\n"))
    message.setBody("")
    return message
}