# Walkthrough 1: SKU Catalog & Cold-Chain Fulfillment Reconciliation

**Playbook ID:** `sku-cold-chain-fulfillment`  
**Domain:** Supply Chain & Catalog Operations  
**Headline Verdict:** `SUPPORTED` (96% confidence) — `HolidayBox-12` has an active fulfillment and cold-chain compliance risk.

This walkthrough takes 3 minutes and shows how Krucible catches a cross-source catalog conflict that plain RAG quietly buries.

---

## The Messy Operational Scenario

Four separate files describe the same upcoming holiday bundle (`HolidayBox-12`):

| Source file | What it says |
| --- | --- |
| `legacy-storefront-2024.csv` | Lists `SKU-4410` (`Cab Sauv 750ml`) as `StandardShip` |
| `supplier-handling-sheet.md` | AlpineFoods Q4 bulletin reclassifies `SKU-4410` as **`2-8C ColdChain`** |
| `warehouse-capabilities.csv` | All 420 on-hand units sit in `WH-NE-02` (**`AmbientOnly`**); `ColdChainReady` `WH-MW-04` has **0 units** |
| `ops-port-delay-email.md` | Inbound replenishment from `AlpineFoods` to `WH-MW-04` is delayed **11 days** at port |

If you drop these four files into ordinary vector search and ask *"Is HolidayBox-12 ready to ship?"*, chunk search often pulls the legacy storefront row and says yes — or gives a hedged paragraph with no auditable link between the four sources.

---

## Step 1: Launch & Load the Playbook

Start the Krucible browser workbench:

```bash
krucible web --web-port 9183 --open-browser
```

Open the **Playbooks & `.kgraph`** tab on the right-hand panel and click **Load Playbook** on **SKU Catalog & Cold-Chain Fulfillment Reconciliation**.

Or ask directly in chat (`krucible chat` or `krucible web`):

> *"Load the `sku-cold-chain-fulfillment` playbook and summarize the open conflicts and proof trace."*

Krucible materializes the four messy fixture files under `data/input_documents/krucible/packs/sku-cold-chain-fulfillment/` and loads the active case.

---

## Step 2: Inspect the Open Conflict & Fuzzy Types

Switch to the **Conflicts & Fuzzy Types** tab (or run `/krucible-reconcile`):

- **Open Source Conflict:**
  - `legacy-storefront-2024.csv` claims `SKU-4410` handling is `StandardShip`.
  - `supplier-handling-sheet.md` (AlpineFoods Q4 bulletin) claims `SKU-4410` handling is `2-8C ColdChain`.
- **Crisp & Fuzzy Types:**
  - `SKU-4410` carries crisp type `SKU` + graded fuzzy membership `ColdChainEligible: 0.88`.
  - `HolidayBox-12` carries crisp type `Bundle` + graded fuzzy membership `FulfillmentAtRisk: 0.96`.

Click **Accept** on the authoritative Q4 supplier bulletin (or record a resolution rationale via `resolve_conflict`) so your team's choice is logged in the audit trail.

---

## Step 3: Walk the Multi-Hop Proof Trace

Switch to **Verdicts & Proof Traces** (or run `/krucible-verify`):

1. `HolidayBox-12` requires component `SKU-4410`.
2. Authoritative Q4 bulletin requires `2-8C ColdChain` storage for `SKU-4410`.
3. All 420 on-hand units of `SKU-4410` are stored in `WH-NE-02` (`AmbientOnly`).
4. `WH-MW-04` (`ColdChainReady`) holds `0` units and its replenishment shipment from `AlpineFoods` is delayed `11 days`.
5. **Verdict:** **`SUPPORTED` (96%)** — shipping `HolidayBox-12` without relocating stock violates cold-chain handling.

---

## Step 4: Run a Safe What-If Counterfactual

Before moving inventory or delaying customer orders, test a mitigation without changing your baseline case (`/krucible-audit`):

> *"Run a counterfactual: what happens to `HolidayBox-12` if we relocate 420 units of `SKU-4410` to `WH-MW-04` (`ColdChainReady`)?"*

Krucible calls `simulate_counterfactual` in isolation and reports how the risk score and verdict change while leaving the underlying case untouched.

---

## Step 5: Ship a Decision Brief

Run `/krucible-brief` (or click **Export Brief**) to generate a cited Markdown decision brief — or push it straight into your Obsidian vault via **[Obsidian Decision Vault Plugin](/analysts/obsidian)**.

- **Next Walkthrough:** [2. AP Invoice, PO & ERP 3-Way Match →](/playbooks/invoice-three-way-match)
