import groovy.json.JsonSlurper

def processData(def message) {
    def reader  = message.getBody(java.io.Reader)
    def bodyStr = reader.text

    def json = new JsonSlurper().parseText(bodyStr)

    def topKeys     = json?.keySet()?.toString()
    def hasDResult  = (json?.d?.results != null)
    def dResultSize = json?.d?.results?.size()

    def topKey    = json?.keySet()?.find {
        it.toString().contains("Acctg") || it.toString().contains("Operational")
    }
    def innerKeys  = topKey ? json[topKey]?.keySet()?.toString() : "NO_TOP_KEY"
    def innerKey   = topKey ? json[topKey]?.keySet()?.find { it } : null
    def resultSize = (topKey && innerKey) ? json[topKey][innerKey]?.size() : -1

    def debug = """TOP_KEYS: ${topKeys}
HAS_D_RESULTS: ${hasDResult}
D_RESULT_SIZE: ${dResultSize}
TOP_KEY_FOUND: ${topKey}
INNER_KEYS: ${innerKeys}
INNER_KEY: ${innerKey}
RESULT_SIZE: ${resultSize}
BODY_PREVIEW: ${bodyStr.take(500)}"""

    // Write debug as body so Data Store captures it
    message.setProperty("SET_TURN24", "")
    message.setBody(debug)
    return message
}