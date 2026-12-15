---
layout: home
title: Krucible | Local-First Decision Support for Messy Data
titleTemplate: false
description: Forge disparate spreadsheets, PDFs, ERPs, and workspace feeds into verifiable .kgraph decision agents with proof traces. Replaces fragile RAG and cloud-locked enterprise platforms.

hero:
  name: Krucible
  text: Local-First Decision Support for Messy Data
  tagline: Forge disparate spreadsheets, PDFs, ERPs, and workspace feeds into verifiable .kgraph decision agents with proof traces. Replaces fragile RAG and cloud-locked enterprise platforms.
  image:
    src: /images/logo/krucible-logo.jpg
    alt: Krucible Logo
  actions:
    - theme: brand
      text: Install & Run Krucible
      link: '#install-krucible'
    - theme: alt
      text: Pre-Done Decision Playbooks
      link: /playbooks/
    - theme: alt
      text: Obsidian Plugin
      link: /analysts/obsidian

features:
  - title: Standalone Kompile Spin + Contextual Intelligence (:8083)
    details: Dedicated isolated install (~/.krucible) pairing Krucible's operational decision workbench, 24 bundled MCP tools, and Contextual Intelligence (:8083) with live SSE updates.
    link: /analysts/contextual-intelligence
    linkText: Contextual Intelligence guide
  - title: 11 Read-Only ERP Integrations
    details: Connect SAP NetWeaver, OData V4, Dynamics 365 F&O, NetSuite, Odoo 19, Salesforce, Oracle Fusion, Oracle EBS, JD Edwards, Infor Mongoose, and Acumatica locally with fail-closed validation and zero secrets in chat.
    link: /analysts/erp-integrations
    linkText: 11 ERP connectors guide
  - title: Pre-Done Operational Decision Playbooks
    details: Load worked SKU Cold-Chain, AP 3-Way Match, or Tariff Waiver cases in one command — complete with real messy spreadsheets, conflicts, fuzzy types, and proof traces.
    link: /playbooks/
    linkText: Explore pre-done playbooks
  - title: Multi-Hop Proof Traces (SUPPORTED / REFUTED / UNKNOWN)
    details: Verify operational claims with walkable derivation traces showing exact source rows, fired rules, conflicting records, counterfactual what-if checks, and missing-data gaps.
    link: /reference/mcp-tools
    linkText: Bundled verification tools
  - title: Obsidian Decision Vault Plugin & Ops Channels
    details: Connect Obsidian directly over ACP v1 to verify selections inline as callout proof traces, sync notes to Fact Sheets, or expose read-only verification to Slack & Discord.
    link: /analysts/obsidian
    linkText: Obsidian plugin guide
  - title: Apache-2.0 Local-First & MCP Native
    details: Run completely on your laptop, workstation, or VPC with local models or any frontier API, and plug Krucible into Claude Code, Codex, OpenCode, or custom agents over MCP.
    link: /developers/
    linkText: Developer & MCP docs
---

<div class="vp-doc" style="max-width: 840px; margin: 24px auto 48px;">

<p style="text-align: center; font-size: 0.92rem; opacity: 0.85; margin: 0 0 28px;">
  <strong>Part of the Kompile Harness Ecosystem</strong> (Kompile · Krucible · Elthoria) · <strong>Apache-2.0 Open Source</strong> · <strong>Dedicated Standalone Spin</strong>
</p>

## Install & Run Krucible {#install-krucible}

One self-contained install into `~/.krucible` (never modifies `~/.kompile`) — includes the Krucible decision workbench, 24 bundled MCP tools, 11 ERP connector profiles, 3 pre-done operational playbooks, zero-Angular Proof Trace panels, and the Obsidian plugin:

<InstallWidget />

```bash
# 1. Launch Krucible's browser decision workbench (chat + Proof Trace & Conflict panels)
krucible web --web-port 9183 --open-browser

# 2. Or launch the interactive terminal decision analyst
krucible chat

# 3. Pair with Contextual Intelligence (:8083) for visual Graph Explorer, Ontologies & Fact Sheets
krucible ci
```

---

## Forge disparate operational sources into verifiable decisions

Instead of relying on chunk-based RAG that guesses from isolated paragraphs or waiting months for a closed cloud decision platform, Krucible refines messy spreadsheets, PDFs, and operational feeds into reconciled relations and proof-backed verdicts on hardware you control.

```text
  Disparate Sources (PDFs · Scans · Spreadsheets · Obsidian · Slack · Drive · Email · ERPs)
      │
      ├──► 1. Ingest & Profile       (profile_tabular_source · Fact Sheets · Obsidian Vault Sync)
      │
      ├──► 2. Reconcile & Sort       (Alias clustering · Source conflict table · Fuzzy types /kgraph)
      │
      ├──► 3. Verify & Simulate      (SUPPORTED / REFUTED / UNKNOWN · Proof traces · Counterfactuals)
      │
      └──► 4. Ship & Connect         (Portable .kgraph · Obsidian callouts · Slack/Discord · MCP)
```

---

## Plain RAG guesses. Enterprise decision platforms lock you in.

### 1. Document parsers stop at raw JSON
Agentic document APIs turn PDFs and tables into Markdown or JSON, then stop. Once you have thousands of supplier sheets, invoices, and ERP exports with conflicting aliases and multi-hop business rules, you are still stuck writing ad-hoc glue scripts to reconcile them.

Krucible connects intake directly to **alias normalization, conflict detection, and fuzzy ontologies** so disagreements surface explicitly instead of getting buried in vector chunks.

### 2. Chunk search cannot prove a multi-hop decision
Vector similarity grabs a handful of similar paragraphs and asks a model to guess. It breaks when an answer depends on joining a supplier bulletin, a legacy storefront feed, an ambient-only warehouse table, and a port-delay email.

Krucible pairs hybrid retrieval with formal multi-hop reasoning (`ask_graph_verify`, `ask_graph_query`, `ask_graph_explain`, `graph_reason`) plus deterministic conflict tracking. Every answer returns **`SUPPORTED`**, **`REFUTED`**, or **`UNKNOWN`** alongside a walkable proof trace and missing-data gaps.

### 3. Enterprise platforms lock you to cloud warehouses
Closed decision platforms assume your data already lives inside Snowflake or a proprietary enterprise cloud behind sales-led contracts. Krucible compiles operational knowledge into portable **`.kgraph`** artifacts and Markdown decision briefs that run locally on your laptop, workstation, or private VPC.

---

## How Krucible compares

| Category | Examples | What They Do | How Krucible Differs |
| --- | --- | --- | --- |
| **Decision Intelligence Platforms** | Quantexa, Aera Technology, RelationalAI, Palantir AIP, Tellius | Enterprise semantic models, operational ontologies, and decision agents over cloud warehouses. | Closed-source, sales-led, cloud-locked. Krucible is **Apache-2.0, local-first, and portable** (`.kgraph` files on your own hardware or VPC). |
| **Agentic Document Parsers** | Reducto, Extend, LlamaParse | Extract tables, PDFs, and scans into Markdown or typed JSON via cloud APIs. | Stop at extraction. Krucible carries data through **entity reconciliation, fuzzy types, conflict gates, multi-hop reasoning, and proof traces**. |
| **AI-Native MDM & Knowledge Graphs** | Tamr, Senzing, Stardog | Deduplicate enterprise records into golden records or semantic graph layers. | Heavy enterprise rollouts. Krucible ships as a **downloadable agent harness** with pre-done playbooks, Obsidian integration, and MCP verification tools. |
| **Coding & Personal Harnesses** | Claude Code, Codex, OpenCode, Hermes, Kompile | Software engineering loops, repo editing, and personal task automation. | Built for code and chat, not reconciling messy multi-source ops data. Krucible plugs into them over **MCP** whenever they need verified operational facts. |

---

## Three focused harnesses on one shared open-source foundation

| Harness | Focus | Repository & Surface |
| --- | --- | --- |
| **[Kompile](https://getkompile.github.io/kompile/)** | **Coding-agent workbench** for developers running Claude Code, Codex, OpenCode, Hermes, and local models across peers. | `GetKompile/kompile` · CLI, Web Harness (`:8081`), Coding Tools (`:8084`) |
| **Krucible** *(this site)* | **Decision support harness** for reconciling messy disparate data sources into verifiable `.kgraph` models and proof traces. | `GetKompile/krucible-harness` · Decision Workbench, Contextual Intelligence (`:8083`), Obsidian Plugin |
| **[Elthoria](https://elthoria-ai.github.io/elthoria-harness/)** | **Interactive world and game harness** built on the same isolated Kompile spin architecture. | `elthoria-ai/elthoria-harness` · TTRPG Engine, Tactical/Hex Boards, Foundry VTT Plugin |

</div>
