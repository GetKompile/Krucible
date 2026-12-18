# Excel, PDFs & Messy Tables

Real catalog and operational data rarely arrives clean. It shows up as multi-tab supplier Excel price books full of formulas and merged headers, bills of materials (BOMs), scanned vendor PDFs, legacy storefront CSV exports with mixed currencies, and emailed exception tables.

Krucible comes **pre-configured out of the box** for these files — so you can drop real spreadsheets and PDFs straight in without cleaning columns by hand or writing conversion scripts.

---

## Built-In Support for Real Spreadsheets & Documents

| Capability | Default | What it does for your catalog & analysis |
| --- | --- | --- |
| **Multi-Tab Excel & Formulas** (`.xlsx`, `.xls`, `.xlsm`) | **ON** | Keeps sheet names, cell coordinates, calculated values, and formula links intact instead of flattening workbooks into messy plain text |
| **Structured PDF Tables** | **ON** | Keeps multi-column rows and headers aligned across digital price sheets, spec sheets, invoices, tariff schedules, and purchase orders |
| **Automatic Scanned-PDF Reading** | **ON** | Reads clean digital PDFs fast and automatically switches to visual OCR when a supplier sends a scanned or stamped document |
| **Header-Preserving Table Reads** | **ON** | Keeps every SKU, part number, and price row tied to its column header across Excel, CSV, Markdown, and PDF files so numbers never lose context |
| **Up-Front File Health Checks** | **ON** | Scans CSV and spreadsheet exports *before* analysis starts — flagging mixed currencies, duplicate SKU/part/invoice IDs, whitespace drift, and blank columns immediately |
| **Focused Analyst Workspace** | **ON** | Keeps software-engineering and code-editing clutter turned off by default so the workspace stays focused on organizing your data |

---

## Checking or Adjusting Your Workspace Settings

In **`krucible web`**, open the **Components & Models** tab on the right-hand panel to review or toggle any file reader live (your preferences are saved automatically). You can also view a quick summary from the terminal:

```bash
krucible profile
```

---

## Three Ready-to-Use Intake Presets

Pick the preset that best matches the files on your desk:

| Preset | Best for | What it prioritizes |
| --- | --- | --- |
| **`spreadsheets-and-erp`** *(default)* | Multi-tab Excel price books, SKU/part CSV exports, BOMs, and live read-only ERP pulls | Formula-aware workbook reading, aligned tables, and SKU/vendor relationship linking |
| **`scanned-invoices-and-pdfs`** | Vendor PDFs, scanned bills of lading, spec sheets, contracts, and signed addenda | Structured PDF table extraction plus automatic visual OCR for scanned pages and stamps |
| **`deep-reconciliation-audit`** | Large cross-source reviews combining ERP records, Excel catalogs, PDFs, and Obsidian notes | Full multi-pass extraction, SKU/part/vendor name matching, side-by-side discrepancy checks, and confidence scoring |

---

## Recommended Workflow for Large Catalogs & Messy Spreadsheets

1. **Drop your files** into `data/input_documents/krucible/` (Excel workbooks, CSVs, PDFs, Markdown, or JSON).
2. **Run a file health check (`/krucible-ingest`):** Review flagged headers, duplicate part/SKU IDs, currency mismatches, and blank rows before drawing conclusions.
3. **Match names & review conflicts (`/krucible-reconcile`):** Group naming variations like `SKU-4410` / `SKU 4410`, `M6-20 SS Bolt` / `Bolt M6x20 Stainless`, or `APEX IND. SUPP. LLC` / `Apex Industrial Supply Inc`, and review conflicting values side by side.
4. **Ask questions & verify claims (`/krucible-verify`):** Every answer cites the exact workbook, sheet, row, or PDF page behind it.

## Practical Recommendations (From 118 Live Test Suites)

- **Start with `spreadsheets-and-erp` — you don't need heavy multi-pass scans for everyday lookups.** For supplier price books, CSV exports, contract clauses, and multilingual catalogs, Krucible's default intake already keeps headers attached to every row and calculates exact counts and totals without extra wait time.
- **Don't paste whole 600-page workbooks or contracts into chat.** Let Krucible pull the exact matching rows, sheets, and clauses first — in live testing, focused table and clause lookups beat pasting whole documents in both accuracy and speed.
- **Switch to `deep-reconciliation-audit` when facts span several files or massive `100+` page binders.** Multi-hop questions (such as linking a product bundle → component SKU → warehouse rule → vendor bulletin) and long binders benefit dramatically from full cross-file relationship linking.
- **Use `/krucible-verify` before signing off on high-stakes exceptions.** Asking Krucible to verify a claim returns **`SUPPORTED`**, **`REFUTED`**, or an honest **`UNKNOWN`** (flagging the exact missing document) instead of guessing when evidence is incomplete or two supplier files contradict each other.
- **For vague or heavily rephrased questions, keep semantic search enabled.** When a question leaves out exact SKU codes, vendor names, or section titles, keyword matching alone can miss the right paragraph — keeping Krucible's built-in semantic search turned on bridges wording differences.

> [!NOTE]
> **Benchmark Disclaimer (`2026-12-17`):** These recommendations come from live public-dataset benchmarks (`118` suites on Claude Opus 5.5, combining stratified RAG/table slices and full-dataset memory evaluations). Real company spreadsheets, scanned invoices, and different AI models can behave differently — test a small batch of your own files first with **`/krucible-ingest`** and a **[Playbook](/playbooks/)**. See **[Operational Recommendations & Benchmarks by Domain →](/concepts/benchmarks-by-domain#operational-recommendations)**.

---

- **Next:** [11 Read-Only ERP Integrations →](/analysts/erp-integrations)
- **Developer configuration details:** [Component Profile & Managed Config Reference →](/concepts/component-profile)
