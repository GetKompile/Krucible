# Upstream Kompile Harness Integration

Krucible delegates model providers, OAuth/API auth, local-runtime GPUs, TUI/Web chat, Enforcer/Judge policies, and `.kgraph` / crawl execution to the upstream **[Kompile Harness ↗](https://getkompile.github.io/kompile/)**, keeping operational decision state cleanly separated in `krucible-mcp-server`.

```text
┌────────────────────────────────────────────────────────────────────┐
│  Upstream Kompile Harness (`kompile chat` / `kompile chat --web`)  │
│  • Model providers, OAuth/API auth, local-runtime GPUs             │
│  • TUI / Web Chat, slash commands, Enforcer, Judge, persistent mem │
│  • Folder-local crawl, hybrid RAG & .kgraph reasoning              │
│  • Dynamic MCP gateway (`mcp_tool_search`, `mcp_tool_call`)        │
└───────────────────────────────┬────────────────────────────────────┘
                                │ stdio (.mcp.json) — KRUCIBLE_KOMPILE_HARNESS_CHILD=true
                                ▼
┌────────────────────────────────────────────────────────────────────┐
│  Krucible MCP Server (`krucible server --transport stdio --port 0`)│
│  • Tabular profiler (CSV/TSV/JSON/JSONL) & duplicate key detection │
│  • Deterministic alias clustering & cross-source conflict engine   │
│  • 3 pre-done decision playbooks with real messy fixtures          │
│  • Counterfactual simulator & Markdown/Obsidian brief exporter     │
│  • Localhost HTTP domain proxy API for zero-Angular web panels     │
└────────────────────────────────────────────────────────────────────┘
```

## Provisioned Workspace Layout (`~/.krucible/kompile-harness`)

| Path | Role |
| --- | --- |
| `.mcp.json` | Spawns `krucible server --transport stdio --port 0` and binds `kompile.dashboard` to `mcp__krucible__get_decision_dashboard` |
| `product-chat-policy.json` | Trusted-local Kompile product web policy declaring `domainProxy.routes` and `.web` Decision Panels |
| `.kompile/roles/krucible-analyst.md` | Decision Analyst persona and native `.kgraph` + MCP gateway policy |
| `.kompile/agents/krucible-ops-channel.md` | Locked-down read-only verifier for Slack/Discord channels |
| `.kompile/skills/krucible-*.md` | Five slash skills (`ingest`, `reconcile`, `verify`, `audit`, `brief`) |
| `data/input_documents/krucible/` | Managed Fact Sheet & playbook source root |
| `data/crawls/kompile-harness-knowledge/graph.kgraph` | Portable knowledge graph opened directly by Contextual Intelligence (`:8083`) |
