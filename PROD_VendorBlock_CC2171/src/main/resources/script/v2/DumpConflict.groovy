def processData(def message) {
    def toSet = { String prop ->
        def val = message.getProperty(prop)?.toString()
        if (!val) return [] as Set
        val.split("\\r?\\n").collect { it?.trim() }.findAll { it } as Set
    }

    def allSet   = toSet("SET_ALL")
    def turnSet  = toSet("SET_TURN24")
    def poSet    = toSet("SET_PO24")
    def openSet  = toSet("SET_OPENITEMS")
    def fullSet  = toSet("SET_FULL_BLOCK")
    def paySet   = toSet("SET_PAY_BLOCK")

    def count = message.getProperty("CONFLICT_COUNT") ?: "0"
    def list  = message.getProperty("CONFLICT_LIST")  ?: ""

    def out = new StringBuilder()
    out.append("=== VENDOR BLOCKING DIAGNOSTIC ===\n\n")
    out.append("### DEBUG COUNTS ALL:${allSet.size()} TURN24:${turnSet.size()} PO24:${poSet.size()} OPEN:${openSet.size()} FULL:${fullSet.size()} PAY:${paySet.size()}\n\n")
    out.append("CONFLICT (FULL_BLOCK vendors that ALSO have a PO in PO24): ${count}\n")
    out.append("----------------------------------------\n")
    out.append(list)
    out.append("\n----------------------------------------\n\n")
    out.append("PO24 sample: ${poSet.take(5).join(' , ')}\n")
    out.append("ALL  sample: ${allSet.take(5).join(' , ')}\n")
    
    out.append("\n=== PO FETCH DEBUG ===\n")
    out.append("PO body length: ${message.getProperty('DBG_PO_BODY_LEN')}\n")
    out.append("PO status: ${message.getProperty('DBG_PO_STATUS')}\n")
    out.append("PO structure: ${message.getProperty('DBG_PO_STRUCT')}\n")
    out.append("PO result count: ${message.getProperty('DBG_PO_RESULT_COUNT')}\n")
    out.append("PO body head:\n${message.getProperty('DBG_PO_BODY_HEAD')}\n")

    message.setBody(out.toString())
    return message
}