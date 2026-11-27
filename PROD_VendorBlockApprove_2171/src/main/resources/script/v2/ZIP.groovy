// This is Groovy Flowstep Version 2.x, running with Groovy runtime 4, Downgrade the script if older behaviour needed.

import com.sap.it.script.v2.api.Message

def Message processData(Message message) {
    String body = message.getBody(String) ?: ""
    message.setProperty("DBG_LOCALIP_BODY_LEN", body.length().toString())
    message.setProperty("DBG_LOCALIP_BODY_PREVIEW", body.take(200))
    return message
}