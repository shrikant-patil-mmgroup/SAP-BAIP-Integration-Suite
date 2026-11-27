// This is Groovy Flowstep Version 2.x, running with Groovy runtime 4, Downgrade the script if older behaviour needed.

def processData(def message) {
    def fullCount = message.getProperty("fullBlockCount") ?: "0"
    def payCount  = message.getProperty("payBlockCount")  ?: "0"

    if (fullCount == "0" && payCount == "0") {
        message.setProperty("noVendorsFound", "true")
    } else {
        message.setProperty("noVendorsFound", "false")
    }
    return message
}