# How Krucible Works (Typical Decision Loop)

Every Krucible investigation follows four concrete, auditable stages so neither you nor your AI models ever guess from raw document fragments:

## 1. Stage & Profile Messy Sources (`/krucible-ingest`)
- Drop spreadsheets (CSV/TSV), JSON/JSONL feeds, PDFs, email notes, or an Obsidian folder into `data/input_documents/krucible/` (or load a [pre-done playbook](/playbooks/)).
- Krucible profiles tabular schemas first (`profile_tabular_source`), immediately flagging mixed currencies, whitespace drift, missing values, and duplicate SKU/invoice identifiers before crawling.
- For visual source connectors (Slack, Drive, Email, Jira, Confluence, 11 ERPs), open **Contextual Intelligence (`:8083`)** with `krucible ci`.

## 2. Reconcile Aliases, Conflicts & Fuzzy Types (`/krucible-reconcile`)
- Cluster messy names like `"APEX IND. SUPP. LLC"` vs `"Apex Industrial Supply Inc"` or `"SKU-4410"` vs `"Cab Sauv 750ml"` (`reconcile_entity_aliases`).
- Surface every source disagreement in the conflict table (`detect_source_conflicts` / `list_conflicts`) — e.g. `legacy-storefront-2024.csv` saying `StandardShip` while `supplier-handling-sheet.md` says `2-8C ColdChain`.
- Inspect crisp types alongside graded fuzzy memberships (`ColdChainEligible: 0.88`) instead of forcing ambiguous records into rigid buckets.
- Resolve conflicts explicitly with an audit note (`resolve_conflict`) or visually in the browser Decision Panel.

## 3. Verify Claims & Run Counterfactuals (`/krucible-verify`, `/krucible-audit`)
- Pair hybrid search (`knowledge_search`, `graph_search`) with formal multi-hop verification (`ask_graph_verify`, `ask_graph_explain`, `graph_reason`).
- Every operational claim resolves to **`SUPPORTED`**, **`REFUTED`**, or **`UNKNOWN`** with exact source citations, fired rules, and missing-data gaps.
- Test operational "what-if" mitigations safely with `simulate_counterfactual` (e.g., *"What if SKU-4410 stock moves from AmbientOnly WH-NE-02 to ColdChainReady WH-MW-04?"*) without mutating baseline facts.

## 4. Ship Briefs, Sync Obsidian & Serve External Agents (`/krucible-brief`)
- Export an auditable Markdown Decision Brief (`export_decision_brief`) or write it straight into your Obsidian vault as callout Markdown (`obsidian_export_decision_brief`).
- Expose the verified workspace to Claude Code, Codex, OpenCode, or allowlisted Slack/Discord channels over MCP and read-only channel agents.
