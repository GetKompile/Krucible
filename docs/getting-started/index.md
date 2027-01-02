# Quick Start & First Check

Go from zero to your first citation-backed SKU catalog verdict in **under 3 minutes**.

> **Before you start (Prerequisites)**
> - **OS:** macOS, Linux, or Windows (PowerShell)
> - **Time:** ~3 minutes
> - **Account or API key:** **Not required** to install Krucible, run `krucible doctor`, upload spreadsheets, or walk through the built-in sample playbooks in the browser workbench. (You can sign in to ChatGPT, Claude, Gemini, or install offline local models whenever you're ready to chat.)

---

## 1. Install Krucible

<InstallWidget />

Krucible installs into a private `~/.krucible` folder on your own machine — keeping your catalogs, files, and logins completely separate from other tools.

---

## 2. Confirm Everything Is Ready

```bash
krucible doctor
```

**Expected output:**

```text
==> Krucible Harness Doctor (v0.1.0)
  dist home:  /Users/<you>/.krucible/components/krucible/current
  home:       /Users/<you>/.krucible
  workspace:  /Users/<you>/.krucible/kompile-harness
  [OK]   java: ...
  [OK]   mcp server: .../libexec/krucible-server
  [OK]   harness assets: .../share/krucible/harness
  [OK]   kompile runtime: ...
```

---

## 3. Open the Browser Workbench & Run Your First Case

```bash
krucible web --open-browser
```

1. In the right-hand **Decision Workbench** panel, open the **Playbooks & `.kgraph`** tab.
2. Click **Load Playbook** on **SKU Catalog & Cold-Chain Fulfillment Reconciliation**.
3. Switch to **Verdicts & Proof Traces** and **Conflicts & Fuzzy Types**.

**What you should see right away:**
- A **`SUPPORTED · 96%`** compliance verdict on `HolidayBox-12` with a 4-step citation trail linking `legacy-storefront-2024.csv`, `supplier-handling-sheet.md`, `warehouse-capabilities.csv`, and `ops-port-delay-email.md`.
- One **OPEN** conflict on `SKU-4410 · shipping_class` (`StandardShip` vs. `2-8C ColdChain`) with an **Audit rationale** field and **Accept** button, plus an **Export Brief** button to download the cited Markdown summary.

*(Prefer the terminal or visual graph map instead? Run `krucible chat` for interactive terminal chat, or `krucible ci` for the [Visual Catalog Explorer](/analysts/contextual-intelligence).)*

---

## Safe Sandbox & Dry-Run Mode

Everything in Krucible is designed so you can test safely without modifying production systems or your baseline files:

- **Built-in sample playbooks:** Three isolated operational test cases ship inside the workbench — load, resolve conflicts, and export briefs with zero risk to your own files.
- **What-if sandbox (`/krucible-audit`):** Tests corrective scenarios (like moving stock to another warehouse or adjusting an invoice) without overwriting your baseline records.
- **Preview before changing configs or pulling ERP data:** Run `krucible setup all --dry-run` to preview external AI client changes before writing files, and run `/krucible-erp` to validate bounded read-only ERP pulls before fetching records.

---

## Next Steps

- **[Key Concepts in Plain English →](/analysts/key-concepts)** — 3-minute glossary of Fact Sheets, category trees, conflicts, and `.kgraph`
- **[Walkthrough 1: SKU Cold-Chain Fulfillment →](/playbooks/sku-cold-chain)**
- **[Excel, PDFs & Messy Tables →](/analysts/spreadsheets-and-pdfs)** — upload your own `.xlsx`, `.csv`, or `.pdf` files
- **[11 Read-Only ERP Integrations →](/analysts/erp-integrations)**
- **[For Developers: Builds, APIs & MCP Setup →](/developers/)**
