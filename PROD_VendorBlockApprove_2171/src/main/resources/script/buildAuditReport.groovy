def processData(def message) {
    def results  = message.getBody(java.io.Reader).text
                          .split("\n").toList().findAll { it.trim() }
    def runDate  = message.getProperty("runDate") ?: "unknown"

    def csv      = new StringBuilder()
    csv.append("Supplier;CompanyCode;BlockType;HTTPStatus;Result\n")
    results.each { line ->
        def parts = line.split("\\|")
        if (parts.size() >= 5) {
            csv.append("${parts[0]};${parts[1]};${parts[2]};${parts[3]};${parts[4]}\n")
        }
    }

    def okCount   = results.count { it.contains("|OK") }
    def failCount = results.count { it.contains("|FAILED") }

    message.setProperty("auditCsv",       csv.toString())
    message.setProperty("auditOk",        okCount.toString())
    message.setProperty("auditFail",      failCount.toString())
    message.setProperty("auditTotal",     results.size().toString())
    message.setProperty("auditFile",      "AuditReport_" + runDate + ".csv")

    def emailBody =
        "Dear MDM Team,\n\n" +
        "Vendor Blocking Execution is complete for " + runDate + ".\n\n" +
        "========================================\n" +
        "EXECUTION SUMMARY\n" +
        "========================================\n" +
        "  Total vendors processed : " + results.size() + "\n" +
        "  Successfully blocked    : " + okCount         + "\n" +
        "  Failed                  : " + failCount       + "\n\n" +
        "Please find the detailed audit report attached.\n\n" +
        "========================================\n" +
        "IMPORTANT\n" +
        "========================================\n" +
        "  - Please verify blocked vendors in SAP S/4HANA via FK03\n" +
        "  - This process runs quarterly per GOG 9a Policy\n\n" +
        "Kind regards,\n" +
        "SAP Integration Suite | Vendor Master Automation"

    message.setProperty("auditEmailBody", emailBody)
    message.setBody(csv.toString())
    return message
}