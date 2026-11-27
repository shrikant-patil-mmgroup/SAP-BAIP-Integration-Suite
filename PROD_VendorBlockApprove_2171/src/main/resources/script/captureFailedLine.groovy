import com.sap.it.script.v2.api.Message

def Message processData(Message message) {

    String supplier    = (message.getProperty("patchSupplier") ?: "").toString()
    String companyCode = (message.getProperty("patchCompanyCode") ?: "").toString()
    String blockType   = (message.getProperty("patchBlockType") ?: "").toString()

    // HTTP status may be missing in exception cases
    String httpStatus  = (message.getHeader("CamelHttpResponseCode") ?: "unknown").toString()

    // Pull exception details
    def exObj = message.getProperty("CamelExceptionCaught")
    String err = (exObj != null ? exObj.toString() : "Unknown error")

    // Make it single-line (important for Gather + CSV parsing)
    err = err.replaceAll("[\\r\\n]+", " ").take(180)

    String line = "${supplier}|${companyCode}|${blockType}|${httpStatus}|FAILED: ${err}"

    // Output a single audit line as body for Gather
    message.setBody(line + "\n")
    return message
}