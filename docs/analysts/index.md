# Start Here — Analyst & Operations Guide

Welcome to **Krucible**. If your week involves cleaning up a large product catalog, matching thousands of parts or SKUs across supplier spreadsheets, or reconciling scanned vendor PDFs, ERP exports, and policy exceptions, you can run your first citation-backed review in under 3 minutes.

*(First time here? Skim **[Key Concepts in Plain English →](/analysts/key-concepts)** to see how Krucible handles source folders, category trees, conflicts, and saved catalog files.)*

---

## Try a Built-In SKU Catalog Case in 60 Seconds

1. Open the Krucible browser workbench:
   ```bash
   krucible web --open-browser
   ```
2. Open the **Playbooks & `.kgraph`** tab on the right-hand panel and click **Load Playbook** on **SKU Catalog & Cold-Chain Fulfillment Reconciliation** (or ask in chat: *"Load the `sku-cold-chain-fulfillment` playbook and walk me through the open conflict"*).
3. Open **Verdicts & Proof Traces** to see the **`SUPPORTED`** citation trail linking bundle `HolidayBox-12` → component `SKU-4410` → ambient warehouse `WH-NE-02` and the `AlpineFoods` port delay.
4. Open **Conflicts & Fuzzy Types** to review the disagreement between `StandardShip` and `2-8C ColdChain` side by side, then click **Accept** on the authoritative Q4 supplier bulletin to log your call in the audit trail.
5. Test a fix safely in chat without changing baseline numbers: *"Run a what-if check: what happens to `HolidayBox-12` if we relocate `SKU-4410` stock to cold-chain warehouse `WH-MW-04`?"*

---

## Six Everyday Analyst Shortcuts

Inside `krucible web` or `krucible chat`, you can ask questions in plain English — or type `/` to trigger one of six guided workflows:

| Shortcut | When to use it |
| --- | --- |
| `/krucible-ingest` | Run a file health check and bring Excel workbooks, CSV catalogs, PDFs, or an Obsidian folder into your project |
| `/krucible-reconcile` | Match duplicate SKU, part, or vendor names, review conflicting figures side by side, and inspect borderline risk scores |
| `/krucible-verify` | Check a catalog or business claim as **`SUPPORTED`**, **`REFUTED`**, or **`UNKNOWN`** with exact cell, row, and page citations |
| `/krucible-audit` | Run a safe "what-if" scenario test without changing your baseline records |
| `/krucible-brief` | Generate a sign-off-ready Markdown summary or export it straight to Obsidian |
| `/krucible-erp` | Connect, preview, and pull read-only records from any of the 11 supported ERP systems |

---

## Analyst Guides by Topic

- **[Key Concepts in Plain English →](/analysts/key-concepts)** — source folders, name matching, category trees, confidence scores, conflicts, and saved `.kgraph` catalogs
- **[Excel, PDFs & Messy Tables →](/analysts/spreadsheets-and-pdfs)** — multi-tab SKU price books, BOMs, scanned invoices, and automatic file health checks
- **[11 Read-Only ERP Integrations →](/analysts/erp-integrations)** — pull products, parts, POs, invoices, goods receipts, and inventory safely from SAP, NetSuite, Dynamics 365, Oracle, Odoo, Salesforce, and more
- **[AI Providers & Local Models →](/analysts/providers-and-models)** — sign in with ChatGPT, Claude, Gemini, or OpenRouter, or keep confidential data completely offline with built-in local models
- **[Step-by-Step Playbooks →](/playbooks/)** — four hands-on walkthroughs across SKU cold-chain, AP 3-way match, tariff waivers, and ERP reconciliation
- **[Operational Recommendations & Benchmarks by Domain →](/concepts/benchmarks-by-domain#operational-recommendations)** — which intake preset and verification mode to choose for spreadsheets, multi-file audits, contracts, and long binders (with full benchmark scope disclaimers)
- **[Visual Catalog Explorer →](/analysts/contextual-intelligence)** — visually browse connected SKUs, parts, vendors, conflicts, and citations in your browser
- **[Obsidian Notes Plugin →](/analysts/obsidian)** — fact-check working notes inline with cited callouts
- **[Read-Only Team Chat (Slack / Discord) →](/analysts/channels)** — let teammates ask routine catalog, shipment, and invoice questions safely without exposing files or ERP logins
