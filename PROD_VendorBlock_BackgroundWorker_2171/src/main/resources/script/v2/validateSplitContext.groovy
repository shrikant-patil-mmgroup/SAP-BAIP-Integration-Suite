import com.sap.it.script.v2.api.Message

def Message processData(Message message) {
    String s  = (message.getProperty("patchSupplier") ?: "").toString()
    String cc = (message.getProperty("patchCompanyCode") ?: "").toString()

    if (!s || !cc) {
        throw new Exception("Split context invalid. Missing Supplier or CompanyCode.")
    }
    return message
}