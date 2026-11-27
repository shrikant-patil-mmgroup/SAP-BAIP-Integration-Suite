// This is Groovy Flowstep Version 2.x, running with Groovy runtime 4, Downgrade the script if older behaviour needed.

import com.sap.it.script.v2.api.Message;
def Message processData(Message message) {
    def body = message.getBody(String);
    body = body.replaceAll("<\\?xml[^>]*\\?>", "");
    body = body.replaceAll("xmlns(.*?)=\"(.*?)\"", "");
    body = body.replaceAll("<(\\w+):(\\w+)", "<$2");
    body = body.replaceAll("</(\\w+):(\\w+)", "</$2");
    message.setBody(body);
    return message;
}