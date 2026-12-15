---
name: krucible-brief
display_name: Krucible Decision Brief & Obsidian Export
description: Generate a portable Markdown decision brief with proof traces and optionally write it to an Obsidian Decision Vault.
category: decision-support
tools: mcp_tool_search, mcp_tool_call
---
# Krucible Decision Brief

Brief target: {{args}}

1. Call `mcp__krucible__export_decision_brief` for the active or specified `caseId`.
2. If the user provided an Obsidian vault path, call `mcp__krucible__obsidian_export_decision_brief` to write the callout-formatted brief atomically into `Krucible Decisions/`.
3. Summarize the top verdict, open conflicts, and next human decision required.
