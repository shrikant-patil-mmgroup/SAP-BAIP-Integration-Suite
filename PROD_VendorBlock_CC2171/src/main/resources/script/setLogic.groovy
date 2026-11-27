def processData(def message) {

    def toSet = { String prop ->
        def val = message.getProperty(prop)?.trim()
        val ? val.split("\n").toList().findAll { it } as Set : [] as Set
    }

    def ALL       = toSet("SET_ALL")
    def TURN24    = toSet("SET_TURN24")
    def PO24      = toSet("SET_PO24")
    def OPENITEMS = toSet("SET_OPENITEMS")

    // FULL_BLOCK = ALL - TURN24 - PO24 - OPENITEMS
    // No turnover, no POs, no balance → full block
    def fullBlock = ALL - TURN24 - PO24 - OPENITEMS

    // PAY_BLOCK = OPENITEMS - TURN24 - PO24
    // Has balance but no turnover and no open POs → payment block only
    def payBlock = (OPENITEMS - TURN24 - PO24) - fullBlock

    message.setProperty("SET_FULL_BLOCK",  fullBlock.join("\n"))
    message.setProperty("SET_PAY_BLOCK",   payBlock.join("\n"))
    message.setProperty("fullBlockCount",  fullBlock.size().toString())
    message.setProperty("payBlockCount",   payBlock.size().toString())

    // Log summary
    def summary = "ALL:${ALL.size()} TURN24:${TURN24.size()} PO24:${PO24.size()} " +
                  "OPENITEMS:${OPENITEMS.size()} FULL_BLOCK:${fullBlock.size()} PAY_BLOCK:${payBlock.size()}"
    message.setProperty("setLogicSummary", summary)

    message.setBody("")
    return message
}