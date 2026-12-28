#!/usr/bin/env node
/**
 * Generates docs/public/llms.txt and docs/public/llms-full.txt for AI agent
 * discovery and full-context ingestion during the VitePress docs build.
 */
import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const docsRoot = path.resolve(__dirname, '..')
const publicDir = path.join(docsRoot, 'public')
const baseUrl = (process.env.DOCS_SITE_URL || 'https://krucible.getkompile.com').replace(/\/+$/, '')

const curatedSections = [
  {
    heading: 'Start Here (Analysts & Catalog Teams)',
    pages: [
      { file: 'index.md', url: '/', title: 'Krucible Home', summary: 'Organize messy product catalogs, large SKU/parts lists, spreadsheets, PDFs, and ERP exports locally.' },
      { file: 'analysts/key-concepts.md', url: '/analysts/key-concepts', title: 'Key Concepts in Plain English', summary: '3-minute glossary: Fact Sheets, alias matching, category trees (ontologies), confidence scores, conflicts, .kgraph, and MCP.' },
      { file: 'getting-started/index.md', url: '/getting-started/', title: 'Quick Start & First Check', summary: 'Install Krucible into ~/.krucible, run krucible doctor, and verify your first SKU case in under 3 minutes.' },
      { file: 'how-it-works.md', url: '/how-it-works', title: 'How Krucible Works', summary: 'Four-step analyst loop: gather files, match & resolve conflicts, verify claims & run what-ifs, export cited briefs.' },
      { file: 'analysts/index.md', url: '/analysts/', title: 'Analyst & Operations Guide', summary: 'Hands-on walkthrough and six everyday slash shortcuts (/krucible-ingest, reconcile, verify, audit, brief, erp).' },
      { file: 'analysts/spreadsheets-and-pdfs.md', url: '/analysts/spreadsheets-and-pdfs', title: 'Excel, PDFs & Messy Tables', summary: 'Multi-tab Excel workbooks, structured PDF tables, scanned-PDF OCR, and up-front file health checks.' },
      { file: 'analysts/erp-integrations.md', url: '/analysts/erp-integrations', title: '11 Read-Only ERP Integrations', summary: 'Read-only snapshots from SAP, NetSuite, Dynamics 365, Oracle, Odoo, Salesforce, JD Edwards, Infor, Acumatica, and OData.' },
      { file: 'analysts/providers-and-models.md', url: '/analysts/providers-and-models', title: 'AI Providers & Local Models', summary: 'Use ChatGPT, Claude, Gemini, Copilot, OpenRouter, or offline local models via krucible models.' },
      { file: 'analysts/contextual-intelligence.md', url: '/analysts/contextual-intelligence', title: 'Visual Catalog Explorer', summary: 'Browse connected SKUs, parts, conflicts, and source citations visually with krucible ci.' },
      { file: 'analysts/obsidian.md', url: '/analysts/obsidian', title: 'Obsidian Notes Plugin', summary: 'Verify highlighted claims inline as cited callouts inside your Obsidian vault.' },
      { file: 'analysts/channels.md', url: '/analysts/channels', title: 'Read-Only Team Chat (Slack & Discord)', summary: 'Allow teammates to ask routine shipment, catalog, and invoice questions in strict read-only mode.' }
    ]
  },
  {
    heading: 'Step-by-Step Playbooks',
    pages: [
      { file: 'playbooks/index.md', url: '/playbooks/', title: 'Playbooks Overview', summary: 'Three built-in sample cases plus a live read-only ERP reconciliation walkthrough.' },
      { file: 'playbooks/sku-cold-chain.md', url: '/playbooks/sku-cold-chain', title: 'Playbook 1: SKU Cold-Chain Fulfillment', summary: 'SUPPORTED (96%) — catch a cold-chain handling conflict across 4 files and test a warehouse transfer.' },
      { file: 'playbooks/invoice-three-way-match.md', url: '/playbooks/invoice-three-way-match', title: 'Playbook 2: AP Invoice 3-Way Match', summary: 'REFUTED (98%) — match vendor aliases and catch unit-price and damaged-quantity variances.' },
      { file: 'playbooks/tariff-contract-audit.md', url: '/playbooks/tariff-contract-audit', title: 'Playbook 3: Vendor Tariff & Waiver Audit', summary: 'UNKNOWN (52%) — refuse to approve an unverified email waiver missing VP sign-off.' },
      { file: 'playbooks/erp-live-reconciliation.md', url: '/playbooks/erp-live-reconciliation', title: 'Playbook 4: Live Read-Only ERP Reconciliation', summary: 'Pull bounded read-only ERP snapshots and reconcile them against local Excel and PDF files.' }
    ]
  },
  {
    heading: 'For Developers & Integrators',
    pages: [
      { file: 'developers/index.md', url: '/developers/', title: 'Developer & Integrator Overview', summary: 'Standalone Java 17 Maven reactor, TypeScript Decision Panels, Obsidian plugin, and spin layout.' },
      { file: 'developers/erp-endpoints.md', url: '/developers/erp-endpoints', title: 'ERP Endpoint & Auth Specifications', summary: 'Exact sourceType codes, REST URL suffixes, Basic/Bearer/AIS JWT auth rules, and crawl payload templates.' },
      { file: 'concepts/verification-and-proof-traces.md', url: '/concepts/verification-and-proof-traces', title: 'Verification, Fuzzy Types & Proof Traces', summary: 'Three-valued verdicts, alias reconciliation, conflict gating, counterfactuals, and 118-suite Claude Opus benchmarks.' },
      { file: 'concepts/benchmarks-by-domain.md', url: '/concepts/benchmarks-by-domain', title: 'Empirical Benchmarks by Domain (118 Live Suites)', summary: 'Per-domain findings across all 11 operational domains (finance, messy tables, KGQA, deductive rules, contracts, verification, multilingual, and memory) mapped to Krucible.' },
      { file: 'concepts/component-profile.md', url: '/concepts/component-profile', title: 'Component Profile & Messy-Data Loaders', summary: 'Managed Kompile JSON configs, benchmark-validated chunking/PPR settings, and model slots.' },
      { file: 'concepts/pre-done-decisions.md', url: '/concepts/pre-done-decisions', title: 'Pre-Done Decisions & Spin Design', summary: 'Architectural invariants separating ~/.krucible from ~/.kompile.' },
      { file: 'reference/mcp-tools.md', url: '/reference/mcp-tools', title: '28 Bundled MCP Tools & HTTP API', summary: 'Stdio JSON-RPC 2.0 tool contracts, 6 resources, 5 prompts, and localhost /api/krucible/* routes.' },
      { file: 'reference/cli-and-launcher.md', url: '/reference/cli-and-launcher', title: 'CLI & Launcher Reference', summary: 'All krucible subcommands (chat, web, ci, setup, crawl, erp, profile, models, doctor) and environment variables.' },
      { file: 'getting-started/installation.md', url: '/getting-started/installation', title: 'Installation, Builds & Spins', summary: 'One-command installer, JBang, Maven/Node/Python builds, and ./build-dist.sh any.' },
      { file: 'getting-started/upstream-kompile.md', url: '/getting-started/upstream-kompile', title: 'Upstream Kompile Harness Integration', summary: 'Process boundary between Kompile Harness and krucible-mcp-server.' },
      { file: 'changelog.md', url: '/changelog', title: 'Changelog', summary: 'Dated release notes and major documentation/engine milestones.' }
    ]
  }
]

function stripFrontmatter(md) {
  const match = md.match(/^---\r?\n[\s\S]*?\r?\n---\r?\n?/)
  return match ? md.slice(match[0].length).trim() : md.trim()
}

fs.mkdirSync(publicDir, { recursive: true })

const llmsLines = [
  '# Krucible',
  '',
  '> Local-first decision support workbench for messy operational data — large product catalogs, thousands of SKUs/parts, supplier Excel workbooks, scanned PDFs, and 11 read-only ERP connectors. Apache-2.0 open source, isolated under ~/.krucible.',
  '',
  '## Machine-Readable Exports & Agent Files',
  '',
  `- [Full Documentation Export (llms-full.txt)](${baseUrl}/llms-full.txt): Complete single-file Markdown export of all Krucible guides, playbooks, and technical references.`,
  `- [Agent Skill (SKILL.md)](${baseUrl}/SKILL.md): Concise operating contract for external AI agents (Claude Code, Codex, Cursor) connecting to Krucible over MCP.`,
  `- [OpenAPI 3.1 Specification (openapi.json)](${baseUrl}/openapi.json): Machine-readable spec for Krucible's localhost HTTP Domain Proxy API (/api/krucible/*).`,
  `- [Upstream Kompile 118-Suite Graph & RAG Benchmarks](https://docs.getkompile.com/concepts/graph-benchmarks): Live Claude Opus evaluation across 112 financial, tabular, KGQA, deductive, legal, multilingual, and enterprise RAG suites plus 6 full-dataset memory suites.`,
  ''
]

const fullParts = [
  '# Krucible — Full Documentation Export',
  '',
  `Source: ${baseUrl}/`,
  `Generated: ${new Date().toISOString().slice(0, 10)}`,
  ''
]

for (const section of curatedSections) {
  llmsLines.push(`## ${section.heading}`, '')
  for (const page of section.pages) {
    const absPath = path.join(docsRoot, page.file)
    if (!fs.existsSync(absPath)) continue
    llmsLines.push(`- [${page.title}](${baseUrl}${page.url}): ${page.summary}`)
    const raw = fs.readFileSync(absPath, 'utf8')
    const body = stripFrontmatter(raw)
    fullParts.push('---', '', `<!-- Source: ${baseUrl}${page.url} (${page.file}) -->`, '', body, '')
  }
  llmsLines.push('')
}

fs.writeFileSync(path.join(publicDir, 'llms.txt'), llmsLines.join('\n'), 'utf8')
fs.writeFileSync(path.join(publicDir, 'llms-full.txt'), fullParts.join('\n'), 'utf8')
console.log(`Generated llms.txt and llms-full.txt (${fullParts.join('\n').length} chars)`)
