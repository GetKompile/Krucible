# How Krucible Works (Typical Analyst Workflow)

Every Krucible investigation follows four clear, auditable stages so you never have to trust an unverified summary or manually cross-check every cell by hand:

## 1. Gather & Health-Check Your Files (`/krucible-ingest`, `/krucible-erp`)
- Drop Excel workbooks (`.xlsx`, `.xls`, `.xlsm`), CSV exports, vendor PDFs, emails, or an Obsidian folder into `data/input_documents/krucible/` — or open one of the [ready-to-run playbooks](/playbooks/).
- Before building the evidence base, Krucible checks your spreadsheets and exports automatically, flagging mixed currencies, inconsistent formatting, blank fields, and duplicate SKU or invoice numbers up front.
- Need live data from your ERP or team tools? Pull read-only snapshots from any of [11 supported ERP systems](/analysts/erp-integrations), or open **Contextual Intelligence (`:8083`)** with `krucible ci` to connect Slack, Google Drive, Email, Jira, or Confluence visually.

## 2. Reconcile Names, Discrepancies & Risk Flags (`/krucible-reconcile`)
- Automatically match inconsistent names across systems — such as `"APEX IND. SUPP. LLC"` vs `"Apex Industrial Supply Inc"` or `"SKU-4410"` vs `"Cab Sauv 750ml"` — so related records don't split into duplicates.
- Review every disagreement side by side in the **Conflicts & Fuzzy Types** panel — for example, `legacy-storefront-2024.csv` listing `StandardShip` while the supplier's Q4 bulletin requires `2-8C ColdChain`.
- See clear categories alongside graded risk scores (such as `ColdChainEligible: 88%` or `FulfillmentAtRisk: 96%`) so borderline cases stand out instead of getting hidden in rigid yes/no buckets.
- Mark which source is authoritative and add a short rationale — your decision is saved in the audit trail while the superseded figure stays visible for reference.

## 3. Verify Claims & Run Safe "What-If" Checks (`/krucible-verify`, `/krucible-audit`)
- Ask direct operational questions across all linked files — combining fast keyword/semantic search with step-by-step verification across multiple documents.
- Every claim resolves to **`SUPPORTED`**, **`REFUTED`**, or **`UNKNOWN`** with exact file, sheet, row, or page citations, the business rules that applied, and a concrete list of any missing approvals or documents.
- Test corrective options safely before acting — for example, *"What happens to `HolidayBox-12` if we move `SKU-4410` stock from ambient warehouse `WH-NE-02` to cold-chain warehouse `WH-MW-04`?"* — without modifying your baseline data.

## 4. Share Decision Briefs, Sync Obsidian & Answer Team Questions (`/krucible-brief`)
- Export a clean, citation-backed Markdown **Decision Brief** ready for finance, procurement, or operations leadership — or save it directly into your [Obsidian vault](/analysts/obsidian) as formatted verification callouts.
- Let teammates ask routine verification questions in allowlisted [Slack or Discord ops channels](/analysts/channels) in strict read-only mode, or share the portable `.kgraph` workspace with other teams and external AI tools.

---

- **Try it hands-on:** [Start Here: Analyst Guide →](/analysts/) · [Step-by-Step Playbooks →](/playbooks/)
- **Looking for the underlying MCP tools and JSON contracts?** See [Verification & Proof Traces Deep Dive](/concepts/verification-and-proof-traces) and [27 Bundled MCP Tools](/reference/mcp-tools).
