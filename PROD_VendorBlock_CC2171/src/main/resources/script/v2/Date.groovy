import groovy.json.JsonSlurper
import java.time.LocalDate
import java.time.format.DateTimeFormatter

def processData(def message) {

    // ── Date Window ──────────────────────────────────────────────
    def today      = LocalDate.now()
    def cutoff     = today.minusMonths(24)
    def fmt        = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    def cutoffV2   = "datetime'${cutoff.format(fmt)}T00:00:00'"
    def cutoffV4   = cutoff.format(fmt)
    def fileSuffix = today.format(fmt)

    message.setProperty("cutoffDateV2", cutoffV2)
    message.setProperty("cutoffDateV4", cutoffV4)
    message.setProperty("fileSuffix",   fileSuffix)
    message.setProperty("runDate",      today.format(fmt))

    // ── Company Codes from Request Body (optional) ───────────────
    def companyCodes = []

    try {
        def reader = message.getBody(java.io.Reader)
        if (reader != null) {
            def json = new JsonSlurper().parse(reader)
            companyCodes = json?.companyCodes ?: []
        }
    } catch (Exception e) {
        companyCodes = []
    }

    message.setProperty("companyCodesInput", companyCodes.join("|"))
    message.setBody("")

    return message
}