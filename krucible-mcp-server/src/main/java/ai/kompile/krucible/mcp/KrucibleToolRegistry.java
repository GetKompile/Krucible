package ai.kompile.krucible.mcp;

import ai.kompile.krucible.domain.*;
import ai.kompile.krucible.domain.DecisionModels.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Bundled Krucible MCP tool, resource, and prompt registry.
 */
public final class KrucibleToolRegistry {
    private final KrucibleWorkspaceService workspace;
    private final Supplier<Map<String, Object>> connectionSupplier;
    private final ObjectMapper mapper;
    private final List<ToolDef> tools = new ArrayList<>();

    public record ToolDef(String name, String description, ObjectNode inputSchema, ToolHandler handler) {}

    @FunctionalInterface
    public interface ToolHandler {
        Object invoke(JsonNode args) throws Exception;
    }

    public KrucibleToolRegistry(KrucibleWorkspaceService workspace, Supplier<Map<String, Object>> connectionSupplier) {
        this.workspace = workspace;
        this.connectionSupplier = connectionSupplier;
        this.mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        registerAllTools();
    }

    public ObjectMapper mapper() {
        return mapper;
    }

    public List<ToolDef> tools() {
        return List.copyOf(tools);
    }

    public Object invokeTool(String name, JsonNode args) throws Exception {
        for (ToolDef def : tools) {
            if (def.name().equals(name)) {
                return def.handler().invoke(args == null ? mapper.createObjectNode() : args);
            }
        }
        throw new IllegalArgumentException("Unknown Krucible MCP tool: " + name);
    }

    public List<Map<String, Object>> listToolDescriptors() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (ToolDef def : tools) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", def.name());
            item.put("description", def.description());
            item.put("inputSchema", def.inputSchema());
            out.add(item);
        }
        return out;
    }

    public List<Map<String, Object>> listResources() {
        return List.of(
                Map.of("uri", "krucible://dashboard", "name", "Krucible Decision Dashboard", "mimeType", "application/json",
                        "description", "Live read-only snapshot of active Fact Sheets, verdicts, open conflicts, and .kgraph status."),
                Map.of("uri", "krucible://packs", "name", "Pre-Done Decision Packs", "mimeType", "application/json",
                        "description", "Catalog of ready-to-run operational decision playbooks with sample messy fixtures."),
                Map.of("uri", "krucible://conflicts", "name", "Open Source Conflicts", "mimeType", "application/json",
                        "description", "All conflicting entity attributes across ingested sources."),
                Map.of("uri", "krucible://workspace", "name", "Krucible Knowledge Workspace", "mimeType", "application/json",
                        "description", "Authoritative local workspace paths, knowledge-base ID, graph.kgraph path, and Contextual Intelligence (:8083) URL."),
                Map.of("uri", "krucible://erp-profiles", "name", "Supported Kompile ERP Profiles (11)", "mimeType", "application/json",
                        "description", "All 11 read-only ERP profiles supported via Kompile Camel HTTP crawling (SAP NetWeaver, OData, Dynamics 365 F&O, NetSuite, Odoo 19, Salesforce, Oracle Fusion, Oracle EBS, JD Edwards, Infor Mongoose, Acumatica)."),
                Map.of("uri", "krucible://profile", "name", "Krucible Spin Component Profile & Messy-Data Presets", "mimeType", "application/json",
                        "description", "Pre-enabled/disabled Kompile extensions, Excel/PDF/OCR/ERP loaders, table-aware chunking, crawl presets, and local model presets.")
        );
    }

    public String readResource(String uri) throws Exception {
        Object payload = switch (uri) {
            case "krucible://dashboard" -> workspace.buildDashboard();
            case "krucible://packs" -> DecisionPacks.listSummaries();
            case "krucible://conflicts" -> allConflicts(null);
            case "krucible://workspace" -> workspace.knowledgeWorkspaceInfo();
            case "krucible://erp-profiles" -> ErpIntegrationCatalog.listProfiles();
            case "krucible://profile" -> SpinProfileCatalog.loadProfile(workspace.workspaceRoot());
            default -> throw new IllegalArgumentException("Unknown Krucible resource URI: " + uri);
        };
        return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(payload);
    }

    public List<Map<String, Object>> listPrompts() {
        return List.of(
                Map.of("name", "krucible-triage", "description", "Orient on active decision cases, open conflicts, and .kgraph status before answering."),
                Map.of("name", "krucible-reconcile", "description", "Profile messy CSV/JSON/Markdown sources, cluster aliases, and surface source conflicts."),
                Map.of("name", "krucible-verify", "description", "Verify an operational claim as SUPPORTED, REFUTED, or UNKNOWN with a walkable proof trace."),
                Map.of("name", "krucible-brief", "description", "Produce an auditable decision brief and optionally export it to an Obsidian vault."),
                Map.of("name", "krucible-erp-sync", "description", "Validate ERP credentials/profile constraints and crawl any of the 11 Kompile ERP sources into graph.kgraph.")
        );
    }

    public Map<String, Object> getPrompt(String name, JsonNode args) {
        String topic = text(args, "topic", "the active operational decision");
        String body = switch (name) {
            case "krucible-triage" -> "Call get_decision_dashboard and krucible_knowledge_workspace first. Summarize active cases, open conflicts, and whether graph.kgraph exists before proposing next steps for " + topic + ".";
            case "krucible-reconcile" -> "Profile all messy inputs with profile_tabular_source, normalize aliases with reconcile_entity_aliases, and surface every disagreement with detect_source_conflicts for " + topic + ".";
            case "krucible-verify" -> "Combine Krucible conflict state with Kompile native ask_graph_verify / ask_graph_explain tools. Record a concrete SUPPORTED, REFUTED, or UNKNOWN verdict via record_claim_verdict for " + topic + ".";
            case "krucible-brief" -> "Generate a grounded Markdown decision brief via export_decision_brief citing every source record, fired rule, conflict resolution, and missing-data gap for " + topic + ".";
            case "krucible-erp-sync" -> "Call list_erp_profiles and plan_erp_crawl (never requesting literal secrets in chat) to build a validated crawl_documents payload for " + topic + ", then reconcile crawled records into graph.kgraph.";
            default -> throw new IllegalArgumentException("Unknown Krucible prompt: " + name);
        };
        return Map.of(
                "description", "Krucible prompt: " + name,
                "messages", List.of(Map.of(
                        "role", "user",
                        "content", Map.of("type", "text", "text", body)
                ))
        );
    }

    private void registerAllTools() {
        register("get_decision_dashboard",
                "Read-only snapshot of Krucible's active decision case, open source conflicts, verdict counts, and .kgraph workspace status.",
                schema(Map.of(), List.of()),
                args -> workspace.buildDashboard());

        register("get_krucible_connection",
                "Return the trusted-local Krucible runtime connection metadata (apiBaseUrl, runtimeId, schema) for managed web decision panels.",
                schema(Map.of(), List.of()),
                args -> connectionSupplier.get());

        register("krucible_knowledge_workspace",
                "Return exact canonical paths for Krucible's managed Fact Sheet input root, Kompile knowledge-base ID, graph.kgraph path, and Contextual Intelligence (:8083) URL.",
                schema(Map.of(), List.of()),
                args -> workspace.knowledgeWorkspaceInfo());

        register("list_krucible_tools",
                "Search or list Krucible's bundled operational decision-support tools by keyword.",
                schema(Map.of("query", prop("string", "Optional keyword filter")), List.of()),
                args -> {
                    String q = text(args, "query", "").toLowerCase(Locale.ROOT);
                    return tools.stream()
                            .filter(t -> q.isEmpty() || t.name().toLowerCase(Locale.ROOT).contains(q)
                                    || t.description().toLowerCase(Locale.ROOT).contains(q))
                            .map(t -> Map.of("name", t.name(), "description", t.description()))
                            .toList();
                });

        register("list_decision_packs",
                "List pre-done operational decision playbooks (SKU cold-chain, AP 3-way match, tariff contract audit) with sample messy fixtures and questions.",
                schema(Map.of(), List.of()),
                args -> DecisionPacks.listSummaries());

        register("load_decision_pack",
                "Materialize a pre-done decision pack's messy CSV/Markdown fixtures into data/input_documents/krucible/packs/<packId>/ and activate its seeded DecisionCase.",
                schema(Map.of("packId", prop("string", "Pack ID (e.g. sku-cold-chain-fulfillment, ap-invoice-three-way-match, vendor-tariff-contract-audit)")),
                        List.of("packId")),
                args -> workspace.loadDecisionPack(requireText(args, "packId")));

        register("create_decision_case",
                "Create and activate a new decision case backed by a named Fact Sheet.",
                schema(Map.of(
                        "title", prop("string", "Short case title"),
                        "domain", prop("string", "Operational domain (e.g. Supply Chain, Finance, Compliance)"),
                        "factSheetName", prop("string", "Fact Sheet name in Contextual Intelligence (:8083)"),
                        "sourceFiles", arrayProp("string", "Optional list of source file paths")
                ), List.of("title")),
                args -> workspace.createDecisionCase(
                        requireText(args, "title"),
                        text(args, "domain", "Operations"),
                        text(args, "factSheetName", null),
                        stringList(args.get("sourceFiles"))));

        register("list_decision_cases",
                "List all decision cases in the Krucible workspace.",
                schema(Map.of(), List.of()),
                args -> workspace.listCases());

        register("get_decision_case",
                "Fetch a full decision case including claim verdicts, proof traces, conflicts, fuzzy types, and counterfactual runs.",
                schema(Map.of("caseId", prop("string", "Optional case ID; defaults to active case")), List.of()),
                args -> workspace.getCase(text(args, "caseId", null))
                        .orElseThrow(() -> new IllegalArgumentException("No matching decision case found")));

        register("profile_tabular_source",
                "Profile a messy CSV, TSV, JSON, or JSONL file or inline snippet: infer types, null counts, duplicate SKU/ID keys, and formatting anomalies.",
                schema(Map.of(
                        "filePath", prop("string", "Absolute or workspace-relative file path"),
                        "content", prop("string", "Inline CSV/TSV/JSON text (alternative to filePath)"),
                        "sourceName", prop("string", "Display name when using inline content"),
                        "format", prop("string", "Optional format hint: csv, tsv, json, jsonl")
                ), List.of()),
                args -> {
                    String fp = text(args, "filePath", null);
                    if (fp != null && !fp.isBlank()) {
                        Path resolved = Path.of(fp);
                        if (!resolved.isAbsolute()) {
                            resolved = workspace.workspaceRoot().resolve(resolved).normalize();
                        }
                        return TabularProfiler.profileFile(resolved);
                    }
                    String content = requireText(args, "content");
                    return TabularProfiler.profileText(
                            text(args, "sourceName", "inline-source"), content, text(args, "format", null));
                });

        register("reconcile_entity_aliases",
                "Normalize and cluster messy entity/SKU/vendor names across disparate feeds using deterministic token & edit similarity.",
                schema(Map.of(
                        "names", arrayProp("string", "List of raw entity names or SKU/vendor aliases"),
                        "threshold", prop("number", "Similarity threshold in (0, 1], default 0.72")
                ), List.of("names")),
                args -> {
                    List<String> names = stringList(args.get("names"));
                    double threshold = args.has("threshold") ? args.get("threshold").asDouble(0.72) : 0.72;
                    return Map.of("clusters", EntityReconciler.clusterAliases(names, threshold));
                });

        register("detect_source_conflicts",
                "Detect conflicting attribute assertions for the same entity across disparate sources and optionally attach them to a decision case.",
                schema(Map.of(
                        "caseId", prop("string", "Optional decision case ID to attach detected conflicts to"),
                        "assertions", objectArrayProp("Array of {source, entityId, attribute, value}")
                ), List.of("assertions")),
                args -> {
                    List<EntityReconciler.SourceAssertion> assertions = new ArrayList<>();
                    JsonNode arr = args.get("assertions");
                    if (arr != null && arr.isArray()) {
                        for (JsonNode n : arr) {
                            assertions.add(new EntityReconciler.SourceAssertion(
                                    text(n, "source", "unknown"),
                                    requireText(n, "entityId"),
                                    requireText(n, "attribute"),
                                    requireText(n, "value")));
                        }
                    }
                    List<ConflictRecord> detected = EntityReconciler.detectConflicts(assertions);
                    String caseId = text(args, "caseId", null);
                    if (caseId != null && !caseId.isBlank() && !detected.isEmpty()) {
                        workspace.addConflicts(caseId, detected);
                    }
                    return Map.of("conflictCount", detected.size(), "conflicts", detected);
                });

        register("list_conflicts",
                "List source conflicts across all decision cases or a specific caseId, optionally filtered by status (OPEN, RESOLVED, DEFERRED).",
                schema(Map.of(
                        "caseId", prop("string", "Optional case ID filter"),
                        "status", prop("string", "Optional status filter: OPEN, RESOLVED, DEFERRED")
                ), List.of()),
                args -> {
                    String caseId = text(args, "caseId", null);
                    String status = text(args, "status", null);
                    List<ConflictRecord> list = allConflicts(caseId);
                    if (status != null && !status.isBlank()) {
                        ConflictStatus want = ConflictStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
                        list = list.stream().filter(c -> c.status() == want).toList();
                    }
                    return Map.of("count", list.size(), "conflicts", list);
                });

        register("resolve_conflict",
                "Resolve a source conflict with an explicit canonical value and audit note.",
                schema(Map.of(
                        "caseId", prop("string", "Optional decision case ID"),
                        "conflictId", prop("string", "Conflict ID to resolve"),
                        "chosenValue", prop("string", "Authoritative canonical value"),
                        "resolutionNote", prop("string", "Audit justification citing the authoritative source")
                ), List.of("conflictId", "chosenValue")),
                args -> workspace.resolveConflict(
                        text(args, "caseId", null),
                        requireText(args, "conflictId"),
                        requireText(args, "chosenValue"),
                        text(args, "resolutionNote", "")));

        register("inspect_fuzzy_types",
                "Inspect reconciled entities and their crisp + graded fuzzy type memberships (e.g. ColdChainEligible: 0.88).",
                schema(Map.of(
                        "caseId", prop("string", "Optional case ID; defaults to active case"),
                        "minScore", prop("number", "Optional minimum fuzzy score filter")
                ), List.of()),
                args -> {
                    DecisionCase dc = workspace.getCase(text(args, "caseId", null))
                            .orElseThrow(() -> new IllegalArgumentException("No active decision case"));
                    double minScore = args.has("minScore") ? args.get("minScore").asDouble(0.0) : 0.0;
                    List<FuzzyTypeMembership> filtered = dc.entities().stream()
                            .filter(e -> minScore <= 0.0 || e.fuzzyTypes().values().stream().anyMatch(v -> v >= minScore))
                            .toList();
                    return Map.of("caseId", dc.caseId(), "entities", filtered);
                });

        register("record_claim_verdict",
                "Record a grounded SUPPORTED, REFUTED, or UNKNOWN claim verdict with cited evidence, derivation trace steps, and missing-data gaps.",
                schema(Map.of(
                        "caseId", prop("string", "Optional case ID; defaults to active case"),
                        "claim", prop("string", "Operational claim being verified"),
                        "status", prop("string", "SUPPORTED, REFUTED, or UNKNOWN"),
                        "confidence", prop("number", "Confidence in [0.0, 1.0]"),
                        "summary", prop("string", "Plain-English verdict summary"),
                        "missingDataGaps", arrayProp("string", "Optional list of missing evidence items")
                ), List.of("claim", "status", "summary")),
                args -> workspace.recordClaimVerdict(
                        text(args, "caseId", null),
                        requireText(args, "claim"),
                        VerdictStatus.valueOf(requireText(args, "status").toUpperCase(Locale.ROOT)),
                        args.has("confidence") ? args.get("confidence").asDouble(0.8) : 0.8,
                        requireText(args, "summary"),
                        List.of(),
                        List.of(),
                        stringList(args.get("missingDataGaps"))));

        register("simulate_counterfactual",
                "Run a counterfactual what-if check against a decision case without overwriting baseline source facts.",
                schema(Map.of(
                        "caseId", prop("string", "Optional case ID; defaults to active case"),
                        "assumption", prop("string", "Counterfactual operational assumption to test"),
                        "targetEntity", prop("string", "Optional entity ID focus")
                ), List.of("assumption")),
                args -> workspace.simulateCounterfactual(
                        text(args, "caseId", null),
                        requireText(args, "assumption"),
                        text(args, "targetEntity", null)));

        register("export_decision_brief",
                "Render a full Markdown decision brief with verdicts, walkable derivation traces, conflict tables, and fuzzy types.",
                schema(Map.of("caseId", prop("string", "Optional case ID; defaults to active case")), List.of()),
                args -> {
                    DecisionCase dc = workspace.getCase(text(args, "caseId", null))
                            .orElseThrow(() -> new IllegalArgumentException("No active decision case"));
                    return Map.of(
                            "caseId", dc.caseId(),
                            "title", dc.title(),
                            "markdown", ObsidianVaultBridge.renderObsidianMarkdown(dc));
                });

        register("obsidian_import_fact_sheet",
                "Import Markdown notes from an Obsidian vault folder into Krucible's managed Fact Sheet input directory and extract wikilinks.",
                schema(Map.of(
                        "vaultPath", prop("string", "Path to the Obsidian vault or subfolder"),
                        "factSheetFolder", prop("string", "Target subfolder under data/input_documents/krucible/obsidian/")
                ), List.of("vaultPath")),
                args -> ObsidianVaultBridge.importVaultFolder(
                        Path.of(requireText(args, "vaultPath")),
                        workspace.managedInputRoot(),
                        text(args, "factSheetFolder", "default")));

        register("obsidian_export_decision_brief",
                "Export a decision case and its SUPPORTED/REFUTED/UNKNOWN proof traces directly into an Obsidian vault as callout Markdown.",
                schema(Map.of(
                        "caseId", prop("string", "Optional case ID; defaults to active case"),
                        "vaultPath", prop("string", "Path to the target Obsidian vault"),
                        "subFolder", prop("string", "Vault subfolder (default: Krucible Decisions)")
                ), List.of("vaultPath")),
                args -> {
                    DecisionCase dc = workspace.getCase(text(args, "caseId", null))
                            .orElseThrow(() -> new IllegalArgumentException("No active decision case"));
                    Path exported = ObsidianVaultBridge.exportDecisionBriefToVault(
                            dc, Path.of(requireText(args, "vaultPath")), text(args, "subFolder", "Krucible Decisions"));
                    return Map.of("caseId", dc.caseId(), "exportedPath", exported.toString());
                });

        register("obsidian_sync_status",
                "Check which Obsidian notes are staged inside Krucible's managed Fact Sheet input directory.",
                schema(Map.of(), List.of()),
                args -> ObsidianVaultBridge.syncStatus(workspace.managedInputRoot()));

        register("list_erp_profiles",
                "List all 11 read-only ERP connectors supported by Kompile's folder-local Camel HTTP crawler (SAP_NETWEAVER, ODATA, DYNAMICS365, NETSUITE, ODOO, SALESFORCE, ORACLE_FUSION, ORACLE_EBS, JD_EDWARDS, INFOR_MONGOOSE, ACUMATICA) with auth modes, required URL suffixes, and example entity sets.",
                schema(Map.of("sourceType", prop("string", "Optional ERP sourceType filter (e.g. ODOO, SAP_NETWEAVER, NETSUITE)")), List.of()),
                args -> {
                    String filter = text(args, "sourceType", null);
                    if (filter != null) {
                        return ErpIntegrationCatalog.findProfile(filter)
                                .orElseThrow(() -> new IllegalArgumentException("Unsupported ERP sourceType: " + filter));
                    }
                    return Map.of("count", ErpIntegrationCatalog.listProfiles().size(), "profiles", ErpIntegrationCatalog.listProfiles());
                });

        register("build_erp_auth_command",
                "Generate a safe, secret-free `krucible erp auth` / `kompile auth source erp` command for any of the 11 supported ERPs (rejects --username on Bearer-only vendors and never accepts literal secrets).",
                schema(Map.of(
                        "sourceType", prop("string", "ERP source type (e.g. SAP_NETWEAVER, ODATA, DYNAMICS365, NETSUITE, ODOO, SALESFORCE, ORACLE_FUSION, ORACLE_EBS, JD_EDWARDS, INFOR_MONGOOSE, ACUMATICA)"),
                        "connectionName", prop("string", "Short stable connection name (e.g. prod, finance, sap-reader)"),
                        "serviceRoot", prop("string", "Explicit ERP API service root URL"),
                        "username", prop("string", "Username (required for SAP_NETWEAVER and ORACLE_EBS; forbidden for Bearer-only ERPs)"),
                        "tenant", prop("string", "Tenant / database header (required for INFOR_MONGOOSE; optional X-Odoo-Database for ODOO)"),
                        "secretSourceMode", prop("string", "How secret will be supplied locally: env, file, or stdin (default: env)"),
                        "secretRef", prop("string", "Environment variable name or private file path (never a literal secret)")
                ), List.of("sourceType", "connectionName", "serviceRoot")),
                args -> Map.of(
                        "command", ErpIntegrationCatalog.buildAuthCommand(
                                requireText(args, "sourceType"),
                                requireText(args, "connectionName"),
                                requireText(args, "serviceRoot"),
                                text(args, "username", null),
                                text(args, "tenant", null),
                                text(args, "secretSourceMode", "env"),
                                text(args, "secretRef", null)),
                        "note", "Credentials are stored in Kompile's owner-private CredentialStore; never paste passwords or tokens into chat."));

        register("plan_erp_crawl",
                "Validate an ERP crawl specification fail-closed against Kompile's 11-ERP profile constraints and emit the exact `crawl_documents` JSON payload plus safe auth command.",
                schema(Map.ofEntries(
                        Map.entry("sourceType", prop("string", "One of the 11 supported Kompile ERP source types")),
                        Map.entry("connectionName", prop("string", "Named local ERP connection (from `krucible erp auth`)")),
                        Map.entry("serviceRoot", prop("string", "Explicit ERP service root URL ending with vendor-required suffix")),
                        Map.entry("entitySet", prop("string", "Single safe collection/model identifier (e.g. Orders, res.partner, vendorBill, F0101)")),
                        Map.entry("select", prop("string", "Comma-separated projection fields (required for ODOO, SALESFORCE, INFOR_MONGOOSE)")),
                        Map.entry("filter", prop("string", "Optional OData filter (only on SAP_NETWEAVER, ODATA, DYNAMICS365)")),
                        Map.entry("orderBy", prop("string", "Optional orderBy clause (where supported)")),
                        Map.entry("keyFields", prop("string", "Comma-separated key fields (required for ORACLE_FUSION, ORACLE_EBS, JD_EDWARDS, INFOR_MONGOOSE, ACUMATICA)")),
                        Map.entry("tenant", prop("string", "Tenant / config name (required for INFOR_MONGOOSE; optional for ODOO)")),
                        Map.entry("sapClient", prop("string", "Optional 3-digit SAP client (SAP_NETWEAVER only)")),
                        Map.entry("maxRecords", prop("integer", "Maximum records per bounded crawl (default 200)")),
                        Map.entry("pageSize", prop("integer", "Records per page (default 50)")),
                        Map.entry("maxPages", prop("integer", "Maximum pages (default 10)"))
                ), List.of("sourceType", "connectionName", "serviceRoot", "entitySet")),
                args -> ErpIntegrationCatalog.validateAndBuildCrawlPlan(new ErpIntegrationCatalog.ErpCrawlPlanRequest(
                        requireText(args, "sourceType"),
                        requireText(args, "connectionName"),
                        requireText(args, "serviceRoot"),
                        requireText(args, "entitySet"),
                        text(args, "select", null),
                        text(args, "filter", null),
                        text(args, "orderBy", null),
                        text(args, "keyFields", null),
                        text(args, "tenant", null),
                        text(args, "sapClient", null),
                        args.path("maxRecords").asInt(200),
                        args.path("pageSize").asInt(50),
                        args.path("maxPages").asInt(10))));

        register("get_spin_profile",
                "Inspect Krucible's active component enable/disable matrix (Kompile extensions, Excel Formula Graph, PDF Tabula/OCR, 11 ERPs, table-aware chunker, pipeline steps, and model presets).",
                schema(Map.of(), List.of()),
                args -> SpinProfileCatalog.loadProfile(workspace.workspaceRoot()));

        register("set_component_enabled",
                "Enable or disable an optional Krucible component, loader, or pipeline step (e.g. step.LEARNING, audio-loader, builtin.code) in the workspace profile.",
                schema(Map.of(
                        "componentId", prop("string", "Component ID from get_spin_profile (e.g. excel-formula-graph, step.LEARNING, builtin.code)"),
                        "enabled", prop("boolean", "true to enable, false to disable")
                ), List.of("componentId", "enabled")),
                args -> SpinProfileCatalog.setComponentEnabled(
                        workspace.workspaceRoot(),
                        requireText(args, "componentId"),
                        args.path("enabled").asBoolean()));

        register("get_messy_data_preset",
                "Return the exact CrawlChunkingConfig, PdfProcessingConfig, pipeline steps, and recommended model presets for a Krucible messy-data crawl profile (spreadsheets-and-erp, scanned-invoices-and-pdfs, deep-reconciliation-audit).",
                schema(Map.of("presetId", prop("string", "Preset ID (defaults to spreadsheets-and-erp)")), List.of()),
                args -> {
                    String pid = text(args, "presetId", null);
                    var preset = SpinProfileCatalog.findCrawlPreset(pid)
                            .orElseThrow(() -> new IllegalArgumentException("Unknown messy-data preset: " + pid));
                    return Map.of("preset", preset, "modelPresets", SpinProfileCatalog.listModelPresets());
                });
    }

    private List<ConflictRecord> allConflicts(String caseId) throws Exception {
        if (caseId != null && !caseId.isBlank()) {
            return workspace.getCase(caseId).map(DecisionCase::conflicts).orElse(List.of());
        }
        return workspace.listCases().stream().flatMap(c -> c.conflicts().stream()).toList();
    }

    private void register(String name, String description, ObjectNode inputSchema, ToolHandler handler) {
        tools.add(new ToolDef(name, description, inputSchema, handler));
    }

    private ObjectNode schema(Map<String, ObjectNode> props, List<String> required) {
        ObjectNode root = mapper.createObjectNode();
        root.put("type", "object");
        ObjectNode properties = root.putObject("properties");
        props.forEach(properties::set);
        if (!required.isEmpty()) {
            ArrayNode req = root.putArray("required");
            required.forEach(req::add);
        }
        return root;
    }

    private ObjectNode prop(String type, String description) {
        ObjectNode node = mapper.createObjectNode();
        node.put("type", type);
        node.put("description", description);
        return node;
    }

    private ObjectNode arrayProp(String itemType, String description) {
        ObjectNode node = mapper.createObjectNode();
        node.put("type", "array");
        node.put("description", description);
        node.putObject("items").put("type", itemType);
        return node;
    }

    private ObjectNode objectArrayProp(String description) {
        ObjectNode node = mapper.createObjectNode();
        node.put("type", "array");
        node.put("description", description);
        node.putObject("items").put("type", "object");
        return node;
    }

    private static String text(JsonNode node, String field, String fallback) {
        if (node == null || !node.has(field) || node.get(field).isNull()) return fallback;
        String val = node.get(field).asText();
        return val.isBlank() ? fallback : val;
    }

    private static String requireText(JsonNode node, String field) {
        String val = text(node, field, null);
        if (val == null) {
            throw new IllegalArgumentException("Missing required argument: " + field);
        }
        return val;
    }

    private static List<String> stringList(JsonNode node) {
        if (node == null || !node.isArray()) return List.of();
        List<String> out = new ArrayList<>();
        for (JsonNode item : node) {
            if (item != null && !item.isNull()) {
                out.add(item.asText());
            }
        }
        return List.copyOf(out);
    }
}
