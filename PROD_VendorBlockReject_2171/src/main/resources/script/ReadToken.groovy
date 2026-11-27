def processData(def message) {
    def token    = ""
    def rawQuery = message.getHeader("CamelHttpRawQuery") ?: ""
    if (!rawQuery) rawQuery = message.getHeader("CamelHttpQuery") ?: ""

    if (rawQuery.contains("token=")) {
        token = rawQuery.split("token=")[1]?.split("&")[0]?.trim() ?: ""
    }
    if (!token) token = message.getHeader("token") ?: ""
    if (!token) throw new Exception("No token provided in request")

    message.setProperty("rejectToken", token)
    message.setBody("")
    return message
}