import com.sap.it.script.v2.api.Message
import groovy.xml.XmlSlurper

def Message processData(Message message) {
    // 1. Retrieve the body as a Reader (This satisfies the CPI streaming check)
    def reader = message.getBody(java.io.Reader)
    
    if (reader != null) {
        // 2. Parse the XML stream directly
        def v = new XmlSlurper().parse(reader)

        // 3. Standardize property names for the rest of the flow
        message.setProperty("patchSupplier",    v.supplier.text())
        message.setProperty("patchCompanyCode", v.companyCode.text())
        message.setProperty("patchBlockType",   v.blockType.text())
    }

    return message
}