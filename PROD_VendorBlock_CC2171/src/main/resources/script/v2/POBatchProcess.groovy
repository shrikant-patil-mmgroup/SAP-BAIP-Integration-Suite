def processData(def message) {
    def skip = message.getProperty("PO_SKIP") ?: "0"
    def top  = message.getProperty("PO_PAGE_SIZE") ?: "1000"
    def cutoffV4 = message.getProperty("cutoffDateV4")

    def query = "\$select=Supplier,CompanyCode,CreationDate" +
                "&\$filter=CompanyCode eq '2171' and CreationDate ge ${cutoffV4}" +
                "&\$orderby=PurchaseOrder" +
                "&\$top=${top}&\$skip=${skip}"

    message.setProperty("poBatchQuery", query)
    message.setBody("")
    return message
}