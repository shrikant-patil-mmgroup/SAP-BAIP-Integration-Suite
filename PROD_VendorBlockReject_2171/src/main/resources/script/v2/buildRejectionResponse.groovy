def processData(def message) {
    def runDate    = message.getProperty("runDate")   ?: "unknown"
    def fullCount  = message.getProperty("fullCount") ?: "0"
    def payCount   = message.getProperty("payCount")  ?: "0"
    def rejectedAt = new Date().format("yyyy-MM-dd HH:mm:ss") + " UTC"

    message.setProperty("REJECTION_EMAIL_BODY",
        "Dear MDM Team,\n\n" +
        "The Inactive Supplier Blocking Company Code 2171 proposal for " + runDate + " has been REJECTED.\n\n" +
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
        "  \u2022 The next monthly/quarterly run will re-analyse all vendors\n\n" +
        
//        "If you rejected by mistake, contact the Integration team.\n\n" +
//        "Kind regards,\n" +
//        "SAP Integration Suite | Vendor Master Automation | MM Kwidzyn"

        "GOG 9a - Payment Transaction Policy\n" 
    )

    message.setBody("")
    return message
}