# Excel, PDFs & Messy Tables

Real operational data rarely arrives as clean JSON. It arrives as multi-tab Excel workbooks full of formulas and merged headers, scanned vendor PDFs, legacy CSV exports with mixed currencies, and emailed exception tables.

Because Krucible is a **domain-specific Kompile spin**, it ships **pre-tuned out of the box** for messy operational files — with coding-only tools pre-disabled and messy-data loaders pre-enabled.

---

## What Is Pre-Enabled by Default

| Capability | Default | What it does for your files |
| --- | --- | --- |
| **Excel Formula Graph** (`.xlsx`, `.xls`, `.xlsm`) | **ON** | Preserves sheet names, cell coordinates, calculated values, and formula dependency links instead of flattening workbooks into unreadable text |
| **Tabula Structured PDF Tables** | **ON** | Extracts multi-column tables from digital invoices, tariff schedules, and purchase orders without losing row/column alignment |
| **AUTO Scanned-PDF Routing** | **ON** | Automatically routes clean digital PDFs through fast text/table extraction and scanned/image PDFs through vision/OCR (`florence-2`) |
| **Table-Aware Chunking** | **ON** | Keeps Markdown, CSV, Excel, and PDF rows attached to their column headers so numbers never detach from what they measure |
| **Tabular Schema Profiler** | **ON** | Inspects CSV/TSV/JSONL files *before* graph ingestion — surfacing mixed currencies, duplicate keys, whitespace drift, and blank columns immediately |
| **Coding & Repo Tools (`builtin.code`)** | **OFF** | Keeps software-engineering clutter out of analyst prompts so models stay focused on operational data (toggle back on anytime if needed) |

---

## Inspecting & Toggling Components

You can inspect your active component profile from either the terminal or the browser workbench:

```bash
# Inspect pre-enabled / pre-disabled components and messy-data presets
krucible profile
```

In **`krucible web`**, open the **Components & Models** tab on the right-hand panel to toggle any component live (changes persist under `~/.krucible/config/krucible-profile.json`).

---

## Three Ready-to-Use Messy-Data Crawl Presets

| Preset | Best for | Routing & extraction behavior |
| --- | --- | --- |
| **`spreadsheets-and-erp`** *(default)* | Excel workbooks, CSV/TSV exports, and the 11 read-only ERP feeds | Excel Formula Graph + `table-aware` chunking + `ENTITIES_THEN_RELATIONS` extraction |
| **`scanned-invoices-and-pdfs`** | Vendor PDFs, scanned bills of lading, contracts, and signed addenda | Tabula tables + `AUTO` PDF vision/OCR routing (`florence-2`) + high-recall table extraction |
| **`deep-reconciliation-audit`** | High-stakes cross-source audits combining ERP, Excel, PDFs, and Obsidian notes | Full multi-pass extraction, alias clustering, conflict detection, and fuzzy ontology scoring |

---

## Recommended Workflow for Messy Spreadsheets

1. **Drop your files** into `data/input_documents/krucible/` (Excel, CSV, PDF, Markdown, or JSONL).
2. **Profile first (`/krucible-ingest`):** Krucible checks headers, duplicate IDs, currency symbols, and blank rows before crawling.
3. **Reconcile aliases (`/krucible-reconcile`):** Merge naming drift like `SKU-4410` / `SKU 4410` or `APEX IND. SUPP. LLC` / `Apex Industrial Supply Inc`.
4. **Verify claims (`/krucible-verify`):** Every verdict cites the exact workbook, sheet, row, or PDF page that proved or refuted the claim.

- **Under the hood:** [Component Profile & Managed Config Reference →](/concepts/component-profile)
- **Next:** [11 Read-Only ERP Integrations →](/analysts/erp-integrations)
