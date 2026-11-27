/*
 * setLogic.groovy
 * The core business rule. Combines every data set gathered so far to
 * decide which vendors are FULL_BLOCK, PAY_BLOCK, or excluded entirely.
 */
def processData(def message) {
    // Converts a newline-separated property into a clean Set of Strings.
    // Handles \n and \r\n line endings and trims whitespace from every entry —
    // without this, hidden formatting differences between properties caused
    // set subtraction to silently fail to match identical-looking keys.
    def toSet = { String prop ->
        def val = message.getProperty(prop)?.toString()
        if (!val) return [] as Set
        val.split("\\r?\\n").collect { it?.trim() }.findAll { it } as Set
    }

    def allVendors = toSet("SET_ALL")
    def turn24     = toSet("SET_TURN24")
    def po24       = toSet("SET_PO24")
    def openItems  = toSet("SET_OPENITEMS")

    // ===== BEGIN CHANGE 2026-08-27 =====
    // SET_NEW_VENDORS holds bare vendor numbers (no company code), unlike
    // the other sets above which use "vendor|companyCode" keys.
    def newVendors = toSet("SET_NEW_VENDORS")

    // Effective pool = active vendors minus anyone still inside their grace period.
    def effectiveAll = allVendors.findAll { key ->
        def vendorNum = key.split("\\|")[0]
        !newVendors.contains(vendorNum)
    } as Set
    // ===== END CHANGE 2026-08-27 =====

    // FULL_BLOCK: no turnover, no PO activity, no open balance.
    def fullBlock = effectiveAll - turn24 - po24 - openItems

    // PAY_BLOCK: has an open balance, but no recent turnover and no recent PO —
    // a vendor already captured in fullBlock cannot also be in payBlock by definition.
    def payBlockRaw      = ((openItems - turn24 - po24) - fullBlock)
    def payBlockFiltered = new HashSet(payBlockRaw)
    // Guards against a stray key in openItems that doesn't correspond to an active vendor.
    payBlockFiltered.retainAll(effectiveAll)

    message.setProperty("SET_FULL_BLOCK",  fullBlock.join("\n"))
    message.setProperty("SET_PAY_BLOCK",   payBlockFiltered.join("\n"))
    message.setProperty("fullBlockCount",  fullBlock.size().toString())
    message.setProperty("payBlockCount",   payBlockFiltered.size().toString())
    message.setProperty("noVendorsFound",
        (fullBlock.size() == 0 && payBlockFiltered.size() == 0).toString())
    message.setBody("")
    return message
}