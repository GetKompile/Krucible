---
name: krucible-ingest
display_name: Krucible Source Intake & Profiling
description: Profile messy CSV, TSV, JSON, PDF, or Obsidian sources and stage them into Krucible's managed Fact Sheet root.
category: decision-support
tools: mcp_tool_search, mcp_tool_call, crawl_discover, crawl_documents, crawl_control, crawl_result, knowledge_status
---
# Krucible Source Intake

Intake request: {{args}}

1. Call `mcp__krucible__krucible_knowledge_workspace` to verify `managedInputRoot`.
2. For structured tables (CSV/TSV/JSON/JSONL), call `mcp__krucible__profile_tabular_source` first to report column types, null rates, duplicate SKU/ID candidates, and formatting anomalies before crawling.
3. For Obsidian vault folders, call `mcp__krucible__obsidian_import_fact_sheet`.
4. Confirm with the user before launching `crawl_documents` over `data/input_documents/krucible/`.
5. Remind the user they can visually inspect the resulting `.kgraph` in Contextual Intelligence (`:8083` → `/#/kgraph` and `/#/fact-sheets`).
