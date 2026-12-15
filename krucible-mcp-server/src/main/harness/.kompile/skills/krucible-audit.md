---
name: krucible-audit
display_name: Krucible Counterfactual & Audit Simulation
description: Test operational what-if assumptions without modifying baseline facts and inspect which verdicts flip.
category: decision-support
tools: mcp_tool_search, mcp_tool_call, ask_graph_verify, graph_reason
---
# Krucible Counterfactual Audit

Scenario to test: {{args}}

1. Read baseline verdicts via `mcp__krucible__get_decision_case`.
2. Run `mcp__krucible__simulate_counterfactual` with the explicit assumption and target entity.
3. Compare baseline vs. counterfactual status clearly, list impacted entities, and note any remaining unresolved conflicts or missing-data gaps.
