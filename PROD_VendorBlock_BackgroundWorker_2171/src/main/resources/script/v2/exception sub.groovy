// This is Groovy Flowstep Version 2.x, running with Groovy runtime 4, Downgrade the script if older behaviour needed.

def processData(def message) {
    def error = message.getProperty("CamelExceptionCaught")?.toString() ?: ""

    def isExpired  = error.contains("No message found")
    def isApproved = error.contains("already been approved") || error.contains("Already approved")
    def isRejected = error.contains("already been used")     || error.contains("Already rejected")
    def isUsed     = isApproved || isRejected

    def borderColor = isUsed ? "#ffc107" : "#dc3545"
    def bgColor     = isUsed ? "#fff8e1"  : "#fdecea"
    def title       = isExpired  ? "Link Expired or Already Used"        :
                      isApproved ? "Already Approved"    :
                      isRejected ? "Already Rejected"    :
                                   "An Error Occurred"
    def line1       = isExpired  ? "This link has already expired or been used." :
                      isApproved ? "This vendor blocking has already been approved and applied in SAP S/4HANA." :
                      isRejected ? "This vendor blocking has already been rejected." :
                                   "An unexpected error occurred while processing your request."
    def line2       = isExpired  ? "Links are valid for 7 days and can only be used once." :
                      isUsed     ? "No further action is required on this link." :
                                  "Please contact the Integration team for assistance."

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
        "max-width:450px;width:90%;border-top:6px solid " + borderColor + "}" +
        ".icon{width:70px;height:70px;background-color:" + bgColor + ";" +
        "border-radius:50%;display:flex;justify-content:center;" +
        "align-items:center;margin:0 auto 20px auto}" +
        ".icon svg{width:35px;height:35px;color:" + borderColor + "}" +
        "h1{font-size:22px;color:#2c3e50;margin:0 0 15px 0}" +
        "p{font-size:15px;line-height:1.6;color:#5c6873;margin:0 0 12px 0}" +
        ".divider{height:1px;background-color:#e9ecef;margin:25px 0 20px 0}" +
        ".footer{font-size:13px;color:#868e96;font-style:italic}" +
        "</style></head><body>" +
        "<div class='card'>" +
        "<div class='icon'>" +
        "<svg fill='currentColor' viewBox='0 0 20 20'>" +
        "<path fill-rule='evenodd' d='M8.257 3.099c.765-1.36 2.722-1.36 " +
        "3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 " +
        "0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 " +
        "012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z' " +
        "clip-rule='evenodd'></path></svg></div>" +
        "<h1>" + title + "</h1>" +
        "<p>" + line1 + "</p>" +
        "<p>" + line2 + "</p>" +
        "<div class='divider'></div>" +
        "<div class='footer'>You may now safely close this window.</div>" +
        "</div></body></html>"

    message.setBody(html)
    message.setHeader("Content-Type", "text/html")
    return message
}