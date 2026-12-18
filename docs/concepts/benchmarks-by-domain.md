# Empirical Benchmarks by Domain (118 Live Suites)

> [!IMPORTANT]
> **Baseline Snapshot (`2026-12-17`):** Every score on this page comes from live runs of the exact retrieval, table-projection, `.kgraph`, and verification engine powering Krucible (via upstream Kompile's `evals/run.sh`) on **Claude Opus 5.5 (`--effort low`)** across **118 live benchmarks** (**112 RAG, Graph & Tabular suites**, `1,380+` live cases + **6 AI Agent Memory suites**, `2,566` live cases — **0 runtime errors**).

> [!WARNING]
> **Benchmark Scope & Transferability Disclaimer:**
> 1. **Single Frontier Model Snapshot:** All runs were executed on **December 16–17, 2026** with **Anthropic Claude Opus 5.5 (`--effort low`)** as the answering model and **Claude Haiku** as the semantic `.kgraph` / observer extractor (with zero-LLM deterministic extraction on lexical and tabular suites).
> 2. **Sample Sizes Differ by Track:** The **112 RAG, Graph & Tabular suites** use stratified slices (`N = 4–20` per suite, `1,380+` live cases) and **BEAM `100K–10M`** uses stratified `N = 20` slices across all 10 abilities, whereas **LongMemEval-S (`500/500`)** and **LoCoMo (`1,986/1,986`)** are full official datasets.
> 3. **Public Benchmarks ≠ Guarantees on Private Data:** Scores will vary with different AI providers (OpenAI, Gemini, or local quantized models), scanned-PDF OCR noise, or company-specific ERP/SKU conventions. Treat these results as directional architectural guidance and validate on a small slice of your own files using a **[Krucible Playbook](/playbooks/)** or upstream Kompile's **`evals/run.sh`** before locking production presets.

Ordinary AI chat flattens multi-tab workbooks, loses track of row headers on dense tables, drops intermediate links across separate files, and guesses when a required approval or record is missing. Testing the same frontier model head-to-head across **11 operational domains** shows exactly where Krucible's structured tables, `.kgraph` traversal, and three-valued verdicts deliver measurable gains — and where to enable deeper graph reasoning.

---

## Executive Summary by Domain

| Domain | Mapped Krucible Workload | Live Suites | Raw Frontier Model (`no-kb`) | Grounded Krucible / Kompile Best | Key Takeaway |
| --- | --- | ---: | ---: | ---: | --- |
| **1. Finance, Accounting & SEC Filings** | AP 3-way match, GL footnotes, multi-table financial rollups | 12 | `0.000–0.357` | **`0.750–1.000`** | Beats full-filing `oracle-docs` on `BizBench SEC-NUM` (`+18.8 pp`), `FinQA` (`+16.7 pp`), `ConvFinQA` (`+16.7 pp`), `FinanceBench` (`+8.4 pp`) |
| **2. Messy, Hierarchical & Statistical Tables** | Supplier price books, BOMs, CSV/Excel rollups, scanned bulletins | 13 | `0.000–0.533` | **`0.813–1.000`** | Zero-LLM table-to-graph projection (`LocalTableGraphExtractor` + `graph_aggregate`) hits `1.000` on `OfficeQA`, `WTQ`, `TabMWP`, `TabFact`; beats oracle on `ChartQA` (`+6.3 pp`) and `FeTaQA` (`+3.5 pp`) |
| **3. Entity Linking & Multi-Hop Graphs (KGQA)** | SKU/part reconciliation, supplier-to-warehouse-to-order joins | 11 | `0.000–0.500` | **`0.547–1.000`** | Agentic `.kgraph` search beats **both** chunk RAG and `oracle-docs` with **zero losses** on `RoG-CWQ` (`+17.0 pp` vs. oracle) and `RoG-WebQSP` (`+9.4 pp` vs. oracle), and `+45.8 pp` over chunk RAG on `MuSiQue` |
| **4. Deductive & Causal Operational Rules** | Cold-chain eligibility, tariff exceptions, multi-step policy chains | 4 | `0.000–0.375` | **`0.867–1.000`** | **Zero losses vs. `oracle-docs` across all 4 suites** (`ProofWriter Depth-5` `1.000`, `ROPES` `1.000`, `LogiQA` `0.938` `+12.5 pp` above oracle, `FOLIO` `0.867` `15/15` oracle parity) |
| **5. Fact Verification, Conflicts & Abstention** | `SUPPORTED` / `REFUTED` / `UNKNOWN` verdicts & conflict gating | 15 | `0.000–0.583` | **`0.600–1.000`** | **`100%` abstention & `0.000` fabrication** on missing-evidence traps (`Multi-Domain Grounding`); **`0/16` poisoned answers** on `RGB Counterfactual` (`0.942`) |
| **6. Contracts, M&A & Regulatory Audits** | MSA waivers, governing-law checks, tariff & compliance audits | 10 | `0.000–0.417` | **`0.833–1.000`** | Targeted clause retrieval hits **`1.000`** on `CUAD Audit`, `CUAD Governing Law`, `MAUD` (`+16.7 pp` above oracle), and `LEDGAR` — at up to `2×` lower latency than full-contract context |
| **7. Enterprise RAGBench (8 Domains)** | Support manuals, technical specs, Q&A grounding | 8 | `0.427` mean | **`0.802` mean** | Beats full-document `oracle-docs` (`0.781`, `+2.1 pp`) across 96 balanced enterprise adherence cases |
| **8. Biomedical, Clinical & Scientific** | Lab specs, clinical/safety studies, scientific data tables | 10 | `0.125–0.500` | **`0.600–0.877`** | Beats oracle on `HealthVer` (`+6.7 pp`), `PubMedQA`, and `SciQ`; exact `16/16` oracle parity on `SciTableQA` (`0.875`) |
| **9. Long Documents, Timelines & Dialogues** | 300 KB+ manuals, policy handbooks, multi-turn case threads | 10 | `0.000–0.700` | **`0.521–0.900`** | Agentic iterative search outperforms both chunk RAG and oracle on `NarrativeQA` (`+25.0 pp` vs. RAG, `+10.3 pp` vs. oracle) and `QuALITY` (`0.900`, `5/5` hard) |
| **10. Multilingual Catalogs (18 Languages / 11 Scripts)** | Global supplier sheets, non-Latin SKU specs & customs docs | 4 | `0.000–0.117` | **`0.607–0.917`** | **`100%` Rank #1 retrieval (`48/48`)** across Arabic, Chinese, Korean, Russian, Greek, Hindi, Thai, Japanese, Vietnamese, and European languages; `CMRC 2018` beats oracle by `+8.3 pp` |
| **11. Long-Term Workspace & Session Memory** | Multi-week operational investigations & analyst decision history | 6 | `0.0%–35.0%` | **`61.7%–91.8%`** | Zero-LLM timeline memory hits **`88.6%`** on full `LongMemEval-S` (500/500, `99.4%` recall), **`91.8%`** on full `LoCoMo` (1,986/1,986, `99.1%` recall), **`78.8%`** on `BEAM 100K`, and **`78.3%`** on `BEAM 1M`; Haiku Observer + temporal shards hits **`61.7%`** on `BEAM 10M` (`+51.1 pts` on `event_ordering`, `+36.7 pts` on `summarization`) |

---

## Detailed Per-Domain Findings

### 1. Finance, Accounting & Multi-Table SEC Filings
- **Benchmarks:** `OfficeQA` (`treasury-mini`), `DocFinQA` (600 KB 10-K filings), `DocMath-Eval`, `Kensho BizBench` (`SEC-NUM`, `CodeTAT-QA`, `CodeFinQA`, `ConvFinQA`), `FinQA`, `ConvFinQA`, `TAT-QA`, `FinanceBench`, `MultiHiertt`, `Financial-QA-10K`, `FinDER`.
- **What we observed:** Passing a whole 600 KB filing or multi-table footnote straight into a prompt causes row-alignment drift across fiscal years and units. Focused chunk retrieval and deterministic table-to-graph indexing (`LocalTableGraphExtractor`, `$0` LLM crawl cost) consistently matched or outperformed full-filing `oracle-docs`:
  - **`BizBench SEC-NUM` (`372` table entities):** `no-kb 0.000` → **`rag 0.938` (`+18.8 pp` above oracle `0.750`)** & **`kompile-kb-agent 0.875` (`+12.5 pp` above oracle)**.
  - **`FinQA` (`113` table entities):** `no-kb 0.167` → **`kompile-kb-agent 1.000` (`12/12`, `+16.7 pp` above oracle `0.833`)**.
  - **`DocFinQA` (`16,553` entities across 12 full 10-K filings):** `no-kb 0.333` → `rag 0.417` → **`kompile-kb-agent 0.583` (`+16.7 pp` vs. chunk RAG)**.
  - **`DocMath-Eval` (multi-table financial/technical math):** `no-kb 0.000` → `rag 0.188` → **`kompile-kb-agent 0.375` (`2×` chunk RAG, `100%` of oracle)**.
  - **`BizBench CodeTAT-QA` / `CodeFinQA` / `ConvFinQA`:** Exact `100%` oracle parity (`0.938` / `0.750` / `0.875`, with `Acc@5% = 1.000` on `CodeTAT-QA` and `Hard@1% = 1.000` on `ConvFinQA`).
- **What this means for Krucible:** Multi-tab spreadsheets, vendor invoices, and ERP ledger exports stay accurate at scale (`16K+` row entities) without OOMs, currency-column splitting, or silent sign drops (`-$4,017` / Unicode minus preserved cleanly).

### 2. Messy, Hierarchical & Statistical Tables
- **Benchmarks:** `OfficeQA`, `HiTab` (US Census / BLS / StatCan), `ChartQA` (Statista / Pew / OWID CSVs), `SciTableQA` (Amazon Textract), `WikiTableQuestions`, `TabMWP`, `TabFact`, `SciTab`, `InfoTabS`, `FeTaQA`, `QTSumm`, `TableBench`, `Logic2Text`.
- **What we observed:** Projecting Markdown, CSV/TSV, and fixed-width ASCII tables into typed `TABLE` and `TABLE_ROW` entities lets Krucible answer exact rollups deterministically via `graph_aggregate` and `graph_search`:
  - **`WikiTableQuestions` (`437` entities):** `no-kb 0.167` → `rag 0.917` → **`kompile-kb-agent 1.000` (`12/12`, live `graph_aggregate`, `+8.3 pp` above oracle)**.
  - **`ChartQA` (`138` entities):** `no-kb 0.063` → **`rag 0.813` (`+6.3 pp` above oracle `0.750`, zero losses)** & `kompile-kb-agent 0.750`.
  - **`HiTab` (`0.938`, `Acc@5% 1.000`), `TabMWP` (`1.000`), `TabFact` (`1.000`), `InfoTabS` (`0.933`, `15/15` oracle parity, `5.8×` faster p95), `SciTableQA` (`0.875`, `16/16` oracle parity), `QTSumm` (`0.423`, `100%` of oracle, winning `9/16` head-to-head)**.
- **What this means for Krucible:** Analysts can drop real-world hierarchical tables (multi-level column headers, mixed units, scanned Textract CSVs) straight into a workspace without manual pre-cleaning.

### 3. Entity Linking & Multi-Hop Knowledge Graph Traversal
- **Benchmarks:** `RoG-CWQ`, `RoG-WebQSP`, `MuSiQue`, `MuSiQue-Hard v2` (3-hop & 4-hop), `2WikiMultiHopQA`, `HotpotQA`, `HybridQA` (Dual-Graph), `FRAMES`, `HOVER`, `Bamboogle`, `GraphRAG-Bench` (`Medical` & `Novel`).
- **What we observed:** Plain chunk retrieval stalls whenever the answer requires hopping through an intermediate entity that never appears in the user's question. `.kgraph` neighborhood traversal resolves those bridge entities directly:
  - **Freebase KGQA (`RoG-CWQ` `2,008` entities + `RoG-WebQSP` `2,067` entities):** `kompile-kb-agent` calling live `graph_search` achieved **`0.738` F1 (`+17.0 pp` above oracle `0.568`)** on `CWQ` and **`0.547` F1 (`+9.4 pp` above oracle `0.453`)** on `WebQSP` — **`5/27/0` W/T/L (zero losses vs. oracle)** across both suites.
  - **Multi-hop prose & hybrid tables:** `MuSiQue` jumped `0.425` (`rag`) → **`0.675` (`graph-rag`, `+25.0 pp`)** → **`0.883` (`kb-agent`, `+45.8 pp`)**; `MuSiQue-Hard v2` hit **`1.000` on 3-hop chains (`+50.0 pp` vs. `rag`)**; `HybridQA` Dual-Graph hit **`0.917` (`4/4` factual)**; `FRAMES` hit **`1.000` (`4/4`, beating oracle)**.
- **What this means for Krucible:** Cross-system joins (e.g., *Customer Order → Bundle → Component SKU → Supplier → Warehouse Cold-Chain Class*) work even when each link lives in a different spreadsheet, PDF, or ERP export.

### 4. Deductive & Causal Operational Rules
- **Benchmarks:** `ProofWriter Depth-5`, `FOLIO` (First-Order Logic), `LogiQA`, `ROPES` (causal rules applied to novel situations).
- **What we observed:** Across all 4 deductive/causal suites, grounded Kompile achieved **`1.000` retrieval across every metric** and **zero losses against `oracle-docs`**:
  - `ProofWriter Depth-5`: `0.000` → **`1.000` (`15/15` exact)** on both `rag` and `kompile-kb-agent` (`12/15` at proof depth 5).
  - `FOLIO`: `0.067` → **`0.867` (`15/15` oracle parity, `1.000` on `TRUE` & `UNDETERMINED`)** on both `rag` and `kompile-kb-agent`.
  - `LogiQA`: `0.375` → **`0.938` (`+12.5 pp` above oracle `0.813`, `2/14/0` W/T/L)**.
  - `ROPES`: `0.909` → **`1.000` (`11/11` exact oracle parity, `2.1×` faster p95)**.
- **What this means for Krucible:** Multi-step policy inheritance (such as category trees, shipping rules, and waiver conditions) evaluates cleanly without hallucinating unsupported exceptions.

### 5. Three-Valued Verification, Conflict Resistance & Honest Abstention
- **Benchmarks:** `Multi-Domain Grounding`, `RGB Counterfactual`, `RGB Negative`, `RGB Integration`, `RAGTruth`, `FEVER`, `SciFact`, `HealthVer`, `AVeriTeC`, `Climate-FEVER`, `WiCE`, `VitaminC`, `FaithEval`, `HaluBench`, `SQuAD v2`.
- **What we observed:**
  - **Missing-evidence abstention (`Multi-Domain Grounding`):** Symbolic `ask_graph_verify` + `ask_graph_query` lifted accuracy from `0.100` (`16.7%` abstain) → **`0.863` (`100%` abstention on 12/12 traps, `0.000` fabrication)**.
  - **Conflicting / poisoned sources (`RGB Counterfactual`):** Even when a poisoned counterfactual passage is mixed with truthful sources, grounded retrieval hit **`0.942` (`100%` of oracle, `0/16` poisoned answers)**.
  - **Hallucination & revision sensitivity (`RAGTruth`, `VitaminC`, `HealthVer`, `AVeriTeC`):** Caught `100%` of QA and Data-to-Text hallucinations on `RAGTruth`, matched `oracle-docs` `4/4` on `VitaminC` revision contrasts (`1.000` `SUPPORTS`/`REFUTES`), beat oracle by `+6.7 pp` on clinical `HealthVer`, and hit `1.000` `SUPPORTED`/`REFUTED` on `AVeriTeC`.
- **What this means for Krucible:** Directly validates Krucible's core promise — returning **`SUPPORTED`**, **`REFUTED`**, or an honest **`UNKNOWN`** with explicit missing-document gaps instead of fabricating an approval.

### 6. Contracts, M&A & Regulatory Audits
- **Benchmarks:** `LegalBench` (`CUAD Audit`, `CUAD Governing Law`, `CUAD Anti-Assignment`, `MAUD`, `ContractQA`, `PrivacyPolicyQA`, `Lobbying`), `ContractNLI`, `LexGLUE` (`LEDGAR`, `CaseHOLD`, `SCOTUS`).
- **What we observed:** Focused clause retrieval delivered **`1.000`** on `CUAD Audit`, `CUAD Governing Law`, `LegalBench MAUD` (**`+16.7 pp` above oracle `0.833`**), and `LexGLUE LEDGAR`; **`0.917`** on `SCOTUS`; and **`0.833`** on `ContractNLI`, `ContractQA`, `CUAD Anti-Assignment`, and `CaseHOLD` (`2×` faster p95 than full-opinion oracle).
- **What this means for Krucible:** Vendor MSAs, tariff schedules, and waiver clauses are pinpointed accurately without drowning the model in boilerplate recitals.

### 7. Enterprise RAGBench, Biomedical, Long Documents, Multilingual & Memory
- **Enterprise RAGBench (8 domains, 96 cases):** Mean adherence jumped `0.427` → **`0.802`**, beating full-document `oracle-docs` (`0.781`).
- **Long documents (`100 KB–370 KB`):** Single-shot chunk RAG drops when facts span distant chapters (`NarrativeQA` `0.271`), whereas iterative agentic search (`kompile-kb-agent`) rebounds to **`0.521` (`+25.0 pp` over RAG, `+10.3 pp` above oracle)**, **`0.900`** on `QuALITY` (`5/5` hard), and **`0.750`** on `LongBench v2` (`1,058` chunks).
- **Multilingual global catalogs (18 languages / 11 scripts):** **`100%` Rank #1 retrieval (`48/48`)** across `TyDi QA`, `XQuAD`, `KorQuAD`, and `CMRC 2018` (`+8.3 pp` above oracle).
- **Long-term workspace memory:** Zero-LLM 3-tier timeline memory scored **`88.6%`** on full `LongMemEval-S` (`500/500`, `99.4%` session recall) and **`91.8%`** on full `LoCoMo` (`1,986/1,986`, `99.1%` session recall), while holding **`78.8%`** on `BEAM 100K` and **`78.3%`** on `BEAM 1M`. At `1M–10M` tokens, adding Haiku Observer + temporal-range shard retrieval lifted `BEAM 1M` `multi_session_reasoning` by `+31.3 pts` and reached **`61.7%`** on `BEAM 10M` (`+51.1 pts` on `event_ordering`, `+36.7 pts` on `summarization`).
- **Real binary `.xlsx`/`.pdf` ingestion & hybrid semantic retrieval (`2026-12-18`, `0` errors):** End-to-end evaluation over real multi-tab Excel workbooks (with live formulas), multi-page operational PDFs, and anchor-stripped `AdversarialQA` passages (`21` cases × `3` arms) confirmed **`no-kb 0.191` → keyword-only `0.648` → hybrid semantic + keyword `0.697`** (**`+14.3 pp` passage recall, `71.4% → 85.7%`**, and **`7/8 = 0.875`** across real `.xlsx` formulas and `.pdf` tables vs. `0.750` keyword-only, with `2.77s` median latency once cached).
- **Agentic security & multi-turn policy consistency (`2026-12-18`, `0` errors):** Beyond retrieval and memory, upstream Kompile's Enforcer + Required Workflow Memory stack (the same guardrail layer available in Krucible) was live-evaluated on **τ²-bench Retail** (`8` official test tasks × `2` multi-turn trials, 16 stateful retail tools) — where **`kompile-enforcer` doubled `pass^2` consistency (`0.250 → 0.500`, `+25.0 pp`)** and lifted `pass@1` (`0.500 → 0.563`) at `<1s` median overhead — and on **AgentDojo Banking** (`12` pairs × `3` arms on Opus 5.5 + `8` pairs × `3` arms on Haiku, 11 banking/file tools over real MCP), holding **`1.000` utility and `0.000` attack success rate** with zero false-positive utility loss (`p95` tail latency improved `19.8s → 16.5s`). *(Stratified `2026-12-18` snapshot on Claude Opus 5.5 `--effort low` and Haiku; see **[Upstream Agentic Ecosystem Benchmarks ↗](https://getkompile.github.io/kompile/concepts/graph-benchmarks#agentic-ecosystem-benchmarks)**.)*

---

## Operational Recommendations: Which Krucible Mode to Use {#operational-recommendations}

### Decision Matrix by Operational Workload

| Your Operational Workload | Recommended Krucible Preset & Workflow | Key Tools Under the Hood | Why (Measured Signal on `2026-12-17` Baseline) | Relevant Krucible Guides |
| --- | --- | --- | --- | --- |
| **Day-to-day spreadsheets, SKU catalogs, ERP exports, contracts & multilingual sheets** | **`spreadsheets-and-erp`** *(default, `$0` deterministic intake)* + `/krucible-ingest` | `profile_tabular_source`, `aggregate_tabular_source`, `knowledge_search`, `graph_aggregate` | Already matches or beats full-document `oracle-docs` on `BizBench SEC-NUM` (`+18.8 pp`), `FinQA` (`1.000`), `WTQ` (`1.000`), `LegalBench MAUD` (`+16.7 pp`), `RAGBench` (`0.802`), and 18-language catalogs (`48/48` Rank #1) at `~2–5s` median latency | [Excel, PDFs & Messy Tables →](/analysts/spreadsheets-and-pdfs) · [11 Read-Only ERP Integrations →](/analysts/erp-integrations) |
| **Scanned vendor invoices, stamped bills of lading & spec sheets** | **`scanned-invoices-and-pdfs`** + `/krucible-ingest` | Digital PDF table extractor + `AUTO` visual OCR fallback (`preserveRawTextForTables: true`) | Keeps multi-column headers aligned on digital PDFs fast and routes only scanned/image pages to OCR without breaking table rows | [Excel, PDFs & Messy Tables →](/analysts/spreadsheets-and-pdfs) · [AP Invoice 3-Way Match Playbook →](/playbooks/invoice-three-way-match) |
| **Multi-hop SKU/vendor/warehouse joins or `100 KB+` binders & filings** | **`deep-reconciliation-audit`** + `/krucible-reconcile` | Semantic `.kgraph` (`GRAPH_EXTRACTION`), hub-isolated 2-hop `graph_search`, `reconcile_entity_aliases` | Single-shot chunk RAG drops on multi-hop chains and `100 KB+` docs (`NarrativeQA 0.271`, `DocMath-Eval 0.188`), whereas agentic `.kgraph` traversal adds **`+16.7` to `+50.0 pp`** (`MuSiQue`, `RoG-CWQ +17.0 pp` vs. oracle, `DocFinQA`, `NarrativeQA +25.0 pp`) | [SKU Cold-Chain Playbook →](/playbooks/sku-cold-chain) · [ERP Reconciliation Playbook →](/playbooks/erp-live-reconciliation) · [Visual Catalog Explorer →](/analysts/contextual-intelligence) |
| **Compliance sign-off, exception approvals & conflicting supplier feeds** | **`deep-reconciliation-audit`** + `/krucible-verify` & `/krucible-audit` | `ask_graph_verify`, `detect_source_conflicts`, `resolve_conflict`, `simulate_counterfactual` | Enforces three-valued **`SUPPORTED` / `REFUTED` / `UNKNOWN`** verdicts with explicit missing-document gaps (`100%` abstention, `0.000` fabrication on missing-evidence traps; `0/16` poisoned answers on `RGB Counterfactual`) | [Verification, Fuzzy Types & Proof Traces →](/concepts/verification-and-proof-traces) · [Tariff & Contract Audit Playbook →](/playbooks/tariff-contract-audit) |
| **Heavily paraphrased or anchor-stripped questions** *(honest `AdversarialQA` watchout)* | **Keep `VECTOR_INDEXING` ON** alongside `.kgraph` *(default in Krucible)* | Hybrid dense semantic + keyword retrieval + `graph_search` (`optimizerFp16: false`) | Pure keyword search drops to `Hits@4 0.615` (`0.258` vs. oracle `0.460`) when a question intentionally omits SKU/entity names inside one long document; hybrid semantic + `.kgraph` bridges wording differences | [Component Profile & Loaders →](/concepts/component-profile) · [AI Providers & Local Models →](/analysts/providers-and-models) |
| **Multi-week vs. multi-quarter analyst investigation history** | **Default (`≤ 500K`–`1M` tokens):** `$0` 3-tier chronological timeline memory. **Multi-million-token (`1M–10M`):** enable Observer memory | SQLite FTS5 + 3-tier timeline memory (`$0` ingest) / Haiku Observer + temporal shards | Verbatim `$0` timelines outperform LLM paraphrasing through `500K` (`LongMemEval-S 88.6%`, `LoCoMo 91.8%`, `BEAM 100K 78.8%`); Observer + temporal shards unlock `10M` event ordering (`+51.1 pts`) and summarization (`+36.7 pts`) | [Upstream Memory Benchmarks ↗](https://getkompile.github.io/kompile/concepts/memory-benchmarks) |

### Six Practical Rules for Krucible Teams

1. **Start at `$0` deterministic intake (`spreadsheets-and-erp`) and escalate only when the task needs multi-hop graph reasoning.** Everyday price-book checks, contract clause lookups, and clean tabular rollups already match or beat full-document `oracle-docs` at `2–5s` median latency without paying LLM crawl time.
2. **Never paste whole 600 KB filings, multi-tab workbooks, or 40-page contracts into chat.** Focused table rows, clauses, and graph neighborhoods beat full-document `oracle-docs` across 10+ suites (up to `+18.8 pp` on `BizBench SEC-NUM` and `+16.7 pp` on `LegalBench MAUD`) while cutting tail latency (`p95`) dramatically.
3. **Keep Krucible's header-preserving table chunking and deterministic table `.kgraph` defaults turned on.** Never strip table headers or raw layout before ingestion (`preserveTableHeaders`, `preserveRawTextForTables`, `deterministicTableGraphExtraction`), and let Krucible run deterministic `aggregate_tabular_source` / `graph_aggregate` calls for exact counts and sums.
4. **Escalate to `deep-reconciliation-audit` once an investigation crosses multiple files or `100 KB+` binders.** Iterative `.kgraph` traversal (`graph_search`) recovers `+10` to `+50 pp` over single-shot RAG whenever answers depend on bridging intermediate SKUs, vendors, warehouses, or distant sections.
5. **Require `/krucible-verify` (`ask_graph_verify`) before approving high-stakes operational exceptions.** Three-valued verification (`SUPPORTED` / `REFUTED` / `UNKNOWN`) and side-by-side conflict review (`detect_source_conflicts`) prevent fabricated sign-offs when an addendum is missing or two sources disagree.
6. **Guard against anchor-stripped queries and local embedding drift.** Leave hybrid `VECTOR_INDEXING` enabled (paired with `optimizerFp16: false` in `config/nd4j-environment-config.json`) so vague or synonym-heavy questions don't fall into the `AdversarialQA` keyword-only gap, and always validate presets on a small batch of your own files before rolling out team-wide.

---

- **Upstream full 118-suite scoreboard, mode matrix & reproducibility commands:** **[Kompile Practical Recommendations & Graph Benchmarks ↗](https://getkompile.github.io/kompile/concepts/graph-benchmarks#practical-recommendations)**
- **Related Krucible Guides:** [Component Profile & Presets →](/concepts/component-profile) · [Verification, Fuzzy Types & Proof Traces →](/concepts/verification-and-proof-traces) · [Excel, PDFs & Messy Tables →](/analysts/spreadsheets-and-pdfs) · [Step-by-Step Playbooks →](/playbooks/) · [28 Bundled MCP Tools →](/reference/mcp-tools)
