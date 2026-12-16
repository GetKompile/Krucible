# Walkthrough 3: Vendor Tariff & Waiver Audit (Refusing to Guess)

**Playbook ID:** `vendor-tariff-contract-audit`  
**Audience:** Procurement, Commercial Ops & Trade Compliance Analysts  
**Outcome:** **`UNKNOWN` (52% confidence)** — Krucible holds approval because MSA Section 7.4 requires a **VP Procurement countersigned addendum**.

One of the biggest risks with AI in procurement and finance is getting a confident "yes" when a required approval is missing. This walkthrough shows how Krucible stops, marks a decision **`UNKNOWN`**, and tells you the exact document required to clear it.

---

## The Business Problem

Procurement needs to confirm whether order `ORD-7719` is approved under a 5% tariff surcharge cap:

| Source file | What it says |
| --- | --- |
| `master-supplier-agreement.md` | **Section 7.4:** Any tariff surcharge increase above **10%** requires a **VP Procurement countersigned addendum** |
| `revised-tariff-schedule.csv` | Effective tariff surcharge for `ORD-7719` is **`18.0%`** |
| `email-waiver-exception.md` | Account manager emails a provisional **`5.0%`** cap, with **no VP countersignature attached** |

---

## Step 1: Load the Tariff Audit Case

In `krucible web --web-port 9183 --open-browser`, open **Playbooks & `.kgraph`** and click **Load Playbook** on **Supplier Contract, Revised Tariff & Waiver Audit** — or ask in chat:

> *"Load `vendor-tariff-contract-audit` and check whether `ORD-7719` is cleared under a 5% tariff surcharge."*

---

## Step 2: Review the Discrepancy & Missing Sign-Off

Open **Conflicts & Fuzzy Types** and **Verdicts & Proof Traces**:

- **Rate Discrepancy:** `18.0%` surcharge in `revised-tariff-schedule.csv` vs `5.0%` provisional email cap in `email-waiver-exception.md`.
- **Contract Clause Triggered:** `master-supplier-agreement.md` §7.4 applies because `18.0% > 10.0%`.
- **Verdict:** **`UNKNOWN` (52%)** — Krucible neither rubber-stamps approval nor permanently rejects the order, because an informal exception exists but formal sign-off is unproven.
- **Missing Document Flagged:** *Signed addendum countersigned by VP Procurement authorizing a surcharge override on `ORD-7719`.*

---

## Step 3: Re-Verify Once the Signed Addendum Arrives

Once Procurement receives the signed PDF addendum:

1. Drop the signed PDF into `data/input_documents/krucible/` (Krucible reads both digital and scanned/signed PDFs automatically).
2. Run `/krucible-ingest` followed by `/krucible-verify`.
3. Re-check `ORD-7719` — the missing-document hold clears and the evidence trail cites the newly signed addendum directly.

- **Next Walkthrough:** [4. Live Read-Only ERP Reconciliation →](/playbooks/erp-live-reconciliation)
