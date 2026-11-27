import java.util.UUID
import groovy.json.JsonOutput

def processData(def message) {
    // Generate unique token
    def token     = UUID.randomUUID().toString().replace("-", "")
    def runDate   = message.getProperty("runDate") ?: ""
    def fullFile  = message.getProperty("FILE_FULL_BLOCK") ?: ""
    def payFile   = message.getProperty("FILE_PAY_BLOCK")  ?: ""
    def fullCount = message.getProperty("fullBlockCount")  ?: "0"
    def payCount  = message.getProperty("payBlockCount")   ?: "0"

    // Store token metadata in Data Store
    def tokenData = JsonOutput.toJson([
        token:     token,
        runDate:   runDate,
        fullFile:  fullFile,
        payFile:   payFile,
        status:    "PENDING",
        createdAt: new Date().toString()
    ])

    message.setProperty("approvalToken",  token)
    message.setProperty("tokenData",      tokenData)
    message.setProperty("fullBlockCount", fullCount)
    message.setProperty("payBlockCount",  payCount)
    message.setBody(tokenData)
    return message
}