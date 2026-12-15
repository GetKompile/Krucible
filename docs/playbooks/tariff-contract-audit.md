# Walkthrough 3: Vendor Tariff & Waiver Audit (`UNKNOWN` Refusal)

**Playbook ID:** `vendor-tariff-contract-audit`  
**Domain:** Procurement & Trade Compliance  
**Headline Verdict:** `UNKNOWN` (52% confidence) — Krucible refuses to guess `SUPPORTED` because MSA Section 7.4 requires a **VP Procurement countersigned addendum**.

One of the hardest problems in AI decision support is getting a system to stop and say **"I cannot prove this yet — here is the exact missing document."** This walkthrough shows Krucible's `UNKNOWN` gate in action.

---

## The Messy Operational Scenario

Procurement needs to decide whether order `ORD-7719` is cleared under a 5% tariff surcharge cap:

| Source file | What it says |
| --- | --- |
| `master-supplier-agreement.md` | **Section 7.4:** Any tariff surcharge increase above **10%** requires a **VP Procurement countersigned addendum** |
| `revised-tariff-schedule.csv` | Effective tariff surcharge for `ORD-7719` is **`18.0%`** |
| `email-waiver-exception.md` | Account manager emails a provisional **`5.0%`** cap, with **no VP countersignature attached** |

---

## Step 1: Load the Tariff Audit Playbook

In `krucible web --web-port 9183 --open-browser`, open **Playbooks & `.kgraph`** and click **Load Playbook** on **Supplier Contract, Revised Tariff & Waiver Audit** — or ask in chat:

> *"Load `vendor-tariff-contract-audit` and verify whether `ORD-7719` is approved at a 5% tariff surcharge."*

---

## Step 2: Inspect the Conflict & Missing-Evidence Gap

Switch to **Conflicts & Fuzzy Types** and **Verdicts & Proof Traces**:

- **Conflict detected:** `18.0%` surcharge in `revised-tariff-schedule.csv` vs `5.0%` provisional email cap in `email-waiver-exception.md`.
- **Policy rule fired:** `master-supplier-agreement.md` §7.4 triggers because `18.0% > 10.0%`.
- **Verdict:** **`UNKNOWN` (52%)** — Krucible refuses to mark the order `SUPPORTED` *or* permanently `REFUTED` because an email exception exists, yet formal authority is unproven.
- **Missing-Data Gap:** *Signed addendum countersigned by VP Procurement authorizing a surcharge override on `ORD-7719`.*

---

## Step 3: Close the Loop When Evidence Arrives

Once Procurement obtains the signed PDF addendum:

1. Drop the signed PDF into `data/input_documents/krucible/` (Krucible's pre-enabled `AUTO` PDF route handles both digital and scanned signatures).
2. Run `/krucible-ingest` followed by `/krucible-verify`.
3. Re-run verification on `ORD-7719` — the missing-data gap clears and the proof trace updates with a direct citation to the newly ingested addendum.

- **Next Walkthrough:** [4. Live Read-Only ERP Reconciliation →](/playbooks/erp-live-reconciliation)
