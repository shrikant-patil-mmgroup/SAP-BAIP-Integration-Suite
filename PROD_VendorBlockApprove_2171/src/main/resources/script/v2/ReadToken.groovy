def processData(def message) {
    def token = ""

    // CamelHttpRawQuery contains full query string e.g. "token=abc123"
    def rawQuery = message.getHeader("CamelHttpRawQuery") ?: ""
    if (!rawQuery) rawQuery = message.getHeader("CamelHttpQuery") ?: ""

    if (rawQuery.contains("token=")) {
        token = rawQuery.split("token=")[1]?.split("&")[0]?.trim() ?: ""
    }

    // Fallback: check direct header
    if (!token) token = message.getHeader("token") ?: ""

    if (!token) throw new Exception(
        "No token provided. RawQuery: [" + rawQuery + "]"
    )

    message.setProperty("approvalToken", token)
    message.setBody("")
    return message
}