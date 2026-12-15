---
layout: home
title: Krucible | Local-First Decision Support for Messy Data
titleTemplate: false
description: Forge disparate spreadsheets, PDFs, 11 ERPs, and workspace feeds into verifiable .kgraph decision agents with proof traces. Replaces fragile RAG and cloud-locked enterprise platforms.

hero:
  name: Krucible
  text: Local-First Decision Support for Messy Data
  tagline: A dedicated operational decision harness where analysts and AI agents turn messy spreadsheets, scanned PDFs, 11 ERP systems, and workspace feeds into reconciled .kgraph models and walkable proof traces — in one self-contained install.
  image:
    src: /images/logo/krucible-logo.jpg
    alt: Krucible Logo
  actions:
    - theme: brand
      text: How It Works
      link: /how-it-works
    - theme: alt
      text: Pre-Done Playbooks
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
  - title: Pre-Enabled Excel, PDF & Messy-Table Loaders
    details: Ships tuned out of the box for operational data — Excel Formula Graph, Tabula PDF tables, AUTO scanned-document routing, table-aware chunking, and CSV/JSONL schema profiling — with coding-only tools pre-disabled.
    link: /analysts/spreadsheets-and-pdfs
    linkText: Spreadsheets & PDFs guide
  - title: 11 Read-Only ERP Integrations
    details: Connect SAP NetWeaver, OData V4, Dynamics 365 F&O, NetSuite, Odoo 19, Salesforce, Oracle Fusion, Oracle EBS, JD Edwards, Infor Mongoose, and Acumatica locally with fail-closed validation and zero secrets in chat.
    link: /analysts/erp-integrations
    linkText: 11 ERP connectors guide
  - title: Pre-Done Operational Decision Playbooks
    details: Load worked SKU Cold-Chain, AP 3-Way Match, or Tariff Waiver cases in one click — complete with real messy spreadsheets, alias drift, source conflicts, fuzzy types, and walkable proof traces.
    link: /playbooks/
    linkText: Explore step-by-step playbooks
  - title: Multi-Hop Proof Traces (SUPPORTED / REFUTED / UNKNOWN)
    details: Verify operational claims across spreadsheets, PDFs, and ERPs with derivation traces citing exact source rows, fired rules, conflicting records, counterfactual what-if checks, and missing-data gaps.
    link: /concepts/verification-and-proof-traces
    linkText: Verification & proof traces
  - title: Obsidian Decision Vault Plugin & Ops Channels
    details: Connect Obsidian directly over ACP v1 to verify selections inline as callout proof traces, sync Markdown notes to Fact Sheets, or expose read-only verification to allowlisted Slack & Discord channels.
    link: /analysts/obsidian
    linkText: Obsidian plugin & ops channels
  - title: Agent-Native Runtime (27 MCP Tools + Contextual Intelligence)
    details: Work in Krucible's built-in browser workbench, terminal, or Contextual Intelligence (:8083) with local models or any frontier AI provider — or plug Krucible into Claude Code, Codex, OpenCode, or custom agents over MCP.
    link: /developers/
    linkText: Developer & MCP docs
---

<InstallWidget />

<div class="vp-doc" style="max-width: 820px; margin: 0 auto 48px;">

## Why a dedicated decision harness (not just RAG or cloud BI)

Ordinary document chat grabs a handful of similar paragraphs and asks a model to guess — so conflicting supplier spreadsheets disappear into prose, scanned invoice tables lose their columns, and multi-hop operational rules silently break. Closed enterprise decision platforms solve the modeling side only by locking your data inside a cloud warehouse behind sales-led contracts.

**Krucible is a local-first decision support harness built for messy operational data:**

| Pillar of the harness | What Krucible runs deterministically | What your analysts & AI agents experience |
| --- | --- | --- |
| **1. Messy-Data Intake & Loaders** | Pre-enabled **Excel Formula Graph** (`.xlsx`/`.xls`/`.xlsm`), **Tabula** structured PDF tables, **AUTO** scanned-PDF routing, `table-aware` chunking, and tabular schema profiling | Drop real workbooks, vendor bulletins, and ERP exports without writing glue scripts — formulas, cells, and scanned tables stay structured |
| **2. Entity Reconciliation & Fuzzy Types** | Alias clustering (`APEX IND. SUPP. LLC` ↔ `Apex Industrial Supply Inc`), explicit source conflict tables, and graded fuzzy ontologies (`ColdChainEligible: 0.88`) | Disagreements surface side-by-side with exact source citations instead of getting silently averaged or overwritten |
| **3. Multi-Hop Proof Traces & Counterfactuals** | Formal `SUPPORTED` / `REFUTED` / `UNKNOWN` verdicts, step-by-step derivation traces, missing-data gap detection, and isolated "what-if" counterfactual simulations | Every answer shows *which rows and rules proved it* — and refuses to guess when a required signature or receipt is missing |
| **4. Bring-Your-Own ERP, Vault & Agent** | 27 bundled MCP tools, 11 read-only ERP profiles, Contextual Intelligence (`:8083`), Obsidian ACP v1 plugin, read-only Slack/Discord channels, and local or cloud AI providers | Run on your own laptop or VPC, switch models anytime, and serve verified facts to external agents over MCP |

---

## How Krucible works: what a typical decision loop looks like

Every investigation — whether a 5-minute invoice check or a cross-warehouse fulfillment audit — follows the same grounded, auditable rhythm:

```text
  1. Stage & Profile          2. Reconcile & Verify (repeat per claim)
  ┌──────────────────────┐    ┌───────────────────────────────────────────┐
  │ krucible web         │    │ /krucible-reconcile · /krucible-verify    │
  │ /krucible-ingest     ├───►│   → Cluster aliases & flag conflicts      │
  │ /krucible-erp        │    │   → Check crisp + fuzzy types (.kgraph)   │
  └──────────────────────┘    │   → Return SUPPORTED / REFUTED / UNKNOWN  │
                              └───────────────┬───────────────▲───────────┘
                                              │               │
                      ┌───────────────────────▼─────┐   ┌─────┴─────────────────────┐
                      │ 3. What-If Counterfactual   │   │ 4. Ship Decision Brief    │
                      │ /krucible-audit             │   │ /krucible-brief           │
                      │ Test mitigations safely     │   │ Export Markdown, Obsidian │
                      │ without mutating baseline   │   │ callout, or .kgraph       │
                      └─────────────────────────────┘   └───────────────────────────┘
```

- **Stage messy inputs first (`/krucible-ingest`, `/krucible-erp`):** Profile CSV/Excel files, crawl scanned PDFs with `AUTO` routing, sync an Obsidian folder, or pull read-only records from any of the 11 supported ERP connectors.
- **Reconcile disagreements explicitly (`/krucible-reconcile`):** Inspect alias clusters, open conflicts, and fuzzy type scores in the browser **Conflicts & Fuzzy Types** panel before trusting any summary.
- **Verify & simulate safely (`/krucible-verify`, `/krucible-audit`):** Ask concrete operational questions and inspect the full proof trace — then run isolated *"what-if?"* checks without altering baseline records.
- **Ship auditable briefs (`/krucible-brief`):** Export a cited Markdown brief, push inline callouts to your **Obsidian vault**, or share read-only answers in allowlisted Slack/Discord channels.

- **Full step-by-step loop:** [How Krucible Works](/how-it-works) · [Analyst Guide](/analysts/) · [Pre-Done Playbooks](/playbooks/)

---

## How Krucible organizes messy operational evidence (at a glance)

Instead of dumping spreadsheets, PDFs, emails, and ERP exports into one flat vector bucket, Krucible separates intake, reconciliation, verification, and presentation into five clear layers:

| Workspace layer | What lives here | Why it helps ops & analyst teams |
| --- | --- | --- |
| **1. Messy-Data Intake** *(Loaders & Profiler)* | Excel formula graphs, Tabula & scanned PDF tables, CSV/JSONL profiles, and 11 read-only ERP feeds | Catches mixed currencies, whitespace drift, broken headers, and scanned tables *before* facts enter the graph |
| **2. Fact Sheets & Entity Graph** *(Portable `.kgraph`)* | Reconciled entities, normalized aliases, source citations, and typed operational relations | Keeps every fact tied to its exact file, sheet, row, or ERP record across sessions and model switches |
| **3. Conflict Register & Fuzzy Types** | Open source disagreements (`StandardShip` vs `2-8C ColdChain`) and graded scores (`FulfillmentAtRisk: 0.96`) | Forces explicit analyst resolution with an audit note instead of letting an AI silently pick a side |
| **4. Proof Traces & Counterfactuals** | `SUPPORTED` / `REFUTED` / `UNKNOWN` derivations, missing-data gaps, and isolated mitigation tests | Proves *why* a decision holds — and clearly says `UNKNOWN` when evidence is incomplete |
| **5. Pre-Enabled Profile & Models** | Curated messy-data component toggles (`builtin.code` off; Excel/PDF/ERP on) and local/cloud model presets | Works out of the box for messy ops data without manual setup; inspect or toggle anytime via `krucible profile` |

- **Plain-English guide:** [Excel, PDFs & Messy Tables](/analysts/spreadsheets-and-pdfs) · [AI Providers & Local Models](/analysts/providers-and-models)
- **Under-the-hood engineering:** [Component Profile & Loaders](/concepts/component-profile) · [Verification & Proof Traces](/concepts/verification-and-proof-traces)

---

## Real-world operational moments Krucible handles for you

### 1. Cold-chain SKU fulfillment & warehouse mismatch
> *"Is `HolidayBox-12` actually safe to ship next week? The legacy storefront CSV says `SKU-4410` is `StandardShip`, but AlpineFoods sent a Q4 cold-chain bulletin and our northeast warehouse is ambient-only."*

Load the bundled `sku-cold-chain-fulfillment` playbook (or drop your own CSVs and supplier notes). Krucible flags the `StandardShip` vs `2-8C ColdChain` conflict, assigns `FulfillmentAtRisk: 0.96`, proves the `SUPPORTED` risk trace across four files, and lets you test *"What if `SKU-4410` moves to `WH-MW-04`?"* before touching inventory. — **[Playbook 1: SKU Cold-Chain Fulfillment](/playbooks/sku-cold-chain)**

### 2. Accounts Payable 3-way match across invoices, POs & ERP receipts
> *"Can we auto-approve `INV-8841` from `APEX IND. SUPP. LLC` for `$7,100.00`? Check `PO-4402` and `GR-9012`."*

Krucible reconciles `APEX IND. SUPP. LLC` ↔ `Apex Industrial Supply Inc`, catches both the `$142.00` vs `$128.00` unit-price jump (+10.94%) and the `50` billed vs `42` undamaged units received, returns **`REFUTED` (98%)**, and pinpoints the exact missing vendor credit memo or amended PO. — **[Playbook 2: AP Invoice 3-Way Match](/playbooks/invoice-three-way-match)**

### 3. Refusing to guess when a contract waiver lacks sign-off
> *"The account manager emailed a 5% tariff cap for `ORD-7719`, but the revised tariff schedule shows 18% and MSA Section 7.4 requires VP Procurement countersignature above 10%."*

Instead of hallucinating approval, Krucible surfaces the `18.0%` vs `5.0%` conflict, returns **`UNKNOWN` (52%)**, and lists the missing VP Procurement countersigned addendum as an explicit gap blocking release. — **[Playbook 3: Vendor Tariff & Waiver Audit](/playbooks/tariff-contract-audit)**

### 4. Reconciling live read-only ERP feeds against local spreadsheets
> *"Pull open purchase orders and goods receipts from SAP NetWeaver or NetSuite, join them against our vendor Excel workbooks, and flag every price or delivery variance."*

Configure owner-private credentials once via `krucible erp auth` (zero secrets ever enter chat or logs), plan a bounded read-only crawl across any of 11 ERP systems, and cross-check ERP records directly against local workbooks and PDFs in one `.kgraph` workspace. — **[Playbook 4: Live Read-Only ERP Reconciliation](/playbooks/erp-live-reconciliation)** · **[11 ERP Integrations](/analysts/erp-integrations)**

### 5. Verifying operational notes inline inside Obsidian
> *"Highlight a claim in my weekly ops review note in Obsidian and drop a cited `SUPPORTED` / `REFUTED` / `UNKNOWN` callout right below it."*

Install the bundled **Krucible Obsidian Decision Vault** plugin (downloadable straight from this site). Select any claim in Obsidian, run **Verify Selection with Krucible**, and insert a formatted Markdown callout with verdict, confidence, source rows, and open conflicts over local ACP v1. — **[Obsidian Decision Vault Plugin](/analysts/obsidian)**

### 6. Safe read-only verification in Slack & Discord ops channels
> *"Let fulfillment managers ask `#ops-triage` whether a shipment is blocked — without giving a chat bot shell access, file write access, or ERP credentials."*

Krucible's pre-built `krucible-ops-channel` policy restricts channel agents to read-only verification tools and allowlisted channels, returning cited verdicts and open conflict IDs while keeping raw credentials and write tools locked down. — **[Read-Only Ops Channels](/analysts/channels)**

---

## How Krucible compares

| Category | Examples | What They Do | How Krucible Differs |
| --- | --- | --- | --- |
| **Decision Intelligence Platforms** | Quantexa, Aera Technology, RelationalAI, Palantir AIP, Tellius | Enterprise semantic models, operational ontologies, and decision agents over cloud warehouses. | Closed-source, sales-led, cloud-locked. Krucible is **Apache-2.0, local-first, and portable** (`.kgraph` files on your own hardware or VPC). |
| **Agentic Document Parsers** | Reducto, Extend, LlamaParse | Extract tables, PDFs, and scans into Markdown or typed JSON via cloud APIs. | Stop at extraction. Krucible carries data through **entity reconciliation, fuzzy types, conflict gates, multi-hop reasoning, and proof traces**. |
| **AI-Native MDM & Knowledge Graphs** | Tamr, Senzing, Stardog | Deduplicate enterprise records into golden records or semantic graph layers. | Heavy enterprise rollouts. Krucible ships as a **downloadable agent harness** with pre-done playbooks, 11 ERP connectors, Obsidian integration, and MCP tools. |
| **Coding & Personal Harnesses** | Claude Code, Codex, OpenCode, Hermes, Kompile | Software engineering loops, repo editing, and personal task automation. | Built for code and chat, not reconciling messy multi-source ops data. Krucible plugs into them over **MCP** whenever they need verified operational facts. |

---

## Three focused harnesses on one shared open-source foundation

| Harness | Focus | Repository & Surface |
| --- | --- | --- |
| **[Kompile](https://getkompile.github.io/kompile/)** | **Coding-agent workbench** for developers running Claude Code, Codex, OpenCode, Hermes, and local models across peers. | `GetKompile/kompile` · CLI, Web Harness (`:8081`), Coding Tools (`:8084`) |
| **Krucible** *(this site)* | **Decision support harness** for reconciling messy disparate data sources into verifiable `.kgraph` models and proof traces. | `GetKompile/krucible-harness` · Decision Workbench, Contextual Intelligence (`:8083`), Obsidian Plugin |
| **[Elthoria](https://elthoria-ai.github.io/elthoria-harness/)** | **Interactive world and game harness** built on the same isolated Kompile spin architecture. | `elthoria-ai/elthoria-harness` · TTRPG Engine, Tactical/Hex Boards, Foundry VTT Plugin |

---

## Next steps for Analysts & Ops Teams

1. **[Start Here: Analyst Guide](/analysts/)** — 3-minute launch and the six everyday `/krucible-*` slash skills.
2. **[Excel, PDFs & Messy Tables](/analysts/spreadsheets-and-pdfs)** — how Krucible's pre-enabled formula graph, Tabula, AUTO scanned-PDF routing, and tabular profiler handle ugly operational files.
3. **[11 Read-Only ERP Integrations](/analysts/erp-integrations)** — connect SAP, OData V4, Dynamics 365, NetSuite, Odoo, Salesforce, Oracle Fusion/EBS, JD Edwards, Infor Mongoose, and Acumatica safely.
4. **[AI Providers & Local Models](/analysts/providers-and-models)** — sign in with ChatGPT, Claude, Gemini, OpenRouter, or run Krucible's pre-wired local retrieval and document models offline.
5. **[Contextual Intelligence (:8083)](/analysts/contextual-intelligence)** — explore Fact Sheets, interactive graphs, ontologies, and visual crawl pipelines in the browser.
6. **[Obsidian Decision Vault Plugin](/analysts/obsidian)** — download the packaged plugin and verify operational notes inline with proof-trace callouts.
7. **[Step-by-Step Playbooks](/playbooks/)** — four hands-on walkthroughs covering Cold-Chain Fulfillment, AP 3-Way Match, Tariff Waiver Audits, and Live ERP Reconciliation.

---

## Building, hosting, or integrating with Krucible?

The site leads with operational decision support for analysts and ops teams, with a dedicated **[For Developers](/developers/)** track covering:

- **[Developer Overview & Architecture](/developers/)** — standalone `krucible-domain` & `krucible-mcp-server` module map, Kompile spin packaging, and zero-Angular TypeScript SDK + web panels
- **[Component Profile & Messy-Data Loaders](/concepts/component-profile)** — managed config files (`krucible-profile.json`, `processing-route-config.json`, `graph-extraction-config.json`, `crawl-presets.json`, `model-presets.json`) and live component toggling
- **[Verification & Proof Traces Deep Dive](/concepts/verification-and-proof-traces)** — `SUPPORTED`/`REFUTED`/`UNKNOWN` verdict semantics, alias normalization, conflict gating, and counterfactual isolation
- **[27 Bundled MCP Tools & HTTP API](/reference/mcp-tools)** — complete stdio JSON-RPC 2.0 tool contracts, 6 resources, 5 prompts, and localhost domain proxy routes
- **[CLI, Launcher & Upstream Kompile](/reference/cli-and-launcher)** — `krucible` subcommands, headless automation, installation options, and **[Upstream Kompile Docs ↗](https://getkompile.github.io/kompile/)**

</div>
