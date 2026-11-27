import java.util.UUID
import groovy.json.JsonOutput

def processData(def message) {
    def token     = UUID.randomUUID().toString().replace("-", "")
    def runDate   = message.getProperty("runDate")        ?: ""
    def fullFile  = message.getProperty("FILE_FULL_BLOCK") ?: ""
    def payFile   = message.getProperty("FILE_PAY_BLOCK")  ?: ""

    def tokenData = JsonOutput.toJson([
        token:    token,
        runDate:  runDate,
        fullFile: fullFile,
        payFile:  payFile,
        status:   "PENDING"
    ])

    message.setProperty("approvalToken", token)
    message.setHeader("approvalTokenHeader", token)
    message.setBody(tokenData)
    return message
}