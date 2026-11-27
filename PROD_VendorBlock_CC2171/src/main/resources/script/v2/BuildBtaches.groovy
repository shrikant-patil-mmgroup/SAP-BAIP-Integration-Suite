def processData(def message) {
    message.setProperty("PO_SKIP", "0")
    message.setProperty("PO_PAGE_SIZE", "1000")
    message.setProperty("PO_HAS_MORE", "true")
    message.setProperty("PO_BATCH_INDEX", "0")
    message.setBody("")
    return message
}