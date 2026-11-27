import com.sap.gateway.ip.core.customdev.util.Message
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import groovy.json.JsonSlurperClassic  // Use Classic in Groovy 2.0 (not JsonSlurper)

def Message processData(Message message) {

    // ── Date Window ──────────────────────────────────────────────
    def today       = LocalDate.now()
    def cutoff      = today.minusMonths(24)
    def fmt         = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    def cutoffV2    = "datetime'${cutoff.format(fmt)}T00:00:00'"  // OData V2
    def cutoffV4    = cutoff.format(fmt)                           // OData V4
    def fileSuffix  = today.format(fmt)

    message.setProperty("cutoffDateV2", cutoffV2)
    message.setProperty("cutoffDateV4", cutoffV4)
    message.setProperty("fileSuffix",   fileSuffix)
    message.setProperty("runDate",      today.format(fmt))

    // ── Company Codes from Request Body (optional) ───────────────
    // Safe body read — Timer sends no body, HTTPS may send JSON
    def companyCodes = []

    try {
        // Read as InputStream first — avoids null on getBody(String)
        def stream = message.getBody(java.io.InputStream)
        if (stream != null) {
            def bodyStr = stream.getText("UTF-8")?.trim()
            if (bodyStr && bodyStr.startsWith("{")) {
                def json = new JsonSlurperClassic().parseText(bodyStr)
                companyCodes = json?.companyCodes ?: []
            }
        }
    } catch (Exception e) {
        // Body was empty or not JSON — not an error, just no filter
        companyCodes = []
    }

    message.setProperty("companyCodesInput", companyCodes.join("|"))

    // ── Clear body — next step is HTTP GET, body should be empty ─
    message.setBody("")

    return message
}
```

---

## How to Upgrade the Script Step to Groovy 2.0

In the Integration Suite designer:
```
1. Click the Script step (Date.groovy)
2. In the properties panel → Script Version
3. Change from "1.0" to "2.0"
4. Replace script content with the fixed version above
5. Click Apply → Save → Deploy