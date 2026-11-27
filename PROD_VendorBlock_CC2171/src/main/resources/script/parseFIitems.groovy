import groovy.json.JsonSlurper

def processData(def message) {
    def body = message.getBody(java.lang.String)
    if (!body) return message

    def json = new JsonSlurper().parseText(body)
    
    // The XML to JSON converter usually creates a structure like:
    // d:A_OperationalAcctgDocItemCube -> d:A_OperationalAcctgDocItemCubeType
    // or if root is suppressed: A_OperationalAcctgDocItemCube -> row/results
    
    def results = []
    
    // Logic to find the list regardless of namespace prefixes
    def topLevel = json.find { it.key.contains("AcctgDoc") }?.value
    if (topLevel) {
        def list = topLevel.find { it.key.contains("Type") || it.key == "results" || it.key.contains("Item") }?.value
        results = list instanceof List ? list : (list ? [list] : [])
    }

    def turn24    = [] as Set
    def openItems = [] as Set

    results.each { r ->
        // Use the 'd:' prefix if the converter is configured to keep namespaces
        def vendor = (r."d:Supplier" ?: r.Supplier)?.toString()?.trim()
        def coCode = (r."d:CompanyCode" ?: r.CompanyCode)?.toString()?.trim()
        def clearingDate = (r."d:ClearingDate" ?: r.ClearingDate)?.toString()?.trim()

        if (!vendor || !coCode) return
        def key = "${vendor}|${coCode}"

        // OData V2 Null dates often come back as "null" or empty strings
        if (clearingDate && clearingDate != "null" && clearingDate != "") {
            turn24 << key
        } else {
            openItems << key
        }
    }

    message.setProperty("SET_TURN24", turn24.join("\n"))
    message.setProperty("SET_OPENITEMS", openItems.join("\n"))
    return message
}