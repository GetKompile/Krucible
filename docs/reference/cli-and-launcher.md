# CLI & Launcher Reference

```text
Usage: krucible [COMMAND] [OPTIONS]
```

| Command | Description |
| --- | --- |
| `krucible` / `krucible chat` | Launch interactive terminal analyst in `~/.krucible/kompile-harness` with `krucible-analyst` role |
| `krucible web [--web-port 9183] [--open-browser]` | Launch Kompile product web chat with `product-chat-policy.json` and zero-Angular Decision Workbench panels |
| `krucible ci` (alias: `studio`) | Launch Contextual Intelligence (`:8083`) pointed at Krucible's workspace |
| `krucible server [--transport stdio\|http] [--port 0]` | Run standalone `krucible-mcp-server` directly |
| `krucible setup <claude-code\|codex\|cursor\|all> [--dry-run] [--uninstall]` | Wire Krucible's local MCP server cleanly into external AI clients |
| `krucible acp --ws --port 9189` | Start ACP v1 WebSocket bridge for the Obsidian Decision Vault plugin |
| `krucible exec "<prompt>"` | Run a single headless decision turn |
| `krucible crawl [ARGS...]` | Run `kompile crawl --offline --document data/input_documents/krucible/` into `graph.kgraph` |
| `krucible erp <auth\|list\|status\|remove>` | Manage owner-private local credentials for all 11 supported ERPs (`kompile auth source erp`) |
| `krucible profile` | Display pre-enabled/disabled components, Excel/PDF/ERP loaders, chunker, and pipeline steps |
| `krucible models` | Display recommended messy-data local/hybrid model presets (`bge-base-en-v1.5`, `bge-m3`, `florence-2`) |
| `krucible doctor` | Verify Java 17+, MCP server, harness assets, Kompile runtime, and Contextual Intelligence |
| `krucible verify-artifact <jar>` | Verify JAR archive ZIP integrity |
| `krucible version` | Print installed Krucible version |

## Environment Variables

| Variable | Default | Purpose |
| --- | --- | --- |
| `KRUCIBLE_HOME` | `~/.krucible` | Dedicated Krucible home directory |
| `KRUCIBLE_WORKSPACE` | `~/.krucible/kompile-harness` | Managed workspace & single knowledge identity |
| `KRUCIBLE_CI_PORT` | `8083` | Port used by `krucible ci` |
| `KRUCIBLE_HARNESS_SYNC` | `1` | Set to `0` to keep custom local edits to `.kompile/roles` & skills |
| `KOMPILE_INSTALL_DIR` | Bundled or `~/.kompile` | Override which Kompile runtime `krucible` delegates to |
