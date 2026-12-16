# Quick Start & First Check

## 1. Install Krucible

<InstallWidget />

## 2. Confirm Your Setup

```bash
krucible doctor
```

This checks your private `~/.krucible` workspace, spreadsheet/PDF loaders, AI presets, and built-in analyst slash commands.

You can also inspect your active file loaders and AI model presets anytime:

```bash
krucible profile
krucible models
```

## 3. Open the Workbench & Run Your First Case

```bash
# Open the browser Decision Workbench (chat + Proof Traces, Conflicts, ERP & Settings panels)
krucible web --web-port 9183 --open-browser

# Or work directly in the terminal
krucible chat

# Or open the visual Contextual Intelligence (:8083) graph & sources workspace
krucible ci
```

Open the **Playbooks & `.kgraph`** tab on the right-hand panel and click **Load Playbook** on **SKU Catalog & Cold-Chain Fulfillment Reconciliation** to walk through discrepancy review, source citations, a safe "what-if" check, and exporting a brief in under 3 minutes.

## Next Steps

- **[Walkthrough 1: SKU Cold-Chain Fulfillment →](/playbooks/sku-cold-chain)**
- **[Excel, PDFs & Messy Tables →](/analysts/spreadsheets-and-pdfs)**
- **[11 Read-Only ERP Integrations →](/analysts/erp-integrations)**
- **[Developer Installation, Builds & JBang →](/getting-started/installation)**
