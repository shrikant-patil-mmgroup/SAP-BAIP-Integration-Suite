def processData(def message) {

    def error = message.getProperty("CamelExceptionCaught")?.toString()?.toLowerCase() ?: "unknown error"

    // --- Scenario Detection ---
    def isExpired = error.contains("no message found") || error.contains("invalid") || error.contains("expired")
    def isUsed    = error.contains("already been used") || error.contains("already been")

    // --- Default UI Values ---
    String title    = "An Error Occurred"
    String message1 = "Something went wrong while processing your request."
    String message2 = "Please retry or contact the Integration team."
    String color    = "#dc3545"   // Red
    String iconBg   = "#fdecea"
    String iconSvg  = "M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z"

    // --- Business Messages ---
    if (isExpired) {
        title    = "Link Expired or Invalid"
        message1 = "This link is either expired, invalid, or already used."
        message2 = "Please request a new approval link if needed."
    }
    else if (isUsed) {
        title    = "Link Already Used"
        message1 = "This action has already been completed."
        message2 = "You cannot perform this action again."
    }

    // --- HTML ---
    def html =
    "<!DOCTYPE html>" +
    "<html lang='en'>" +
    "<head>" +
    "<meta charset='UTF-8'>" +
    "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
    "<title>" + title + "</title>" +
    "<style>" +
    "body{" +
        "font-family:'Segoe UI',Roboto,Arial,sans-serif;" +
        "background:linear-gradient(135deg,#f4f6f8,#eef2f5);" +
        "display:flex;justify-content:center;align-items:center;" +
        "height:100vh;margin:0}" +

    ".card{" +
        "background:#ffffff;" +
        "padding:45px 55px;" +
        "border-radius:14px;" +
        "box-shadow:0 12px 40px rgba(0,0,0,0.10);" +
        "text-align:center;" +
        "max-width:460px;width:90%;" +
        "border-top:6px solid " + color + ";}" +

    ".icon{" +
        "width:72px;height:72px;" +
        "border-radius:50%;" +
        "background:" + iconBg + ";" +
        "display:flex;justify-content:center;align-items:center;" +
        "margin:0 auto 20px;}" +

    ".icon svg{" +
        "width:36px;height:36px;color:" + color + ";}" +

    "h1{" +
        "font-size:22px;color:#1f2d3d;margin-bottom:12px;font-weight:600}" +

    "p{" +
        "font-size:15px;line-height:1.6;color:#5c6873;margin:6px 0}" +

    ".divider{" +
        "height:1px;background:#e5e9ef;margin:22px 0}" +

    ".footer{" +
        "font-size:13px;color:#8a94a6;font-style:italic}" +

    "</style>" +
    "</head>" +

    "<body>" +
    "<div class='card'>" +

    "<div class='icon'>" +
    "<svg fill='currentColor' viewBox='0 0 20 20'>" +
    "<path fill-rule='evenodd' d='" + iconSvg + "' clip-rule='evenodd'></path>" +
    "</svg>" +
    "</div>" +

    "<h1>" + title + "</h1>" +
    "<p>" + message1 + "</p>" +
    "<p>" + message2 + "</p>" +

    "<div class='divider'></div>" +

    "<div class='footer'>You may now safely close this window.</div>" +

    "</div>" +
    "</body></html>"

    message.setBody(html)
    message.setHeader("Content-Type", "text/html")

    return message
}