import groovy.json.JsonSlurper

def processData(def message) {

    def reader = message.getBody(java.io.Reader)
    if (reader == null) {
        throw new Exception("Null body from PO service")
    }

    def bodyStr = reader.text
    if (!bodyStr || bodyStr.trim().isEmpty()) {
        throw new Exception("Empty body from PO service")
    }

    def json = new JsonSlurper().parseText(bodyStr)

    // OData V4 returns { "value": [...] }
    def results = json?.value ?: []

    if (!(results instanceof List)) results = [results]

    def po24 = [] as Set

    results.each { r ->
        def vendor = r.Supplier?.toString()?.trim()
        def coCode = r.CompanyCode?.toString()?.trim()
        if (!vendor || !coCode) return
        po24 << "${vendor}|${coCode}"
    }

    message.setProperty("SET_PO24", po24.join("\n"))

    message.setBody("")
    return message
}