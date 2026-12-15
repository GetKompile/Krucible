# External MCP Client Presets

Any MCP-compatible coding or ops agent (Claude Code, Codex, OpenCode, Cursor, Claude Desktop) can query Krucible's operational decision engine over stdio without accessing raw ERP or workspace credentials.

Drop `claude-code.mcp.json` into your repository's `.mcp.json` (or merge the `krucible` server block), then ask your agent to call:

- `list_decision_packs` / `load_decision_pack`
- `profile_tabular_source`
- `reconcile_entity_aliases`
- `detect_source_conflicts` / `list_conflicts` / `resolve_conflict`
- `record_claim_verdict` / `simulate_counterfactual` / `export_decision_brief`
- `obsidian_import_fact_sheet` / `obsidian_export_decision_brief`
