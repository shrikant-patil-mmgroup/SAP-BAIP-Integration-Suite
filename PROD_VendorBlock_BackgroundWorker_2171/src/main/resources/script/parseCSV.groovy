def processData(def message) {
    def testMode  = true
    def testLimit = 2

    def fullCsvRaw = message.getProperty("CSV_FULL_BLOCK_RAW")
    def payCsvRaw  = message.getProperty("CSV_PAY_BLOCK_RAW")

    if (fullCsvRaw instanceof byte[]) fullCsvRaw = new String(fullCsvRaw, "UTF-8")
    if (payCsvRaw  instanceof byte[]) payCsvRaw  = new String(payCsvRaw,  "UTF-8")

    fullCsvRaw = fullCsvRaw?.toString() ?: ""
    payCsvRaw  = payCsvRaw?.toString()  ?: ""

    def fullVendors = []
    def payVendors  = []

    // Split safely for both \n and \r\n
    fullCsvRaw.split(/\r?\n/).toList().findAll { it.trim() }.drop(1).each { line ->
        def parts = line.split(";", -1)
        if (parts.size() >= 2 && parts[0]?.trim()) {
            fullVendors << [
                supplier:    parts[0].trim(),
                companyCode: parts[1].trim(),
                blockType:   "FULL_BLOCK"
            ]
        }
    }

    payCsvRaw.split(/\r?\n/).toList().findAll { it.trim() }.drop(1).each { line ->
        def parts = line.split(";", -1)
        if (parts.size() >= 2 && parts[0]?.trim()) {
            payVendors << [
                supplier:    parts[0].trim(),
                companyCode: parts[1].trim(),
                blockType:   "PAY_BLOCK"
            ]
        }
    }

    if (testMode) {
        fullVendors = fullVendors.take(testLimit)
        payVendors  = payVendors.take(testLimit)
    }

    def vendors = fullVendors + payVendors
    message.setProperty("totalVendors", vendors.size().toString())

    // IMPORTANT: No <vendors> wrapper. One <vendor> per line.
    def out = new StringBuilder()
    vendors.each { v ->
        out.append("<vendor>")
           .append("<supplier>").append(escapeXml(v.supplier)).append("</supplier>")
           .append("<companyCode>").append(escapeXml(v.companyCode)).append("</companyCode>")
           .append("<blockType>").append(escapeXml(v.blockType)).append("</blockType>")
           .append("</vendor>\n")
    }

    message.setBody(out.toString())
    return message
}

static String escapeXml(String s) {
    if (s == null) return ""
    return s.replace("&","&amp;")
            .replace("<","&lt;")
            .replace(">","&gt;")
            .replace("\"","&quot;")
            .replace("'","&apos;")
}