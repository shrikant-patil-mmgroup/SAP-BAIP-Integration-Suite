import com.sap.it.script.v2.api.Message
import groovy.xml.XmlSlurper

def Message processData(Message message) {

    String body = message.getBody(java.io.Reader)?.text ?: ""
    body = body.trim()

    def root = new XmlSlurper(false,false).parseText("<root>${body}</root>")
    def v = root.vendor[0]

    message.setProperty("pSupplier", v.Supplier.text())
    message.setProperty("pCompanyCode", v.CompanyCode.text())
    message.setProperty("pSupplierName", v.SupplierName.text())
    message.setProperty("pSupplierAccountGroup", v.SupplierAccountGroup.text())
    message.setProperty("pBlockType", v.BlockType.text())
    message.setProperty("pDeletionIndicator", v.DeletionIndicator.text())
    message.setProperty("pPaymentBlockingReason", v.PaymentBlockingReason.text())

    return message
}