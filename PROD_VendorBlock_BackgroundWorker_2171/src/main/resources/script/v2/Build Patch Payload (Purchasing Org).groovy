// This is Groovy Flowstep Version 2.x, running with Groovy runtime 4, Downgrade the script if older behaviour needed.

package script.v2

// This is Groovy Flowstep Version 2.x, running with Groovy runtime 4, Downgrade the script if older behaviour needed.

/*
 * buildPOBlockPayload.groovy
 * -------------------------------------------------------------------------
 * WHAT:
 *   Builds the MERGE payload for A_SupplierPurchasingOrg, setting
 *   PurchasingIsBlockedForSupplier = true for a vendor at the Purchasing
 *   Organization level (table LFM1-SPERM).
 *
 * WHY:
 *   The existing step before this one (Build Patch Payload - Copy) only
 *   blocks the vendor at company-code level (LFB1-SPERR / posting block).
 *   That stops payments, but a buyer can still raise a brand-new Purchase
 *   Order against a FULL_BLOCK vendor, because PO creation is controlled
 *   by LFM1-SPERM, a completely separate table at the purchasing-org
 *   level. Policy GOG 9a requires a fully inactive vendor (FULL_BLOCK) to
 *   be stopped from new PO activity too — PAY_BLOCK vendors still have an
 *   open balance and must be allowed to keep receiving POs, so they must
 *   never reach this script. The router placed before this step already
 *   guarantees that; the check below is a second, defensive guarantee.
 *
 * MAPPING (confirmed via table T024E, not assumed):
 *   PurchasingOrganization = CompanyCode. T024E was checked directly and
 *   company code 2171 maps 1:1 to purchasing org 2171, and the same 1:1
 *   pattern holds for every other company code in the landscape
 *   (0001->0001, 2590->2590, 2640->2640). If that ever stops being 1:1 for
 *   a new company code, this is the one line in the whole implementation
 *   that would need to change.
 *
 * INPUT properties (already set earlier in this same Local Integration
 * Process by vendorChunkToProps.groovy):
 *   patchSupplier, patchCompanyCode, patchBlockType
 *
 * OUTPUT:
 *   - patchPurchasingOrg : used by the new Request-Reply step's Resource Path
 *   - patchStage         : "PURCHASING_ORG_BLOCK" — read by the capture
 *                           success/failed scripts so the audit report can
 *                           tell this PATCH apart from the company-code one
 *   - message body       : the MERGE payload XML
 * -------------------------------------------------------------------------
 */
import com.sap.it.script.v2.api.Message

def Message processData(Message message) {

    // ===== BEGIN CHANGE 2026-10-08 =====
    String s  = (message.getProperty("patchSupplier") ?: "").toString()
    String cc = (message.getProperty("patchCompanyCode") ?: "").toString()
    String bt = (message.getProperty("patchBlockType") ?: "").toString()

    // Defensive guard — the router already filters out PAY_BLOCK, but if
    // the router condition is ever edited incorrectly, fail loudly here
    // rather than silently blocking PO creation for a vendor that is
    // still allowed to receive new POs.
    if (bt != "FULL_BLOCK") {
        throw new Exception("buildPOBlockPayload called for non-FULL_BLOCK vendor (Supplier=${s}, BlockType=${bt}). Router misconfiguration suspected.")
    }

    String purgOrg = cc  // PurchasingOrganization = CompanyCode (T024E confirmed)
    message.setProperty("patchPurchasingOrg", purgOrg)
    message.setProperty("patchStage", "PURCHASING_ORG_BLOCK")

    // Same "simplified XML" convention as buildPtachPayload.groovy: the
    // adapter's own Fields box stays empty, and this body is what the
    // OData V2 adapter turns into the real MERGE request.
    String payload =
        "<A_SupplierPurchasingOrg>" +
            "<A_SupplierPurchasingOrgType>" +
                "<Supplier>${esc(s)}</Supplier>" +
                "<PurchasingOrganization>${esc(purgOrg)}</PurchasingOrganization>" +
                "<PurchasingIsBlockedForSupplier>true</PurchasingIsBlockedForSupplier>" +
            "</A_SupplierPurchasingOrgType>" +
        "</A_SupplierPurchasingOrg>"

    message.setBody(payload)
    message.setHeader("Content-Type", "application/xml")
    // ===== END CHANGE 2026-10-08 =====

    return message
}

// Copied verbatim from buildPtachPayload.groovy so both scripts escape
// XML identically.
static String esc(String str) {
    if (str == null) return ""
    return str.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
}