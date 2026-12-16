# AI Providers & Local Models

Krucible works with **the AI subscriptions your team already pays for** — and also comes with **built-in local model presets** so confidential spreadsheets, supplier contracts, and ERP extracts can stay completely private and offline on your own hardware.

---

## 1. Sign In With Your Existing AI Provider

Use your existing ChatGPT, Claude, Gemini, Copilot, or OpenRouter account directly inside `krucible web` or `krucible chat`:

```bash
# Sign in or switch models anytime inside chat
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
- **OpenRouter** and private company gateways (vLLM, LiteLLM, Ollama, or internal OpenAI-compatible endpoints)

Because your evidence, reconciled names, discrepancies, and citations live in your local workspace (not inside a chat thread), you can switch AI models mid-investigation without losing any work.

---

## 2. Built-In Local Models for Private & Offline Analysis

When you want sensitive invoices, pricing sheets, or international supplier documents processed completely on your own machine, Krucible pre-configures five specialized local presets:

| Built-In Role | Preset | What it helps you do |
| --- | --- | --- |
| **Fast English Search** | `bge-base-en-v1.5` | Quickly find matching rows, clauses, and policy exceptions across English spreadsheets, contracts, and ERP records |
| **Multilingual Search** | `bge-m3` | Search across international supplier sheets, customs tariffs, and non-English invoices |
| **High-Precision Ranking** | `ms-marco-MiniLM-L-6-v2` | Surfaces the exact relevant rows and contract clauses first so noisy boilerplate doesn't distract the analysis |
| **Scanned PDF & Stamp Reader** | `florence-2` | Reads scanned invoices, stamped delivery receipts, and image-only PDFs automatically |
| **Local Document Q&A** | `chat-model-document` | Runs grounded Q&A and citation summaries locally with no data leaving your machine |

Check your active presets anytime:

```bash
krucible models
```

Or review them visually under the **Components & Models** tab inside `krucible web`.

---

## 3. Keeping Sensitive Data Private

- **Isolated workspace:** All operational files, `.kgraph` evidence bases, and ERP credentials stay under `~/.krucible` (separate from any other tools on your machine).
- **Works offline:** Once local presets are installed, file health checks, vendor/SKU name matching, conflict detection, and claim verification run completely offline with zero external network calls.
- **Stable defaults out of the box:** Krucible pre-tunes local retrieval settings so spreadsheet and PDF indexing works reliably without manual configuration.

- **Technical details:** [Component Profile & Model Presets →](/concepts/component-profile)
- **Upstream local-models guide:** [Kompile Local Models ↗](https://getkompile.github.io/kompile/local-models/)
