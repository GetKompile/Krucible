# Walkthrough 2: AP Invoice, PO & ERP 3-Way Match

**Playbook ID:** `ap-invoice-three-way-match`  
**Domain:** Finance & Accounts Payable  
**Headline Verdict:** `REFUTED` (98% confidence) — Invoice `INV-8841` cannot be auto-approved for `$7,100.00`.

This walkthrough demonstrates how Krucible handles **vendor alias drift**, **multi-field price & quantity conflicts**, and **hard `REFUTED` blocks** with explicit missing-document gaps.

---

## The Messy Operational Scenario

Accounts Payable receives invoice `INV-8841` for `$7,100.00` (50 units @ `$142.00`) from **`APEX IND. SUPP. LLC`**, and must match it against two operational exports:

| Source file | Key fields |
| --- | --- |
| `vendor-invoice-8841.md` | Vendor: `APEX IND. SUPP. LLC` · Qty: `50` · Unit price: `$142.00` · Total: `$7,100.00` |
| `purchase-order-4402.csv` | Vendor: `Apex Industrial Supply Inc` · PO: `PO-4402` · Qty: `50` · Unit price: `$128.00` |
| `erp-goods-receipt.csv` | Receipt: `GR-9012` · PO: `PO-4402` · Undamaged received qty: **`42`** (`8` units damaged on arrival) |

---

## Step 1: Load the AP 3-Way Match Playbook

In `krucible web --web-port 9183 --open-browser`, open **Playbooks & `.kgraph`** and click **Load Playbook** on **AP Invoice, PO & ERP 3-Way Match** — or ask in chat:

> *"Load `ap-invoice-three-way-match` and check whether `INV-8841` can be auto-approved."*

---

## Step 2: Reconcile Vendor Aliases

Run `/krucible-reconcile` (which uses `reconcile_entity_aliases`):

- `APEX IND. SUPP. LLC` and `Apex Industrial Supply Inc` normalize to the same canonical vendor entity instead of splitting into orphan records.
- Every downstream comparison (`PO-4402`, `GR-9012`, `INV-8841`) links to the single canonical vendor ID.

---

## Step 3: Review Both Conflicts & the `REFUTED` Verdict

Open **Conflicts & Fuzzy Types** and **Verdicts & Proof Traces**:

1. **Unit-Price Variance (+10.94%):** Invoice bills **`$142.00`** vs authorized PO rate **`$128.00`** on `PO-4402`.
2. **Received-Quantity Variance (-8 units):** Invoice bills **`50`** units vs **`42`** undamaged units confirmed on `GR-9012`.
3. **Verdict:** **`REFUTED` (98%)** — auto-approval of `$7,100.00` is blocked.
4. **Missing-Data Gap:** Krucible explicitly identifies what would unblock payment: a **vendor credit memo** for the 8 damaged units plus an **amended PO** authorizing the `$142.00` unit price (or a corrected invoice at `42 × $128.00 = $5,376.00`).

---

## Step 4: Test a Partial-Payment Counterfactual

Ask in chat (`/krucible-audit`):

> *"Simulate a counterfactual: if the vendor issues a corrected invoice for 42 units at $128.00 ($5,376.00), does 3-way match pass?"*

Krucible evaluates the adjusted claim without altering the original disputed invoice record.

---

## Step 5: Export the Dispute Packet

Run `/krucible-brief` to generate an audit-ready Markdown dispute summary citing `INV-8841`, `PO-4402`, and `GR-9012` — ready to send to AP leadership or attach to your ERP ticket.

- **Next Walkthrough:** [3. Vendor Tariff & Waiver Audit →](/playbooks/tariff-contract-audit)
