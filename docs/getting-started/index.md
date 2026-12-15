# Quick Start & Smoke Test

## 1. Install Krucible

<InstallWidget />

## 2. Verify Your Install

```bash
krucible doctor
```

Expected output confirms your isolated `~/.krucible` home, bundled decision server, Kompile runtime, pre-enabled messy-data component profile, and all analyst roles & slash skills.

You can also inspect Krucible's pre-enabled messy-data components and model presets directly:

```bash
krucible profile
krucible models
```

## 3. Launch & Run Your First Verified Decision

```bash
# Browser Decision Workbench (Kompile Web Chat + Proof Trace, Conflict, ERP & Component panels)
krucible web --web-port 9183 --open-browser

# Or terminal analyst
krucible chat

# Or Contextual Intelligence (:8083) visual graph & Fact Sheets workspace
krucible ci
```

Load the bundled `sku-cold-chain-fulfillment` playbook from the right-hand panel or chat prompt to walk through conflict resolution, fuzzy type inspection, counterfactual checks, and Obsidian export end to end.

## Next Steps

- **[Walkthrough 1: SKU Cold-Chain Fulfillment →](/playbooks/sku-cold-chain)**
- **[Excel, PDFs & Messy Tables →](/analysts/spreadsheets-and-pdfs)**
- **[11 Read-Only ERP Integrations →](/analysts/erp-integrations)**
- **[Developer Installation, Builds & JBang →](/getting-started/installation)**
