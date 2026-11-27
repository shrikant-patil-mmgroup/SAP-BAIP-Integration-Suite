def processData(def message) {
    def batchData = message.getProperty("PO_BATCHES") ?: ""
    def index = (message.getProperty("PO_BATCH_INDEX") ?: "0").toInteger()

    def batches = batchData ? batchData.split(";;;") : []
    if (index >= batches.size()) {
        message.setProperty("PO_LOOP_DONE", "true")
        message.setBody("")
        return message
    }

    def currentBatch = batches[index].split(",").findAll { it.trim() }

    // Build OR filter, padding each vendor to 10 digits
    def orClause = currentBatch.collect { v ->
        def padded = v.padLeft(10, '0')
        "Supplier eq '${padded}'"
    }.join(" or ")

    def cutoffV4 = message.getProperty("cutoffDateV4")
    def query = "\$select=Supplier,PurchaseOrder,PurchaseOrderType,CreationDate,CompanyCode" +
                "&\$filter=CompanyCode eq '2171' and CreationDate ge ${cutoffV4} and (${orClause})"

    message.setProperty("poBatchQuery", query)
    message.setBody("")
    return message
}