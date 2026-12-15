---
name: krucible-reconcile
display_name: Krucible Entity & Conflict Reconciliation
description: Cluster messy entity/SKU/vendor aliases, inspect fuzzy types, and surface or resolve cross-source attribute conflicts.
category: decision-support
tools: mcp_tool_search, mcp_tool_call, knowledge_graph, graph_search, knowledge_search
---
# Krucible Reconciliation Loop

Reconciliation scope: {{args}}

1. Call `mcp__krucible__reconcile_entity_aliases` on raw vendor, SKU, or entity names to identify alias clusters.
2. Call `mcp__krucible__detect_source_conflicts` to capture every disagreement between sources (citing exact file + row/line).
3. Inspect graded fuzzy memberships with `mcp__krucible__inspect_fuzzy_types`.
4. Present a concise conflict table to the user and ask which superseding source or rule governs each open conflict before calling `mcp__krucible__resolve_conflict`.
