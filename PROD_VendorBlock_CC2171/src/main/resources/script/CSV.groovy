def processData(def message) {

    def fileSuffix = message.getProperty("fileSuffix")

    def toSet = { String prop ->
        def val = message.getProperty(prop)?.trim()
        val ? val.split("\n").toList().findAll { it } as Set : [] as Set
    }

    def fullBlock = toSet("SET_FULL_BLOCK")
    def payBlock  = toSet("SET_PAY_BLOCK")

    // FULL_BLOCK CSV
    def fullCsv = new StringBuilder()
    fullCsv.append("Supplier,CompanyCode,BlockType,DeletionIndicator,PaymentBlockingReason\n")
    fullBlock.sort().each { key ->
        def parts = key.split("\\|")
        fullCsv.append("${parts[0]},${parts.size() > 1 ? parts[1] : ''},FULL_BLOCK,true,R\n")
    }

    // PAY_BLOCK CSV
    def payCsv = new StringBuilder()
    payCsv.append("Supplier,CompanyCode,BlockType,DeletionIndicator,PaymentBlockingReason\n")
    payBlock.sort().each { key ->
        def parts = key.split("\\|")
        payCsv.append("${parts[0]},${parts.size() > 1 ? parts[1] : ''},PAY_BLOCK,false,R\n")
    }

    message.setProperty("CSV_FULL_BLOCK",  fullCsv.toString())
    message.setProperty("CSV_PAY_BLOCK",   payCsv.toString())
    message.setProperty("FILE_FULL_BLOCK", "FULL_BLOCK_${fileSuffix}.csv")
    message.setProperty("FILE_PAY_BLOCK",  "PAY_BLOCK_${fileSuffix}.csv")

    message.setBody("")
    return message
}