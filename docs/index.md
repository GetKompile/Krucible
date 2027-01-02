---
layout: home
title: Krucible | Organize Messy Catalogs, Parts & Operational Data
titleTemplate: false
description: Turn messy product catalogs, thousands of SKUs and parts, supplier spreadsheets, scanned PDFs, and live ERP exports into clean, citation-backed answers — right on your own computer.

hero:
  name: Krucible
  text: Organize Messy Catalogs, Parts & Spreadsheets
  tagline: Pull together thousands of inconsistent SKUs, supplier price books, bills of materials, scanned invoices, and ERP exports into clear, citation-backed answers — without cleaning files by hand or migrating to a cloud warehouse.
  image:
    src: /images/logo/krucible-logo.jpg
    alt: Krucible Logo
  actions:
    - theme: brand
      text: Key Concepts
      link: /analysts/key-concepts
    - theme: alt
      text: How It Works
      link: /how-it-works
    - theme: alt
      text: Try a Real Case
      link: /playbooks/
    - theme: alt
      text: Analyst Guide
      link: /analysts/
    - theme: alt
      text: For Developers
      link: /developers/

features:
  - title: Built for Large Catalogs, Parts & SKUs
    details: Organize thousands of products, industrial parts, and assemblies across supplier sheets, storefront feeds, and warehouse exports — matching duplicate part numbers and grouping overlapping categories automatically.
    link: /analysts/key-concepts
    linkText: Key concepts in plain English
  - title: Real Excel Workbooks & Scanned PDFs
    details: Drop multi-tab spreadsheets with formulas, scanned vendor invoices, tariff schedules, and messy CSV exports straight in. Krucible keeps cells, headers, and tables intact and flags mixed currencies or duplicate IDs up front.
    link: /analysts/spreadsheets-and-pdfs
    linkText: Spreadsheets & PDFs guide
  - title: Side-by-Side Conflicts & What-If Checks
    details: When two files disagree on a price, spec, or shipping class, Krucible shows both rows side by side so you choose the authoritative record with a short audit note — and lets you test "what-if" fixes safely.
    link: /playbooks/
    linkText: Explore step-by-step playbooks
  - title: Answers That Cite Every Row & Refuse to Guess
    details: Every question resolves to SUPPORTED, REFUTED, or UNKNOWN with exact workbook, sheet, row, or PDF page citations. If a required approval or document is missing, Krucible tells you what is missing instead of guessing.
    link: /how-it-works
    linkText: How an investigation works
  - title: Read-Only Connections to 11 ERPs
    details: Pull live products, parts, purchase orders, invoices, receipts, and inventory from SAP, NetSuite, Dynamics 365, Oracle, Odoo, Salesforce, and more — strictly read-only, with logins kept private on your computer.
    link: /analysts/erp-integrations
    linkText: 11 ERP connectors guide
  - title: Visual Explorer, Obsidian & Private AI
    details: Browse linked items visually in your browser, fact-check notes inline inside Obsidian, and use ChatGPT, Claude, Gemini, or built-in offline local models so sensitive pricing and supplier data never leaves your machine.
    link: /analysts/providers-and-models
    linkText: AI providers & local models
---

<InstallWidget />

<div class="vp-doc" style="max-width: 820px; margin: 0 auto 48px;">

## Why analysts use Krucible instead of manual spreadsheets or generic AI chat

If you manage a **large product catalog**, **thousands of SKUs or parts**, or **supplier spreadsheets and invoices**, you know how quickly manual cleanup breaks down. Dropping those files into ordinary AI chat flattens multi-tab workbooks, loses column headers on scanned PDFs, and guesses when two files contradict each other — leaving you to double-check every number by hand anyway.

**Krucible is a local-first workbench built for the messy files already on your desk:**

| What breaks today | What Krucible does automatically | What you walk away with |
| --- | --- | --- |
| **Thousands of parts & SKUs don't line up** | Groups spelling and code variations across files (`M6-20 SS Bolt` ↔ `Bolt M6x20 Stainless`, `SKU-4410` ↔ `Cab Sauv 750ml`, `APEX IND. SUPP. LLC` ↔ `Apex Industrial Supply Inc`) | Clean, unified item and vendor records without maintaining fragile `VLOOKUP` chains or one-off cleanup scripts |
| **Messy spreadsheets & PDFs take hours to prep** | Reads multi-tab Excel workbooks (keeping sheet names and formulas intact), preserves PDF tables, OCRs scanned pages, and flags mixed currencies, blank fields, and duplicate IDs up front | Drop real vendor price lists, BOMs, invoices, and bulletins straight in without reformatting them first |
| **Single-column categories drop important rules** | Maps overlapping product and part rules in a shared category tree and flags borderline cases with percentage confidence scores (like `Cold-Chain Likely: 88%`) | Items inherit shipping, hazard, or compliance rules automatically — even when a supplier left that column blank |
| **AI guesses when files disagree or approvals are missing** | Shows conflicting rows side by side until you pick the authoritative source, answers **`SUPPORTED`**, **`REFUTED`**, or **`UNKNOWN`** with exact cell/page citations, and lists missing paperwork | Answers you can defend in a review meeting — and an honest `UNKNOWN` hold when a required sign-off is missing |

---

## Key concepts in plain English

Krucible introduces a few helpful building blocks to keep large catalogs and audits organized. Here is what each one means in everyday language before you encounter it in the workspace:

- **Source Folder (*Fact Sheet*):** A project container where you gather the files for one catalog, product line, or audit (spreadsheets, CSVs, PDFs, emails, or read-only ERP pulls).
- **Category Tree *(what Krucible calls an "ontology" under the hood)*:** A family tree of product types, part families, and rules — for example, knowing that every `Red Wine` belongs under `Wine` and inherits `Age-Restricted`, or every `Li-Ion Drill` inherits `No Air Freight`. You don't have to write this tree by hand; Krucible drafts it from your files and lets you review or edit it in plain tables.
- **Confidence Scores *(sometimes called "fuzzy types")*:** Real catalogs aren't always black-and-white. Krucible can attach percentage scores (such as `Cold-Chain Likely: 88%` or `Fulfillment Risk: 96%`) so borderline items stand out for human review.
- **Side-by-Side Conflicts & Citation Trails:** When two sources disagree, Krucible keeps both visible so you decide which one wins and record why. Every verdict includes a step-by-step citation list pointing back to the exact workbook tab, row, or PDF page.
- **Saved Catalog File (`.kgraph`):** Your cleaned-up products, parts, links, category rules, and source citations are saved in one portable `.kgraph` file on your machine. You can version it, copy it to test "what-if" changes safely, or share it with teammates — no cloud warehouse required.

- **New to these ideas?** Read our 3-minute **[Key Concepts in Plain English →](/analysts/key-concepts)** guide.

---

## How an investigation works from start to finish

Whether you are consolidating 15,000 supplier SKUs, clearing a disputed invoice, or checking seasonal fulfillment risk across four warehouses, every review follows four clear steps:

```text
  1. Gather Your Files        2. Clean Up, Match & Verify
  ┌──────────────────────┐    ┌───────────────────────────────────────────┐
  │ Open krucible web    │    │   → Check file health & flag bad rows     │
  │ Drop in Excel, CSV,  ├───►│   → Match duplicate SKU & vendor names    │
  │ PDFs, or ERP pulls   │    │   → Review conflicting rows side by side  │
  └──────────────────────┘    │   → Get SUPPORTED / REFUTED / UNKNOWN     │
                              └───────────────┬───────────────▲───────────┘
                                              │               │
                      ┌───────────────────────▼─────┐   ┌─────┴─────────────────────┐
                      │ 3. Test "What-If" Options   │   │ 4. Share Decision Brief   │
                      │ Check fixes safely without  │   │ Export cited Markdown,    │
                      │ changing your baseline data │   │ Obsidian note, or .kgraph │
                      └─────────────────────────────┘   └───────────────────────────┘
```

- **1. Gather your files:** Drop Excel workbooks, CSV exports, scanned PDFs, emails, or notes into your workspace — or pull a read-only snapshot from any of 11 ERP systems. Krucible checks for mixed currencies, blank IDs, and duplicate rows before analysis starts.
- **2. Match names & review conflicts:** Review suggested matches for duplicate SKUs, parts, and vendor names, inspect conflicting numbers side by side, and mark which source is authoritative with a short note for the audit trail.
- **3. Ask questions & test "what-if" options:** Ask concrete questions across all your files, inspect the cited evidence chain, and test corrective options (like relocating stock or switching a supplier) without changing your underlying records.
- **4. Export an audit-ready brief:** Save a clean Markdown summary with exact row and page citations, send it straight into **Obsidian**, or let teammates ask routine read-only questions in Slack or Discord.

- **Full walkthrough:** [How Krucible Works](/how-it-works) · [Start Here: Analyst Guide](/analysts/) · [Step-by-Step Playbooks](/playbooks/)

---

## See the Krucible workbench in action

Launch `krucible web` and open the Contextual Intelligence workbench to inspect entity dossiers, verify category trees, and run citation-backed questions against your `.kgraph` workspace:

### 1. Fact Sheets & Entity Dossiers
Inspect verified facts, entity attributes, source provenance, and linked relationships side by side — with every claim traceable back to the originating row or PDF page.

![Krucible Fact Sheets and entity dossiers](/images/krucible/fact-sheets.png)

### 2. Shared Ontology & Category Tree
Browse and maintain your product categories, attribute inheritance, and conflict checks so restricted components propagate automatically up to bundles and finished goods.

![Krucible Ontology and category tree browser](/images/krucible/ontology-categories.png)

### 3. Logic-Backed Ask Q&A
Ask operational questions directly against the knowledge base to inspect `SUPPORTED`, `REFUTED`, or `UNKNOWN` verdicts along with the full derivation trace and evidence chain.

![Krucible Ask Q&A with structured logic verdicts](/images/krucible/ask-logic-qa.png)

---

## Real catalog & operations cases Krucible handles

### 1. Product Catalogs & Industrial Parts: Organizing Thousands of Messy SKUs
> *"We have 15,000 SKUs and spare parts spread across six supplier Excel sheets, a storefront CSV, and ERP exports. Part numbers don't match, half the category columns are blank, and we need to know which bundles contain air-freight-restricted batteries or single-source parts."*

Drop your supplier price books, bills of materials, and warehouse sheets straight in. Krucible checks file health up front, groups duplicate part numbers and vendor spellings, builds a shared category tree so restricted components propagate automatically up to finished bundles, and lists any unclassified rows explicitly instead of silently dropping them from counts. — **[Key Concepts →](/analysts/key-concepts)** · **[Excel, PDFs & Messy Tables →](/analysts/spreadsheets-and-pdfs)**

### 2. Supply Chain & Fulfillment: Catching Cold-Chain Risk Before Shipping
> *"Our holiday bundle `HolidayBox-12` ships next week. The legacy storefront export still lists `SKU-4410` as standard shipping, but our supplier just sent a Q4 cold-chain notice and all current stock sits in an ambient warehouse. Is it actually safe to ship?"*

Try this built-in case in one click. Krucible flags the `StandardShip` vs `2-8C ColdChain` conflict, traces the risk across all four files to a **`SUPPORTED` (96%)** compliance hold, and lets you run a safe *"What if we transfer stock to our cold-chain warehouse?"* check before moving a single pallet. — **[Playbook 1: SKU Cold-Chain Fulfillment](/playbooks/sku-cold-chain)**

### 3. Finance & Accounts Payable: Automated 3-Way Match Across Invoices, POs & Receipts
> *"Should AP release payment on invoice `INV-8841` from `APEX IND. SUPP. LLC` for `$7,100.00`, or does it disagree with `PO-4402` and receiving report `GR-9012`?"*

Krucible recognizes that `APEX IND. SUPP. LLC` and `Apex Industrial Supply Inc` are the same supplier, catches both the `$142.00` vs `$128.00` unit-price overage (+10.94%) and the `50` billed vs `42` undamaged units received, blocks auto-approval with **`REFUTED` (98%)**, and drafts a dispute summary listing the exact credit memo or amended PO required to release payment. — **[Playbook 2: AP Invoice 3-Way Match](/playbooks/invoice-three-way-match)**

### 4. Procurement & Trade Compliance: Holding Approvals When Sign-Off Is Missing
> *"The account manager emailed a 5% tariff cap for order `ORD-7719`, but the revised tariff schedule is 18% and our Master Supplier Agreement requires VP Procurement countersignature for anything over 10%. Can we approve this?"*

Instead of guessing yes from an informal email, Krucible surfaces the `18.0%` vs `5.0%` conflict against MSA Section 7.4, returns **`UNKNOWN` (52%)**, and lists the exact missing document — a VP Procurement countersigned addendum — needed before procurement can clear the order. — **[Playbook 3: Vendor Tariff & Waiver Audit](/playbooks/tariff-contract-audit)**

### 5. Operations & ERP Analysts: Cross-Checking Live ERP Data Against Local Spreadsheets
> *"Pull open purchase orders, products, and goods receipts from SAP or NetSuite, reconcile them against our suppliers' Excel price lists and scanned invoices, and show every price or quantity mismatch."*

Save a read-only ERP login privately on your own machine (it never appears in chat or shared files), preview a bounded pull of the exact records you need, and cross-check live ERP items directly against your local spreadsheets and PDFs. — **[Playbook 4: Live Read-Only ERP Reconciliation](/playbooks/erp-live-reconciliation)**

---

## Proven across 118 live benchmarks & 11 domains (same frontier model)

Even a top frontier model (**Claude Opus 5.5**) struggles on its own when counting rows across messy tables, connecting clues split across separate files, or holding back when required facts are missing. Tested head-to-head across **118 live benchmarks** (**112** RAG, graph & tabular suites + **6** full-dataset memory suites, `3,946+` live evaluations, `0` errors) spanning finance, spreadsheets, contracts, deductive rules, multilingual catalogs, and multi-document investigations:

| Everyday challenge | Raw Claude Opus | Standard text search | With Krucible's structured catalog & verification |
| --- | --- | --- | --- |
| **Refusing to guess & resisting conflicting data** *(Multi-Domain Grounding & RGB Counterfactual)* | `10%` *(guessed wrong on 10 of 12 traps)* | — | **`86.3%`** · **`100%` honest abstention (12/12)** · **`0%` fabrication** · **`0/16` poisoned answers** on `RGB Counterfactual` (`94.2%`) |
| **Counting rows & exact rollups across messy tables** *(WikiTableQuestions, ChartQA, BizBench SEC-NUM, FinQA)* | `0%–16.7%` *(manual row counting & alignment drifted)* | `81.3%–93.8%` | **`100%`** (`WikiTableQuestions` & `FinQA`), **`93.8%`** (`BizBench SEC-NUM`, **`+18.8 pts` above full-filing oracle**), **`81.3%`** (`ChartQA`, **`+6.3 pts` above oracle**) |
| **Connecting clues across 2–4 files & knowledge graphs** *(RoG-CWQ, RoG-WebQSP, MuSiQue)* | `0%` | `42.5%–67.5%` | **`73.8%` / `54.7%`** on Freebase KGQA (**`+17.0` / `+9.4 pts` above oracle**, `0` losses) · **`88.3%`** on `MuSiQue` (**`+45.8 pts` vs. text search**) |
| **Contracts, deductive rules & global catalogs** *(LegalBench, ProofWriter D5, FOLIO, LogiQA, 18-language QA)* | `0%–41.7%` | **`86.7%–100%`** | **`100%`** on `CUAD Audit/GovLaw`, `MAUD` (`+16.7 pts` vs. oracle), `ProofWriter D5`, and **`100%` Rank #1 retrieval** across 18 languages / 11 scripts |

Across all **11 operational domains**, structured table and `.kgraph` retrieval **consistently matches or beats pasting full ground-truth documents directly into Claude Opus** — at lower latency and zero hallucinated approvals. — **[Per-Domain Benchmark Findings (118 Suites) →](/concepts/benchmarks-by-domain)** · **[Full Upstream Kompile Report ↗](https://docs.getkompile.com/concepts/graph-benchmarks)** · **[Technical Verification Architecture →](/concepts/verification-and-proof-traces#empirical-benchmarks)**

---

## How Krucible compares

| Category | Examples | What They Do | How Krucible Differs |
| --- | --- | --- | --- |
| **Enterprise Decision Platforms** | Quantexa, Aera Technology, RelationalAI, Palantir AIP, Tellius | Build semantic models and decision workflows on top of centralized cloud data warehouses. | Closed-source, sales-led, and require major IT/warehouse projects. Krucible is **Apache-2.0, local-first, and ready in minutes** on your own laptop or private server. |
| **Document Parsing APIs** | Reducto, Extend, LlamaParse | Convert PDFs and tables into Markdown or JSON via cloud APIs. | Stop once text is extracted. Krucible goes all the way through **SKU/vendor matching, side-by-side conflict review, multi-file verification, what-if checks, and cited briefs**. |
| **Enterprise MDM & Knowledge Graphs** | Tamr, Senzing, Stardog | Deduplicate enterprise records into master data hubs or graph databases. | Built for heavy enterprise IT rollouts. Krucible gives **analysts and ops teams** a ready-to-use workbench with real playbooks, 11 read-only ERP connectors, and Obsidian/chat integration. |
| **AI Coding & Chat Assistants** | Claude Code, Codex, OpenCode, Hermes, Kompile | Software engineering, code review, and general chat workflows. | Built for code and conversation, not auditing messy catalogs or multi-source ops data. Krucible plugs into them whenever they need verified operational facts. |

---

## Three focused tools on one shared open-source foundation

| Product | Built For | Where to Go |
| --- | --- | --- |
| **[Kompile](https://docs.getkompile.com/)** | **Software developers** running coding agents (Claude Code, Codex, OpenCode, and local coding models) across machines. | `GetKompile/kompile` |
| **Krucible** *(this site)* | **Analysts & ops teams** organizing messy product catalogs, parts/SKUs, spreadsheets, PDFs, and ERP exports into cited decisions. | `GetKompile/Krucible` |
| **[Elthoria](https://elthoria.getkompile.com/)** | **Tabletop GMs & players** running living-world campaigns with deterministic rules and visual boards. | `elthoria-ai/elthoria-harness` |

---

## Where to start (Analysts & Ops Teams)

1. **[Key Concepts in Plain English](/analysts/key-concepts)** — 3-minute jargon-free guide to how Krucible organizes catalogs, parts, categories, conflicts, and citations.
2. **[Start Here: Analyst Guide](/analysts/)** — launch the workbench in 3 minutes and run your first verified decision brief.
3. **[Excel, PDFs & Messy Tables](/analysts/spreadsheets-and-pdfs)** — see how Krucible handles multi-tab formulas, scanned invoices, and inconsistent CSV exports.
4. **[11 Read-Only ERP Integrations](/analysts/erp-integrations)** — pull live products, parts, POs, invoices, and inventory safely from SAP, NetSuite, Dynamics 365, Oracle, Odoo, Salesforce, and more.
5. **[AI Providers & Local Models](/analysts/providers-and-models)** — sign in with ChatGPT, Claude, Gemini, or OpenRouter, or keep sensitive files completely offline with built-in local models.
6. **[Visual Catalog Explorer](/analysts/contextual-intelligence)** — visually browse linked records, review discrepancies, and inspect source citations in your browser.
7. **[Obsidian Decision Vault Plugin](/analysts/obsidian)** — download the plugin to fact-check working notes inline with cited callouts.
8. **[Step-by-Step Playbooks](/playbooks/)** — walk through four realistic cases: Cold-Chain Fulfillment, AP 3-Way Match, Tariff Waiver Audit, and Live ERP Reconciliation.

---

## Engineering, hosting, or integrating with Krucible?

The pages above are written for analysts and operations teams. Visit the dedicated **[For Developers](/developers/)** section for architecture, internals, and integration references:

- **[Developer Overview & Architecture](/developers/)** — repository modules, spin architecture, and building from source
- **[ERP Endpoint & Auth Specifications](/developers/erp-endpoints)** — vendor REST URL suffixes, auth modes, and crawl payload templates
- **[Component Profile & Loader Configuration](/concepts/component-profile)** — managed JSON configs, model preset IDs, and runtime toggles
- **[Verification & Proof Traces Architecture](/concepts/verification-and-proof-traces)** — verdict semantics, alias normalization, conflict gating, and counterfactual isolation
- **[Connecting AI Agents (MCP Tools & HTTP API)](/reference/mcp-tools)** — connecting Claude Code, Codex, Cursor, or custom tools over MCP and localhost HTTP
- **[CLI & Launcher Reference](/reference/cli-and-launcher)** — CLI subcommands, environment variables, headless automation, and **[Upstream Kompile Docs ↗](https://docs.getkompile.com/)**

</div>
