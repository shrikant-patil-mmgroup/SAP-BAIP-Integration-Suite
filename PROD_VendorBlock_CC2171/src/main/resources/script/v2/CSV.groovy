/*
 * generateCSVs.groovy
 * Builds the three output CSVs (combined, FULL_BLOCK-only, PAY_BLOCK-only)
 * from the final vendor sets and their metadata.
 */
def processData(def message) {
    def fileSuffix          = message.getProperty("fileSuffix") ?: ""
    def fileSuffixDataStore = message.getProperty("fileSuffixDataStore") ?: ""

    def toSet = { String prop ->
        def val = message.getProperty(prop)?.toString()
        if (!val) return [] as Set
        val.split("\\r?\\n").collect { it?.trim() }.findAll { it } as Set
    }

    def fullBlock = toSet("SET_FULL_BLOCK")
    def payBlock  = toSet("SET_PAY_BLOCK")

    // Existing name/accGroup lookup — unchanged, untouched field order.
    def metaMap = [:]
    (message.getProperty("VENDOR_META_RAW") ?: "").split("\\r?\\n").findAll { it.trim() }.each { line ->
        def p = line.split("\\|", -1)
        if (p.size() >= 4) metaMap["${p[0]}|${p[1]}".toString()] = [name: p[2], accGroup: p[3]]
    }

    // Separate, independent lookup for the vendor's creation date — kept
    // apart from VENDOR_META_RAW deliberately, so the existing name/accGroup
    // parsing above is never at risk of breaking due to field-order changes.
    def createdMap = [:]
    (message.getProperty("CREATED_META_RAW") ?: "").split("\\r?\\n").findAll { it.trim() }.each { line ->
        def p = line.split("\\|", -1)
        if (p.size() >= 3) createdMap["${p[0]}|${p[1]}".toString()] = p[2]
    }

    // ===== BEGIN CHANGE 2026-10-08 =====
    //Creation Date column added
    // PurchasingIsBlockedForSupplier column added after PaymentBlockingReason.
    // TRUE only for FULL_BLOCK vendors — PO creation is blocked only when the
    // vendor is fully inactive. PAY_BLOCK vendors keep FALSE: they still have
    // an open balance and may legitimately receive new POs while only their
    // payment is withheld.
    def header =
        'Supplier;CompanyCode;SupplierName;SupplierCreationDate;SupplierAccountGroup;BlockType;DeletionIndicator;SupplierIsBlockedForPosting;PaymentBlockingReason;PurchasingIsBlockedForSupplier\n'
    // ===== END CHANGE 2026-10-08 =====

    def buildRow = { key, blockType, delInd, blockedForPosting ->
        def p = key.split("\\|")
        def meta = metaMap[key] ?: [name: "", accGroup: ""]
        def safeName = meta.name?.replace(";", " ") ?: ""
        def created = createdMap[key] ?: ""
        // ===== BEGIN CHANGE 2026-10-08 =====
        def purgBlock = (blockType == "FULL_BLOCK") ? "true" : "false"
        "${p[0]};${p[1]};${safeName};${created};${meta.accGroup};${blockType};${delInd};${blockedForPosting};A;${purgBlock}\n"
        // ===== END CHANGE 2026-10-08 =====
    }

    def combined = new StringBuilder(header)
    fullBlock.sort().each { combined.append(buildRow(it, "FULL_BLOCK", "true", "true")) }
    payBlock.sort().each  { combined.append(buildRow(it, "PAY_BLOCK", "false", "false")) }

    def fullCsv = new StringBuilder(header)
    fullBlock.sort().each { fullCsv.append(buildRow(it, "FULL_BLOCK", "true", "true")) }

    def payCsv = new StringBuilder(header)
    payBlock.sort().each  { payCsv.append(buildRow(it, "PAY_BLOCK", "false", "false")) }

    message.setProperty("CSV_COMBINED",   combined.toString())
    message.setProperty("CSV_FULL_BLOCK", fullCsv.toString())
    message.setProperty("CSV_PAY_BLOCK",  payCsv.toString())
    message.setProperty("FILE_COMBINED",  "VendorBlock_${fileSuffix}.csv")
    message.setProperty("FILE_FULL_BLOCK", "FULL_BLOCK_${fileSuffixDataStore}.csv")
    message.setProperty("FILE_PAY_BLOCK", "PAY_BLOCK_${fileSuffixDataStore}.csv")
    message.setProperty("fullBlockCount", fullBlock.size().toString())
    message.setProperty("payBlockCount",  payBlock.size().toString())
    message.setBody("")
    return message
}