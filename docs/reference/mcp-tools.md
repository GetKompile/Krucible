# Bundled MCP Tools, Resources & Prompts

`krucible-mcp-server` exposes **28 deterministic MCP tools**, **6 read-only MCP resources**, and **5 structured prompts** over stdio JSON-RPC 2.0 (namespaced as `mcp__krucible__*` inside Kompile) plus a companion localhost HTTP Domain API for the web Decision Panels.

## Bundled Tools

| Category | Tool | Purpose |
| --- | --- | --- |
| **Workspace & Dashboard** | `get_decision_dashboard` | Pinned read-only summary of active case, conflicts, verdicts, and `.kgraph` state |
| | `get_krucible_connection` | Returns `krucible.connection.v1` (`apiBaseUrl`, `runtimeId`, `:8083` URL) |
| | `krucible_knowledge_workspace` | Canonical paths for managed Fact Sheets, KB ID, and `graph.kgraph` |
| | `list_krucible_tools` | Keyword filter across bundled Krucible tools |
| **Pre-Done Playbooks** | `list_decision_packs` | Lists built-in operational decision packs |
| | `load_decision_pack` | Materializes real CSV/Markdown fixtures and activates seeded case |
| **Cases & Verdicts** | `create_decision_case` | Creates and activates a new Fact Sheet decision case |
| | `list_decision_cases` | Lists all cases in the workspace |
| | `get_decision_case` | Reads full case including verdicts, traces, conflicts, and fuzzy types |
| | `record_claim_verdict` | Persists a `SUPPORTED`, `REFUTED`, or `UNKNOWN` verdict with gaps |
| | `simulate_counterfactual` | Tests a what-if operational assumption without mutating baseline facts |
| | `export_decision_brief` | Renders auditable Markdown brief with proof traces & conflict tables |
| **Messy Data & Conflicts** | `profile_tabular_source` | Profiles CSV/TSV/JSON/JSONL/Markdown table types, nulls, duplicate IDs, currency drift |
| | `aggregate_tabular_source` | Runs deterministic `COUNT`/`SUM`/`AVG`/`MIN`/`MAX` rollups (with case/snake_case-resilient filters and optional `groupBy`) over CSV/TSV/JSON/JSONL/Markdown tables |
| | `reconcile_entity_aliases` | Clusters messy SKU/vendor aliases with deterministic similarity scoring |
| | `detect_source_conflicts` | Surfaces conflicting attribute assertions across disparate sources |
| | `list_conflicts` | Lists conflicts filtered by `caseId` and/or `OPEN`/`RESOLVED` status |
| | `resolve_conflict` | Records canonical value & human audit justification |
| | `inspect_fuzzy_types` | Lists entities with crisp types + graded fuzzy membership scores |
| **Obsidian Vault Plugin** | `obsidian_import_fact_sheet` | Imports Obsidian notes into managed Fact Sheet dir & extracts wikilinks |
| | `obsidian_export_decision_brief` | Atomically writes callout-formatted proof traces into an Obsidian vault |
| | `obsidian_sync_status` | Reports staged Obsidian notes in Krucible's managed retrieval root |
| **11-ERP Integrations** | `list_erp_profiles` | Lists all 11 read-only Kompile ERP profiles, auth modes, URL suffixes, and example entities |
| | `build_erp_auth_command` | Generates secret-free `krucible erp auth` commands (enforces Basic vs Bearer rules) |
| | `plan_erp_crawl` | Validates vendor profile constraints fail-closed and emits exact `crawl_documents` JSON |
| **Spin Profile & Presets** | `get_spin_profile` | Inspects pre-enabled/disabled extensions, Excel/PDF/OCR/ERP loaders, chunker & model presets |
| | `set_component_enabled` | Persists a workspace enable/disable toggle (e.g. `step.LEARNING`, `audio-loader`, `builtin.code`) |
| | `get_messy_data_preset` | Returns exact `CrawlChunkingConfig`, `PdfProcessingConfig`, steps & model presets for a crawl profile |

## MCP Resources & Prompts

- **Resources:** `krucible://dashboard`, `krucible://packs`, `krucible://conflicts`, `krucible://workspace`, `krucible://erp-profiles`, `krucible://profile`
- **Prompts:** `krucible-triage`, `krucible-reconcile`, `krucible-verify`, `krucible-brief`, `krucible-erp-sync`

## Localhost HTTP Domain Proxy API (`product-chat-policy.json`)

Machine-readable specification: **[OpenAPI 3.1 (`openapi.json`) ↗](/openapi.json)** · Agent discovery: **[`llms.txt` ↗](/llms.txt)** · **[`SKILL.md` ↗](https://krucible.getkompile.com/SKILL.md)** · **[`.well-known/mcp.json` ↗](/.well-known/mcp.json)**

- `GET /api/krucible/health`
- `GET /api/krucible/dashboard`
- `GET /api/krucible/cases` · `GET /api/krucible/cases/{caseId}` · `GET /api/krucible/cases/{caseId}/brief`
- `POST /api/krucible/inputs/upload`
- `GET /api/krucible/conflicts` · `POST /api/krucible/conflicts/{conflictId}/resolve`
- `GET /api/krucible/packs` · `POST /api/krucible/packs/{packId}/load`
- `GET /api/krucible/erp/profiles` · `POST /api/krucible/erp/plan`
- `GET /api/krucible/profile` · `POST /api/krucible/profile/toggle`
