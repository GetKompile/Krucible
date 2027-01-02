# Changelog

All notable changes to **Krucible** (`GetKompile/Krucible`) are documented on this page.

---

## 2026-12-17 — Seamlessness, Excel Direct Profiling, Deterministic Aggregation & Agent-Ready Docs

- **Direct `.xlsx` / `.xlsm` profiling & aggregation:** `TabularProfiler` now parses real Excel OOXML worksheets (shared strings, inline strings, cached formula/numeric values, sparse cell coordinates) directly with zero extra dependencies.
- **28th bundled MCP tool (`aggregate_tabular_source`) & native `graph_aggregate`:** Eliminates manual LLM row-counting drift with deterministic `COUNT`, `SUM`, `AVG`, `MIN`, `MAX`, `filters`, and `groupBy` over CSV, TSV, JSON, JSONL, Markdown, and Excel tables.
- **Benchmark-validated graph defaults:** Updated managed configs (`crawl-presets.json`, `graph-extraction-config.json`, `processing-route-config.json`, `krucible-profile.json`) with header-preserving table chunking, newline-aligned overlap, 2-hop hub-isolated semantic PPR, open-schema 32K verification, and raw-text table preservation.
- **Cross-column SKU/part alias linking:** `reconcile_entity_aliases` now supports `recordPairs` (e.g., `{"id": "SKU-4410", "name": "Cab Sauv 750ml"}`) alongside string similarity.
- **Launcher upgrades:** Fixed `krucible crawl` to pass `--offline --document`, added one-command `krucible setup <claude-code|codex|cursor|all> [--dry-run] [--uninstall]`, made `krucible ci` auto-install `contextual-intelligence` on first run, and added non-destructive config upgrade syncing.
- **Decision Workbench UI:** Added **Export Brief** Markdown download, per-conflict audit rationale input, and direct file upload with instant tabular health checks (`GET /api/krucible/cases/{caseId}/brief`, `POST /api/krucible/inputs/upload`).
- **Analyst-first docs & agent discoverability:** Added **[Key Concepts in Plain English](/analysts/key-concepts)**, split technical ERP specs into **[ERP Endpoint & Auth Specs](/developers/erp-endpoints)**, added 37-suite Claude Opus benchmark evidence, and shipped `llms.txt`, `llms-full.txt`, `SKILL.md`, `openapi.json`, `robots.txt`, and `sitemap.xml`.

---

## 2026-12-15 — Initial Standalone Krucible Harness Release (`GetKompile/Krucible`)

- Shipped standalone pure-Java 17 Maven reactor (`krucible-bom`, `krucible-domain`, `krucible-mcp-server`) isolated under `~/.krucible`.
- Bundled 27 MCP tools, 6 resources, 5 prompts, 3 pre-done operational playbooks (`sku-cold-chain-fulfillment`, `ap-invoice-three-way-match`, `vendor-tariff-contract-audit`), all 11 read-only Kompile ERP connectors, zero-Angular Decision Panels, Obsidian Decision Vault plugin (`krucible-obsidian-bridge`), and dedicated GitHub Pages documentation site.

---

- **GitHub Releases:** [github.com/GetKompile/Krucible/releases ↗](https://github.com/GetKompile/Krucible/releases)
