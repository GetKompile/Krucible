# Krucible — Local-First Decision Support Harness for Messy Data

<p align="center">
  <img src="docs/public/images/logo/krucible-logo.jpg" alt="Krucible Logo" width="220" />
</p>

**Forge disparate spreadsheets, PDFs, ERPs, Obsidian vaults, and workspace feeds into verifiable `.kgraph` decision briefs with proof traces — Apache-2.0, local-first, and built as a standalone Kompile spin paired with Contextual Intelligence (`:8083`).**

- **Dedicated Documentation & Landing Site:** https://getkompile.github.io/krucible-harness/
- **Repository:** https://github.com/GetKompile/krucible-harness
- **Underlying Agent Runtime (Kompile):** https://getkompile.github.io/kompile/
- **Sibling Ecosystem Harness (Elthoria):** https://github.com/elthoria-ai/elthoria-harness

---

## Quick Install (`~/.krucible`)

One self-contained install into `~/.krucible` (never modifies `~/.kompile`):

```bash
# macOS & Linux
curl -fsSL https://raw.githubusercontent.com/GetKompile/krucible-harness/main/install.sh | bash
```

```powershell
# Windows (PowerShell)
irm https://raw.githubusercontent.com/GetKompile/krucible-harness/main/install.ps1 | iex
```

```bash
# Launch browser Decision & Proof Trace Workbench
krucible web --web-port 9183 --open-browser

# Or interactive terminal decision analyst
krucible chat

# Or Contextual Intelligence (:8083) visual Graph Explorer, Ontologies & Fact Sheets
krucible ci
```

---

## What Ships Inside the Krucible Spin

1. **Pure-Java Decision Engine & Standalone MCP Server (`krucible-domain`, `krucible-mcp-server`)**
   - **27 bundled MCP tools**, **6 resources**, and **5 prompts** over stdio JSON-RPC 2.0 + localhost HTTP domain API
   - **Messy-Data Spin Profile & Managed Config Bundle (`src/main/config/`)** — pre-enables Excel Formula Graph (`kompile-loader-excel`), PDF Tabula + `AUTO` VLM/OCR, `table-aware` chunking, `ENTITIES_THEN_RELATIONS` graph extraction, 11 ERPs, and declarative local model presets (`bge-base-en-v1.5`, `bge-m3`, `ms-marco-MiniLM-L-6-v2`, `florence-2`, `optimizerFp16=false`), while pre-disabling `builtin.code` and coding surfaces (`krucible profile`, `krucible models`)
   - **11-ERP Integration Catalog & Fail-Closed Validator** (`SAP_NETWEAVER`, `ODATA`, `DYNAMICS365`, `NETSUITE`, `ODOO`, `SALESFORCE`, `ORACLE_FUSION`, `ORACLE_EBS`, `JD_EDWARDS`, `INFOR_MONGOOSE`, `ACUMATICA`) paired with `krucible erp auth` (`kompile auth source erp`) and Kompile's folder-local Camel HTTP crawler
   - **Tabular Profiler** (CSV/TSV/JSON/JSONL type inference, mixed-currency detection, duplicate SKU/ID flags)
   - **Entity Alias Reconciler & Source Conflict Tracker** (fuzzy alias clustering, explicit conflict resolution with audit notes)
   - **3 Pre-Done Operational Playbooks** (`sku-cold-chain-fulfillment`, `ap-invoice-three-way-match`, `vendor-tariff-contract-audit`) with real messy fixtures, fuzzy types, and `SUPPORTED`/`REFUTED`/`UNKNOWN` proof traces
   - **Counterfactual Simulator & Decision Brief Exporter**
2. **Kompile Spin Persona & Policy (`krucible-mcp-server/src/main/harness/`)**
   - `product-chat-policy.json` + capability-gated `product-chat-channels.json`
   - `krucible-analyst` role, 6 slash skills (`/krucible-ingest`, `/krucible-reconcile`, `/krucible-verify`, `/krucible-audit`, `/krucible-brief`, `/krucible-erp`), and locked-down read-only `krucible-ops-channel` agent for Slack/Discord
3. **Zero-Angular Web Decision Panels (`frontend/`)**
   - TypeScript SDK (`@krucible/decision-api`) + managed iframe workbench (`krucible-decision-panels`) for Verdicts & Proof Traces, Conflicts & Fuzzy Types, Pre-Done Playbooks, and ERP Connectors (11)
4. **Companion Plugins & Connectors (`integrations/`)**
   - **Obsidian Decision Vault Bridge (`integrations/obsidian/krucible-obsidian-bridge/`)** — connects Obsidian over ACP v1 (`krucible acp --ws --port 9189`) to insert `SUPPORTED`/`REFUTED`/`UNKNOWN` callouts inline and sync notes to Fact Sheets
   - **11-ERP Crawl Presets (`integrations/erp/erp-crawl-presets.json`)** — ready-to-adapt `crawl_documents` templates for all 11 supported ERPs
   - **MCP Client Presets (`integrations/mcp-clients/`)** for Claude Code, Codex, OpenCode, and Cursor
5. **Dedicated VitePress Site & Automated GitHub Actions**
   - `ci.yml`, `build-java-distributions.yml`, `release.yml`, and `pages.yml` ready out of the box

---

## Development & Verification

```bash
# Build & test Java modules
mvn test
mvn -pl krucible-mcp-server -am package

# Build & test zero-Angular frontend SDK, web panels & Obsidian ACP client
npm --prefix frontend ci
npm --prefix frontend test

# Package Obsidian plugin & build VitePress documentation site
npm --prefix docs ci
npm --prefix docs run build

# Run launcher & artifact boundary tests
python3 tools/release/test_launcher_artifact_boundary.py -v

# Build self-contained distribution archive (or target local ~/.kompile)
./build-dist.sh any
./build-dist.sh any --kompile-home ~/.kompile
```

## License

Licensed under the [Apache License, Version 2.0](LICENSE).
