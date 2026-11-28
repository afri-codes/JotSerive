#!/usr/bin/env python3
"""Generates the Civil E-Filing & Master Data API reference (HTML).

Field rules and samples are maintained by hand below; update them when the
request DTOs in civilCaseEfiling/dto or the master-data controllers change.

Usage (from the repo root):
    python3 docs/api/generate_api_docs.py
writes docs/api/civil-efiling-master-data-api.html and then prints it to
docs/api/civil-efiling-master-data-api.pdf with headless Chrome/Chromium
(set CHROME_PATH to point at a specific browser). If no browser is found the
HTML is still written and a warning is printed. Pass a second path to also
write the bare page body (no <html>/<head> wrapper) used for the Artifact page.
"""
import html, json, os, shutil, subprocess, sys, tempfile

R, O, C = "req", "opt", "cond"   # required / optional / conditional

def f(path, typ, need, note=""):
    return (path, typ, need, note)

def prefixed(prefix, fields):
    return [(prefix + p, t, n, note) for (p, t, n, note) in fields]

# ---------------------------------------------------------------- shared objects
ADMISSION = [
    f("admission", "object", R, "Case header. If omitted, filing fails with a server error."),
    f("admission.urgency", "boolean", R, "<code>true</code> marks the matter as urgent."),
    f("admission.urgentReason", "string", C, "Expected when <code>urgency</code> is <code>true</code>."),
    f("admission.caseSubtypeUuid", "uuid", R, "From <a href=\"#md-case-subtypes\">GET /case-subtypes</a>. Rejected if unknown."),
    f("admission.courtSubmissionUuid", "uuid", R, "From <a href=\"#md-court-submission\">GET /court-submission</a>. Rejected if unknown."),
    f("admission.courtUuid", "uuid", R, "From <a href=\"#md-courts\">GET /courts</a>. Rejected if unknown."),
    f("admission.hasCourtFee", "boolean", R, "Whether a court fee applies."),
    f("admission.summary", "string", O, ""),
    f("admission.prayers", "string", O, "Reliefs sought."),
    f("admission.facts", "string", O, ""),
    f("admission.factsVerification", "string", O, ""),
    f("admission.currency", "string", O, "e.g. <code>TZS</code>."),
    f("admission.value", "number", O, "Claim value."),
    f("admission.nature", "array", O, "Case natures."),
    f("admission.nature[].natureUuid", "uuid", R, "Required per item. From <a href=\"#md-case-natures\">GET /case-natures</a>."),
    f("admission.referenceNo", "string", O, "Leave empty. The server assigns the reference number."),
]

def admission(api_key_required):
    rows = list(ADMISSION)
    if api_key_required:
        rows.insert(1, f("admission.apiKey", "string", R,
                         "Institution API key. Must be active and approved, otherwise the plaint is rejected."))
    else:
        rows.append(f("admission.apiKey", "string", O, "Not checked on this endpoint."))
    return rows

COMPLAINANT = [
    f("[].appearedAs", "enum", R, "<code>applicant</code> | <code>respondent</code> | <code>appellant</code> | <code>defendant</code>"),
    f("[].address", "string", R, ""),
    f("[].postcode", "string", R, ""),
    f("[].institutionName", "string", O, ""),
    f("[].institutionUuid", "uuid", O, "From <a href=\"#md-institution\">GET /institution</a>."),
    f("[].stakeholderUuid", "uuid", O, "From <a href=\"#md-stakeholders\">GET /stakeholders</a>."),
    f("[].mobile", "string", O, "Digits only, starting with <code>0</code> or a country code, e.g. <code>255712345678</code>."),
    f("[].telephone", "string", O, "Same format as <code>mobile</code>."),
    f("[].email", "string", O, "Valid e-mail address."),
]
RESPONDENT = [
    f("[].name", "string", R, ""),
    f("[].appearedAs", "enum", R, "<code>applicant</code> | <code>respondent</code> | <code>appellant</code> | <code>defendant</code>"),
    f("[].gender", "enum", R, "<code>Male</code> | <code>Female</code> (case-sensitive)"),
    f("[].age", "integer", R, ""),
    f("[].countryName", "string", R, ""),
    f("[].address", "string", R, ""),
    f("[].postcode", "string", R, ""),
    f("[].nin", "string", O, "National ID (NIDA) number."),
    f("[].mobile", "string", O, "Digits only, starting with <code>0</code> or a country code."),
    f("[].telephone", "string", O, "Same format as <code>mobile</code>."),
    f("[].email", "string", O, "Valid e-mail address."),
    f("[].stakeholderUuid", "uuid", O, "From <a href=\"#md-stakeholders\">GET /stakeholders</a>."),
    f("[].institutionUuid", "uuid", O, "From <a href=\"#md-institution\">GET /institution</a>."),
]
EXEMPTION = [
    f("caseExemption", "object", O, "Send only when claiming a court-fee exemption."),
    f("caseExemption.exemptionTypeUuid", "uuid", R, "Required when <code>caseExemption</code> is sent. From <a href=\"#md-court-exemptions\">GET /court-exemptions</a>."),
    f("caseExemption.byLawExemption", "string", O, "Law granting the exemption."),
    f("caseExemption.file", "string", O, "Supporting file reference."),
    f("caseExemption.path", "string", O, "Supporting file path."),
]
LEGAL = [
    f("[].rollNumber", "string", R, "Advocate roll number."),
    f("[].fullName", "string", R, ""),
    f("[].representing", "enum", R, "<code>defendant</code> | <code>petitioner</code> | <code>plaintiff</code> | <code>respondent</code>"),
    f("[].nidaNumber", "string", O, ""),
    f("[].qualification", "enum", O, "<code>solicitor</code> | <code>state_attorney</code> | <code>legal_representative</code>"),
]

def parties(strict):
    """strict = service enforces 'at least one party' and 'at least one advocate'."""
    if strict:
        cnote = ("Send the key, even as <code>[]</code>. At least one complainant <em>or</em> "
                 "respondent is required across the two lists.")
        lnote = "At least one legal practitioner is required."
        cneed, lneed = C, R
    else:
        cnote, lnote, cneed, lneed = "", "", O, O
    rows = [f("complainant", "array", cneed, cnote)]
    rows += prefixed("complainant", COMPLAINANT)
    rows += [f("respondent", "array", cneed, cnote)]
    rows += prefixed("respondent", RESPONDENT)
    rows += EXEMPTION
    rows += [f("legalPractitioner", "array", lneed, lnote)]
    rows += prefixed("legalPractitioner", LEGAL)
    return rows

def existing(used):
    note = ("Parties already on the referenced case." if used
            else "Accepted but currently <strong>not saved</strong> by this endpoint.")
    rows = []
    for key, lst in (("existingComplainants", "complainantUuids"), ("existingRespondents", "respondentUuids")):
        rows += [
            f(key, "object", O, note),
            f(f"{key}.{lst}", "array", R, f"Required when <code>{key}</code> is sent. Must have at least one item."),
            f(f"{key}.{lst}[].uuid", "uuid", R, "Party UUID."),
            f(f"{key}.{lst}[].isComplainant", "boolean", O, "Default <code>true</code>."),
            f(f"{key}.{lst}[].isRespondent", "boolean", O, "Default <code>false</code>."),
        ]
    return rows

CASE_REF = f("caseReference", "string", R, "Reference of an existing civil case. Rejected with <q>Case Reference not found</q> otherwise.")

# ---------------------------------------------------------------- sample bodies
S_ADMISSION = {
    "urgency": False,
    "urgentReason": None,
    "summary": "Recovery of TZS 45,000,000 being unpaid balance under a supply contract.",
    "prayers": "Judgment for TZS 45,000,000, interest at court rate and costs.",
    "facts": "The defendant took delivery of goods on 14 March 2026 and has not paid the balance.",
    "factsVerification": "Verified at Dar es Salaam this 20th day of November 2026.",
    "currency": "TZS",
    "value": 45000000.0,
    "caseSubtypeUuid": "3f1c2a9e-6b7d-4c1e-9a52-0d4e8b7f61a3",
    "courtSubmissionUuid": "a8e4d0c2-17b5-4f6a-8c3d-92e1f5b0a7c4",
    "courtUuid": "5b9e7f31-c2d4-4a8e-b610-7e3f9a2c58d1",
    "hasCourtFee": True,
    "nature": [{"natureUuid": "c7d2e9a4-81f3-4b56-a0e7-3d9c1b5f2e86"}],
}
S_COMPLAINANT = [{
    "institutionName": "Mwanza Hardware Supplies Ltd",
    "appearedAs": "applicant",
    "address": "Plot 12, Kenyatta Road, Mwanza",
    "postcode": "33101",
    "mobile": "255754210987",
    "email": "legal@mwanzahardware.co.tz",
    "institutionUuid": "e2a7c9f1-5d3b-4e80-9c16-8b4f0a2d73e5",
}]
S_RESPONDENT = [{
    "nin": "19850412-11101-00023-17",
    "name": "Juma Hassan Mrisho",
    "appearedAs": "defendant",
    "gender": "Male",
    "age": 41,
    "countryName": "Tanzania",
    "address": "Mikocheni B, Dar es Salaam",
    "postcode": "14112",
    "mobile": "255712345678",
}]
S_LEGAL = [{
    "nidaNumber": "19790822-14101-00041-29",
    "rollNumber": "8421",
    "fullName": "Neema Joseph Kweka",
    "qualification": "solicitor",
    "representing": "plaintiff",
}]
S_EXISTING = {
    "existingComplainants": {"complainantUuids": [
        {"uuid": "9d3f6b2a-4c8e-47a1-b05d-e1c7a9f2384b", "isComplainant": True, "isRespondent": False}]},
    "existingRespondents": {"respondentUuids": [
        {"uuid": "1a7e4c9d-2b5f-4e83-96c0-d8f3b1a6e257", "isComplainant": False, "isRespondent": True}]},
}

def body(head, adm=None, with_existing=False):
    b = dict(head)
    b["admission"] = adm or {k: v for k, v in S_ADMISSION.items() if v is not None}
    b["complainant"] = S_COMPLAINANT
    b["respondent"] = S_RESPONDENT
    b["legalPractitioner"] = S_LEGAL
    if with_existing:
        b.update(S_EXISTING)
    return b

def ok(msg, key="CaseCode"):
    return {"data": {key: "6e0b8f42-9a1d-4c37-b2e5-f81d3a7c90b6"}, "status": 200, "message": msg, "page": 0, "size": 0}

def fail(code, msg):
    return {"status": "FAILED", "trxnId": None, "statusCode": code, "message": msg, "data": None}

# ---------------------------------------------------------------- civil endpoints
plaint_adm = {"apiKey": "JOT-INST-7F3A9C21E4B8", **{k: v for k, v in S_ADMISSION.items() if v is not None}}

CIVIL = [
    dict(id="civil-plaint", method="POST", path="/api/civil-case/plaint", title="File a civil plaint",
         intro="Opens a new civil suit. This is the only filing endpoint that checks the institution API key.",
         fields=admission(True) + parties(False),
         req=body({}, plaint_adm),
         res=ok("Case filed successfully. Please upload documents.", "caseCode"),
         errors=[("500", fail(5000, "The institution Api Key given is inactive or there is no Api Key"))],
         notes=["The success key is <code>caseCode</code> (lower-case <em>c</em>). Every other filing endpoint returns <code>CaseCode</code>."]),
    dict(id="civil-application", method="POST", path="/api/civil-case/application", title="File an application in a civil case",
         intro="Files an application attached to an existing civil case.",
         fields=[CASE_REF,
                 f("enablingLaw", "string", R, "Provision the application is brought under."),
                 f("oathParticular", "string", R, "Affidavit / oath particulars.")]
                + admission(False) + parties(True) + existing(True),
         req=body({"caseReference": "CC-2026-00154",
                   "enablingLaw": "Order XXXVII Rule 1(a) of the Civil Procedure Code, Cap. 33 R.E. 2019",
                   "oathParticular": "Affidavit of Neema Joseph Kweka sworn on 20 November 2026"},
                  with_existing=True),
         res=ok("Application Case filed successfully Please Upload Documents"),
         errors=[("400", fail(5002, "Validation errors: Case Reference not found, ")),
                 ("500", fail(5000, "Error filing case: At least one legal practitioner must be provided."))]),
    dict(id="civil-appeal", method="POST", path="/api/civil-case/appeal-final-decision", title="File an appeal against a final decision",
         intro="Appeals the final decision in an existing civil case.",
         fields=[CASE_REF,
                 f("groundOfAppeal", "string", R, "Grounds of appeal."),
                 f("appealType", "string", R, "Type of appeal.")]
                + admission(False) + parties(True) + existing(False),
         req=body({"caseReference": "CC-2026-00154",
                   "groundOfAppeal": "1. The trial court erred in law in admitting an unstamped contract.",
                   "appealType": "Civil Appeal"}),
         res=ok("Appeal Case filed successfully Please Upload Documents"),
         errors=[("500", fail(5000, "Error filing case: At least one complainant or respondent must be provided."))]),
    dict(id="civil-bill-of-cost", method="POST", path="/api/civil-case/bill-of-cost", title="File a bill of costs",
         intro="Files a bill of costs against an existing civil case.",
         fields=[CASE_REF,
                 f("bills", "array", O, "Cost items. Can be empty."),
                 f("bills[].particular", "string", R, "Required per item. Description of the cost."),
                 f("bills[].amount", "number", R, "Required per item. Amount in the case currency."),
                 f("bills[].attachment", "string", O, "Accepted, not currently saved.")]
                + admission(False) + parties(True) + existing(False),
         req=body({"caseReference": "CC-2026-00154",
                   "bills": [{"particular": "Instruction fees", "amount": 1500000.0},
                             {"particular": "Attendance on 3 hearing dates", "amount": 450000.0}]}),
         res=ok("Bill of Cost Case filed successfully Please Upload Documents"),
         errors=[("500", fail(5000, "Error filing case: At least one legal practitioner must be provided."))]),
    dict(id="civil-execution", method="POST", path="/api/civil-case/civil-execution-of-decree", title="Apply for execution of a decree",
         intro="Applies to execute the decree in an existing civil case.",
         fields=[CASE_REF,
                 f("enablingLaw", "string", R, ""),
                 f("facts", "string", R, ""),
                 f("particularsOfExecution", "string", R, ""),
                 f("verification", "string", R, ""),
                 f("oathParticular", "string", R, ""),
                 f("execution", "array", O, "Execution modes sought."),
                 f("execution[].executionId", "string (uuid)", R, "Required per item. From <a href=\"#md-execution-mode\">GET /execution-mode</a>."),
                 f("execution[].admissionId", "string (uuid)", R, "Required per item. UUID of the admission being executed.")]
                + admission(False) + parties(True) + existing(False),
         req=body({"caseReference": "CC-2026-00154",
                   "enablingLaw": "Order XXI Rule 10 of the Civil Procedure Code, Cap. 33 R.E. 2019",
                   "facts": "Decree dated 2 October 2026 for TZS 45,000,000 remains unsatisfied.",
                   "particularsOfExecution": "Attachment and sale of motor vehicle T 482 DKL.",
                   "verification": "Verified at Dar es Salaam this 20th day of November 2026.",
                   "oathParticular": "Affidavit of Neema Joseph Kweka",
                   "execution": [{"executionId": "4b8d1e6f-a3c2-4d97-8e05-c6f2b9a17d34",
                                  "admissionId": "6e0b8f42-9a1d-4c37-b2e5-f81d3a7c90b6"}]}),
         res=ok("Execution Case filed successfully Please Upload Documents"),
         errors=[("500", fail(5000, "Error filing case: Execution ID cannot be null"))],
         notes=["The chosen execution mode is not saved yet: the record is created with an empty mode (lookup is commented out in <code>addOrUpdateCaseExecution</code>)."]),
]

# ---------------------------------------------------------------- master data
MD = [
    # id-suffix, resource label, GET path, sync path, sync msg, get msg(trxnId), esb method, esb path, sample names
    ("courts", "Courts", "/courts", "/sync-courts", "Courts data saved successfully", "courts retrieved successfully",
     "POST", "/court/list", ["High Court of Tanzania – Dar es Salaam Sub-Registry", "Resident Magistrate's Court of Mwanza"]),
    ("court-levels", "Court levels", "/court-levels", "/sync-court-levels", "Court levels synced successfully", "CourtLevel retrieved successfully",
     "POST", "/court-levels/list", ["Court of Appeal", "High Court"]),
    ("case-subtypes", "Case subtypes", "/case-subtypes", "/sync-case-subtypes", "case subType synced successfully", "case subType synced successfully",
     "POST", "/case-subtypes/list", ["Civil Case", "Miscellaneous Civil Application"]),
    ("case-natures", "Case natures", "/case-natures", "/sync-natures", "nature synced successfully", "case nature retrieved successfully",
     "POST", "/case-natures/list", ["Breach of Contract", "Recovery of Debt"]),
    ("court-submission", "Court submissions", "/court-submission", "/sync-court-submission", "court submission synced successfully", "court submission synced successfully",
     "GET", "/court-submission/list", ["Plaint", "Chamber Summons"]),
    ("submission-types", "Submission types", "/submission-types", "/sync-submission-types", "submission type synced successfully", "submission types successfully",
     "POST", "/submission-types/list", ["Written Statement of Defence", "Reply to Defence"]),
    ("court-exemptions", "Court exemptions", "/court-exemptions", "/sync-court-exemptions", "court exemptions synced successfully", "Court Exemption retrieved successfully",
     "POST", "/court-exemption/list", ["Government Institution", "Legal Aid"]),
    ("execution-mode", "Execution modes", "/execution-mode", "/sync-execution-mode", "execution mode synced successfully", "execution mode synced successfully",
     "POST", "/execution-mode", ["Attachment and sale of movable property", "Arrest and detention as a civil prisoner"]),
    ("application-type", "Application types", "/application-type", "/sync-application-type", "Application type synced successfully", "Application type synced successfully",
     "POST", "/application-type/list", ["Extension of Time", "Temporary Injunction"]),
    ("institution", "Institutions", "/institution", "/sync-institution", "Institution synced successfully", "Institution synced successfully",
     "GET", "/institution/list", ["Tanzania Revenue Authority", "National Bank of Commerce"]),
    ("stakeholders", "Stakeholders", "/stakeholders", "/sync-stakeholders", "Stakeholders synced successfully", "Stakeholders synced successfully",
     "GET", "/stakeholders/list", ["Office of the Solicitor General", "Tanganyika Law Society"]),
]
UUIDS = ["0f6a2c8e-3b1d-4e97-a5c4-7d2e9b1f6038", "b3e9d7a1-64c2-4f08-9e5b-2a7c1d8f40e6"]

def md_endpoints(row):
    sid, label, gpath, spath, smsg, gmsg, emethod, epath, names = row
    items = [{"uuid": u, "name": n} for u, n in zip(UUIDS, names)]
    base = "/api/master-data"
    out = [
        dict(id=f"md-{sid}", method="GET", path=base + gpath, title=f"List {label.lower()}",
             intro=f"Returns every {label.lower()[:-1] if label.endswith('s') else label.lower()} record for dropdowns. No request body.",
             fields=[], req=None,
             res={"status": "SUCCESS", "trxnId": gmsg, "statusCode": 5001, "message": "Success", "data": items},
             resfields=[f("data[].uuid", "uuid", R, "Use this value in filing requests."),
                        f("data[].name", "string", R, "")]),
        dict(id=f"md-{sid}-list", method=emethod, path=base + epath, title=f"List {label.lower()} (GovESB, paged)",
             intro="Signed GovESB request. The signature is checked before anything is returned.",
             fields=ESB_FIELDS, req=esb_req(),
             res=esb_res(items),
             resfields=ESB_RES_FIELDS,
             errors=[("200", {"data": {"success": False, "message": "Signature verification has failed!!"},
                              "signature": "MEUCIQDk...base64..."})],
             notes=(["<strong>GET with a request body.</strong> Some proxies and HTTP clients drop GET bodies; "
                     "if callers see empty requests, change this mapping to <code>@PostMapping</code>."] if emethod == "GET" else [])
                   + (["Only natures with <code>caseRegisterId = 1</code> (civil) are returned."] if sid == "case-natures" else [])),
        dict(id=f"md-{sid}-sync", method="GET", path=base + spath, title=f"Sync {label.lower()} from source",
             intro="Admin/maintenance call. Pulls the latest records from the upstream system into the local table. No request body.",
             fields=[], req=None,
             res={"status": "SUCCESS", "trxnId": None, "statusCode": 5001, "message": "Success", "data": smsg}),
    ]
    # Documented scope: the portal GET lists only (no GovESB lists, no sync jobs)
    out = [e for e in out if e["id"] == f"md-{sid}"]
    return label, out

ESB_FIELDS = [
    f("data", "object", R, "Signed payload."),
    f("data.requestId", "string", R, "GovESB request ID."),
    f("data.esbBody", "object", R, ""),
    f("data.esbBody.pageNumber", "integer", R, "1-based page number. Must be present."),
    f("data.esbBody.perPage", "integer", R, "Page size. Must be present."),
    f("signature", "string", R, "ECC signature of the JSON in <code>data</code>."),
]
ESB_RES_FIELDS = [
    f("data.success", "boolean", R, ""),
    f("data.esbBody.data[]", "array", R, "<code>{ uuid, name }</code> records."),
    f("data.esbBody.meta", "object", R, "<code>currentPage</code>, <code>from</code>, <code>lastPage</code>, <code>nextPage</code> (null on last page), <code>perPage</code>, <code>to</code>, <code>total</code>."),
    f("signature", "string", R, "Server signature of <code>data</code>."),
]
def esb_req():
    return {"data": {"requestId": "ESB-20261127-000981", "esbBody": {"pageNumber": 1, "perPage": 10}},
            "signature": "MEUCIQCx...base64..."}
def esb_res(items):
    return {"data": {"success": True, "esbBody": {"data": items, "meta": {
        "currentPage": 1, "from": 1, "lastPage": 1, "nextPage": None, "perPage": 10, "to": 2, "total": 2}}},
        "signature": "MEQCIF9...base64..."}

# ---------------------------------------------------------------- rendering
NEED = {R: ("Required", "req"), O: ("Optional", "opt"), C: ("Conditional", "cond")}

def js(obj):
    return html.escape(json.dumps(obj, indent=2, ensure_ascii=False))

def field_table(rows, caption):
    if not rows:
        return ""
    out = [f'<h4>{caption}</h4><div class="tbl"><table><thead><tr><th>Field</th><th>Type</th><th>Status</th><th>Notes</th></tr></thead><tbody>']
    for path, typ, need, note in rows:
        depth = path.count(".")
        label, cls = NEED[need]
        out.append(f'<tr class="d{min(depth,3)}"><td><code class="fp">{html.escape(path)}</code></td>'
                   f'<td class="ty">{html.escape(typ)}</td><td><span class="pill {cls}">{label}</span></td>'
                   f'<td>{note}</td></tr>')
    out.append("</tbody></table></div>")
    return "".join(out)

def code_block(title, obj, status=None):
    s = f'<span class="code-st">HTTP {status}</span>' if status else ""
    return (f'<figure class="code"><figcaption><span>{title}</span>{s}'
            f'<button type="button" class="copy">Copy</button></figcaption><pre>{js(obj)}</pre></figure>')

def endpoint(e):
    m = e["method"]
    parts = [f'<section class="ep" id="{e["id"]}">',
             f'<div class="ep-head"><span class="verb {m.lower()}">{m}</span><code class="path">{html.escape(e["path"])}</code></div>',
             f'<h3>{e["title"]}</h3><p class="intro">{e["intro"]}</p>']
    if e["fields"]:
        parts.append(field_table(e["fields"], "Request body"))
    else:
        parts.append('<p class="nobody">No request body or parameters.</p>')
    if e.get("resfields"):
        parts.append(field_table(e["resfields"], "Response fields"))
    parts.append('<div class="samples">')
    if e["req"] is not None:
        parts.append(code_block("Sample request", e["req"]))
    parts.append(code_block("Sample response", e["res"], 200))
    for st, obj in e.get("errors", []):
        parts.append(code_block("Error response", obj, st))
    parts.append("</div>")
    for n in e.get("notes", []):
        parts.append(f'<p class="note">{n}</p>')
    parts.append("</section>")
    return "".join(parts)

def nav_link(e):
    return f'<a href="#{e["id"]}"><span class="v {e["method"].lower()}">{e["method"]}</span>{html.escape(e["path"].replace("/api/civil-case","").replace("/api/master-data",""))}</a>'

def build():
    md_groups = [md_endpoints(r) for r in MD]
    nav = ['<nav class="side" aria-label="Endpoints"><p class="brand">JoT Stakeholder API</p>',
           '<a class="top" href="#conventions">Conventions</a>',
           '<p class="grp">Civil case e-filing</p>'] + [nav_link(e) for e in CIVIL]
    nav.append('<p class="grp">Master data</p>')
    for label, eps in md_groups:
        nav += [nav_link(e) for e in eps]
    nav.append("</nav>")

    main = [f'<main><header class="hero"><p class="eyebrow">jotStakeHolderService · port 8009</p>'
            f'<h1>Civil E-Filing &amp; Master Data API</h1>'
            f'<p class="lede">Request fields, required/optional status, and sample requests and responses for '
            f'<code>CivilFileController</code> and the read-only (GET) master-data endpoints. Generated from the source on 27 November 2026.</p>'
            f'<div class="legend"><span class="pill req">Required</span> must be sent'
            f'<span class="pill cond">Conditional</span> required in a stated situation'
            f'<span class="pill opt">Optional</span> may be left out</div></header>']
    main.append(CONVENTIONS)
    main.append('<h2 class="group" id="civil">Civil case e-filing <span>/api/civil-case</span></h2>')
    main.append('<p class="group-intro">Look up the UUIDs a filing needs with the master-data endpoints first. '
                'Every filing returns a <code>CaseCode</code> (the new admission UUID). Upload documents against that code next.</p>')
    main += [endpoint(e) for e in CIVIL]
    main.append('<h2 class="group" id="master">Master data <span>/api/master-data</span></h2>')
    main.append('<p class="group-intro">Read-only lookups that supply the UUIDs used in filings.</p>')
    for label, eps in md_groups:
        main.append(f'<h2 class="sub">{label}</h2>')
        main += [endpoint(e) for e in eps]
    main.append("</main>")
    return f'<title>Civil E-Filing API</title>{FONTS}<style>{CSS}</style><div class="shell">{"".join(nav)}{"".join(main)}</div><script>{JS}</script>'

CONVENTIONS = """
<section class="conv" id="conventions">
<h2>Conventions</h2>
<dl>
<dt>Content type</dt><dd><code>Content-Type: application/json</code> on every request with a body.</dd>
<dt>Auth</dt><dd>No route security in this service. <code>/plaint</code> checks <code>admission.apiKey</code>.</dd>
<dt>Enums</dt><dd>Send the exact constant, case-sensitive: <code>state_attorney</code>, not <code>state-attorney</code>; <code>Male</code>, not <code>male</code>.</dd>
<dt>Filing success</dt><dd>HTTP 200 with <code>{ data, status, message, page, size }</code>. <code>page</code> and <code>size</code> are always <code>0</code> here.</dd>
<dt>Errors</dt><dd><code>{ status: "FAILED", trxnId, statusCode, message, data }</code>.
<code>statusCode</code> 5002 → HTTP 400 (validation); 5000 → HTTP 500 (business rule or server error). Business-rule failures are reported as HTTP 500 with the reason in <code>message</code>.</dd>
<dt>Master-data lists</dt><dd>Each list puts its human message in <code>trxnId</code> and returns <code>message: "Success"</code>. Read the records from <code>data</code>.</dd>
</dl>
<div class="callout"><strong>What the server checks right now.</strong> Bean validation runs only on top-level request fields and on <code>admission.nature[]</code>.
Fields marked <em>Required</em> inside <code>admission</code>, party lists, <code>caseExemption</code>, <code>bills</code> and <code>execution</code> are part of the contract, but a missing value is not caught with a clean 400 today.
It surfaces later as a 500 or bad data. Always send them. Adding <code>@Valid</code> to the nested fields in the request DTOs would enforce them.
The rules that <em>are</em> enforced by the service: admission present, court / subtype / submission UUIDs exist, and for application, appeal, bill of costs and execution at least one party and at least one legal practitioner.</div>
</section>"""

FONTS = ('<link rel="preconnect" href="https://fonts.googleapis.com"><link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>'
         '<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Public+Sans:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap">')

CSS = """
:root{--ground:#F5F7F6;--panel:#FFFFFF;--ink:#17211D;--muted:#5C6963;--line:#DCE3DF;--soft:#EBF0ED;
--accent:#0E6655;--accent-soft:#DDF0EA;--get:#2C5AA0;--get-soft:#E2EBF8;
--req:#A63D24;--req-soft:#F8E6E0;--cond:#8A5A00;--cond-soft:#F7EDD6;--opt:#56635D;--opt-soft:#E9EEEB;
--code-bg:#13201B;--code-ink:#D6E6DF;--code-line:#26372F;
--sans:"Public Sans",system-ui,-apple-system,"Segoe UI",sans-serif;--mono:"JetBrains Mono",ui-monospace,SFMono-Regular,Menlo,monospace}
@media (prefers-color-scheme:dark){:root:not([data-theme="light"]){color-scheme:dark;--ground:#0F1513;--panel:#161E1B;--ink:#E3ECE8;--muted:#98A69F;--line:#2A3632;--soft:#1C2622;
--accent:#4FC7A9;--accent-soft:#163A31;--get:#83AEF0;--get-soft:#1B2B44;--req:#F09378;--req-soft:#3D221A;--cond:#E3BC6A;--cond-soft:#3A2E14;--opt:#A7B4AE;--opt-soft:#222D29;
--code-bg:#0A100D;--code-ink:#CFE2D9;--code-line:#1F2C27}}
:root[data-theme="dark"]{color-scheme:dark;--ground:#0F1513;--panel:#161E1B;--ink:#E3ECE8;--muted:#98A69F;--line:#2A3632;--soft:#1C2622;
--accent:#4FC7A9;--accent-soft:#163A31;--get:#83AEF0;--get-soft:#1B2B44;--req:#F09378;--req-soft:#3D221A;--cond:#E3BC6A;--cond-soft:#3A2E14;--opt:#A7B4AE;--opt-soft:#222D29;
--code-bg:#0A100D;--code-ink:#CFE2D9;--code-line:#1F2C27}
*{box-sizing:border-box}
body{background:var(--ground);color:var(--ink);font:15px/1.6 var(--sans);margin:0}
code{font-family:var(--mono);font-size:.86em}
a{color:var(--accent)}
.shell{display:grid;grid-template-columns:260px minmax(0,1fr);max-width:1320px;margin:0 auto}
.side{position:sticky;top:env(safe-area-inset-top,0px);align-self:start;height:100vh;overflow-y:auto;padding:24px 16px 40px;border-right:1px solid var(--line);font-size:13px}
.side .brand{font-weight:700;letter-spacing:.02em;margin:0 0 12px}
.side a{display:flex;gap:8px;align-items:baseline;padding:4px 6px;border-radius:4px;color:var(--ink);text-decoration:none;font-family:var(--mono);font-size:12px;word-break:break-all}
.side a:hover,.side a:focus-visible{background:var(--soft)}
.side a.top{font-family:var(--sans);font-size:13px}
.side .grp{margin:18px 0 6px;font-size:11px;text-transform:uppercase;letter-spacing:.08em;color:var(--muted);font-weight:600}
.side .v{flex:none;width:34px;font-size:10px;font-weight:600}
.v.post{color:var(--accent)}.v.get{color:var(--get)}
.mdnav summary{cursor:pointer;padding:4px 6px;border-radius:4px}
.mdnav summary:hover{background:var(--soft)}
.mdnav a{padding-left:14px}
main{min-width:0;padding-inline:40px;padding-block:32px 80px}
.hero{max-width:72ch;margin-bottom:32px}
.eyebrow{font-family:var(--mono);font-size:12px;color:var(--muted);margin:0}
h1{font-size:34px;line-height:1.15;margin:6px 0 12px;text-wrap:balance;letter-spacing:-.01em}
.lede{color:var(--muted);margin:0 0 16px}
.legend{display:flex;flex-wrap:wrap;gap:6px 10px;align-items:center;font-size:13px;color:var(--muted)}
.legend .pill{margin-left:8px}.legend .pill:first-child{margin-left:0}
.conv{background:var(--panel);border:1px solid var(--line);border-radius:8px;padding:20px 24px;margin-bottom:40px}
.conv h2{margin:0 0 12px;font-size:18px}
.conv dl{display:grid;grid-template-columns:150px minmax(0,1fr);gap:8px 16px;margin:0 0 16px}
.conv dt{font-weight:600}.conv dd{margin:0}
.callout{border-left:3px solid var(--cond);background:var(--cond-soft);padding:12px 16px;border-radius:0 6px 6px 0;font-size:14px}
h2.group{font-size:24px;margin:48px 0 4px;padding-top:12px;border-top:2px solid var(--ink)}
h2.group span{font-family:var(--mono);font-size:14px;font-weight:400;color:var(--muted);margin-left:8px}
.group-intro{color:var(--muted);max-width:72ch;margin:0 0 24px}
h2.sub{font-size:18px;margin:40px 0 0;color:var(--muted);font-weight:600;letter-spacing:.01em}
.ep{padding:24px 0 28px;border-bottom:1px solid var(--line);scroll-margin-top:16px}
.ep-head{display:flex;flex-wrap:wrap;gap:10px;align-items:center}
.verb{font-family:var(--mono);font-size:12px;font-weight:600;padding:3px 8px;border-radius:4px}
.verb.post{background:var(--accent-soft);color:var(--accent)}.verb.get{background:var(--get-soft);color:var(--get)}
.path{font-size:15px;font-weight:500;word-break:break-all}
.ep h3{font-size:19px;margin:10px 0 4px}
.intro{margin:0 0 12px;max-width:72ch}
h4{font-size:12px;text-transform:uppercase;letter-spacing:.08em;color:var(--muted);margin:20px 0 8px}
.tbl{overflow-x:auto;border:1px solid var(--line);border-radius:6px;background:var(--panel)}
table{border-collapse:collapse;width:100%;font-size:13.5px;min-width:640px}
th{text-align:left;font-weight:600;font-size:12px;color:var(--muted);background:var(--soft);padding:8px 12px}
td{padding:7px 12px;border-top:1px solid var(--line);vertical-align:top}
td:nth-child(1){white-space:nowrap}td:nth-child(3){white-space:nowrap}
.ty{font-family:var(--mono);font-size:12px;color:var(--muted);white-space:nowrap}
.fp{color:var(--ink)}
tr.d1 .fp{padding-left:14px}tr.d2 .fp{padding-left:28px}tr.d3 .fp{padding-left:42px}
tr.d1,tr.d2,tr.d3{background:transparent}
.fp{display:inline-block}
.pill{display:inline-block;font-size:11px;font-weight:600;letter-spacing:.02em;padding:2px 8px;border-radius:999px}
.pill.req{background:var(--req-soft);color:var(--req)}
.pill.cond{background:var(--cond-soft);color:var(--cond)}
.pill.opt{background:var(--opt-soft);color:var(--opt)}
.nobody{color:var(--muted);font-size:14px;margin:12px 0}
.samples{display:grid;grid-template-columns:repeat(auto-fit,minmax(340px,1fr));gap:12px;margin-top:16px}
.code{margin:0;background:var(--code-bg);border-radius:6px;overflow:hidden;min-width:0}
.code figcaption{display:flex;gap:10px;align-items:center;padding:6px 8px 6px 14px;border-bottom:1px solid var(--code-line);color:var(--code-ink);font-size:12px;font-weight:600}
.code figcaption span:first-child{flex:1}
.code-st{font-family:var(--mono);font-weight:400;opacity:.75}
.copy{font:600 11px var(--sans);background:transparent;color:var(--code-ink);border:1px solid var(--code-line);border-radius:4px;padding:3px 10px;cursor:pointer}
.copy:hover{border-color:var(--code-ink)}
.copy:focus-visible,.side a:focus-visible,.mdnav summary:focus-visible{outline:2px solid var(--accent);outline-offset:2px}
.code pre{margin:0;padding:12px 14px;overflow:auto;max-height:440px;color:var(--code-ink);font:12.5px/1.55 var(--mono)}
.note{font-size:14px;background:var(--soft);border-radius:6px;padding:10px 14px;margin:12px 0 0;max-width:80ch}
@media (max-width:900px){.shell{grid-template-columns:1fr}.side{position:static;height:auto;border-right:0;border-bottom:1px solid var(--line);max-height:50vh}main{padding-inline:16px}.conv dl{grid-template-columns:1fr}.conv dt{margin-top:6px}.samples{grid-template-columns:1fr}h1{font-size:27px}}
@media (prefers-reduced-motion:no-preference){html{scroll-behavior:smooth}}
@page{size:A4;margin:14mm 12mm}
@media print{
:root,:root[data-theme="dark"],:root:not([data-theme="light"]){color-scheme:light;--ground:#FFFFFF;--panel:#FFFFFF;--ink:#17211D;--muted:#4F5C56;--line:#D3DBD7;--soft:#EEF2F0;
--accent:#0E6655;--accent-soft:#DDF0EA;--get:#2C5AA0;--get-soft:#E2EBF8;--req:#A63D24;--req-soft:#F8E6E0;--cond:#8A5A00;--cond-soft:#F7EDD6;--opt:#56635D;--opt-soft:#E9EEEB;
--code-bg:#F4F6F5;--code-ink:#17211D;--code-line:#D3DBD7}
*{-webkit-print-color-adjust:exact;print-color-adjust:exact}
body{font-size:11px}
.callout,.legend,.note,.intro,.lede,.nobody{font-size:11px}
.conv dl{grid-template-columns:110px minmax(0,1fr);gap:4px 12px}.conv dt{margin-top:0}
.shell{display:block;max-width:none}
.side,.copy{display:none}
main{padding:0}
h1{font-size:24px}
.code{border:1px solid var(--line)}
.code pre{max-height:none;overflow:visible;white-space:pre-wrap;word-break:break-word;font-size:9.5px}
.samples{display:block}.samples .code{margin-top:8px}
.tbl{overflow:visible}table{min-width:0;font-size:10px}td:nth-child(1){white-space:normal;word-break:break-all}
tr,.code figcaption,.ep-head{break-inside:avoid}
.ep-head,h3,h4{break-after:avoid}
h2.group{break-before:page}
a{color:inherit;text-decoration:none}
}
"""

JS = """
document.querySelectorAll('.copy').forEach(function(b){b.addEventListener('click',function(){
  var pre=b.closest('figure').querySelector('pre');var t=pre.textContent;
  function sel(){var r=document.createRange();r.selectNodeContents(pre);var s=getSelection();s.removeAllRanges();s.addRange(r);b.textContent='Selected';}
  try{navigator.clipboard.writeText(t).then(function(){b.textContent='Copied';setTimeout(function(){b.textContent='Copy'},1500)},sel);}catch(e){sel();}
});});
"""

CHROME_CANDIDATES = [
    "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome",
    "/Applications/Chromium.app/Contents/MacOS/Chromium",
    "/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge",
    "google-chrome", "google-chrome-stable", "chromium", "chromium-browser", "chrome",
]

def find_chrome():
    for c in ([os.environ["CHROME_PATH"]] if os.environ.get("CHROME_PATH") else []) + CHROME_CANDIDATES:
        path = c if os.path.isabs(c) else shutil.which(c)
        if path and os.path.exists(path):
            return path
    return None

def write_pdf(html_path):
    pdf_path = os.path.splitext(html_path)[0] + ".pdf"
    chrome = find_chrome()
    if not chrome:
        print(f"warning: Chrome/Chromium not found (set CHROME_PATH); {pdf_path} was not updated", file=sys.stderr)
        return
    before = os.path.getmtime(pdf_path) if os.path.exists(pdf_path) else None
    with tempfile.TemporaryDirectory() as profile:  # throwaway profile so a running Chrome isn't touched
        result = subprocess.run(
            [chrome, "--headless", "--disable-gpu", "--no-pdf-header-footer", "--virtual-time-budget=8000",
             f"--user-data-dir={profile}", f"--print-to-pdf={pdf_path}", "file://" + os.path.abspath(html_path)],
            capture_output=True, text=True)
    if not os.path.exists(pdf_path) or os.path.getmtime(pdf_path) == before:
        print(f"warning: PDF generation failed: {result.stderr.strip()[-500:]}", file=sys.stderr)
        return
    print(f"wrote {pdf_path}")

if __name__ == "__main__":
    page = build()
    out = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(os.path.abspath(__file__)), "civil-efiling-master-data-api.html")
    if len(sys.argv) > 2:                          # artifact body (no html/head wrapper)
        with open(sys.argv[2], "w") as fh:
            fh.write(page)
    with open(out, "w") as fh:                     # standalone file for the repo
        title_end = page.index("</style>") + len("</style>")
        fh.write('<!doctype html>\n<html lang="en">\n<head>\n<meta charset="utf-8">\n'
                 '<meta name="viewport" content="width=device-width, initial-scale=1">\n'
                 + page[:title_end] + '\n</head>\n<body>\n' + page[title_end:] + '\n</body>\n</html>\n')
    print(f"wrote {out}")
    write_pdf(out)
