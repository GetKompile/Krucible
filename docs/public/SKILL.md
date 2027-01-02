---
name: krucible
description: Use Krucible's local-first decision support MCP server to organize messy product catalogs, large SKU/parts lists, Excel/CSV/Markdown tables, scanned PDFs, and 11 read-only ERP exports with row-level citations and zero counting drift.
homepage: https://krucible.getkompile.com/
license: Apache-2.0
---

# Krucible Agent Skill

Krucible (`GetKompile/Krucible`) is an Apache-2.0, local-first operational decision workbench isolated under `~/.krucible`. It ships **28 deterministic MCP tools**, 6 resources, 5 prompts, and a localhost HTTP Domain Proxy API (`/api/krucible/*`).

## Install & Connect in One Command

```bash
# 1. Install Krucible locally into ~/.krucible (macOS & Linux)
curl -fsSL https://raw.githubusercontent.com/GetKompile/Krucible/main/install.sh | bash

# 2. Wire Krucible's stdio MCP server into Claude Code, Codex, or Cursor
krucible setup all --dry-run    # preview changes safely first
krucible setup all              # write mcpServers.krucible cleanly

# 3. Verify installation
krucible doctor
```

## Core Operating Rules for AI Agents

1. **Orient first:** Call `get_decision_dashboard` and `krucible_knowledge_workspace` to inspect active cases, open conflicts, and `.kgraph` state.
2. **Profile & aggregate tables deterministically:**
   - Call `profile_tabular_source` on `.xlsx`, `.xlsm`, `.csv`, `.tsv`, `.json`, `.jsonl`, or Markdown tables before drawing conclusions.
   - **Never count or sum table rows manually in prose.** Call `aggregate_tabular_source` (for local files/snippets) or Kompile's `graph_aggregate` (for crawled `.kgraph` `TABLE_ROW` entities) for exact `COUNT`/`SUM`/`AVG`/`MIN`/`MAX` rollups with case/snake_case-resilient filters and `groupBy`.
3. **Match aliases & surface conflicts transparently:**
   - Use `reconcile_entity_aliases` (supporting both string similarity and cross-column `recordPairs` like `{"id": "SKU-4410", "name": "Cab Sauv 750ml"}`).
   - Use `detect_source_conflicts` / `list_conflicts`. Never silently overwrite a source disagreement; record operator decisions with `resolve_conflict`.
4. **Emit three-valued verdicts with citations & zero fabrication:**
   - Classify every operational claim strictly as **`SUPPORTED`**, **`REFUTED`**, or **`UNKNOWN`** via `record_claim_verdict` (paired with Kompile's `ask_graph_verify` / `ask_graph_query` when `.kgraph` exists).
   - Keep `UNKNOWN` holds honest with explicit `missingDataGaps` whenever a required approval or document is absent.
5. **Test fixes safely & keep ERP logins private:**
   - Use `simulate_counterfactual` (and Kompile `graph_reasoning_query(operation="SCENARIO")`) for isolated what-if checks.
   - Never ask for or echo ERP passwords or API keys in chat — generate secret-free login commands via `build_erp_auth_command` (`krucible erp auth`) and validate pulls fail-closed with `plan_erp_crawl`.

## Key Documentation Links

- Documentation Home: https://krucible.getkompile.com/
- Full Markdown Export (`llms-full.txt`): https://krucible.getkompile.com/llms-full.txt
- 28 Bundled MCP Tools & HTTP API: https://krucible.getkompile.com/reference/mcp-tools
- OpenAPI 3.1 Spec: https://krucible.getkompile.com/openapi.json
- 11 ERP Endpoint & Auth Specs: https://krucible.getkompile.com/developers/erp-endpoints
