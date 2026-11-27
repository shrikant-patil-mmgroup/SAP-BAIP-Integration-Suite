def processData(def message) {
    // Token comes as URL query parameter
    def token = message.getHeader("token") ?: ""
    if (!token) throw new Exception("No token provided in request")
    
    message.setProperty("approvalToken", token)
    message.setHeader("SapDataStoreId", "TOKEN_" + token)
    message.setBody("")
    return message
}