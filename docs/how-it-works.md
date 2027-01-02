# How Krucible Works (Typical Analyst Workflow)

Every Krucible project — whether you are cleaning up a 15,000-SKU product catalog, matching industrial parts across supplier price books, or auditing disputed invoices — follows four clear steps so you never have to trust an unverified guess:

*(New to Krucible's terminology? Take 3 minutes to read **[Key Concepts in Plain English →](/analysts/key-concepts)** first.)*

---

## 1. Gather & Health-Check Your Files (`/krucible-ingest`, `/krucible-erp`)
- Drop Excel workbooks (`.xlsx`, `.xls`, `.xlsm`), CSV exports, vendor PDFs, emails, or an Obsidian folder into your project's source folder (`data/input_documents/krucible/`) — or open one of the [ready-to-run sample playbooks](/playbooks/).
- Before organizing anything, Krucible checks your spreadsheets and CSV exports automatically, flagging mixed currencies, inconsistent formatting, blank columns, and duplicate SKU, part, or invoice IDs up front.
- Need live records from your ERP or team tools? Pull read-only snapshots from any of [11 supported ERP systems](/analysts/erp-integrations), or open the [Visual Catalog Explorer](/analysts/contextual-intelligence) with `krucible ci` to connect Slack, Google Drive, Email, Jira, or Confluence visually.

## 2. Match Names, Review Conflicts & Check Categories (`/krucible-reconcile`)
- Automatically group inconsistent part numbers, SKUs, and supplier names across files — such as `"M6-20 SS Bolt"` vs `"Bolt M6x20 Stainless"`, `"SKU-4410"` vs `"Cab Sauv 750ml"`, or `"APEX IND. SUPP. LLC"` vs `"Apex Industrial Supply Inc"` — so duplicates don't skew your counts.
- Review every disagreement side by side — for example, a legacy storefront CSV listing `StandardShip` while a supplier's Q4 PDF bulletin requires `2-8C ColdChain`.
- Inspect product categories alongside percentage confidence scores (such as `Cold-Chain Likely: 88%` or `Fulfillment Risk: 96%`) so borderline items stand out instead of getting hidden in rigid yes/no columns.
- Pick which source is authoritative and add a short note — your decision is saved in the audit trail while the superseded figure stays visible for reference.

## 3. Ask Questions & Test "What-If" Options (`/krucible-verify`, `/krucible-audit`)
- Ask direct catalog or operational questions across all linked files at once.
- Every claim resolves to **`SUPPORTED`**, **`REFUTED`**, or **`UNKNOWN`** with exact workbook, sheet, row, or PDF page citations, the business rules that applied, and a concrete list of any missing approvals or documents.
- Test corrective options safely before acting — for example, *"What happens to `HolidayBox-12` if we move `SKU-4410` stock from ambient warehouse `WH-NE-02` to cold-chain warehouse `WH-MW-04`?"* — without modifying your baseline catalog or records.

## 4. Export Briefs, Sync Obsidian & Answer Team Questions (`/krucible-brief`)
- Export a clean, citation-backed Markdown **Decision Brief** ready for merchandising, finance, procurement, or operations leadership — or save it directly into your [Obsidian vault](/analysts/obsidian) as formatted verification callouts.
- Let teammates ask routine verification questions in allowlisted [Slack or Discord team channels](/analysts/channels) in strict read-only mode, or share your portable saved catalog file (`.kgraph`) with other teams.

---

- **Try it hands-on:** [Key Concepts in Plain English →](/analysts/key-concepts) · [Start Here: Analyst Guide →](/analysts/) · [Step-by-Step Playbooks →](/playbooks/)
- **Looking for architecture, internals, or automation APIs?** See [For Developers & Integrators →](/developers/).
