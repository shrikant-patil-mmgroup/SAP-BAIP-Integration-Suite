import com.sap.gateway.ip.core.customdev.util.Message;

def Message processData(Message message) {
    def body = message.getBody(String);
    // Remove all namespaces so the Splitter doesn't need a prefix
    body = body.replaceAll("<\\?xml[^>]*\\?>", "");
    body = body.replaceAll("xmlns(.*?)=\"(.*?)\"", "");
    body = body.replaceAll("<(\\w+):(\\w+)", "<$2");
    body = body.replaceAll("</(\\w+):(\\w+)", "</$2");
    message.setBody(body);
    return message;
}