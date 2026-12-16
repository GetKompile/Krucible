# Start Here — Analyst & Operations Guide

Welcome to **Krucible**. If your week involves reconciling messy Excel workbooks, scanned vendor PDFs, ERP exports, emails, and policy exceptions, you can produce your first citation-backed decision brief in under 3 minutes.

## Try a Real Case in 60 Seconds

1. Open the Krucible browser workbench:
   ```bash
   krucible web --web-port 9183 --open-browser
   ```
2. Open the **Playbooks & `.kgraph`** tab on the right-hand Decision Workbench panel and click **Load Playbook** on **SKU Catalog & Cold-Chain Fulfillment Reconciliation** (or ask in chat: *"Load the `sku-cold-chain-fulfillment` playbook and walk me through the open conflict"*).
3. Open **Verdicts & Proof Traces** to see the **`SUPPORTED`** evidence chain linking `HolidayBox-12` → `SKU-4410` → ambient warehouse `WH-NE-02` and the `AlpineFoods` port delay.
4. Open **Conflicts & Fuzzy Types** to review the disagreement between `StandardShip` and `2-8C ColdChain` side by side, then click **Accept** on the authoritative Q4 supplier bulletin to log your call in the audit trail.
5. Test a mitigation in chat without changing baseline numbers: *"Run a what-if check: what happens to `HolidayBox-12` if we relocate `SKU-4410` stock to cold-chain warehouse `WH-MW-04`?"*

## Six Everyday Analyst Commands

Inside `krucible web` or `krucible chat`, type `/` to trigger guided analyst workflows:

| Command | When to use it |
| --- | --- |
| `/krucible-ingest` | Check formatting, read Excel/CSV/PDF files, or import an Obsidian folder into your case workspace |
| `/krucible-reconcile` | Match duplicate SKU/vendor names, review conflicting figures side by side, and inspect risk scores |
| `/krucible-verify` | Evaluate a business claim as **`SUPPORTED`**, **`REFUTED`**, or **`UNKNOWN`** with exact source citations |
| `/krucible-audit` | Run a safe "what-if" scenario check without modifying your underlying records |
| `/krucible-brief` | Generate a sign-off-ready Markdown decision brief or export it straight to Obsidian |
| `/krucible-erp` | Connect, verify, and pull read-only data from any of the 11 supported ERP systems |

## Analyst Guides by Topic

- **[Excel, PDFs & Messy Tables →](/analysts/spreadsheets-and-pdfs)** — multi-tab Excel formulas, structured PDF tables, scanned invoices, and automatic file health checks
- **[11 Read-Only ERP Integrations →](/analysts/erp-integrations)** — pull POs, invoices, goods receipts, suppliers, and inventory from SAP, NetSuite, Dynamics 365, Oracle, Odoo, Salesforce, and more
- **[AI Providers & Local Models →](/analysts/providers-and-models)** — sign in with ChatGPT, Claude, Gemini, or OpenRouter, or keep sensitive files completely offline with built-in local models
- **[Step-by-Step Playbooks →](/playbooks/)** — four hands-on operational walkthroughs across supply chain, AP, procurement, and ERP reconciliation
- **[Contextual Intelligence (:8083) Workspace →](/analysts/contextual-intelligence)** — visually inspect connected records, discrepancies, and citations in your browser
- **[Obsidian Decision Vault Plugin →](/analysts/obsidian)** — fact-check working notes inline with cited callouts
- **[Read-Only Ops Channels (Slack / Discord) →](/analysts/channels)** — let teammates ask routine shipment and invoice questions safely without exposing files or ERP credentials
