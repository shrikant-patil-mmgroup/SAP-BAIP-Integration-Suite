import groovy.xml.XmlSlurper
import groovy.json.JsonOutput

def processData(def message) {
    def bodyStr    = message.getBody(java.io.Reader).text
    def xml        = new XmlSlurper().parseText(bodyStr)

    def supplier    = xml.supplier.text()
    def companyCode = xml.companyCode.text()
    def blockType   = xml.blockType.text()

    message.setProperty("patchSupplier",    supplier)
    message.setProperty("patchCompanyCode", companyCode)
    message.setProperty("patchBlockType",   blockType)

    def payload = [PaymentBlockingReason: "R"]
    if (blockType == "FULL_BLOCK") {
        payload["DeletionIndicator"] = true
    }

    message.setBody(JsonOutput.toJson(payload))
    message.setHeader("Content-Type",  "application/json")
    message.setHeader("X-CSRF-Token",  message.getProperty("csrfToken") ?: "")
    return message
}