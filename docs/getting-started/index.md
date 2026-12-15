# Quick Start & Smoke Test

## 1. Install Krucible

<InstallWidget />

## 2. Verify Your Install

```bash
krucible doctor
```

Expected output confirms Java 17+, `krucible-mcp-server`, the Kompile runtime (bundled or `~/.kompile`), and all harness roles/skills.

## 3. Launch & Run Your First Verified Decision

```bash
# Browser Decision Workbench (Kompile Web Chat + zero-Angular Proof Trace & Conflict panels)
krucible web --web-port 9183 --open-browser

# Or terminal analyst
krucible chat

# Or Contextual Intelligence (:8083) visual graph & Fact Sheets workspace
krucible ci
```

Load the bundled `sku-cold-chain-fulfillment` playbook from the right-hand panel or chat prompt to test conflict resolution, fuzzy type inspection, counterfactual checks, and Obsidian export end to end.
