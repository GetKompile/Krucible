# Obsidian Decision Vault Plugin (`krucible-obsidian-bridge`)

Many analysts already keep vendor notes, supplier updates, contract clauses, and weekly ops reviews in **Obsidian**. With the **Krucible Obsidian Decision Vault** plugin, you can verify claims right inside your notes — inserting cited **`SUPPORTED`**, **`REFUTED`**, or **`UNKNOWN`** callouts without copy-pasting between apps.

## 1. Download & Install the Plugin

- **Download packaged ZIP:** [`krucible-obsidian-bridge.zip`](https://getkompile.github.io/Krucible/obsidian/krucible-obsidian-bridge.zip) ([`manifest.json`](https://getkompile.github.io/Krucible/obsidian/manifest.json) · [SHA-256](https://getkompile.github.io/Krucible/obsidian/krucible-obsidian-bridge.zip.sha256))
- **Or copy from your local install:** `~/.krucible/components/krucible/current/share/krucible/integrations/obsidian/krucible-obsidian-bridge/`

Unzip the `krucible-obsidian-bridge/` folder into:

```text
<your-obsidian-vault>/.obsidian/plugins/krucible-obsidian-bridge/
```

Then enable **Krucible Decision Vault Bridge** under **Obsidian → Settings → Community Plugins**.

## 2. Connect Obsidian to Your Local Krucible Workspace

Start the local bridge from your terminal:

```bash
krucible acp --ws --port 9189
```

Copy the printed local WebSocket URL (`ws://127.0.0.1:9189/acp?token=...`) into **Obsidian → Settings → Krucible Decision Vault Bridge**. All verification traffic stays strictly on `127.0.0.1` on your machine.

## 3. What You Can Do Inside Obsidian

| Command | How analysts use it |
| --- | --- |
| **Verify selected claim in Krucible** | Highlight any sentence in a weekly review or vendor memo and insert a formatted `> [!check] SUPPORTED`, `> [!failure] REFUTED`, or `> [!question] UNKNOWN` callout with exact source citations and open conflicts |
| **Send current note to Krucible Fact Sheet** | Push an analyst note — including any embedded Markdown tables — directly into your active Krucible case |
| **Open Contextual Intelligence (`:8083`)** | Jump straight to the visual graph and discrepancy workspace in your browser |
| **Check Krucible ACP bridge status** | Confirm your local connection and visual workspace URLs |

## 4. Keep Your Vault & Decision Briefs in Sync

You can also sync folders directly from `krucible web` or `krucible chat` without leaving Krucible:

- **Import working notes:** Pull a folder of Obsidian notes (including `[[wikilinks]]` and Markdown tables) into your Krucible workspace with `/krucible-ingest`.
- **Save decision briefs back to Obsidian:** Run `/krucible-brief` to write verdicts, citation traces, conflict summaries, and risk flags cleanly into `<your-vault>/Krucible Decisions/<case-name>.md`.
- **Technical MCP tool details:** See [27 Bundled MCP Tools](/reference/mcp-tools) for `obsidian_import_fact_sheet`, `obsidian_export_decision_brief`, and `obsidian_sync_status`.
