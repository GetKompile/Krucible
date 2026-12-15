# Step-by-Step Decision Playbooks

Krucible ships **three runnable operational decision packs** right inside `krucible-mcp-server` plus a **fourth live ERP reconciliation walkthrough**. Loading any bundled pack materializes real messy CSV and Markdown fixtures under `data/input_documents/krucible/packs/<id>/` and populates an active decision case with entities, graded fuzzy types, source conflicts, and walkable proof traces.

| # | Playbook | Domain | Verdict Highlight | Walkthrough |
| --- | --- | --- | --- | --- |
| **1** | **SKU Catalog & Cold-Chain Fulfillment** (`sku-cold-chain-fulfillment`) | Supply Chain & Catalog Ops | `SUPPORTED` (96%) — active fulfillment & cold-chain compliance risk + warehouse counterfactual | [Open Walkthrough 1 →](/playbooks/sku-cold-chain) |
| **2** | **AP Invoice, PO & ERP 3-Way Match** (`ap-invoice-three-way-match`) | Finance & Accounts Payable | `REFUTED` (98%) — alias drift, +10.94% price variance, 8 damaged units, auto-approval blocked | [Open Walkthrough 2 →](/playbooks/invoice-three-way-match) |
| **3** | **Vendor Tariff & Waiver Audit** (`vendor-tariff-contract-audit`) | Procurement & Trade Compliance | `UNKNOWN` (52%) — refuses to guess without VP Procurement countersignature under MSA §7.4 | [Open Walkthrough 3 →](/playbooks/tariff-contract-audit) |
| **4** | **Live Read-Only ERP Reconciliation** (`erp-live-reconciliation`) | Cross-System ERP + Spreadsheets | Connects any of the 11 read-only ERP profiles to local Excel/PDF records in one `.kgraph` | [Open Walkthrough 4 →](/playbooks/erp-live-reconciliation) |

---

## Loading Any Bundled Playbook

- **Browser Decision Workbench (`krucible web --web-port 9183 --open-browser`):** Open the **Playbooks & `.kgraph`** tab and click **Load Playbook**.
- **Terminal Chat (`krucible chat`):** Ask naturally — e.g. *"Load the `sku-cold-chain-fulfillment` playbook and walk me through the open conflict."*
- **External MCP Client (Claude Code, Codex, OpenCode, Cursor):**

```json
{
  "tool": "mcp__krucible__load_decision_pack",
  "arguments": {
    "packId": "sku-cold-chain-fulfillment"
  }
}
```

## What Every Playbook Demonstrates

1. **Messy multi-source intake:** Conflicting CSVs, vendor bulletins, purchase orders, emails, and ERP exports rather than clean toy JSON.
2. **Explicit conflict gating:** Source disagreements stay visible in the Conflict Register until an analyst resolves them with an audit rationale.
3. **Three-valued verdicts:** Playbooks 1, 2, and 3 deliberately cover all three verdicts — **`SUPPORTED`**, **`REFUTED`**, and **`UNKNOWN`** — so you can see how Krucible proves positive risk, blocks bad approvals, and refuses to guess when evidence is missing.
4. **Safe counterfactuals & export:** Test operational mitigations without mutating baseline facts, then export a cited Markdown Decision Brief or Obsidian callout.
