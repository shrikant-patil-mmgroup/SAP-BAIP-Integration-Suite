def processData(def message) {
    def runDate   = message.getProperty("runDate")   ?: "unknown"
    def fullCount = message.getProperty("fullCount") ?: "0"
    def payCount  = message.getProperty("payCount")  ?: "0"
    def rejectedAt = new Date().format("yyyy-MM-dd HH:mm:ss") + " UTC"

    // Email body for MDM team
    def emailBody =
        "Dear MDM Team,\n\n" +
        "The Vendor Blocking proposal for " + runDate + " has been REJECTED.\n\n" +
        "========================================\n" +
        "REJECTION SUMMARY\n" +
        "========================================\n" +
        "  Run Date           : " + runDate    + "\n" +
        "  Full Block vendors : " + fullCount  + "\n" +
        "  Pay Block vendors  : " + payCount   + "\n" +
        "  Decision           : REJECTED\n" +
        "  Rejected At        : " + rejectedAt + "\n\n" +
        "========================================\n" +
        "WHAT HAPPENS NOW\n" +
        "========================================\n" +
        "  \u2022 NO changes have been made in SAP S/4HANA\n" +
        "  \u2022 NO vendors have been blocked\n" +
        "  \u2022 The approval link is now invalid\n" +
        "  \u2022 The next quarterly run will re-analyse all vendors\n\n" +
        "If you rejected by mistake or wish to reconsider,\n" +
        "please contact the Integration team to trigger a new run.\n\n" +
        "Kind regards,\n" +
        "SAP Integration Suite | Vendor Master Automation | MM Kwidzyn"

    message.setProperty("REJECTION_EMAIL_BODY", emailBody)

    // HTML page returned to browser
    def html =
        "<html>" +
        "<head><style>" +
        "body{font-family:Arial,sans-serif;background:#f5f5f5;padding:40px;margin:0}" +
        ".card{background:white;padding:30px;border-radius:8px;max-width:520px;" +
        "margin:auto;box-shadow:0 2px 8px rgba(0,0,0,0.1)}" +
        ".title{color:#C00000;font-size:22px;font-weight:bold;margin-bottom:16px}" +
        ".row{display:flex;padding:8px 0;border-bottom:1px solid #eee}" +
        ".label{color:#666;width:180px;flex-shrink:0}" +
        ".value{color:#000;font-weight:bold}" +
        ".footer{margin-top:20px;color:#888;font-size:13px}" +
        "</style></head>" +
        "<body><div class='card'>" +
        "<div class='title'>&#10007; Vendor Blocking Rejected</div>" +
        "<div class='row'><span class='label'>Run Date</span><span class='value'>" + runDate + "</span></div>" +
        "<div class='row'><span class='label'>Full Block vendors</span><span class='value'>" + fullCount + "</span></div>" +
        "<div class='row'><span class='label'>Pay Block vendors</span><span class='value'>" + payCount + "</span></div>" +
        "<div class='row'><span class='label'>Decision</span><span class='value' style='color:#C00000'>REJECTED</span></div>" +
        "<div class='row'><span class='label'>Rejected At</span><span class='value'>" + rejectedAt + "</span></div>" +
        "<div class='footer'>" +
        "No changes have been made in SAP S/4HANA.<br>" +
        "Contact the Integration team if you wish to reconsider." +
        "</div>" +
        "</div></body></html>"

    message.setBody(html)
    message.setHeader("Content-Type", "text/html")
    return message
}