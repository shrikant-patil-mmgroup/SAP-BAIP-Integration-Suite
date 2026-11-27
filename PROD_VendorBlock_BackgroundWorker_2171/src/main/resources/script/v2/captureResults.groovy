import com.sap.gateway.ip.core.customdev.util.Message

def processData(def Message message) {

    def httpStatus  = (message.getHeader("CamelHttpResponseCode") ?: "unknown").toString()
    def body        = message.getBody(java.io.Reader)?.text ?: ""
    def supplier    = (message.getProperty("patchSupplier") ?: "").toString()
    def companyCode = (message.getProperty("patchCompanyCode") ?: "").toString()
    def blockType   = (message.getProperty("patchBlockType") ?: "").toString()

    def summary =
        "PATCH_HTTP=" + httpStatus +
        " | S=" + supplier +
        " | CC=" + companyCode +
        " | BT=" + blockType +
        " | BODY=" + body.take(300)

    // Always store summary for later steps / monitoring
    message.setProperty("PATCH_RESULT_SUMMARY", summary)

    // Only fail intentionally when you want to debug
    def debugFail = (message.getProperty("DEBUG_FAIL") ?: "false").toString().equalsIgnoreCase("true")
    if (debugFail) {
        throw new Exception(summary)
    }

    return message
}