import com.sap.it.script.v2.api.Message
import groovy.xml.XmlSlurper

def Message processData(Message message) {
    def reader = message.getBody(java.io.Reader)
    if (!reader) throw new Exception("Empty split chunk")
    
    // 1. Read the XML chunk from the Splitter
    def v = new XmlSlurper().parse(reader)
    String s = v.supplier.text()
    String c = v.companyCode.text()
    String bt = v.blockType.text()

    // 2. Set Properties for the OData URL
    message.setProperty("patchSupplier", s)
    message.setProperty("patchCompanyCode", c)
    message.setProperty("patchBlockType", bt)

    boolean isFull = (bt == "FULL_BLOCK")

    // 3. Build the XML Payload for the OData Adapter
    String payload = 
        "<A_SupplierCompany>" +
            "<A_SupplierCompanyType>" +
                "<Supplier>${esc(s)}</Supplier>" +
                "<CompanyCode>${esc(c)}</CompanyCode>" +
                (isFull ? "<SupplierIsBlockedForPosting>true</SupplierIsBlockedForPosting>" : "") +
                (isFull ? "<DeletionIndicator>true</DeletionIndicator>" : "") +
                "<PaymentBlockingReason>A</PaymentBlockingReason>" +
            "</A_SupplierCompanyType>" +
        "</A_SupplierCompany>"

    message.setBody(payload)
    message.setHeader("Content-Type", "application/xml")
    
    return message
}

// Helper to safely escape XML characters
static String esc(String str) {
    if (str == null) return ""
    return str.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
}