# Developer & Integrator Overview

`GetKompile/Krucible` is structured as a standalone, zero-submodule Kompile spin repository mirroring `elthoria-ai/elthoria-harness`:

| Module / Directory | Purpose |
| --- | --- |
| `krucible-bom/` | Maven Bill of Materials aligning `ai.kompile.krucible:*` artifacts |
| `krucible-domain/` | Pure Java 17 decision engine: tabular profiler, alias reconciler, conflict engine, pre-done playbooks, 11-ERP catalog, spin-profile catalog, counterfactuals, Obsidian vault sync, atomic JSON store |
| `krucible-mcp-server/` | Standalone stdio JSON-RPC 2.0 MCP server (28 tools, 6 resources, 5 prompts) + localhost HTTP domain API + Kompile spin harness assets (`src/main/config/`, `src/main/harness/`, `src/main/spin/`, `krucible` launcher) |
| `frontend/` | Zero-Angular TypeScript SDK (`@krucible/decision-api`) + managed web iframe Decision Workbench (`krucible-decision-panels`: Verdicts, Conflicts, Playbooks, ERP Connectors, Components & Models) |
| `integrations/obsidian/krucible-obsidian-bridge/` | Standalone Obsidian Decision Vault plugin over ACP v1 |
| `integrations/erp/` | Curated read-only ERP crawl presets covering all 11 Kompile ERP source types |
| `integrations/mcp-clients/` | Ready-to-drop MCP presets for Claude Code, Codex, OpenCode, and Cursor |
| `docs/` | Dedicated VitePress product landing & documentation site deployed via GitHub Pages |
| `tools/release/` | Kompile capability probe, deterministic Obsidian plugin packager, archive verifier, and launcher boundary tests |
| `.github/workflows/` | Full CI (`ci.yml`), portable Java dist builder (`build-java-distributions.yml`), GitHub Release publisher (`release.yml`), and GitHub Pages (`pages.yml`) |

## Deep Dives & Contracts

- **[Installation, Builds & Spins →](/getting-started/installation)** — Maven reactor (`mvn test`), Node/Python tests, `build-dist.sh any`, JBang catalog, and release packaging
- **[ERP Endpoint & Auth Specifications →](/developers/erp-endpoints)** — `sourceType` codes, REST URL suffixes, Basic/Bearer/AIS JWT rules, and fail-closed crawl presets for all 11 ERPs
- **[Verification & Proof Traces Architecture →](/concepts/verification-and-proof-traces)** — verdict semantics, conflict gating, fuzzy types, counterfactual isolation, and **[118-suite live Claude Opus benchmarks](/concepts/verification-and-proof-traces#empirical-benchmarks)**
- **[Empirical Benchmarks by Domain (118 Live Suites) →](/concepts/benchmarks-by-domain)** — per-domain findings across all 11 operational domains mapped directly onto Krucible workloads
- **[Full 118-Suite Graph & Grounded RAG Report ↗](https://docs.getkompile.com/concepts/graph-benchmarks)** — complete scoreboard, `LocalTableGraphExtractor` + `graph_aggregate` results, KGQA & semantic PPR lifts, and 25 production fixes
- **[Component Profile & Messy-Data Loaders →](/concepts/component-profile)** — managed Kompile config JSONs (`src/main/config/`), model preset IDs, and runtime toggling
- **[Pre-Done Decisions & Spin Design →](/concepts/pre-done-decisions)** — architectural choices separating Krucible (`~/.krucible`) from upstream Kompile (`~/.kompile`)
- **[28 Bundled MCP Tools & HTTP API →](/reference/mcp-tools)** — full tool, resource, prompt, and localhost HTTP route reference
- **[CLI & Launcher Reference →](/reference/cli-and-launcher)** — subcommands (`chat`, `web`, `ci`, `erp`, `profile`, `models`, `server`, `acp`, `exec`, `crawl`, `doctor`) and environment variables
