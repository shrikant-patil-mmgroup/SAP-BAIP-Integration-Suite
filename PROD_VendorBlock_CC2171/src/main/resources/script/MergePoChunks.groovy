def processData(def message) {
    def total = (message.getProperty("PO_BATCH_INDEX") ?: "0").toInteger()

    def po24 = [] as Set
    (0..<total).each { i ->
        def chunk = message.getProperty("PO_CHUNK_${i}")?.toString()
        if (chunk) {
            chunk.split("\\r?\\n").each { line ->
                def v = line?.trim()
                if (v) po24 << v
            }
        }
    }

    message.setProperty("SET_PO24", po24.join("\n"))
    message.setProperty("PO_MERGED_FROM_CHUNKS", total.toString())
    message.setBody("")
    return message
}