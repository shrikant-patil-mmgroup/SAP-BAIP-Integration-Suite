import com.sap.it.script.v2.api.Message

def Message processData(Message message) {

    String supplier    = (message.getProperty("patchSupplier") ?: "").toString()
    String companyCode = (message.getProperty("patchCompanyCode") ?: "").toString()
    String blockType   = (message.getProperty("patchBlockType") ?: "").toString()
    String httpStatus  = (message.getHeader("CamelHttpResponseCode") ?: "unknown").toString()

    String line = "${supplier}|${companyCode}|${blockType}|${httpStatus}|OK"

    message.setBody(line + "\n")
    return message
}