// This is Groovy Flowstep Version 2.x, running with Groovy runtime 4, Downgrade the script if older behaviour needed.

import groovy.json.JsonSlurper

def processData(def message) {
    def reader  = message.getBody(java.io.Reader)
    def bodyStr = reader?.text?.trim()
    if (!bodyStr) throw new Exception("Token not found or expired")

    def json    = new JsonSlurper().parseText(bodyStr)
    def token   = json?.token?.toString()
    def status  = json?.status?.toString()
    def runDate = json?.runDate?.toString()

    if (status != "PENDING") throw new Exception("Token already used or invalid. Status: " + status)

    message.setProperty("runDate",       runDate)
    message.setProperty("fileFullBlock", "FULL_BLOCK_" + runDate + ".csv")
    message.setProperty("filePayBlock",  "PAY_BLOCK_"  + runDate + ".csv")
    message.setBody("")
    return message
}