import com.sap.it.script.v2.api.Message

def Message processData(Message message) {
    // Safely get DataStore bytes to String
    def getStr = { p -> p instanceof byte[] ? new String((byte[])p, "UTF-8") : (p ?: "").toString() }
    String fullRaw = getStr(message.getProperty("CSV_FULL_BLOCK_RAW"))
    String payRaw  = getStr(message.getProperty("CSV_PAY_BLOCK_RAW"))
    
    def vendors = []
    def parse = { raw, type ->
        def lines = raw.split(/\r?\n/).toList().findAll { it.trim() }
        lines.drop(1).each { 
            def p = it.split(";", -1)*.trim()
            if (p.size() >= 2 && p[0]) vendors << [s: p[0], c: p[1], t: type]
        }
    }
    parse(fullRaw, "FULL_BLOCK")
    parse(payRaw, "PAY_BLOCK")

    //--------------- Begin of Test Limits--------------------------------------------------
    //int limit = (message.getProperty("testLimit") ?: 2) as int
    //def selected = vendors.findAll{it.t=="FULL_BLOCK"}.take(limit) + vendors.findAll{it.t=="PAY_BLOCK"}.take(limit)
    //message.setProperty("TOTAL_SEL", selected.size().toString())
    //--------------- End of Test Limits--------------------------------------------------
    
    
    // Test Mode Handling
boolean testMode = (message.getProperty("testMode") ?: "false").toBoolean()
def selected
if (testMode) {
    int limit = (message.getProperty("testLimit") ?: 2) as int
        selected = vendors.findAll { it.t == "FULL_BLOCK" }.take(limit) + vendors.findAll { it.t == "PAY_BLOCK" }.take(limit)
} else {  
    selected = vendors
}
// Statistics
message.setProperty("TOTAL_FOUND", vendors.size().toString())
message.setProperty("TOTAL_SEL", selected.size().toString())

    
    // Output clean XML for the Iterating Splitter
    def xml = new StringBuilder("<vendors>")
    selected.each { v ->
        xml.append("<vendor><supplier>${v.s}</supplier><companyCode>${v.c}</companyCode><blockType>${v.t}</blockType></vendor>")
    }
    xml.append("</vendors>")
    
    message.setBody(xml.toString())
    return message
}