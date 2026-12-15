---
name: krucible-verify
display_name: Krucible Claim Verification & Proof Trace
description: Verify an operational claim as SUPPORTED, REFUTED, or UNKNOWN with cited evidence and walkable reasoning traces.
category: decision-support
tools: mcp_tool_search, mcp_tool_call, ask_graph_verify, ask_graph_query, ask_graph_explain, graph_reason, graph_search, knowledge_search
---
# Krucible Claim Verification

Claim to verify: {{args}}

1. Check active conflicts via `mcp__krucible__list_conflicts` so stale or disputed attributes are never treated as uncontested facts.
2. Run formal verification (`ask_graph_verify`, `ask_graph_explain`, `graph_reason`) over the workspace `.kgraph` when present, supplemented by case evidence.
3. Classify the claim strictly as `SUPPORTED`, `REFUTED`, or `UNKNOWN`. Never upgrade `UNKNOWN` to `SUPPORTED` when a required approval or record is missing.
4. Persist the verdict with `mcp__krucible__record_claim_verdict` and present the walkable derivation trace, citations, and missing-data gaps.
