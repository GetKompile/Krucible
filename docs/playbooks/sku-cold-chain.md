# Walkthrough 1: SKU Catalog & Cold-Chain Fulfillment Risk

**Playbook ID:** `sku-cold-chain-fulfillment`  
**Audience:** Supply Chain, Merchandising & Fulfillment Analysts  
**Outcome:** **`SUPPORTED` (96% confidence)** — `HolidayBox-12` cannot safely ship from current inventory without a cold-chain transfer.

This 3-minute walkthrough shows how Krucible catches a cross-file shipping compliance risk that ordinary search or AI chat quietly misses.

---

## The Business Problem

Four separate files on your desk describe next week's holiday bundle (`HolidayBox-12`):

| Source file | What it says |
| --- | --- |
| `legacy-storefront-2024.csv` | Still lists `SKU-4410` (`Cab Sauv 750ml`) as `StandardShip` |
| `supplier-handling-sheet.md` | AlpineFoods Q4 supplier bulletin reclassifies `SKU-4410` as **`2-8C ColdChain`** |
| `warehouse-capabilities.csv` | All 420 on-hand units sit in `WH-NE-02` (**`AmbientOnly`**); cold-chain warehouse `WH-MW-04` has **0 units** |
| `ops-port-delay-email.md` | Inbound replenishment from `AlpineFoods` to `WH-MW-04` is delayed **11 days** at port |

If you drop these four files into generic AI chat and ask *"Is HolidayBox-12 ready to ship?"*, it often reads the storefront export and says yes — or gives a vague caveat with no clear trail linking the supplier notice, warehouse inventory, and port delay.

---

## Step 1: Open the Workbench & Load the Case

Launch the Krucible browser workbench:

```bash
krucible web --web-port 9183 --open-browser
```

Open the **Playbooks & `.kgraph`** tab on the right-hand panel and click **Load Playbook** on **SKU Catalog & Cold-Chain Fulfillment Reconciliation**.

Or ask directly in chat (`krucible web` or `krucible chat`):

> *"Load the `sku-cold-chain-fulfillment` playbook and summarize the open discrepancies and evidence trail."*

Krucible adds the four sample files to your workspace (`data/input_documents/krucible/packs/sku-cold-chain-fulfillment/`) and opens the active case.

---

## Step 2: Review the Discrepancy & Risk Flags

Open the **Conflicts & Fuzzy Types** tab (or run `/krucible-reconcile`):

- **Open Source Discrepancy:**
  - `legacy-storefront-2024.csv` lists `SKU-4410` as `StandardShip`.
  - `supplier-handling-sheet.md` (AlpineFoods Q4 bulletin) requires `2-8C ColdChain`.
- **Item Classification & Risk Scores:**
  - `SKU-4410` is tagged as a `SKU` with a **`ColdChainEligible` (88%)** handling flag.
  - `HolidayBox-12` is tagged as a `Bundle` with a **`FulfillmentAtRisk` (96%)** risk flag.

Click **Accept** on the authoritative Q4 supplier bulletin and enter a short rationale — Krucible records your call in the audit trail while preserving the superseded storefront entry for reference.

---

## Step 3: Inspect the Citation-Backed Evidence Trail

Open **Verdicts & Proof Traces** (or run `/krucible-verify`):

1. `HolidayBox-12` contains component `SKU-4410`.
2. The authoritative Q4 supplier bulletin requires `2-8C ColdChain` handling for `SKU-4410`.
3. All 420 on-hand units of `SKU-4410` sit in `WH-NE-02` (`AmbientOnly`).
4. Cold-chain warehouse `WH-MW-04` holds `0` units, and its replenishment shipment from `AlpineFoods` is delayed `11 days`.
5. **Verdict:** **`SUPPORTED` (96%)** — shipping `HolidayBox-12` as currently staged violates cold-chain handling requirements.

---

## Step 4: Test a Warehouse Transfer ("What-If" Check)

Before issuing a transfer order or notifying fulfillment managers, test your fix safely without changing baseline records (`/krucible-audit`):

> *"Run a what-if check: what happens to `HolidayBox-12` if we relocate 420 units of `SKU-4410` to cold-chain warehouse `WH-MW-04`?"*

Krucible runs the scenario in an isolated sandbox and shows how the risk score and shipping verdict change while leaving your baseline case untouched.

---

## Step 5: Export an Audit-Ready Decision Brief

Run `/krucible-brief` (or click **Export Brief**) to produce a cited Markdown brief ready to share with fulfillment and merchandising leadership — or export it straight into your Obsidian vault with the **[Obsidian Decision Vault Plugin](/analysts/obsidian)**.

- **Next Walkthrough:** [2. AP Invoice, PO & ERP 3-Way Match →](/playbooks/invoice-three-way-match)
