def processData(def message) {
    def toSet = { String prop ->
        def val = message.getProperty(prop)?.toString()
        if (!val) return [] as Set
        val.split("\\r?\\n").collect { it?.trim() }.findAll { it } as Set
    }

    // Extract unique vendor numbers from SET_ALL (format: vendor|coCode)
    def allVendors = toSet("SET_ALL").collect { it.split("\\|")[0] }.unique()

    // Split into batches of 100
    def batchSize = 100
    def batches = allVendors.collate(batchSize)

    // Store batches as a single property, separated by ";;;" between batches, "," within
    def batchData = batches.collect { it.join(",") }.join(";;;")

    message.setProperty("PO_BATCHES", batchData)
    message.setProperty("PO_BATCH_TOTAL", batches.size().toString())
    message.setProperty("PO_BATCH_INDEX", "0")
    message.setProperty("SET_PO24", "")  // initialize empty

    message.setBody("")
    return message
}