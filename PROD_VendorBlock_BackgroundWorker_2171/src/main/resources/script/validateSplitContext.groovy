import com.sap.it.script.v2.api.Message

def Message processData(Message message) {
    String seq = (message.getProperty("pSeq") ?: "").toString()
    String s   = (message.getProperty("patchSupplier") ?: "").toString()
    String cc  = (message.getProperty("patchCompanyCode") ?: "").toString()

    if (!seq || !s || !cc) {
        throw new Exception("Split context invalid. Seq=" + seq + " Supplier=" + s + " CompanyCode=" + cc)
    }
    return message
}