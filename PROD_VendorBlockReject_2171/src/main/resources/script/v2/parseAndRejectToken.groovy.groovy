// This is Groovy Flowstep Version 2.x, running with Groovy runtime 4, Downgrade the script if older behaviour needed.

import groovy.json.JsonSlurper
import groovy.json.JsonOutput

def processData(def message) {
    def reader  = message.getBody(java.io.Reader)
    def bodyStr = reader?.text?.trim()

    // Handle byte array from Data Store
    if (!bodyStr) {
        def raw = message.getBody()
        if (raw instanceof byte[]) {
            bodyStr = new String(raw, "UTF-8").trim()
        }
    }

    if (!bodyStr) throw new Exception("Token not found or already expired")

    def json   = new JsonSlurper().parseText(bodyStr)
    def status = json?.status?.toString()

    // Validate token status
    if (status == "REJECTED") {
        throw new Exception("This rejection link has already been used.")
    }
    if (status == "APPROVED") {
        throw new Exception("Vendor blocking has already been approved and applied. Rejection is no longer possible.")
    }
    if (status != "PENDING") {
        throw new Exception("Token is invalid or expired. Status: " + status)
    }

    def runDate   = json?.runDate?.toString()   ?: "unknown"
    def token     = json?.token?.toString()     ?: ""
    def fullCount = json?.fullCount?.toString() ?: "0"
    def payCount  = json?.payCount?.toString()  ?: "0"

    message.setProperty("runDate",   runDate)
    message.setProperty("fullCount", fullCount)
    message.setProperty("payCount",  payCount)

    // Build updated token JSON with REJECTED status
    def updatedToken = [
        token:      token,
        status:     "REJECTED",
        runDate:    runDate,
        fullCount:  fullCount,
        payCount:   payCount,
        rejectedAt: new Date().format("yyyy-MM-dd HH:mm:ss") + " UTC"
    ]

    message.setBody(JsonOutput.toJson(updatedToken))
    return message
}