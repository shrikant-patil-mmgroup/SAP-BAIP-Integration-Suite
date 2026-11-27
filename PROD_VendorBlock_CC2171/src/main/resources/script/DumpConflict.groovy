def processData(def message) {
    def count = message.getProperty("CONFLICT_COUNT") ?: "0"
    def list  = message.getProperty("CONFLICT_LIST")  ?: ""

    def allC  = message.getProperty("vendorCount") ?: "?"
    def fullC = message.getProperty("fullBlockCount") ?: "?"
    def payC  = message.getProperty("payBlockCount") ?: "?"

    def out = new StringBuilder()
    out.append("=== VENDOR BLOCKING DIAGNOSTIC ===\n\n")
    out.append("ALL vendors:      ${allC}\n")
    out.append("FULL_BLOCK count: ${fullC}\n")
    out.append("PAY_BLOCK count:  ${payC}\n\n")
    out.append("CONFLICT (FULL_BLOCK vendors that ALSO have a PO in PO24): ${count}\n")
    out.append("----------------------------------------\n")
    out.append(list)
    out.append("\n----------------------------------------\n")

    message.setBody(out.toString())
    return message
}