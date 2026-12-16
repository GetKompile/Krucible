# Excel, PDFs & Messy Tables

Real operational data rarely arrives clean. It shows up as multi-tab Excel workbooks full of formulas and merged headers, scanned vendor PDFs, legacy CSV exports with mixed currencies, and emailed exception tables.

Krucible comes **pre-configured out of the box** for these files — so you can drop real spreadsheets and PDFs straight in without cleaning columns by hand or writing conversion scripts.

---

## Built-In Support for Real Operational Files

| Capability | Default | What it does for your analysis |
| --- | --- | --- |
| **Multi-Tab Excel & Formulas** (`.xlsx`, `.xls`, `.xlsm`) | **ON** | Preserves sheet names, cell coordinates, calculated values, and formula links instead of flattening workbooks into unreadable text |
| **Structured PDF Tables** | **ON** | Keeps multi-column rows and headers aligned across digital invoices, tariff schedules, and purchase orders |
| **Automatic Scanned-PDF Reading** | **ON** | Reads clean digital PDFs fast and automatically switches to visual OCR when a vendor sends a scanned or stamped document |
| **Header-Preserving Table Reads** | **ON** | Keeps every numeric row tied to its column header across Excel, CSV, Markdown, and PDF files so figures never lose context |
| **Up-Front File Health Checks** | **ON** | Scans CSV and tabular exports *before* analysis starts — flagging mixed currencies, duplicate SKU/invoice IDs, whitespace drift, and blank columns immediately |
| **Focused Analyst Workspace** | **ON** | Keeps software-engineering and code-editing tools turned off by default so your workspace stays focused on operational data (can be turned back on anytime) |

---

## Checking or Adjusting Your Workspace Settings

You can check what is enabled from either the terminal or the browser workbench:

```bash
# View active file loaders and messy-data presets
krucible profile
```

In **`krucible web`**, open the **Components & Models** tab on the right-hand panel to toggle any option live (your preferences are saved automatically).

---

## Three Ready-to-Use Intake Presets

Pick the preset that matches the files on your desk:

| Preset | Best for | What it prioritizes |
| --- | --- | --- |
| **`spreadsheets-and-erp`** *(default)* | Multi-tab Excel workbooks, CSV exports, and live read-only ERP feeds | Formula-aware workbook reading, aligned tables, and entity-relationship extraction |
| **`scanned-invoices-and-pdfs`** | Vendor PDFs, scanned bills of lading, contracts, and signed addenda | Structured PDF table extraction plus automatic visual OCR for scanned pages and stamps |
| **`deep-reconciliation-audit`** | High-stakes cross-source reviews combining ERP, Excel, PDFs, and Obsidian notes | Full multi-pass extraction, vendor/SKU name matching, side-by-side discrepancy checks, and risk scoring |

---

## Recommended Workflow for Messy Spreadsheets

1. **Drop your files** into `data/input_documents/krucible/` (Excel, CSV, PDF, Markdown, or JSON).
2. **Run a file health check (`/krucible-ingest`):** Review flagged headers, duplicate IDs, currency mismatches, and blank rows before drawing conclusions.
3. **Match names & review conflicts (`/krucible-reconcile`):** Merge naming variations like `SKU-4410` / `SKU 4410` or `APEX IND. SUPP. LLC` / `Apex Industrial Supply Inc`, and review conflicting values side by side.
4. **Verify claims (`/krucible-verify`):** Every verdict cites the exact workbook, sheet, row, or PDF page that proved or refuted the answer.

- **Technical configuration details:** [Component Profile & Managed Config Reference →](/concepts/component-profile)
- **Next:** [11 Read-Only ERP Integrations →](/analysts/erp-integrations)
