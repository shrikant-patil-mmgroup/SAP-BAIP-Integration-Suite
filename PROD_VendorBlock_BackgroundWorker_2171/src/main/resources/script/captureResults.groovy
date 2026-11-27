def processData(def message) {
    def httpStatus  = message.getHeader("CamelHttpResponseCode")?.toString() ?: "unknown"
    def supplier    = message.getProperty("patchSupplier")    ?: ""
    def companyCode = message.getProperty("patchCompanyCode") ?: ""
    def blockType   = message.getProperty("patchBlockType")   ?: ""
    def success     = (httpStatus in ["200", "204", "202"])

    message.setBody("${supplier}|${companyCode}|${blockType}|${httpStatus}|${success ? 'OK' : 'FAILED'}")
    return message
}