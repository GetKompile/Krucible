---
name: krucible-erp
display_name: Krucible 11-ERP Connector & Reconciliation
description: Connect, validate, crawl, and reconcile any of Kompile's 11 read-only ERP profiles (SAP NetWeaver, OData, Dynamics 365 F&O, NetSuite, Odoo 19, Salesforce, Oracle Fusion, Oracle EBS, JD Edwards, Infor Mongoose, Acumatica) into Krucible's .kgraph.
category: decision-support
tools: mcp_tool_search, mcp_tool_call, integrations, sources, crawl_discover, crawl_documents, crawl_control, crawl_result, knowledge_status, knowledge_search, graph_search, ask_graph_verify, ask_graph_explain
---
# Krucible 11-ERP Integration & Reconciliation

ERP request: {{args}}

1. Call `mcp__krucible__list_erp_profiles` (or inspect saved connections via Kompile's `integrations` / `sources` tools) to confirm the exact ERP profile, auth mode, required service-root suffix, and required fields (`select`, `keyFields`, `tenant`, `sapClient`).
2. Never ask the user to paste raw passwords or bearer tokens into chat. Use `mcp__krucible__build_erp_auth_command` to give them the exact `krucible erp auth` command using `--secret-from-env`, `--secret-file`, or `--secret-stdin`.
3. Call `mcp__krucible__plan_erp_crawl` to validate the service root, `entitySet`, and vendor-specific query constraints fail-closed and generate the exact `crawl_documents` JSON envelope.
4. Once confirmed by the user, invoke Kompile's native `crawl_documents` with the generated payload, poll with `crawl_control`, and inspect results with `crawl_result`.
5. Reconcile crawled ERP entities against spreadsheets, PDFs, or emails using `reconcile_entity_aliases`, `detect_source_conflicts`, and `ask_graph_verify`.
