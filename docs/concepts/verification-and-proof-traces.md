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

- **Related:** [27 Bundled MCP Tools & HTTP API →](/reference/mcp-tools) · [Component Profile & Loaders →](/concepts/component-profile)
