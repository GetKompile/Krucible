# Developer & Integrator Overview

`GetKompile/krucible-harness` is structured as a standalone, zero-submodule Kompile spin repository mirroring `elthoria-ai/elthoria-harness`:

| Module / Directory | Purpose |
| --- | --- |
| `krucible-bom/` | Maven Bill of Materials aligning `ai.kompile.krucible:*` artifacts |
| `krucible-domain/` | Pure Java 17 decision engine: tabular profiler, alias reconciler, conflict engine, pre-done playbooks, counterfactuals, Obsidian vault sync, atomic JSON store |
| `krucible-mcp-server/` | Standalone stdio JSON-RPC 2.0 MCP server + localhost HTTP domain API + Kompile spin harness assets (`src/main/harness/`, `src/main/spin/`, `krucible` launcher) |
| `frontend/` | Zero-Angular TypeScript SDK (`@krucible/decision-api`) + managed web iframe Decision Workbench (`krucible-decision-panels`) |
| `integrations/obsidian/krucible-obsidian-bridge/` | Standalone Obsidian Decision Vault plugin over ACP v1 |
| `integrations/mcp-clients/` | Ready-to-drop MCP presets for Claude Code, Codex, OpenCode, and Cursor |
| `docs/` | Dedicated VitePress product landing & documentation site deployed via GitHub Pages |
| `tools/release/` | Kompile capability probe, deterministic Obsidian plugin packager, archive verifier, and launcher boundary tests |
| `.github/workflows/` | Full CI (`ci.yml`), portable Java dist builder (`build-java-distributions.yml`), GitHub Release publisher (`release.yml`), and Pages (`pages.yml`) |
