# Krucible Decision Vault — Obsidian ACP v1 Bridge Plugin (`krucible-obsidian-bridge`)

Connect **Obsidian** directly to your local **Krucible Harness** over **Agent Client Protocol (ACP) v1** (`krucible acp --ws --port 9189`) and pair with Krucible's bundled `obsidian_import_fact_sheet` / `obsidian_export_decision_brief` MCP tools.

## Install in Obsidian

1. Download [`krucible-obsidian-bridge.zip`](https://getkompile.github.io/krucible-harness/obsidian/krucible-obsidian-bridge.zip) (or copy `share/krucible/integrations/obsidian/krucible-obsidian-bridge/` from your `~/.krucible` install).
2. Extract `krucible-obsidian-bridge/` into `<your-vault>/.obsidian/plugins/krucible-obsidian-bridge/`.
3. Open **Obsidian → Settings → Community Plugins**, enable **Krucible Decision Vault Bridge**, and configure your ACP URL.

## Connect to Local Krucible

1. Start Krucible's local ACP WebSocket bridge:
   ```bash
   krucible acp --ws --port 9189
   ```
2. In Obsidian **Settings → Krucible Decision Vault Bridge**, paste the Connect URL (e.g. `ws://127.0.0.1:9189/acp?token=...`).
3. Use the Command Palette (`Ctrl/Cmd+P`):
   - **Krucible: Verify selected claim in Krucible (insert proof-trace callout)**
   - **Krucible: Send current note to Krucible Fact Sheet**
   - **Krucible: Open Contextual Intelligence (:8083) in browser**
   - **Krucible: Check Krucible ACP bridge status**
