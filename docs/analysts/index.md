# Start Here — Analyst & Operations Guide

Welcome to **Krucible**. If you reconcile messy spreadsheets, vendor PDFs, ERP exports, emails, and policy exceptions, you can get your first proof-backed decision brief in under 3 minutes.

## Try a Pre-Done Playbook in 60 Seconds

1. Start the Krucible browser workbench:
   ```bash
   krucible web --web-port 9183 --open-browser
   ```
2. Open the **Playbooks & `.kgraph`** tab on the right-hand Decision Workbench panel and click **Load Playbook** on **SKU Catalog & Cold-Chain Fulfillment Reconciliation** (or ask in chat: *"Load the sku-cold-chain-fulfillment playbook and walk me through the open conflict"*).
3. Switch to **Verdicts & Proof Traces** to inspect the `SUPPORTED` multi-hop proof trace linking `HolidayBox-12 → SKU-4410 → WH-NE-02 (AmbientOnly)` and `AlpineFoods` port delay.
4. Switch to **Conflicts & Fuzzy Types** to review the conflicting `StandardShip` vs `2-8C ColdChain` records and click **Accept** on the authoritative Q4 supplier bulletin.
5. Ask in chat: *"Run a counterfactual: what happens to HolidayBox-12 if SKU-4410 stock moves to WH-MW-04 (ColdChainReady)?"*

## Built-In Analyst Slash Skills

| Skill | When to use it |
| --- | --- |
| `/krucible-ingest` | Profile messy CSV/TSV/JSON files or import an Obsidian folder into Fact Sheets |
| `/krucible-reconcile` | Cluster duplicate SKUs/vendors, inspect fuzzy types, and review source conflicts |
| `/krucible-verify` | Verify a business claim as `SUPPORTED`, `REFUTED`, or `UNKNOWN` with citations |
| `/krucible-audit` | Run a what-if counterfactual check without altering baseline records |
| `/krucible-brief` | Render a Markdown decision brief or export it to your Obsidian vault |
| `/krucible-erp` | Configure, validate, and crawl any of the 11 supported ERP systems into `.kgraph` |

## Next Steps

- **[11 Read-Only ERP Integrations →](/analysts/erp-integrations)**
- **[Pre-Done Decision Playbooks →](/playbooks/)**
- **[Contextual Intelligence (:8083) Workspace →](/analysts/contextual-intelligence)**
- **[Obsidian Decision Vault Plugin →](/analysts/obsidian)**
- **[Read-Only Ops Channels (Slack / Discord) →](/analysts/channels)**
