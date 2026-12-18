# Verification, Fuzzy Types & Proof Traces

This architecture guide explains how Krucible guarantees auditable, non-hallucinated operational verdicts across messy multi-source data.

---

## 1. Three-Valued Epistemic Verdicts

Every operational claim evaluated through Krucible (`record_claim_verdict`, `ask_graph_verify`, `ask_graph_explain`, `graph_reason`) resolves to one of **three explicit verdicts** rather than free-form prose:

| Verdict | Meaning | When Krucible emits it |
| --- | --- | --- |
| **`SUPPORTED`** | Positive multi-hop derivation succeeds with no unresolved blocking contradiction | All required rows, rules, and authoritative records chain cleanly (e.g., `HolidayBox-12` cold-chain risk) |
| **`REFUTED`** | Authoritative records directly contradict the claim | Price or quantity variance exceeds contract/PO bounds (e.g., `INV-8841` billed `$142.00` vs PO `$128.00` and `50` vs `42` units received) |
| **`UNKNOWN`** | Evidence is incomplete, ambiguous, or missing a required approval/document | Policy mandates a missing artifact — e.g., MSA §7.4 VP Procurement countersignature on `ORD-7719` |

Every verdict object records:
- `verdict` (`SUPPORTED` | `REFUTED` | `UNKNOWN`) and numeric `confidence` (`0.0–1.0`)
- `proofTrace`: ordered list of derivation steps citing source file, row/section, and fired rule
- `missingDataGaps`: concrete list of missing documents, approvals, or ERP fields required to move an `UNKNOWN` verdict to `SUPPORTED` or `REFUTED`
- `openConflictIds`: links to any unresolved source conflicts touching the involved entities

---

## 2. Explicit Alias Reconciliation & Conflict Gating

Messy operational feeds fail silently when two systems spell the same vendor or SKU differently, or disagree on an attribute.

1. **Deterministic Alias Normalization (`EntityReconciler`):** Normalizes punctuation, legal suffixes (`LLC`, `Inc`, `Corp`, `Ltd`), whitespace, and casing to propose candidate clusters (`APEX IND. SUPP. LLC` ↔ `Apex Industrial Supply Inc`) with transparent similarity scores.
2. **Conflict Register (`detect_source_conflicts` / `list_conflicts`):** Whenever two sources assert competing values for the same canonical entity + attribute (e.g., `StandardShip` vs `2-8C ColdChain`), Krucible preserves **both** assertions and creates an open conflict entry rather than silently picking last-write-wins.
3. **Audited Resolution (`resolve_conflict`):** Analysts or authorized workflows select an authoritative source and attach a resolution note; both the winning value and the superseded assertion remain inspectable in the audit trail.

---

## 3. Crisp Types + Graded Fuzzy Ontologies

Rigid boolean schemas break on messy ops data. Krucible models entities with **both**:
- **Crisp operational types:** `SKU`, `Bundle`, `Warehouse`, `Vendor`, `Invoice`, `PurchaseOrder`, `GoodsReceipt`, `Contract`.
- **Graded fuzzy memberships (`0.0–1.0`):** e.g., `ColdChainEligible: 0.88`, `FulfillmentAtRisk: 0.96`, `PriceVarianceHigh: 0.94`.

Fuzzy memberships let analysts rank borderline risk cases and feed continuous signals into Kompile's Contextual Intelligence (`:8083`) graph reasoning engine without throwing away nuance.

---

## 4. Isolated Counterfactual Simulations

`simulate_counterfactual` clones the active case state in memory, applies the hypothesized intervention (e.g., *"Move 420 units of `SKU-4410` from `WH-NE-02` to `WH-MW-04`"* or *"Issue credit memo for 8 damaged units"*), re-evaluates impacted rules and risk scores, and returns a before/after diff **without mutating the persisted workspace**.

---

## 5. Persistence & Portability

- Workspace state is persisted atomically under `.krucible/workspace.json` (temp-file + atomic move, never corrupting partial writes).
- Reconciled graphs compile to portable **`.kgraph`** artifacts compatible with Kompile Contextual Intelligence (`:8083`) and downstream MCP clients.
- Decision briefs export as cited Markdown or inline **Obsidian callouts** (`> [!success]`, `> [!danger]`, `> [!warning]`).

---

## 6. Empirical Benchmarks (118 Live Suites on Claude Opus) {#empirical-benchmarks}

Upstream Kompile's graph, tabular-projection, memory, and verification engine — the exact `.kgraph` and retrieval stack powering Krucible — was evaluated head-to-head on **Claude Opus 5.5 (`--effort low`)** across **118 live benchmarks** (**112 RAG/Graph/OfficeQA suites**, `1,380+` live cases + **6 full-dataset AI Agent Memory suites**, `2,566` live cases — **0 runtime errors**):

| Benchmark | Cases | Opus Raw (`no-kb`) | Chunk RAG (`rag`) | Semantic `graph-rag` / `symbolic-kb` | Agentic Graph Tools (`kompile-kb-agent`) | `oracle-docs` | Key Gain |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | --- |
| **Multi-Domain Grounding** *(Score / Abstain / Fab)* | 20 | `0.100` *(16.7% / 8.3%)* | — | **`0.863`** *(**100% / 0.0%**)* | — | — | **`+76.3 pp`** vs. raw (`0.0%` fabrication) |
| **RoG-CWQ & RoG-WebQSP** *(Freebase KGQA, `2K+` entities)* | 32 | `0.000` | `0.675` / `0.442` | — | **`0.738`** / **`0.547`** *(live `graph_search`)* | `0.568` / `0.453` | **`+17.0 pp`** / **`+9.4 pp` ABOVE oracle** (`5/27/0` W/T/L) |
| **MuSiQue & MuSiQue-Hard v2** *(2–4 hop F1)* | 16 | `0.000` / `0.208` | `0.425` / `0.625` | **`0.675`** / `0.625` | **`0.883`** / **`0.750`** *(`3hop 1.000`)* | `0.883` / `0.750` | **`+45.8 pp`** vs. RAG / **`+50.0 pp`** 3-hop |
| **BizBench SEC-NUM & FinQA** *(SEC tables, Acc@1%)* | 28 | `0.000` / `0.167` | **`0.938`** / `0.917` | — | **`0.875`** / **`1.000`** | `0.750` / `0.833` | **`+18.8 pp`** / **`+16.7 pp` ABOVE oracle** |
| **WikiTableQuestions & ChartQA** *(Tables, Acc@1%)* | 28 | `0.167` / `0.063` | `0.917` / **`0.813`** | — | **`1.000`** / **`0.750`** *(live `graph_aggregate`)* | `0.917` / `0.750` | **`+8.3 pp`** / **`+6.3 pp` ABOVE oracle** |
| **ProofWriter D5, FOLIO & LogiQA** *(Deductive logic)* | 46 | `0.000` / `0.067` / `0.375` | **`1.000`** / **`0.867`** / **`0.938`** | — | **`1.000`** / **`0.867`** / — | `1.000` / `0.867` / `0.813` | **`0` losses vs. oracle** (`LogiQA +12.5 pp` above oracle) |
| **LegalBench CUAD / MAUD & LEDGAR** *(Contracts)* | 48 | `0.083–0.417` | **`1.000`** *(4 suites)* | — | — | `0.833–1.000` | **`MAUD +16.7 pp` ABOVE oracle** |
| **RAGBench 8-Domain Mean** *(96 enterprise cases)* | 96 | `0.427` | **`0.802`** | — | — | `0.781` | **`+37.5 pp`** vs. raw *(`+2.1 pp` vs. oracle)* |
| **LongMemEval-S & LoCoMo** *(Full-dataset memory)* | 2,486 | `0.0%` | — | — | **`88.6%`** / **`91.8%`** *(`$0` timeline)* | — | `99.4%` / `99.1%` session recall; `BEAM 100K 78.8%` (`$0`), `BEAM 10M 61.7%` (Haiku Observer) |

> [!NOTE]
> **Benchmark Scope Disclaimer (`2026-12-17`):** Measured on a single frontier backbone (**Claude Opus 5.5 `--effort low`** + **Claude Haiku** semantic extractor) across stratified `N = 4–20` RAG/Graph slices (`1,380+` live cases) and full-dataset `LongMemEval-S` / `LoCoMo` memory runs (`0` runtime errors). Public benchmarks do not guarantee identical accuracy on private catalogs or other models — validate on a sample of your own files before locking production presets.

- **Deterministic table-to-graph projection (`LocalTableGraphExtractor` + `TableMemberOntologyBridge` + `graph_aggregate`):** Converts Markdown, CSV/TSV, HTML, and fixed-width ASCII tables into typed `TABLE`/`TABLE_ROW` entities at zero LLM crawl cost (scaling cleanly to `16,553` entities on full 600 KB 10-K filings in `DocFinQA`), enabling exact deterministic `COUNT`/`SUM`/`AVG` rollups (`12/12 = 1.000` on `WikiTableQuestions`).
- **Symbolic abstention & poison resistance:** Achieved **`100%` abstention (12/12)** and **`0.000` fabrication** on missing-evidence traps, plus **`0/16` poisoned answers** on `RGB Counterfactual` (`0.942`).
- **Operational mode recommendations & full 11-domain findings:** **[Operational Recommendations & Benchmarks by Domain →](/concepts/benchmarks-by-domain#operational-recommendations)**
- **Full 118-suite scoreboard & 25 production fixes:** **[Kompile Graph & Grounded RAG Benchmarks ↗](https://getkompile.github.io/kompile/concepts/graph-benchmarks#practical-recommendations)**

- **Related:** [Empirical Benchmarks by Domain →](/concepts/benchmarks-by-domain) · [28 Bundled MCP Tools & HTTP API →](/reference/mcp-tools) · [Component Profile & Loaders →](/concepts/component-profile)
