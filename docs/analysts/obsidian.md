# Obsidian Decision Vault Plugin (`krucible-obsidian-bridge`)

Keep your operational research notes, supplier bulletins, and verified decision briefs right inside **Obsidian** — connected live to your local Krucible Harness over **ACP v1** and backed by atomic vault sync MCP tools.

## 1. Download & Install the Plugin

- **Pre-packaged ZIP:** [`krucible-obsidian-bridge.zip`](https://getkompile.github.io/krucible-harness/obsidian/krucible-obsidian-bridge.zip) ([`manifest.json`](https://getkompile.github.io/krucible-harness/obsidian/manifest.json) · [SHA-256](https://getkompile.github.io/krucible-harness/obsidian/krucible-obsidian-bridge.zip.sha256))
- **From your local `~/.krucible` install:** copy `~/.krucible/components/krucible/current/share/krucible/integrations/obsidian/krucible-obsidian-bridge/`

Extract the `krucible-obsidian-bridge/` directory into:

```text
<your-obsidian-vault>/.obsidian/plugins/krucible-obsidian-bridge/
```

Then enable **Krucible Decision Vault Bridge** under **Obsidian → Settings → Community Plugins**.

## 2. Start Local Krucible ACP Bridge

```bash
krucible acp --ws --port 9189
```

Paste the printed WebSocket Connect URL (`ws://127.0.0.1:9189/acp?token=...`) into **Settings → Krucible Decision Vault Bridge**.

## 3. Commands Inside Obsidian

| Command | What it does |
| --- | --- |
| **Verify selected claim in Krucible** | Sends highlighted claim + active note context to Krucible and inserts a `> [!check] SUPPORTED`, `> [!failure] REFUTED`, or `> [!question] UNKNOWN` proof-trace callout inline |
| **Send current note to Krucible Fact Sheet** | Stages the active Markdown note and profiles embedded tables |
| **Open Contextual Intelligence (`:8083`)** | Opens the visual `.kgraph` and Fact Sheets workspace in your browser |
| **Check Krucible ACP bridge status** | Displays active ACP WebSocket and `:8083` URLs |

## 4. Bidirectional Vault Sync via MCP

From `krucible chat` or `krucible web`, you can also sync entire folders without opening Obsidian:

- `obsidian_import_fact_sheet` — imports Markdown notes into `data/input_documents/krucible/obsidian/` and extracts `[[wikilinks]]`.
- `obsidian_export_decision_brief` — atomically writes a decision case's verdicts, derivation traces, conflict table, and fuzzy types into `<vault>/Krucible Decisions/<caseId>.md` with YAML frontmatter.
- `obsidian_sync_status` — lists all staged Obsidian notes in Krucible's managed retrieval root.
