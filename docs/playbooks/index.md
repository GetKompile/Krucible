# Step-by-Step Analyst Playbooks

Krucible comes with **three ready-to-run sample cases** built right into the workbench, plus a **fourth walkthrough for live ERP reconciliation**. Loading any sample case places realistic messy spreadsheets, invoices, contracts, and supplier notes into your workspace so you can practice reconciling conflicts, inspecting citations, and testing "what-if" scenarios in minutes.

| # | Playbook | Team / Role | Outcome Demonstrated | Walkthrough |
| --- | --- | --- | --- | --- |
| **1** | **SKU Catalog & Cold-Chain Fulfillment** (`sku-cold-chain-fulfillment`) | Supply Chain & Fulfillment Analysts | **`SUPPORTED` (96%)** — catches a hidden cold-chain compliance risk across 4 files and tests a warehouse move | [Open Walkthrough 1 →](/playbooks/sku-cold-chain) |
| **2** | **AP Invoice, PO & ERP 3-Way Match** (`ap-invoice-three-way-match`) | Finance & Accounts Payable Analysts | **`REFUTED` (98%)** — matches vendor name variations, catches a +10.94% price jump and 8 damaged units, and blocks bad payment | [Open Walkthrough 2 →](/playbooks/invoice-three-way-match) |
| **3** | **Vendor Tariff & Waiver Audit** (`vendor-tariff-contract-audit`) | Procurement & Trade Compliance Analysts | **`UNKNOWN` (52%)** — refuses to approve an unverified email waiver without required VP Procurement sign-off | [Open Walkthrough 3 →](/playbooks/tariff-contract-audit) |
| **4** | **Live Read-Only ERP Reconciliation** (`erp-live-reconciliation`) | Operations & ERP Analysts | Pulls live POs, invoices, and receipts from any of 11 ERPs and cross-checks them against local Excel workbooks and PDFs | [Open Walkthrough 4 →](/playbooks/erp-live-reconciliation) |

---

## How to Load Any Sample Case

- **In the Browser Workbench (`krucible web --web-port 9183 --open-browser`):** Open the **Playbooks & `.kgraph`** tab on the right-hand panel and click **Load Playbook**.
- **In Terminal Chat (`krucible chat`):** Ask in plain English — for example: *"Load the `sku-cold-chain-fulfillment` playbook and walk me through the open discrepancy."*
- **From another AI tool over MCP:** Call `load_decision_pack` with the playbook ID (see [27 Bundled MCP Tools](/reference/mcp-tools)).

## What These Playbooks Show You

1. **Realistic, messy inputs:** Conflicting CSV exports, supplier bulletins, purchase orders, emails, and ERP records — not pre-cleaned demo tables.
2. **Side-by-side discrepancy review:** Conflicting figures stay visible until an analyst picks the authoritative source and leaves an audit rationale.
3. **All three verdict states in action:** Playbooks 1, 2, and 3 deliberately demonstrate **`SUPPORTED`**, **`REFUTED`**, and **`UNKNOWN`** — showing how Krucible proves real operational risk, blocks invalid approvals, and holds back when required paperwork is missing.
4. **Safe "what-if" checks & deliverables:** Test corrective options without altering your baseline case, then export a sign-off-ready Markdown Decision Brief or Obsidian note.
