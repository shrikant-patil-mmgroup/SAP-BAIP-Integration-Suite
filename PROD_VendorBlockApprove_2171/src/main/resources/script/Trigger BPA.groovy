import com.sap.it.script.v2.api.Message

def Message processData(Message message) {
    String body = message.getBody(String) ?: ""
    def lines = body.split(/\r?\n/).findAll { it.trim() }
    message.setProperty("DBG_VENDOR_LINE_COUNT_BEFORE_SPLIT", lines.size().toString())
    message.setProperty("DBG_VENDOR_PREVIEW_BEFORE_SPLIT", lines.take(4).join("\n"))
    return message
}