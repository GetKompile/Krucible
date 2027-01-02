# AI Providers & Local Models

Krucible works with **the AI accounts your team already uses** — and also includes **built-in offline local models** so confidential price sheets, supplier contracts, parts catalogs, and ERP extracts never have to leave your computer.

---

## 1. Sign In With Your Existing AI Account

Use your existing ChatGPT, Claude, Gemini, Copilot, or OpenRouter account directly inside `krucible web` or `krucible chat`:

```bash
# Launch chat, then sign in or switch models anytime
krucible chat
# Inside chat:
/login
/model
```

Supported providers include:
- **OpenAI / ChatGPT**
- **Anthropic / Claude**
- **Google Gemini**
- **GitHub Copilot**
- **OpenRouter** and private company AI gateways

Because your cleaned catalog, matched SKU names, conflicts, and row citations are stored locally on your machine (not inside a chat thread), you can switch AI providers mid-project without losing any work.

---

## 2. Built-In Local Models for Private & Offline Work

When you want sensitive supplier pricing, bills of materials, or international invoices processed completely offline on your own computer, Krucible pre-configures five specialized local capabilities:

| Built-In Role | What it helps you do |
| --- | --- |
| **Fast English Catalog Search** | Quickly find matching SKU rows, part descriptions, and policy clauses across English spreadsheets, contracts, and ERP pulls |
| **Multilingual Search** *(opt-in)* | Search across international supplier sheets, customs tariffs, and non-English invoices |
| **High-Precision Row Ranking** | Brings the exact relevant spreadsheet rows and contract clauses to the top so boilerplate text doesn't get in the way |
| **Scanned PDF & Stamp Reader** | Reads scanned vendor invoices, stamped delivery receipts, and image-only PDFs automatically |
| **Local Document Q&A** | Answers catalog and audit questions with citations completely offline — zero data leaves your computer |

View or toggle your active presets anytime in **`krucible web`** under the **Components & Models** tab, or run:

```bash
krucible models
```

---

## 3. Keeping Sensitive Data Private

- **Isolated local folder:** All catalog files, saved `.kgraph` snapshots, and ERP logins stay inside `~/.krucible` on your machine.
- **Works offline:** Once local models are downloaded, file health checks, SKU/vendor matching, conflict review, and claim verification run completely offline with zero external network calls.
- **Ready out of the box:** Local settings come pre-tuned for spreadsheets and PDFs so you don't have to tweak configuration files manually.

- **For Developers:** [Component Profile & Exact Model Preset IDs →](/concepts/component-profile) · [Upstream Kompile Local Models ↗](https://docs.getkompile.com/local-models/)
