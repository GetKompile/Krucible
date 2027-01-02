# Obsidian Notes Plugin

Many analysts keep supplier notes, product change logs, contract clauses, and weekly ops reviews in **Obsidian**. With the **Krucible Obsidian Plugin**, you can highlight any claim right inside your notes and insert a cited **`SUPPORTED`**, **`REFUTED`**, or **`UNKNOWN`** callout without copy-pasting between apps.

---

## 1. Download & Install the Plugin

- **Download packaged ZIP:** [`krucible-obsidian-bridge.zip`](https://krucible.getkompile.com/obsidian/krucible-obsidian-bridge.zip) ([`manifest.json`](https://krucible.getkompile.com/obsidian/manifest.json) · [SHA-256](https://krucible.getkompile.com/obsidian/krucible-obsidian-bridge.zip.sha256))
- **Or copy from your local install:** `~/.krucible/components/krucible/current/share/krucible/integrations/obsidian/krucible-obsidian-bridge/`

Unzip the `krucible-obsidian-bridge/` folder into:

```text
<your-obsidian-vault>/.obsidian/plugins/krucible-obsidian-bridge/
```

Then enable **Krucible Decision Vault Bridge** under **Obsidian → Settings → Community Plugins**.

---

## 2. Connect Obsidian to Krucible on Your Machine

Start the local connection bridge from your terminal (this runs strictly on your own computer so Obsidian can talk to your local Krucible workspace):

```bash
krucible acp --ws --port 9189
```

Copy the local connection URL it prints into **Obsidian → Settings → Krucible Decision Vault Bridge**. No notes or credentials leave your computer.

---

## 3. What You Can Do Inside Obsidian

| Command | How analysts use it |
| --- | --- |
| **Verify selected claim in Krucible** | Highlight any sentence in a catalog review or vendor memo and insert a formatted `SUPPORTED`, `REFUTED`, or `UNKNOWN` callout with exact row/page citations and open conflicts |
| **Send current note to Krucible Fact Sheet** | Push an analyst note — including embedded Markdown tables — straight into your active Krucible project |
| **Open Visual Catalog Explorer** | Jump straight to the browser map and conflict view |
| **Check Krucible bridge status** | Confirm your local Obsidian connection is active |

---

## 4. Keep Your Vault & Decision Briefs in Sync

You can also sync folders directly from `krucible web` or `krucible chat` without leaving Krucible:

- **Import working notes:** Pull a folder of Obsidian notes (including `[[wikilinks]]` and Markdown tables) into your Krucible project with `/krucible-ingest`.
- **Save decision briefs back to Obsidian:** Run `/krucible-brief` to write verdicts, citation trails, conflict summaries, and risk flags cleanly into `<your-vault>/Krucible Decisions/<case-name>.md`.
- **For Developers:** See [28 Bundled MCP Tools & HTTP API →](/reference/mcp-tools) for the underlying Obsidian sync tools and ACP protocol details.
