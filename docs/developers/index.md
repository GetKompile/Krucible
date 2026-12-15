# Developer & Integrator Overview

`GetKompile/krucible-harness` is structured as a standalone, zero-submodule Kompile spin repository mirroring `elthoria-ai/elthoria-harness`:

| Module / Directory | Purpose |
| --- | --- |
| `krucible-bom/` | Maven Bill of Materials aligning `ai.kompile.krucible:*` artifacts |
| `krucible-domain/` | Pure Java 17 decision engine: tabular profiler, alias reconciler, conflict engine, pre-done playbooks, 11-ERP catalog, spin-profile catalog, counterfactuals, Obsidian vault sync, atomic JSON store |
| `krucible-mcp-server/` | Standalone stdio JSON-RPC 2.0 MCP server (27 tools, 6 resources, 5 prompts) + localhost HTTP domain API + Kompile spin harness assets (`src/main/config/`, `src/main/harness/`, `src/main/spin/`, `krucible` launcher) |
| `frontend/` | Zero-Angular TypeScript SDK (`@krucible/decision-api`) + managed web iframe Decision Workbench (`krucible-decision-panels`: Verdicts, Conflicts, Playbooks, ERP Connectors, Components & Models) |
| `integrations/obsidian/krucible-obsidian-bridge/` | Standalone Obsidian Decision Vault plugin over ACP v1 |
| `integrations/erp/` | Curated read-only ERP crawl presets covering all 11 Kompile ERP source types |
| `integrations/mcp-clients/` | Ready-to-drop MCP presets for Claude Code, Codex, OpenCode, and Cursor |
| `docs/` | Dedicated VitePress product landing & documentation site deployed via GitHub Pages |
| `tools/release/` | Kompile capability probe, deterministic Obsidian plugin packager, archive verifier, and launcher boundary tests |
| `.github/workflows/` | Full CI (`ci.yml`), portable Java dist builder (`build-java-distributions.yml`), GitHub Release publisher (`release.yml`), and GitHub Pages (`pages.yml`) |

## Deep Dives & Contracts

- **[Verification & Proof Traces Architecture →](/concepts/verification-and-proof-traces)** — verdict semantics, conflict gating, fuzzy types, and counterfactual isolation
- **[Component Profile & Messy-Data Loaders →](/concepts/component-profile)** — managed Kompile config JSONs (`src/main/config/`) and runtime toggling
- **[Pre-Done Decisions & Spin Design →](/concepts/pre-done-decisions)** — architectural choices separating Krucible (`~/.krucible`) from upstream Kompile (`~/.kompile`)
- **[27 Bundled MCP Tools & HTTP API →](/reference/mcp-tools)** — full tool, resource, prompt, and localhost HTTP route reference
- **[CLI & Launcher Reference →](/reference/cli-and-launcher)** — subcommands (`chat`, `web`, `ci`, `erp`, `profile`, `models`, `server`, `acp`, `exec`, `crawl`, `doctor`)
- **[Installation, Builds & Spins →](/getting-started/installation)** — Maven reactor, `build-dist.sh any`, JBang catalog, and release packaging
