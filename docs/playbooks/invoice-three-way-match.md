# Walkthrough 2: AP Invoice, PO & Receiving 3-Way Match

**Playbook ID:** `ap-invoice-three-way-match`  
**Audience:** Finance, Accounts Payable & Audit Analysts  
**Outcome:** **`REFUTED` (98% confidence)** — Invoice `INV-8841` for `$7,100.00` fails 3-way match and is placed on payment hold.

This walkthrough shows how Krucible catches **vendor name variations**, **unit-price and quantity variances**, and **exact paperwork required to resolve a payment dispute**.

---

## The Business Problem

Accounts Payable receives invoice `INV-8841` for `$7,100.00` (50 units @ `$142.00`) from **`APEX IND. SUPP. LLC`**, and needs to verify it against the original purchase order and warehouse receiving report:

| Source file | Key figures |
| --- | --- |
| `vendor-invoice-8841.md` | Vendor: `APEX IND. SUPP. LLC` · Qty: `50` · Unit price: `$142.00` · Total: `$7,100.00` |
| `purchase-order-4402.csv` | Vendor: `Apex Industrial Supply Inc` · PO: `PO-4402` · Qty: `50` · Unit price: `$128.00` |
| `erp-goods-receipt.csv` | Receipt: `GR-9012` · PO: `PO-4402` · Undamaged received qty: **`42`** (`8` units damaged on arrival) |

---

## Step 1: Load the AP 3-Way Match Case

In `krucible web --web-port 9183 --open-browser`, open **Playbooks & `.kgraph`** and click **Load Playbook** on **AP Invoice, PO & ERP 3-Way Match** — or ask in chat:

> *"Load `ap-invoice-three-way-match` and check whether `INV-8841` can be approved for payment."*

---

## Step 2: Match Vendor Name Variations Automatically

Run `/krucible-reconcile`:

- Krucible recognizes that `APEX IND. SUPP. LLC` and `Apex Industrial Supply Inc` refer to the same supplier instead of treating them as separate vendors.
- `PO-4402`, `GR-9012`, and `INV-8841` are linked under one canonical vendor record so every price and quantity figure compares cleanly.

---

## Step 3: Review Both Variances & the `REFUTED` Hold

Open **Conflicts & Fuzzy Types** and **Verdicts & Proof Traces**:

1. **Unit-Price Variance (+10.94%):** Invoice bills **`$142.00`** vs the authorized PO price of **`$128.00`** on `PO-4402`.
2. **Received-Quantity Variance (-8 units):** Invoice bills **`50`** units vs **`42`** undamaged units confirmed on receiving report `GR-9012`.
3. **Verdict:** **`REFUTED` (98%)** — auto-approval of `$7,100.00` is blocked.
4. **What Unblocks Payment:** Krucible lists the exact missing items: a **vendor credit memo** for the 8 damaged units plus an **amended PO** authorizing the `$142.00` rate — or a corrected invoice for `42 × $128.00 = $5,376.00`.

---

## Step 4: Test a Corrected-Invoice Scenario ("What-If" Check)

Ask in chat (`/krucible-audit`):

> *"Run a what-if check: if the vendor sends a revised invoice for 42 undamaged units at $128.00 ($5,376.00), does 3-way match pass?"*

Krucible evaluates the revised figures in isolation without overwriting the original disputed invoice record.

---

## Step 5: Export the Dispute Packet

Run `/krucible-brief` to generate an audit-ready Markdown dispute summary citing `INV-8841`, `PO-4402`, and `GR-9012` — ready to send to the vendor, AP leadership, or attach to your ERP payment hold ticket.

- **Next Walkthrough:** [3. Vendor Tariff & Waiver Audit →](/playbooks/tariff-contract-audit)
