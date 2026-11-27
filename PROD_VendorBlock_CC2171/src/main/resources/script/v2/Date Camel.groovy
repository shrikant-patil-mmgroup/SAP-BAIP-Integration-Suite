/*
 * Date.groovy
 * Runs first in the flow. Establishes all date-related properties used
 * downstream: the 24-month activity cutoff, the new-vendor grace-period
 * cutoff, the timestamp used to name output files, and the date-only
 * stamp used for the Data Store entry names.
 */
import java.time.ZonedDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
def processData(def message) {
    // All dates are calculated in Vienna local time so the "today" used for
    // cutoffs matches the business's actual working day/timezone, not UTC.
    def zone   = ZoneId.of("Europe/Vienna")
    def nowVie = ZonedDateTime.now(zone)
    def today  = nowVie.toLocalDate()
    // 24-month lookback used by the FI turnover/open-items and PO checks.
    def cutoff = today.minusMonths(24)
    def fmt    = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    // OData V2 date literal format required by A_OperationalAcctgDocItemCube filters.
    message.setProperty("cutoffDateV2", "datetime'${cutoff.format(fmt)}T00:00:00'")
    // OData V4 plain date format required by the PurchaseOrder API filters.
    message.setProperty("cutoffDateV4", cutoff.format(fmt))
    // ===== BEGIN CHANGE 2026-08-27 =====
    // New-vendor grace period: a vendor created within this window is never
    // blocked, even if it shows no activity yet — it simply hasn't had time
    // to transact. Independent of the 24-month activity cutoff above.
    def newVendorCutoff = today.minusMonths(6)
    message.setProperty("newVendorCutoffDate", newVendorCutoff.format(fmt))
    // ===== END CHANGE 2026-08-27 =====
    // Date+time stamp (Vienna time) used to make each run's output file names unique.
    def dtFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")
    message.setProperty("fileSuffix", nowVie.format(dtFmt))
    // ===== BEGIN CHANGE 2026-08-27 =====
    // Date only — e.g. 2026-07-31. Used for the FULL_BLOCK/PAY_BLOCK
    // Data Store entry names (read by generateCSVs.groovy).
    message.setProperty("fileSuffixDataStore", today.format(fmt))
    // ===== END CHANGE 2026-08-27 =====
    message.setProperty("runDate", today.format(fmt))
    message.setProperty("companyCodesInput", "2171")
    message.setBody("")
    return message
}