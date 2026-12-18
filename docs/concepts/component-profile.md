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

- `config/krucible-profile.json` — component enable/disable matrix + header-preserving table chunking (`preserveHeadings`, `preserveTableHeaders`, `newlineAlignedOverlap`, `preserveRawTextForTables`, `deterministicTableGraphExtraction`)
- `config/processing-route-config.json` — `pdfRoutingMode: "AUTO"` with `local-vlm` → `host-chat-model` fallback, plus `preserveRawTextForTables: true` and `deterministicTableGraphExtraction: true`
- `config/graph-extraction-config.json` — `decomposedPassStrategy: "ENTITIES_THEN_RELATIONS"`, 2-hop hub-isolated semantic PPR (`semanticPprHops: 2`, `serializeRelationFirst: true`, `excludeHubTypes: ["DOCUMENT", "CHUNK", "FOLDER", "TOPIC", "KNOWLEDGE_BASE"]`), open-schema verification (`openSchemaVerification: true`, `schemaPromptBudgetChars: 32000`), `deterministicTableProjection: true`, and operational entity/relation defaults (`SKU`, `Bundle`, `Vendor`, `Invoice`, `PurchaseOrder`, `Warehouse`, `Contract`, `TariffSchedule`)
- `config/crawl-presets.json` — 3 presets (`spreadsheets-and-erp`, `scanned-invoices-and-pdfs`, `deep-reconciliation-audit`), all pre-configured with `preserveHeadings`, `preserveTableHeaders`, `newlineAlignedOverlap`, `preserveRawTextForTables`, and `deterministicTableGraphExtraction`
- `config/model-presets.json` — declarative local/hybrid model stack (`bge-base-en-v1.5`, optional `bge-m3`, `ms-marco-MiniLM-L-6-v2` reranker, lazy `florence-2` OCR VLM, `chat-model-document`)
- `config/nd4j-environment-config.json` — safe defaults (`optimizerFp16: false` to prevent all-NaN BGE embeddings on CUDA)

## Recommended Preset Selection (Benchmark-Backed)

Across **118 live upstream Kompile benchmark suites** (`2026-12-17` baseline on Claude Opus 5.5 `--effort low`, `0` runtime errors), choosing the right preset avoids both unnecessary latency on clean lookups and silent accuracy drops on multi-hop or long-document audits:

| Preset / Toggle | When to Use It | Why (Measured Signal) |
| --- | --- | --- |
| **`spreadsheets-and-erp`** *(default, `$0` deterministic table `.kgraph`)* | Day-to-day SKU catalogs, multi-tab Excel price books, CSV exports, ERP pulls, contract clauses, and multilingual sheets | Header-preserving chunking (`preserveTableHeaders`, `newlineAlignedOverlap`) + `deterministicTableGraphExtraction` (`LocalTableGraphExtractor`) already matches or beats full-document `oracle-docs` on `BizBench SEC-NUM` (`+18.8 pp`), `FinQA` (`1.000`), `WTQ` (`1.000`), `LegalBench MAUD` (`+16.7 pp`), and 18-language retrieval (`48/48` Rank #1) at `~2–5s` median latency |
| **`scanned-invoices-and-pdfs`** | Vendor PDFs, bills of lading, stamped/scanned addenda, and multi-column spec sheets | Runs fast digital PDF table extraction first and routes only scanned/image pages to `AUTO` VLM OCR while preserving raw table layout (`preserveRawTextForTables: true`) |
| **`deep-reconciliation-audit`** *(adds semantic `GRAPH_EXTRACTION`, `ENRICHMENT`, `LEARNING`)* | Cross-file multi-hop SKU/vendor/warehouse joins, `100 KB+` binders/filings, or strict compliance gating | Activates hub-isolated 2-hop semantic PPR (`graph_search`) and open-schema symbolic verification (`ask_graph_verify`, `32K` budget) — driving `+12.5` to `+50.0 pp` lifts on multi-hop/long-doc suites (`MuSiQue`, `NarrativeQA`, `DocFinQA`) and `100%` abstention / `0.0%` fabrication on missing-evidence traps |
| **Keep `VECTOR_INDEXING` ON + `optimizerFp16: false`** | Heavily paraphrased or anchor-stripped user questions | Pure lexical search degrades when questions omit literal SKU/entity anchors (`AdversarialQA` watchout); hybrid dense + `.kgraph` recovers semantic recall, while `optimizerFp16: false` prevents all-NaN BGE embeddings on CUDA |

> [!NOTE]
> **Benchmark Disclaimer:** These preset recommendations reflect a dated `2026-12-17` snapshot on Claude Opus 5.5 (`--effort low`) + Claude Haiku extractor over stratified `N = 4–20` RAG slices and full-dataset memory suites (`LongMemEval-S`, `LoCoMo`). Always validate preset accuracy and latency on a representative sample of your own files before standardizing across a team. See **[Operational Recommendations & Benchmarks by Domain →](/concepts/benchmarks-by-domain#operational-recommendations)** and **[Excel, PDFs & Messy Tables →](/analysts/spreadsheets-and-pdfs)**.

## Inspect or Toggle Anytime

```bash
# Terminal summary of enabled/disabled components & recommended models
krucible profile
krucible models
```

Or open the **Components & Models** tab in `krucible web` (backed by `get_spin_profile`, `set_component_enabled`, and `get_messy_data_preset`).
