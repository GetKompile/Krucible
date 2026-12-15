<p align="center">
  <a href="https://getkompile.github.io/krucible-harness/">
    <img alt="Krucible" src="docs/public/images/logo/krucible-logo.jpg" width="220" style="border-radius: 16px;" />
  </a>
</p>

<h1 align="center">Krucible</h1>

<p align="center">
  <strong>Local-First Decision Support Harness for Messy Operational Data</strong><br />
  Forge disparate spreadsheets, PDFs, ERPs, Obsidian vaults, and workspace feeds into verifiable <code>.kgraph</code> decision briefs with walkable proof traces. Replaces fragile chunk-RAG and cloud-locked enterprise decision platforms.
</p>

<p align="center">
  <a href="https://github.com/GetKompile/krucible-harness/actions/workflows/ci.yml"><img src="https://github.com/GetKompile/krucible-harness/actions/workflows/ci.yml/badge.svg" alt="CI" /></a>
  <a href="https://github.com/GetKompile/krucible-harness/actions/workflows/release.yml"><img src="https://github.com/GetKompile/krucible-harness/actions/workflows/release.yml/badge.svg" alt="Release" /></a>
  <a href="https://github.com/GetKompile/krucible-harness/actions/workflows/pages.yml"><img src="https://github.com/GetKompile/krucible-harness/actions/workflows/pages.yml/badge.svg" alt="Docs" /></a>
  <a href="https://github.com/GetKompile/krucible-harness/releases"><img src="https://img.shields.io/github/v/release/GetKompile/krucible-harness?include_prereleases&label=release" alt="Latest Release" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-Apache%202.0-orange.svg" alt="Apache-2.0 License" /></a>
</p>

<p align="center">
  <a href="https://getkompile.github.io/krucible-harness/"><strong>Documentation</strong></a> ·
  <a href="https://getkompile.github.io/krucible-harness/how-it-works">How It Works</a> ·
  <a href="https://getkompile.github.io/krucible-harness/playbooks/">Pre-Done Playbooks</a> ·
  <a href="https://getkompile.github.io/krucible-harness/analysts/erp-integrations">11 ERP Connectors</a> ·
  <a href="https://getkompile.github.io/krucible-harness/analysts/contextual-intelligence">Contextual Intelligence (:8083)</a> ·
  <a href="https://getkompile.github.io/krucible-harness/analysts/obsidian">Obsidian Plugin</a> ·
  <a href="https://getkompile.github.io/krucible-harness/concepts/component-profile">Component Profile</a> ·
  <a href="https://getkompile.github.io/krucible-harness/reference/mcp-tools">27 MCP Tools</a> ·
  <a href="https://github.com/GetKompile/krucible-harness/releases">Releases</a>
</p>

---

## Why Krucible?

- **Document parsers stop at raw JSON.** Cloud parsing APIs turn PDFs and tables into Markdown or JSON, then leave you writing glue scripts when thousands of supplier sheets, invoices, and ERP exports disagree. Krucible connects intake directly to **tabular profiling, alias clustering, fuzzy type ontologies, and an explicit conflict table**.
- **Plain vector RAG guesses on multi-hop decisions.** Similarity search grabs isolated paragraphs and asks a model to speculate—breaking whenever a decision depends on joining a storefront feed, a superseding supplier bulletin, a warehouse capability sheet, and an ops exception email. Krucible pairs hybrid retrieval with formal reasoning (`ask_graph_verify`, `ask_graph_explain`, `graph_reason`) so every claim resolves to **`SUPPORTED`**, **`REFUTED`**, or **`UNKNOWN`** with exact source citations and missing-data gaps.
- **Enterprise decision platforms lock you to cloud warehouses.** Closed platforms assume your operational data already lives inside Snowflake behind sales-led contracts. Krucible compiles reconciled operational knowledge into portable **`.kgraph`** artifacts and Markdown decision briefs that run locally on your laptop, workstation, or private VPC under **Apache-2.0**.

```text
  Messy Operational Sources (Excel · CSV/JSONL · PDFs/Scans · 11 ERPs · Obsidian · Slack · Drive · Email)
      │
      ├──► 1. Ingest & Profile       Excel Formula Graph · Tabula/VLM AUTO PDF · Tabular Profiler · 11 ERPs
      │
      ├──► 2. Reconcile & Sort       Alias clustering · Source conflict table · Fuzzy types (/kgraph :8083)
      │
      ├──► 3. Verify & Simulate      SUPPORTED / REFUTED / UNKNOWN · Proof traces · Counterfactual what-ifs
      │
      └──► 4. Ship & Connect         Portable .kgraph · Obsidian callouts · Slack/Discord · External MCP
```

---

## Quick Start: Install & Run in 60 Seconds

Krucible installs self-contained into **`~/.krucible`** and never modifies `~/.kompile`, credentials, or coding workspaces.

### 1. Install

**macOS & Linux**
```bash
curl -fsSL https://raw.githubusercontent.com/GetKompile/krucible-harness/main/install.sh | bash
```

**Windows (PowerShell)**
```powershell
irm https://raw.githubusercontent.com/GetKompile/krucible-harness/main/install.ps1 | iex
```

**JBang (Any OS/Architecture)**
```bash
jbang app install krucible@GetKompile/krucible-harness
```

### 2. Launch

```bash
# Browser Decision & Proof Trace Workbench (Chat + Verdicts, Conflicts, Playbooks, 11 ERPs & Components)
krucible web --web-port 9183 --open-browser

# Interactive terminal decision analyst
krucible chat

# Visual Graph Explorer, Fact Sheets, Ontologies & Reasoning (:8083)
krucible ci

# Inspect pre-enabled/disabled messy-data components & model presets
krucible profile
krucible models
```

---

## Try a Pre-Done Operational Playbook

Krucible ships **three runnable decision packs** out of the box. Loading any pack writes real messy CSV/Markdown fixtures into `data/input_documents/krucible/packs/<id>/` and populates an active case with conflicts, graded fuzzy types, and proof traces:

| Playbook ID | Operational Domain | Messy Sources & Conflicts | Seeded Verdict |
| --- | --- | --- | --- |
| **`sku-cold-chain-fulfillment`** | Supply Chain & Catalog Ops | Stale 2024 storefront CSV (`StandardShip`) vs. Q4 supplier bulletin (`2-8C ColdChain`), `AmbientOnly` `WH-NE-02`, and 11-day `AlpineFoods` port delay | **`SUPPORTED`** (96%) — `HolidayBox-12` fulfillment risk proven across 3 hops |
| **`ap-invoice-three-way-match`** | Finance & Accounts Payable | Vendor alias (`APEX IND. SUPP. LLC` ↔ `Apex Industrial Supply Inc`), +10.9% unit price drift vs. `PO-4402`, 42 usable vs. 50 billed on `GR-9012` | **`REFUTED`** (98%) — payment auto-approval blocked with credit-memo gap |
| **`vendor-tariff-contract-audit`** | Procurement & Compliance | 18% revised HS-code tariff vs. provisional 5% email waiver lacking VP Procurement countersignature required by MSA §7.4 | **`UNKNOWN`** (52%) — refuses to guess; flags missing VP addendum explicitly |

Load any pack from the **Playbooks & `.kgraph`** tab in `krucible web`, or ask in `krucible chat`:
> *"Load the `sku-cold-chain-fulfillment` playbook, walk me through the open conflict, and run a counterfactual assuming SKU-4410 moves to WH-MW-04."*

---

## 11 Read-Only ERP Integrations

Krucible integrates directly with all **11 read-only ERP connectors** in Kompile's folder-local crawler—no cloud warehouse, SAP RFC/BAPI plugins, or vendor SDKs required, and **zero credentials ever enter chat or JSON configs**:

| Profile (`sourceType`) | Auth Mode | Required Root Suffix | Example Collections |
| --- | --- | --- | --- |
| `SAP_NETWEAVER` | Basic | `/sap/opu/odata/sap/<service>/` | `Orders`, `A_PurchaseOrder`, `A_SupplierInvoice` |
| `ODATA` | Basic / Bearer | `/odata/` | `Orders`, `Invoices`, `Products`, `Vendors` |
| `DYNAMICS365` | Bearer | `/data/` *(F&O, not Dataverse)* | `CustomersV3`, `VendorsV2`, `ReleasedProductsV2` |
| `NETSUITE` | Bearer | `/services/rest/record/v1/` | `customer`, `vendor`, `purchaseOrder`, `vendorBill` |
| `ODOO` | Bearer *(+ opt. tenant)* | `/json/2/` *(Odoo 19 JSON-2)* | `res.partner`, `product.product`, `account.move` |
| `SALESFORCE` | Bearer | `/services/data/v<ver>/` | `Account`, `Order`, `Product2`, `Contract` |
| `ORACLE_FUSION` | Basic / Bearer | `/fscmRestApi/resources/<ver>/` | `invoices`, `purchaseOrders`, `suppliers` |
| `ORACLE_EBS` | Basic | `/webservices/rest/<alias>/` | `RA_INTERFACE_LINES_ALL`, `AP_INVOICES_INTERFACE` |
| `JD_EDWARDS` | Basic / AIS JWT | `/jderest/v2/dataservice/table/` | `F0101`, `F4101`, `F4301`, `F0411` |
| `INFOR_MONGOOSE` | Bearer *(+ req. tenant)* | `/IDORequestService/ido/` | `SLItems`, `SLVendors`, `SLPos`, `UserNames` |
| `ACUMATICA` | Bearer | `/entity/<endpoint>/<ver>/` | `Customer`, `Vendor`, `StockItem`, `Bill` |

```bash
# Save owner-private ERP credentials locally (interactive wizard or env/file/stdin)
krucible erp auth --name odoo-prod --source-type ODOO \
  --service-root https://erp.example.com/json/2/ \
  --tenant acme_prod --secret-from-env ODOO_API_KEY

# Validate profile constraints & generate crawl_documents payload via /krucible-erp
krucible erp list
```

Ready-to-adapt crawl envelopes for all 11 ERPs ship in [integrations/erp/erp-crawl-presets.json](integrations/erp/erp-crawl-presets.json). See the full **[11 ERP Integrations Guide](https://getkompile.github.io/krucible-harness/analysts/erp-integrations)**.

---

## Pre-Configured for Messy Data (Not a Coding IDE)

Because Krucible is a dedicated Kompile spin, it ships real managed configs under `config/` that pre-enable messy-data pipelines and pre-disable coding clutter:

| Layer | Pre-Enabled by Default | Pre-Disabled by Default |
| --- | --- | --- |
| **Extensions** | `builtin.knowledge`, `builtin.graph`, `builtin.crawl`, `builtin.model`, `builtin.pipeline` | `builtin.code` (`code_search`, `code_graph`, `local_code_index`) |
| **Loaders** | **Excel Formula Graph** (`.xls`/`.xlsx`/`.xlsm`/`.ods` sheets + formulas + decision tables), **PDF Tabula + AUTO VLM**, **CSV/TSV/JSONL Profiler**, **11 ERPs**, **Obsidian Vaults**, **Slack/Email/Drive/OneDrive/Notion** | `audio-loader`, `reddit-crawler` |
| **Chunking & Graph** | `table-aware` chunker, `AUTO` PDF routing (`TEXT_EXTRACTION` + Tabula → VLM fallback on scans), `BOTH` table storage, `ENTITIES_THEN_RELATIONS` pass strategy | Fixed-window table splitting; forced VLM on digital PDFs |
| **Crawl Presets** | `spreadsheets-and-erp` *(default)*, `scanned-invoices-and-pdfs`, `deep-reconciliation-audit` | `ENRICHMENT` & `LEARNING` off by default for fast triage (toggleable 1-click) |
| **Model Presets** | `bge-base-en-v1.5` (768-dim), `ms-marco-MiniLM-L-6-v2` reranker, lazy `florence-2` OCR VLM, `chat-model-document` (`optimizerFp16=false`) | `bge-m3` multilingual 8K (opt-in); weights fetched on demand, never bloated into release ZIPs |

Inspect or toggle components anytime with `krucible profile`, `krucible models`, the **Components & Models** tab in `krucible web`, or `set_component_enabled`.

---

## Companion Plugins, Channels & MCP Clients

- **Obsidian Decision Vault Plugin (`krucible-obsidian-bridge`):** Connects Obsidian directly to `krucible acp --ws --port 9189` to verify highlighted claims inline as `> [!check] SUPPORTED` / `> [!failure] REFUTED` / `> [!question] UNKNOWN` proof-trace callouts, send notes to Fact Sheets, and bidirectionally sync vaults via `obsidian_import_fact_sheet` & `obsidian_export_decision_brief`. Packaged automatically at [integrations/obsidian/krucible-obsidian-bridge](integrations/obsidian/krucible-obsidian-bridge/README.md).
- **Read-Only Slack & Discord Ops Channel Agent (`krucible-ops-channel`):** Locked-down verifier (`product-chat-channels.json`) that answers operational verification questions in allowlisted team channels while denying shell, file, crawl, and mutation tools.
- **External MCP Clients (Claude Code, Codex, OpenCode, Cursor):** Drop [integrations/mcp-clients/claude-code.mcp.json](integrations/mcp-clients/claude-code.mcp.json) into any repo so coding or ops agents can verify operational claims without raw ERP or workspace credentials.
- **Contextual Intelligence (`:8083`):** Launch `krucible ci` to open visual Fact Sheets, `.kgraph` fuzzy-type filters, Graph Explorer, Ontology deduplication, and Reasoning tables over the exact same `graph.kgraph`.

---

## How Krucible Compares & Ecosystem Fit

| Category | Examples | How Krucible Differs |
| --- | --- | --- |
| **Decision Intelligence Platforms** | Quantexa, Aera Technology, RelationalAI, Palantir AIP, Tellius | Closed-source, sales-led, cloud/Snowflake-locked. Krucible is **Apache-2.0, local-first, and portable** (`.kgraph` on your own hardware or VPC). |
| **Agentic Document Parsers** | Reducto, Extend, LlamaParse | Stop at Markdown/JSON extraction. Krucible carries data through **Excel formula graphs, alias reconciliation, conflict gates, fuzzy types, and multi-hop proof traces**. |
| **AI-Native MDM & Graph Layers** | Tamr, Senzing, Stardog | Heavy enterprise deployments. Krucible installs in one command into `~/.krucible` with pre-done playbooks, Obsidian integration, and MCP tools. |

### The Kompile Three-Harness Ecosystem

| Harness | Focus | Repository & Surface |
| --- | --- | --- |
| **[Kompile](https://getkompile.github.io/kompile/)** | Coding-agent workbench (Claude Code, Codex, OpenCode, Hermes, local models) | `GetKompile/kompile` · CLI, Web Harness (`:8081`), Coding Tools (`:8084`) |
| **Krucible** *(this repo)* | Local-first decision support over messy operational data | `GetKompile/krucible-harness` · Decision Workbench, Contextual Intelligence (`:8083`), 11 ERPs, Obsidian Plugin |
| **[Elthoria](https://elthoria-ai.github.io/elthoria-harness/)** | Interactive tabletop world & game agent environment | `elthoria-ai/elthoria-harness` · TTRPG Engine, Tactical/Hex Boards, Foundry VTT Plugin |

---

## Architecture & Process Boundary

```text
┌─────────────────────────────────────────────────────────────────────┐
│  Kompile Harness (`kompile chat` / `kompile chat --web` / `:8083`)  │
│  • Model providers, OAuth/API auth, local-runtime GPUs              │
│  • TUI / Web Chat, Enforcer, Judge, persistent memory, Channels     │
│  • Folder-local crawl (Excel, Tabula/VLM PDF, 11 ERPs) & .kgraph    │
│  • Dynamic MCP gateway (`mcp_tool_search`, `mcp_tool_call`)         │
└────────────────────────────────┬────────────────────────────────────┘
                                 │ stdio JSON-RPC 2.0 (.mcp.json)
                                 ▼
┌─────────────────────────────────────────────────────────────────────┐
│  Krucible MCP Server (`krucible server --transport stdio --port 0`) │
│  • 27 bundled MCP tools, 6 resources, 5 prompts                     │
│  • Tabular profiler, alias reconciler, conflict & fuzzy-type store  │
│  • 3 pre-done playbooks, 11-ERP validator, spin-profile toggles     │
│  • Counterfactual simulator & Obsidian vault sync                   │
│  • Localhost HTTP Domain Proxy API for zero-Angular web panels      │
└─────────────────────────────────────────────────────────────────────┘
```

---

## For Developers & Contributors

### Repository Layout

| Path | Responsibility |
| --- | --- |
| `krucible-bom/` | Maven BOM aligning `ai.kompile.krucible:*` coordinates |
| `krucible-domain/` | Pure Java 17 domain engine (`DecisionModels`, `TabularProfiler`, `EntityReconciler`, `DecisionPacks`, `ErpIntegrationCatalog`, `SpinProfileCatalog`, `ObsidianVaultBridge`, `KrucibleWorkspaceService`) |
| `krucible-mcp-server/` | Standalone stdio JSON-RPC 2.0 MCP server + localhost HTTP Domain API + `src/main/harness/` spin persona + `src/main/config/` managed messy-data configs + `krucible` CLI launcher |
| `frontend/` | Zero-Angular TypeScript SDK (`@krucible/decision-api`) + managed iframe Decision Workbench (`krucible-decision-panels`) |
| `integrations/` | Obsidian Decision Vault ACP plugin (`obsidian/krucible-obsidian-bridge/`), 11-ERP presets (`erp/`), and MCP client presets (`mcp-clients/`) |
| `docs/` | Dedicated VitePress landing & documentation site deployed via GitHub Pages |
| `tools/release/` | Kompile capability probe (`kompile_capabilities.py`), Obsidian packager (`package-obsidian-plugin.py`), distribution smoke verifier (`verify-dist-any.py`), and boundary tests (`test_launcher_artifact_boundary.py`) |
| `.github/workflows/` | Automated `ci.yml`, `build-java-distributions.yml`, `release.yml`, and `pages.yml` |

### Build & Test From Source

Requires **Java 17+**, **Maven 3.9+**, **Node.js 20+**, and **Python 3.9+** (no sibling `kompile` checkout required to compile or test):

```bash
# 1. Build & test Java modules (domain, 11-ERP validator, spin profile, 27-tool stdio/HTTP MCP server)
mvn test
mvn -pl krucible-mcp-server -am package

# 2. Build & test zero-Angular Decision Panels + Obsidian ACP client
npm --prefix frontend ci
npm --prefix frontend test

# 3. Package Obsidian plugin & build VitePress documentation site
npm --prefix docs ci
npm --prefix docs run build

# 4. Run launcher, policy & managed-config invariant tests
python3 tools/release/test_launcher_artifact_boundary.py -v

# 5. Build & smoke-verify the portable distribution archive
./build-dist.sh any                                 # self-contained (bundles Kompile cli-harness-any)
./build-dist.sh any --kompile-home ~/.kompile       # local dev build targeting installed ~/.kompile
```

### Automated Releases

Pushing a `v*` tag (or triggering `workflow_dispatch` on `.github/workflows/release.yml`) builds, checksums (`sha256sum`), smoke-tests, and publishes `krucible-harness-<version>-any.zip`, `krucible-harness-any.zip`, `krucible-decision-panels.zip`, `krucible-obsidian-bridge.zip`, `krucible-mcp-server.jar`, and `jbang-catalog.json` to GitHub Releases.

---

## License

Copyright © 2026 Kompile Inc. Licensed under the **[Apache License, Version 2.0](LICENSE)**.
