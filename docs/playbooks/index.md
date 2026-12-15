# Pre-Done Decision Playbooks

Krucible ships **three runnable operational decision packs** right inside `krucible-mcp-server`. Loading any pack materializes real messy CSV and Markdown fixtures under `data/input_documents/krucible/packs/<id>/` and populates an active decision case with entities, graded fuzzy types, source conflicts, and walkable proof traces.

---

## 1. SKU Catalog & Cold-Chain Fulfillment (`sku-cold-chain-fulfillment`)

**Domain:** Supply Chain & Catalog Operations  
**Messy Sources:** `legacy-storefront-2024.csv`, `supplier-handling-sheet.md`, `warehouse-capabilities.csv`, `ops-port-delay-email.md`

- **Conflict detected:** `SKU-4410` (`Cab Sauv 750ml`) is tagged `StandardShip` in the legacy 2024 storefront CSV, but `2-8C ColdChain` in AlpineFoods' Q4 handling bulletin.
- **Fuzzy types:** `SKU-4410` carries crisp type `SKU` + fuzzy `ColdChainEligible: 0.88`; `HolidayBox-12` carries `FulfillmentAtRisk: 0.96`.
- **Verdict (`SUPPORTED` — 96%):** `HolidayBox-12` has an active fulfillment and cold-chain compliance risk because all 420 on-hand units sit in `AmbientOnly` warehouse `WH-NE-02` while `ColdChainReady` `WH-MW-04` has 0 stock due to an 11-day `AlpineFoods` port delay.
- **Try this counterfactual:** *"What happens to HolidayBox-12 if SKU-4410 moves to WH-MW-04 (ColdChainReady)?"*

---

## 2. AP Invoice, PO & ERP 3-Way Match (`ap-invoice-three-way-match`)

**Domain:** Finance & Accounts Payable  
**Messy Sources:** `vendor-invoice-8841.md`, `purchase-order-4402.csv`, `erp-goods-receipt.csv`

- **Alias reconciliation:** `APEX IND. SUPP. LLC` ↔ `Apex Industrial Supply Inc`.
- **Conflicts detected:** Unit price `$142.00` billed vs `$128.00` on `PO-4402` (+10.94%); quantity `50` billed vs `42` undamaged units received on `GR-9012`.
- **Verdict (`REFUTED` — 98%):** Invoice `INV-8841` cannot be auto-approved for `$7,100.00`.
- **Missing-data gap:** Vendor credit memo or amended PO authorizing `$142.00` unit price.

---

## 3. Supplier Contract, Revised Tariff & Waiver Audit (`vendor-tariff-contract-audit`)

**Domain:** Procurement & Trade Compliance  
**Messy Sources:** `master-supplier-agreement.md`, `revised-tariff-schedule.csv`, `email-waiver-exception.md`

- **Conflict detected:** `ORD-7719` surcharge `18.0%` in tariff table vs provisional `5.0%` email cap from account manager.
- **Verdict (`UNKNOWN` — 52%):** MSA Section 7.4 mandates a **VP Procurement countersigned addendum** for tariff increases above 10%. Krucible refuses to guess `SUPPORTED` and flags the missing signature explicitly.

---

## Loading Any Playbook

In `krucible web`, open **Playbooks & `.kgraph`** and click **Load Playbook**.  
In `krucible chat` or any MCP client, call:

```json
{ "tool": "mcp__krucible__load_decision_pack", "arguments": { "packId": "sku-cold-chain-fulfillment" } }
```
