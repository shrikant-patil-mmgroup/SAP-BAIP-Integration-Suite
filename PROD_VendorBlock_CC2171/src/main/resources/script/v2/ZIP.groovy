import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper

/**
 * Standard CPI Entry Point - Groovy 4 Optimized
 */
def Message processData(Message message) {
    // 1. Use Reader for streaming to avoid Memory violations
    def reader = message.getBody(java.io.Reader)
    if (!reader) return message

    try {
        def json = new JsonSlurper().parse(reader)
        
        // 2. Locate the data results in the JSON structure
        // Finds the key containing "AcctgDoc" regardless of XML-to-JSON prefixes
        def topKey = json.keySet().find { it.contains("AcctgDoc") }
        def results = json[topKey]?.find { it.key.contains("Type") || it.key == "results" }?.value ?: []

        if (results instanceof Map) results = [results]

        Set<String> turn24 = []
        Set<String> openItems = []

        // 3. Process each line item
        results.each { r ->
            // Handles both prefixed (d:Supplier) and non-prefixed keys
            String vendor = (r."d:Supplier" ?: r.Supplier)?.toString()?.trim()
            String coCode = (r."d:CompanyCode" ?: r.CompanyCode)?.toString()?.trim()
            String clearingDate = (r."d:ClearingDate" ?: r.ClearingDate)?.toString()?.trim()

            if (!vendor || !coCode) return
            String key = "${vendor}|${coCode}"

            // Determine if item is Cleared (Turnover) or Open (Balance)
            if (clearingDate && clearingDate != "null" && clearingDate != "") {
                turn24 << key
            } else {
                openItems << key
            }
        }

        // 4. Set properties for use in later steps
        message.setProperty("SET_TURN24", turn24.join("\n"))
        message.setProperty("SET_OPENITEMS", openItems.join("\n"))

    } catch (Exception e) {
        // FIXED: Properly closed exception message and block
        throw new Exception("FI Parsing Error: ${e.getMessage()}", e)
    } finally {
        reader.close()
    }

    // Clear body to optimize memory usage
    message.setBody("")
    return message
}