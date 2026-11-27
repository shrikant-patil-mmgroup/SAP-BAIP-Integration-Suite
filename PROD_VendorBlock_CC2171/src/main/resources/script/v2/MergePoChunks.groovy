def processData(def message) {
    def total = (message.getProperty("PO_BATCH_INDEX") ?: "0").toInteger()

    def po24 = [] as Set
    (0..<total).each { i ->
        def chunk = message.getProperty("PO_CHUNK_${i}".toString())?.toString()
        if (chunk) {
            chunk.split("\\r?\\n").each { line ->
                def v = line?.trim()
                if (v) po24 << v.toString()
            }
        }
    }

    message.setProperty("SET_PO24", po24.join("\n"))
    message.setBody("")
    return message
}