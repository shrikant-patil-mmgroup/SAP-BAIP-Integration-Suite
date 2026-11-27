def processData(def message) {
    def httpStatus  = message.getHeader("CamelHttpResponseCode")?.toString() ?: "unknown"
    def body        = message.getBody(java.io.Reader)?.text ?: ""
    def supplier    = message.getProperty("patchSupplier")    ?: ""
    def companyCode = message.getProperty("patchCompanyCode") ?: ""

    def debug = "HTTP=" + httpStatus + "\n" +
                "Supplier=" + supplier + "\n" +
                "CC=" + companyCode + "\n" +
                "Body=" + body

    message.setProperty("PATCH_DEBUG", debug)
    message.setBody(debug)
    return message
}