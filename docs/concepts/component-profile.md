# Component Profile, Loaders & Messy-Data Presets

One major advantage of shipping **Krucible** as a dedicated Kompile spin is pre-enabling the exact loaders, chunkers, PDF/OCR routing, and local model presets needed for messy operational data—while pre-disabling coding IDE clutter so small models and analysts stay focused.

## Pre-Enabled vs. Pre-Disabled Matrix (`config/krucible-profile.json`)

| Layer | Pre-Enabled (Default ON) | Pre-Disabled (Default OFF) |
| --- | --- | --- |
| **Kompile Built-In Extensions** | `builtin.knowledge`, `builtin.graph`, `builtin.crawl`, `builtin.model`, `builtin.pipeline` | `builtin.code` (`code_search`, `code_graph`, `local_code_index`) |
| **Document & Table Loaders** | **`ExcelLoaderImpl`** (`.xls`/`.xlsx`/`.xlsm`/`.ods` sheet Markdown + formula dependency graph + decision tables), **`PdfTableLoaderImpl` / Tabula**, **CSV/TSV/JSONL Profiler**, **11 Read-Only ERPs**, **Obsidian Vaults**, **Slack/Email/Drive/OneDrive/Notion**, **VLM OCR PDF** (`AUTO` fallback) | `audio-loader`, `reddit-crawler` |
| **Chunking & Graph Extraction** | `table-aware` chunker (`kompile-chunker-table-aware`), `AUTO` PDF routing (`TEXT_EXTRACTION` + Tabula first, VLM fallback on scans), `BOTH` table storage, `ENTITIES_THEN_RELATIONS` pass strategy | Raw fixed-window table splitting; forced VLM on digital PDFs |
| **Pipeline Steps** | `LOADING`, `MARKDOWN_EXTRACTION`, `CHUNKING`, `LEXICAL_INDEX`, `GRAPH_EXTRACTION`, `VECTOR_INDEXING`, `ENTITY_RESOLUTION` | `ENRICHMENT`, `LEARNING` (toggled on via `deep-reconciliation-audit` or `set_component_enabled`) |
| **Companion Surfaces** | Contextual Intelligence (`:8083`), `local-runtime` | Crawl Manager (`:8082`, opt-in), Coding Tools (`:8084`, disabled) |

## Managed Kompile Config Files Provisioned Automatically

Running any `krucible` command provisions real Kompile config files into `~/.krucible/kompile-harness/config/` (project-over-global precedence; existing user edits are preserved):

- `config/krucible-profile.json` — component enable/disable matrix
- `config/processing-route-config.json` — `pdfRoutingMode: "AUTO"` with `local-vlm` → `host-chat-model` fallback
- `config/graph-extraction-config.json` — `decomposedPassStrategy: "ENTITIES_THEN_RELATIONS"` + operational entity/relation defaults (`SKU`, `Bundle`, `Vendor`, `Invoice`, `PurchaseOrder`, `Warehouse`, `Contract`, `TariffSchedule`)
- `config/crawl-presets.json` — 3 presets: `spreadsheets-and-erp` (default), `scanned-invoices-and-pdfs`, and `deep-reconciliation-audit`
- `config/model-presets.json` — declarative local/hybrid model stack (`bge-base-en-v1.5`, optional `bge-m3`, `ms-marco-MiniLM-L-6-v2` reranker, lazy `florence-2` OCR VLM, `chat-model-document`)
- `config/nd4j-environment-config.json` — safe defaults (`optimizerFp16: false` to prevent all-NaN BGE embeddings on CUDA)

## Inspect or Toggle Anytime

```bash
# Terminal summary of enabled/disabled components & recommended models
krucible profile
krucible models
```

Or open the **Components & Models** tab in `krucible web` (backed by `get_spin_profile`, `set_component_enabled`, and `get_messy_data_preset`).
