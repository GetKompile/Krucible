# AI Providers & Local Models

Krucible works with **any frontier AI provider** you already use — and also ships **pre-wired local model presets** for private retrieval, reranking, and scanned-document parsing so sensitive spreadsheets and ERP records can stay completely on your own hardware.

---

## 1. Using Cloud AI Providers (ChatGPT, Claude, Gemini, OpenRouter)

Just like Kompile and Elthoria, Krucible lets you sign in with your existing AI provider subscriptions or API keys directly from `krucible chat` or `krucible web`:

```bash
# Interactive setup or switch providers anytime inside chat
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
- **OpenRouter** and any OpenAI-compatible private endpoint (vLLM, LiteLLM, Ollama, corporate gateway)

You can switch models mid-investigation without losing your Fact Sheets, `.kgraph` entities, open conflicts, or proof traces.

---

## 2. Krucible's Curated Local Model Presets

For private document intake, multilingual supplier sheets, and scanned invoices, Krucible pre-configures four task-specific local presets:

| Role | Preset Model | Purpose in Krucible |
| --- | --- | --- |
| **Default Embeddings** | `bge-base-en-v1.5` | Fast, accurate local dense retrieval over English spreadsheets, contracts, and ERP records |
| **Multilingual Embeddings** | `bge-m3` | Cross-lingual supplier sheets, customs tariffs, and international invoices |
| **Precision Reranker** | `ms-marco-MiniLM-L-6-v2` | Re-scores candidate rows and clauses before verification so noisy chunks do not distract the reasoner |
| **Scanned PDF / Table VLM** | `florence-2` | Reads scanned invoices, stamped receipts, and image-only PDFs automatically under `AUTO` routing |
| **Document Chat Preset** | `chat-model-document` | Local grounded Q&A and extraction tuned for operational tables and proof-trace synthesis |

Inspect the active model presets anytime:

```bash
krucible models
```

Or open the **Components & Models** tab inside `krucible web`.

---

## 3. Keeping Data Local & Private

- **Isolated state:** All workspace data, `.kgraph` files, and credentials live under `~/.krucible` (never mixed with `~/.kompile`).
- **Offline-capable verification:** Once local models are staged, profiling, alias clustering, conflict detection, and graph verification run completely offline with zero outbound network calls.
- **No silent precision traps:** Krucible ships a managed runtime configuration that keeps embedding precision stable out of the box (preventing NaN embedding corruption on document crawls).

- **Technical configuration details:** [Component Profile & Model Presets →](/concepts/component-profile)
- **Upstream local-models guide:** [Kompile Local Models ↗](https://getkompile.github.io/kompile/local-models/)
