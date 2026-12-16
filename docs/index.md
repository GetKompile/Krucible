---
layout: home
title: Krucible | Audit-Ready Decision Support for Messy Operational Data
titleTemplate: false
description: Turn conflicting spreadsheets, scanned PDFs, emails, and live ERP exports into audit-ready answers where every conclusion cites the exact cell, row, or page — right on your own machine.

hero:
  name: Krucible
  text: Audit-Ready Answers From Messy Operational Data
  tagline: Reconcile conflicting Excel workbooks, scanned invoices, supplier emails, and live ERP data into clear, citation-backed decisions — without cleaning files by hand or moving data into a cloud warehouse.
  image:
    src: /images/logo/krucible-logo.jpg
    alt: Krucible Logo
  actions:
    - theme: brand
      text: How It Works
      link: /how-it-works
    - theme: alt
      text: Try a Real Case
      link: /playbooks/
    - theme: alt
      text: 11 ERP Connectors
      link: /analysts/erp-integrations
    - theme: alt
      text: Analyst Guide
      link: /analysts/
    - theme: alt
      text: For Developers
      link: /developers/

features:
  - title: Works With Real Excel Workbooks & Scanned PDFs
    details: Drop multi-tab spreadsheets with formulas, scanned vendor invoices, tariff schedules, and messy CSV exports straight in. Krucible keeps cells, tables, and formulas intact and flags mixed currencies or duplicate IDs before analysis begins.
    link: /analysts/spreadsheets-and-pdfs
    linkText: Spreadsheets & PDFs guide
  - title: Direct Read-Only Connections to 11 ERPs
    details: Pull live purchase orders, invoices, goods receipts, suppliers, and inventory from SAP, NetSuite, Dynamics 365, Oracle Fusion/EBS, Odoo, Salesforce, JD Edwards, Infor, Acumatica, or OData — strictly read-only, with credentials kept private on your machine.
    link: /analysts/erp-integrations
    linkText: 11 ERP connectors guide
  - title: Audit-Ready Verdicts That Refuse to Guess
    details: Every business question resolves to SUPPORTED, REFUTED, or UNKNOWN with exact cell, row, and page citations. When a required sign-off or credit memo is missing, Krucible tells you what is missing instead of making up an answer.
    link: /concepts/verification-and-proof-traces
    linkText: How verdicts & proof traces work
  - title: Side-by-Side Discrepancy Review & What-If Checks
    details: Automatically match inconsistent vendor or SKU names across files, review conflicting figures side by side with an audit trail, and test "what-if" scenarios (like moving stock or adjusting an invoice) before committing to a change.
    link: /playbooks/
    linkText: Explore step-by-step playbooks
  - title: Verify Notes in Obsidian & Answer Ops Questions in Chat
    details: Highlight any claim in your Obsidian working notes to insert a cited verification callout, or let teammates ask routine shipment and invoice questions in Slack or Discord without exposing source files or ERP logins.
    link: /analysts/obsidian
    linkText: Obsidian & ops channels
  - title: Visual Workspace, Private Local AI, or Your Existing Models
    details: Work in a clean browser workspace, explore connected records visually, and use ChatGPT, Claude, Gemini, or built-in local models that keep sensitive financial and supplier data completely offline on your own hardware.
    link: /analysts/providers-and-models
    linkText: AI providers & local models
---

<InstallWidget />

<div class="vp-doc" style="max-width: 820px; margin: 0 auto 48px;">

## Why analysts use Krucible instead of generic AI chat or cloud BI

Generic AI chat tools flatten spreadsheets into plain text, lose column headers on scanned invoices, and guess when two files disagree — leaving you to double-check every number by hand anyway. Traditional enterprise decision platforms solve the modeling problem only after months of warehouse migrations and IT projects.

**Krucible is a local-first workbench built for the messy reality on an analyst's desk:**

| What breaks today | What Krucible does automatically | What you walk away with |
| --- | --- | --- |
| **Messy files require hours of cleanup** | Reads multi-tab Excel workbooks (formulas and sheet coordinates intact), extracts multi-column PDF tables, OCRs scanned documents, and flags mixed currencies, blank fields, and duplicate IDs up front | Drop real vendor exports, invoices, and bulletins straight in without writing scripts or reformatting spreadsheets first |
| **Names don't match & files contradict each other** | Groups vendor and SKU spelling variations (`APEX IND. SUPP. LLC` ↔ `Apex Industrial Supply Inc`), puts conflicting numbers side by side, and scores borderline risk cases transparently | Every discrepancy stays visible until you choose the authoritative record and leave an audit note — nothing gets silently overwritten |
| **AI answers can't survive a review meeting** | Evaluates questions across all linked files into **`SUPPORTED`**, **`REFUTED`**, or **`UNKNOWN`**, cites every source row and policy clause, lists missing approvals, and supports safe "what-if" checks | Answers you can defend to Finance, Legal, or Ops leadership — and an honest `UNKNOWN` hold when a required sign-off is missing |
| **Live data is trapped in ERPs & notes** | Connects read-only to 11 ERP systems, pairs with a visual graph workspace (`:8083`), verifies claims inside Obsidian, answers questions in Slack/Discord, and runs with cloud or offline local models | Everything stays on your laptop or private server in portable `.kgraph` files — no cloud warehouse migration required |

---

## How an investigation works from start to finish

Whether you are clearing a disputed invoice in five minutes or auditing seasonal fulfillment risk across four warehouses, every review follows the same four-step analyst workflow:

```text
  1. Gather Your Files        2. Reconcile & Verify (per question)
  ┌──────────────────────┐    ┌───────────────────────────────────────────┐
  │ krucible web         │    │ /krucible-reconcile · /krucible-verify    │
  │ /krucible-ingest     ├───►│   → Match vendor & SKU name variations    │
  │ /krucible-erp        │    │   → Review conflicting numbers side-by-side│
  └──────────────────────┘    │   → Get SUPPORTED / REFUTED / UNKNOWN     │
                              └───────────────┬───────────────▲───────────┘
                                              │               │
                      ┌───────────────────────▼─────┐   ┌─────┴─────────────────────┐
                      │ 3. Test "What-If" Options   │   │ 4. Share Decision Brief   │
                      │ /krucible-audit             │   │ /krucible-brief           │
                      │ Check fixes safely without  │   │ Export cited Markdown,    │
                      │ changing your baseline data │   │ Obsidian note, or .kgraph │
                      └─────────────────────────────┘   └───────────────────────────┘
```

- **1. Gather your files (`/krucible-ingest`, `/krucible-erp`):** Drop Excel workbooks, CSVs, scanned PDFs, emails, or notes into your workspace — or pull a read-only snapshot from any of 11 ERP systems. Krucible flags formatting and currency issues before analysis starts.
- **2. Reconcile discrepancies (`/krucible-reconcile`):** Review matched vendor/SKU names, inspect conflicting values side by side, and mark which source is authoritative with a short note for the audit trail.
- **3. Verify claims & test "what-if" options (`/krucible-verify`, `/krucible-audit`):** Ask concrete business questions, inspect the cited evidence chain, and test corrective options (like relocating stock or crediting damaged units) without changing your underlying records.
- **4. Export an audit-ready brief (`/krucible-brief`):** Produce a clean Markdown decision brief with full citations, save it directly into **Obsidian**, or let teammates query verified findings in read-only Slack/Discord channels.

- **Full step-by-step loop:** [How Krucible Works](/how-it-works) · [Analyst Guide](/analysts/) · [Step-by-Step Playbooks](/playbooks/)

---

## How Krucible keeps evidence organized and auditable

Instead of tossing spreadsheets, PDFs, emails, and ERP exports into one unstructured pile, Krucible separates your investigation into five clear workspace layers:

| Workspace layer | What it keeps track of | Why it matters in a review |
| --- | --- | --- |
| **1. Smart File Intake** | Multi-tab Excel formulas, structured PDF tables, scanned documents, CSV health checks, and read-only ERP snapshots | Catches mixed currencies, duplicate IDs, and unreadable scans *before* bad data skews your numbers |
| **2. Linked Evidence Base** *(Portable `.kgraph`)* | Canonical vendors, SKUs, orders, invoices, contracts, and the exact relationships linking them | Every fact stays tied to its exact workbook, sheet, row, PDF page, or ERP record — even if you switch AI models |
| **3. Discrepancy & Risk Register** | Side-by-side source disagreements (e.g., `StandardShip` vs `2-8C ColdChain`) and graded risk flags (e.g., `FulfillmentAtRisk: 96%`) | Surfaces edge cases and conflicts explicitly so an analyst signs off on the call instead of letting AI guess |
| **4. Citations & What-If Sandbox** | `SUPPORTED` / `REFUTED` / `UNKNOWN` verdicts, step-by-step source citations, missing-approval lists, and isolated scenario tests | Shows *why* a decision holds, calls out missing paperwork, and lets you test fixes safely |
| **5. Ready-to-Work Analyst Setup** | Operational loaders pre-enabled out of the box, software-coding clutter turned off, and your choice of cloud or offline local AI | Ready for analyst work in minutes without manual tuning; inspect or adjust anytime via `krucible profile` |

- **Analyst guides:** [Excel, PDFs & Messy Tables](/analysts/spreadsheets-and-pdfs) · [AI Providers & Local Models](/analysts/providers-and-models)
- **Technical deep dives:** [Component Profile & Loaders](/concepts/component-profile) · [Verification & Proof Traces](/concepts/verification-and-proof-traces)

---

## Real analyst use cases Krucible handles out of the box

### 1. Supply Chain & Fulfillment: Catching Cold-Chain Compliance Risk Before Shipping
> *"Our holiday bundle `HolidayBox-12` ships next week. The legacy storefront export still lists `SKU-4410` as standard shipping, but our supplier just sent a Q4 cold-chain notice and all current stock sits in an ambient warehouse. Is it actually safe to ship?"*

Drop your catalog CSV, supplier bulletin, warehouse inventory sheet, and port-delay email into Krucible (or try the built-in case in one click). Krucible flags the `StandardShip` vs `2-8C ColdChain` conflict, traces the risk across all four files to a **`SUPPORTED` (96%)** compliance hold, and lets you run a safe *"What if we transfer stock to our cold-chain warehouse?"* check before moving a single pallet. — **[Playbook 1: SKU Cold-Chain Fulfillment](/playbooks/sku-cold-chain)**

### 2. Finance & Accounts Payable: Automated 3-Way Match Across Invoices, POs & Receipts
> *"Should AP release payment on invoice `INV-8841` from `APEX IND. SUPP. LLC` for `$7,100.00`, or does it disagree with `PO-4402` and receiving report `GR-9012`?"*

Krucible recognizes that `APEX IND. SUPP. LLC` and `Apex Industrial Supply Inc` are the same supplier, catches both the `$142.00` vs `$128.00` unit-price overage (+10.94%) and the `50` billed vs `42` undamaged units received, blocks auto-approval with **`REFUTED` (98%)**, and drafts a dispute summary listing the exact credit memo or amended PO required to release payment. — **[Playbook 2: AP Invoice 3-Way Match](/playbooks/invoice-three-way-match)**

### 3. Procurement & Trade Compliance: Holding Approvals When Sign-Off Is Missing
> *"The account manager emailed a 5% tariff cap for order `ORD-7719`, but the revised tariff schedule is 18% and our Master Supplier Agreement requires VP Procurement countersignature for anything over 10%. Can we approve this?"*

Instead of guessing yes from an informal email, Krucible surfaces the `18.0%` vs `5.0%` conflict against MSA Section 7.4, returns **`UNKNOWN` (52%)**, and lists the exact missing document — a VP Procurement countersigned addendum — needed before procurement can clear the order. — **[Playbook 3: Vendor Tariff & Waiver Audit](/playbooks/tariff-contract-audit)**

### 4. Operations & ERP Analysts: Cross-Checking Live ERP Data Against Local Spreadsheets
> *"Pull open purchase orders and goods receipts from SAP or NetSuite, reconcile them against our suppliers' Excel price lists and scanned invoices, and show every price or quantity mismatch."*

Save a read-only ERP login privately on your own machine (it never appears in chat or shared logs), pull a bounded snapshot from any of 11 ERP systems, and cross-check live ERP records directly against local workbooks and PDFs in a single workspace. — **[Playbook 4: Live Read-Only ERP Reconciliation](/playbooks/erp-live-reconciliation)** · **[11 ERP Integrations](/analysts/erp-integrations)**

### 5. Research & Ops Leads: Fact-Checking Working Notes Directly Inside Obsidian
> *"While writing my weekly operations review in Obsidian, I want to highlight a claim and drop a cited verification block right underneath it — showing whether the data supports it and which files disagree."*

Install the bundled **Krucible Obsidian Decision Vault** plugin. Highlight any claim in your note, run **Verify selected claim in Krucible**, and insert a clean Markdown callout showing the verdict (`SUPPORTED` / `REFUTED` / `UNKNOWN`), confidence, source citations, and open discrepancies. — **[Obsidian Decision Vault Plugin](/analysts/obsidian)**

### 6. Operations Teams: Self-Service Q&A in Slack & Discord Without Risk
> *"Let warehouse and finance managers ask `#ops-triage` why an invoice is on hold or whether a bundle is cleared to ship — without giving a chat bot access to edit files or touch ERP credentials."*

Connect Krucible's read-only ops channel mode to allowlisted Slack or Discord channels. Teammates get instant, citation-backed answers and conflict summaries while raw source files, ERP credentials, and approval changes stay strictly locked inside the analyst's workspace. — **[Read-Only Ops Channels](/analysts/channels)**

---

## How Krucible compares

| Category | Examples | What They Do | How Krucible Differs |
| --- | --- | --- | --- |
| **Enterprise Decision Platforms** | Quantexa, Aera Technology, RelationalAI, Palantir AIP, Tellius | Build semantic models and decision workflows on top of centralized cloud data warehouses. | Closed-source, sales-led, and require major IT/warehouse projects. Krucible is **Apache-2.0, local-first, and ready in minutes** on your own laptop or private server. |
| **Document Parsing APIs** | Reducto, Extend, LlamaParse | Convert PDFs and tables into Markdown or JSON via cloud APIs. | Stop once text is extracted. Krucible goes all the way through **name matching, side-by-side conflict review, multi-file verification, what-if checks, and cited briefs**. |
| **Enterprise MDM & Knowledge Graphs** | Tamr, Senzing, Stardog | Deduplicate enterprise records into master data hubs or graph databases. | Built for heavy enterprise IT rollouts. Krucible gives **analysts and ops teams** a ready-to-use workbench with real playbooks, 11 read-only ERP connectors, and Obsidian/chat integration. |
| **AI Coding & Chat Assistants** | Claude Code, Codex, OpenCode, Hermes, Kompile | Software engineering, code review, and general chat workflows. | Built for code and conversation, not auditing messy multi-source ops data. Krucible plugs into them whenever they need verified operational facts. |

---

## Three focused tools on one shared open-source foundation

| Product | Built For | Repository & Workspace |
| --- | --- | --- |
| **[Kompile](https://getkompile.github.io/kompile/)** | **Software engineers** running Claude Code, Codex, OpenCode, Hermes, and local coding models across machines. | `GetKompile/kompile` · CLI, Web Harness (`:8081`), Coding Tools (`:8084`) |
| **Krucible** *(this site)* | **Analysts & operations teams** turning messy spreadsheets, PDFs, emails, and ERP exports into audit-ready decisions with citations. | `GetKompile/Krucible` · Decision Workbench, Contextual Intelligence (`:8083`), Obsidian Plugin |
| **[Elthoria](https://elthoria-ai.github.io/elthoria-harness/)** | **Tabletop GMs & players** running living-world campaigns with deterministic rules and visual boards. | `elthoria-ai/elthoria-harness` · TTRPG Engine, Tactical/Hex Boards, Foundry VTT Plugin |

---

## Where to start (Analysts & Ops Teams)

1. **[Start Here: Analyst Guide](/analysts/)** — launch the workbench in 3 minutes and run your first verified decision brief.
2. **[Excel, PDFs & Messy Tables](/analysts/spreadsheets-and-pdfs)** — see how Krucible handles multi-tab formulas, scanned invoices, and inconsistent CSV exports.
3. **[11 Read-Only ERP Integrations](/analysts/erp-integrations)** — pull live POs, invoices, inventory, and vendor records safely from SAP, NetSuite, Dynamics 365, Oracle, Odoo, Salesforce, and more.
4. **[AI Providers & Local Models](/analysts/providers-and-models)** — sign in with ChatGPT, Claude, Gemini, or OpenRouter, or keep sensitive data completely offline with built-in local models.
5. **[Contextual Intelligence (:8083)](/analysts/contextual-intelligence)** — visually browse linked records, review discrepancies, and explore source citations in your browser.
6. **[Obsidian Decision Vault Plugin](/analysts/obsidian)** — download the plugin to fact-check working notes inline with cited callouts.
7. **[Step-by-Step Playbooks](/playbooks/)** — walk through four realistic cases: Cold-Chain Fulfillment, AP 3-Way Match, Tariff Waiver Audit, and Live ERP Reconciliation.

---

## Engineering, hosting, or integrating with Krucible?

The main guide above is written for analysts and operations teams. Visit the dedicated **[For Developers](/developers/)** track for technical architecture and integration references:

- **[Developer Overview & Architecture](/developers/)** — standalone module layout (`krucible-domain`, `krucible-mcp-server`), spin packaging, and web panels
- **[Component Profile & Messy-Data Loaders](/concepts/component-profile)** — managed configuration files (`krucible-profile.json`, `processing-route-config.json`, `graph-extraction-config.json`, `crawl-presets.json`, `model-presets.json`)
- **[Verification & Proof Traces Deep Dive](/concepts/verification-and-proof-traces)** — verdict semantics, alias normalization, conflict gating, and counterfactual isolation
- **[27 Bundled MCP Tools & HTTP API](/reference/mcp-tools)** — stdio JSON-RPC 2.0 tool contracts, resources, prompts, and localhost routes
- **[CLI, Launcher & Upstream Kompile](/reference/cli-and-launcher)** — CLI subcommands, headless automation, installation options, and **[Upstream Kompile Docs ↗](https://getkompile.github.io/kompile/)**

</div>
