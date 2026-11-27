// This is Groovy Flowstep Version 2.x, running with Groovy runtime 4, Downgrade the script if older behaviour needed.

def processData(def message) {
    def error = message.getProperty("CamelExceptionCaught")?.toString() ?: "Unknown error"

    def isExpired  = error.contains("No message found")
    def isUsed     = error.contains("already been used") || error.contains("already been")

    def title   = isExpired ? "Link Expired or Already Used" : "An Error Occurred"
    def message1 = isExpired ?
        "This rejection link has already been used or has expired." :
        "An unexpected error occurred while processing your request."
    def message2 = isExpired ?
        "If you believe this is a mistake, please contact the Integration team." :
        "Please contact the Integration team with the error details."
    def color   = "#dc3545"

    def html =
        "<!DOCTYPE html><html lang='en'><head>" +
        "<meta charset='UTF-8'>" +
        "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
        "<title>" + title + "</title>" +
        "<style>" +
        "body{font-family:'Segoe UI',Roboto,Helvetica,Arial,sans-serif;" +
        "background-color:#f4f6f8;display:flex;justify-content:center;" +
        "align-items:center;height:100vh;margin:0}" +
        ".card{background:#ffffff;padding:40px 50px;border-radius:12px;" +
        "box-shadow:0 8px 30px rgba(0,0,0,0.08);text-align:center;" +
        "max-width:450px;width:90%;border-top:6px solid " + color + "}" +
        ".icon-container{width:70px;height:70px;background-color:#fdecea;" +
        "border-radius:50%;display:flex;justify-content:center;" +
        "align-items:center;margin:0 auto 20px auto}" +
        ".icon-container svg{width:35px;height:35px;color:" + color + "}" +
        "h1{font-size:22px;color:#2c3e50;margin:0 0 15px 0}" +
        "p{font-size:15px;line-height:1.6;color:#5c6873;margin:0 0 12px 0}" +
        ".divider{height:1px;background-color:#e9ecef;margin:25px 0 20px 0}" +
        ".footer{font-size:13px;color:#868e96;font-style:italic}" +
        "</style></head><body>" +
        "<div class='card'>" +
        "<div class='icon-container'>" +
        "<svg fill='currentColor' viewBox='0 0 20 20'>" +
        "<path fill-rule='evenodd' d='M4.293 4.293a1 1 0 011.414 0L10 " +
        "8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 " +
        "1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414" +
        "L8.586 10 4.293 5.707a1 1 0 010-1.414z' clip-rule='evenodd'>" +
        "</path></svg></div>" +
        "<h1>" + title + "</h1>" +
        "<p>" + message1 + "</p>" +
        "<p>" + message2 + "</p>" +
        "<div class='divider'></div>" +
        "<div class='footer'>You may now safely close this window.</div>" +
        "</div></body></html>"

    message.setBody(html)
    message.setHeader("Content-Type", "text/html")
    return message
}