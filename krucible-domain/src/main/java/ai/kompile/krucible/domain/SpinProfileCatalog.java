package ai.kompile.krucible.domain;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Manages Krucible's domain-specific component enable/disable matrix, messy-data
 * crawl/loader presets (Excel formula graph, Tabula/VLM PDF, table-aware chunking,
 * 11 ERPs), and declarative local/hybrid model presets.
 */
public final class SpinProfileCatalog {
    private static final ObjectMapper MAPPER = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    private SpinProfileCatalog() {}

    public record ComponentToggle(
            String id,
            String category,
            String displayName,
            String module,
            boolean enabled,
            String reason
    ) {}

    public record CrawlPreset(
            String id,
            String displayName,
            String description,
            String pipelineId,
            Map<String, Object> chunking,
            Map<String, Object> pdfProcessing,
            List<String> steps
    ) {}

    public record ModelPreset(
            String id,
            String role,
            String modelId,
            String runtime,
            boolean enabledByDefault,
            Integer dimensions,
            String notes
    ) {}

    public record SpinProfileSnapshot(
            String schemaVersion,
            String profileId,
            String defaultCrawlPreset,
            String chunkerName,
            String pdfRoutingMode,
            String graphPassStrategy,
            List<ComponentToggle> components,
            List<CrawlPreset> crawlPresets,
            List<ModelPreset> modelPresets
    ) {}

    public static List<ComponentToggle> defaultComponents() {
        return List.of(
                // Built-in Kompile CLI extensions
                new ComponentToggle("builtin.knowledge", "extension", "Hybrid Knowledge Search", "kompile-cli", true,
                        "Hybrid lexical/vector search across Fact Sheets and .kgraph"),
                new ComponentToggle("builtin.graph", "extension", "Knowledge Graph & Reasoning", "kompile-cli", true,
                        "Knowledge graph CRUD, 2-hop hub-isolated semantic PPR, graph_aggregate, and ask_graph_* verification"),
                new ComponentToggle("builtin.crawl", "extension", "Folder-Local Document & ERP Crawl", "kompile-cli", true,
                        "Local document, spreadsheet, PDF, Obsidian, and 11-ERP crawling"),
                new ComponentToggle("builtin.model", "extension", "Local Model Runtime", "kompile-cli", true,
                        "Local model inventory and opt-in model_runtime bootstrap/conversion"),
                new ComponentToggle("builtin.pipeline", "extension", "OCR / VLM Pipelines", "kompile-cli", true,
                        "Structured OCR/VLM and extraction pipelines"),
                new ComponentToggle("builtin.code", "extension", "Coding & Repo AST Tools", "kompile-cli", false,
                        "Disabled by default: Krucible is an operational decision harness, not a coding IDE"),

                // Data & Document Loaders
                new ComponentToggle("excel-formula-graph", "loader", "Excel Formula Graph Loader (.xls/.xlsx/.xlsm/.ods)", "kompile-loader-excel", true,
                        "Emits Markdown sheet tables + formula dependency graph + decision tables ahead of Tika"),
                new ComponentToggle("pdf-tables-tabula", "loader", "PDF Table Extractor (Tabula + AUTO VLM)", "kompile-loader-pdf-tables", true,
                        "Fast Tabula table extraction on digital PDFs with automatic VLM fallback on scans"),
                new ComponentToggle("tabular-csv-jsonl", "loader", "CSV / TSV / JSONL Profiler", "krucible-domain", true,
                        "Deterministic schema profiling, currency-drift, and duplicate SKU/ID detection"),
                new ComponentToggle("erp-11-connectors", "loader", "11 Read-Only ERP Connectors", "kompile-source-erp", true,
                        "SAP NetWeaver, OData V4, Dynamics 365 F&O, NetSuite, Odoo 19, Salesforce, Oracle Fusion/EBS, JDE, Infor, Acumatica"),
                new ComponentToggle("obsidian-vault", "loader", "Obsidian Decision Vault Sync", "krucible-domain", true,
                        "Bidirectional Obsidian Fact Sheet import and callout proof-trace export"),
                new ComponentToggle("workspace-feeds", "loader", "Workspace Connectors (Slack/Email/Drive/OneDrive/Notion)", "kompile-sources", true,
                        "Ingests approval emails, shared supplier sheets, and policy pages"),
                new ComponentToggle("vlm-ocr-pdf", "loader", "Scanned PDF OCR / VLM (Florence-2)", "kompile-ocr", true,
                        "Lazy-triggered only when AUTO PDF routing detects scanned/image PDFs"),
                new ComponentToggle("audio-loader", "loader", "Audio Transcription Loader", "kompile-loader-audio", false,
                        "Disabled by default for tabular/document ops workloads; enable on demand"),
                new ComponentToggle("reddit-crawler", "loader", "Reddit Community Crawler", "kompile-source-reddit", false,
                        "Disabled by default; opt in for market intelligence feeds"),

                // Pipeline Steps (Optional Heavy Stages)
                new ComponentToggle("step.ENRICHMENT", "pipeline-step", "Graph Enrichment", "kompile-crawl-graph", false,
                        "Cross-document summaries & communities (enabled in deep-reconciliation-audit preset)"),
                new ComponentToggle("step.LEARNING", "pipeline-step", "KGE / PSL Weight Learning", "kompile-graph-reasoning", false,
                        "Trains link-prediction embeddings & probabilistic rule weights (enabled in deep-reconciliation-audit preset)"),

                // Companion Surfaces
                new ComponentToggle("companion.contextual-intelligence", "companion", "Contextual Intelligence (:8083)", "kompile-app-contextual-intelligence", true,
                        "Visual Fact Sheets, .kgraph fuzzy types, Graph Explorer, Ontologies, and Reasoning"),
                new ComponentToggle("companion.local-runtime", "companion", "Kompile Local Runtime", "kompile-local-runtime", true,
                        "Optional local embeddings, reranking, OCR/VLM, and local LLM execution"),
                new ComponentToggle("companion.crawl-manager", "companion", "Crawl Manager (:8082)", "kompile-app-crawl-manager", false,
                        "Optional add-on for scheduled high-volume background crawl pools"),
                new ComponentToggle("companion.coding-tools", "companion", "Coding Tools (:8084)", "kompile-app-coding-tools", false,
                        "Belongs to Kompile Coding Workbench; disabled in Krucible")
        );
    }

    public static List<CrawlPreset> listCrawlPresets() {
        return List.of(
                new CrawlPreset(
                        "spreadsheets-and-erp",
                        "Spreadsheets, Catalogs & ERP Feeds (Default)",
                        "Prioritizes Excel workbooks with formula dependency graphs, header-preserving table chunking, deterministic raw-text table-to-graph extraction, CSV/TSV/JSONL profiling, and Kompile's 11 read-only ERP connectors.",
                        "table-aware",
                        Map.of("chunkerName", "table-aware", "chunkSize", 1200, "chunkOverlap", 120,
                                "options", Map.of(
                                        "preserveTables", true,
                                        "preserveHeadings", true,
                                        "preserveTableHeaders", true,
                                        "newlineAlignedOverlap", true,
                                        "preserveRawTextForTables", true,
                                        "deterministicTableGraphExtraction", true,
                                        "extractExcelFormulas", true)),
                        Map.of("processingMode", "AUTO", "tableExtractionMethod", "AUTO", "tableStorageMode", "BOTH", "useVlm", false),
                        List.of("LOADING", "MARKDOWN_EXTRACTION", "CHUNKING", "LEXICAL_INDEX", "GRAPH_EXTRACTION", "VECTOR_INDEXING", "ENTITY_RESOLUTION")
                ),
                new CrawlPreset(
                        "scanned-invoices-and-pdfs",
                        "Scanned Invoices, Contracts & Multi-Table PDFs",
                        "Runs AUTO PDF classification with Tabula table extraction, header-preserving chunking, and automatic VLM/OCR fallback on scanned vendor invoices, shipping manifests, and signed addenda.",
                        "vlm-ocr-pdf",
                        Map.of("chunkerName", "table-aware", "chunkSize", 1000, "chunkOverlap", 150,
                                "options", Map.of(
                                        "preserveTables", true,
                                        "preserveHeadings", true,
                                        "preserveTableHeaders", true,
                                        "newlineAlignedOverlap", true,
                                        "preserveRawTextForTables", true,
                                        "deterministicTableGraphExtraction", true)),
                        Map.of("processingMode", "AUTO", "tableExtractionMethod", "AUTO", "tableStorageMode", "BOTH",
                                "useVlm", true, "vlmModelId", "florence-2"),
                        List.of("LOADING", "MARKDOWN_EXTRACTION", "CHUNKING", "LEXICAL_INDEX", "GRAPH_EXTRACTION", "VECTOR_INDEXING", "ENTITY_RESOLUTION")
                ),
                new CrawlPreset(
                        "deep-reconciliation-audit",
                        "Deep Reconciliation & Probabilistic Weight Learning",
                        "Full pipeline including header-preserving table chunking, deterministic table-to-graph extraction, cross-document ENRICHMENT, and KGE/PSL LEARNING for multi-hop rule-weight calibration and counterfactual audits.",
                        "chat-model-document",
                        Map.of("chunkerName", "table-aware", "chunkSize", 1200, "chunkOverlap", 150,
                                "options", Map.of(
                                        "preserveTables", true,
                                        "preserveHeadings", true,
                                        "preserveTableHeaders", true,
                                        "newlineAlignedOverlap", true,
                                        "preserveRawTextForTables", true,
                                        "deterministicTableGraphExtraction", true,
                                        "extractExcelFormulas", true)),
                        Map.of("processingMode", "AUTO", "tableExtractionMethod", "AUTO", "tableStorageMode", "BOTH",
                                "useVlm", true, "vlmModelId", "florence-2"),
                        List.of("LOADING", "MARKDOWN_EXTRACTION", "CHUNKING", "LEXICAL_INDEX", "GRAPH_EXTRACTION",
                                "VECTOR_INDEXING", "ENTITY_RESOLUTION", "ENRICHMENT", "LEARNING")
                )
        );
    }

    public static Optional<CrawlPreset> findCrawlPreset(String presetId) {
        if (presetId == null || presetId.isBlank()) {
            return Optional.of(listCrawlPresets().get(0));
        }
        String norm = presetId.trim().toLowerCase(Locale.ROOT);
        return listCrawlPresets().stream().filter(p -> p.id().equals(norm)).findFirst();
    }

    public static List<ModelPreset> listModelPresets() {
        return listModelPresets(null);
    }

    /**
     * Load Krucible's declarative model slots from {@code <workspace>/config/model-presets.json}
     * (falling back to lightweight slot pointers when unprovisioned). Dimensions and footprints
     * are never hardcoded here; they are resolved dynamically from model metadata by upstream
     * {@code kompile local-models}.
     */
    @SuppressWarnings("unchecked")
    public static List<ModelPreset> listModelPresets(Path workspaceRoot) {
        if (workspaceRoot != null) {
            Path presetFile = workspaceRoot.toAbsolutePath().normalize()
                    .resolve("config").resolve("model-presets.json");
            if (Files.isRegularFile(presetFile)) {
                try {
                    Map<String, Object> doc = MAPPER.readValue(presetFile.toFile(), Map.class);
                    if (doc.get("slots") instanceof Map<?, ?> slotsMap) {
                        List<ModelPreset> loaded = new ArrayList<>();
                        for (Map.Entry<?, ?> entry : slotsMap.entrySet()) {
                            String slot = String.valueOf(entry.getKey());
                            if (!(entry.getValue() instanceof Map<?, ?> slotObj)) continue;
                            String def = slotObj.get("default") == null ? "" : String.valueOf(slotObj.get("default"));
                            String role = slotObj.get("role") == null ? slot : String.valueOf(slotObj.get("role"));
                            String runtime = slotObj.get("runtime") == null ? "local-runtime" : String.valueOf(slotObj.get("runtime"));
                            boolean byDefault = Boolean.TRUE.equals(slotObj.get("bootstrapByDefault"));
                            String notes = slotObj.get("notes") == null ? "" : String.valueOf(slotObj.get("notes"));
                            loaded.add(new ModelPreset(slot, role, def, runtime, byDefault, null, notes));
                        }
                        if (!loaded.isEmpty()) {
                            return List.copyOf(loaded);
                        }
                    }
                } catch (IOException ignored) {
                    // Fall back to default slot pointers below.
                }
            }
        }
        return List.of(
                new ModelPreset("embeddingEnglish", "embedding", "BAAI/bge-base-en-v1.5", "local-runtime", true, null,
                        "Default English dense encoder for Fact Sheets and hybrid RAG (optimizerFp16=false)."),
                new ModelPreset("embeddingMultilingual", "embedding", "BAAI/bge-m3", "local-runtime", false, null,
                        "Optional multilingual encoder for international supplier sheets and multi-language catalogs."),
                new ModelPreset("reranker", "reranker", "cross-encoder/ms-marco-MiniLM-L-6-v2", "local-runtime", true, null,
                        "Cross-encoder reranker over BM25 + dense candidates to surface exact SKU, PO, and invoice rows."),
                new ModelPreset("visionOcr", "vision-ocr", "active-multimodal-chat", "provider", false, null,
                        "Swappable Vision/OCR slot (active multimodal provider, ds4sd/SmolDocling-256M-preview, or microsoft/Florence-2-base)."),
                new ModelPreset("chatLlm", "llm", "active-provider-or-kompile-local", "provider", false, null,
                        "Runs ENTITIES_THEN_RELATIONS decomposed extraction with active provider or local GGUF/SameDiff model.")
        );
    }

    public static SpinProfileSnapshot loadProfile(Path workspaceRoot) throws IOException {
        Map<String, Boolean> overrides = readToggleOverrides(workspaceRoot);
        List<ComponentToggle> merged = new ArrayList<>();
        for (ComponentToggle base : defaultComponents()) {
            boolean enabled = overrides.getOrDefault(base.id(), base.enabled());
            merged.add(new ComponentToggle(base.id(), base.category(), base.displayName(), base.module(), enabled, base.reason()));
        }
        return new SpinProfileSnapshot(
                "krucible.spin-profile.v1",
                "krucible-messy-data",
                "spreadsheets-and-erp",
                "table-aware",
                "AUTO",
                "ENTITIES_THEN_RELATIONS",
                List.copyOf(merged),
                listCrawlPresets(),
                listModelPresets(workspaceRoot)
        );
    }

    /** Persist a swappable model slot override into shared {@code config/model-selections.json}. */
    @SuppressWarnings("unchecked")
    public static Map<String, String> selectModelSlot(Path workspaceRoot, String slot, String modelRef) throws IOException {
        if (slot == null || slot.isBlank() || modelRef == null || modelRef.isBlank()) {
            throw new IllegalArgumentException("slot and modelRef are required");
        }
        Path file = workspaceRoot.toAbsolutePath().normalize().resolve("config").resolve("model-selections.json");
        Map<String, String> selections = new LinkedHashMap<>();
        if (Files.isRegularFile(file)) {
            Map<String, Object> raw = MAPPER.readValue(file.toFile(), Map.class);
            Object nested = raw.get("selections");
            Map<?, ?> src = nested instanceof Map<?, ?> m ? m : raw;
            for (Map.Entry<?, ?> e : src.entrySet()) {
                if (e.getKey() != null && e.getValue() instanceof String s && !s.isBlank()) {
                    selections.put(String.valueOf(e.getKey()), s.trim());
                }
            }
        }
        selections.put(slot.trim(), modelRef.trim());
        Files.createDirectories(file.getParent());
        Map<String, Object> envelope = new LinkedHashMap<>();
        envelope.put("schemaVersion", "kompile.model-selections.v1");
        envelope.put("updatedAt", java.time.Instant.now().toString());
        envelope.put("selections", selections);
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.writeString(tmp, MAPPER.writeValueAsString(envelope) + "\n", StandardCharsets.UTF_8);
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        return Map.copyOf(selections);
    }

    public static ComponentToggle setComponentEnabled(Path workspaceRoot, String componentId, boolean enabled) throws IOException {
        if (componentId == null || componentId.isBlank()) {
            throw new IllegalArgumentException("componentId is required");
        }
        String trimmed = componentId.trim();
        ComponentToggle match = defaultComponents().stream()
                .filter(c -> c.id().equals(trimmed))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown Krucible component: " + trimmed));

        Map<String, Boolean> overrides = new LinkedHashMap<>(readToggleOverrides(workspaceRoot));
        overrides.put(match.id(), enabled);
        writeToggleOverrides(workspaceRoot, overrides);
        return new ComponentToggle(match.id(), match.category(), match.displayName(), match.module(), enabled, match.reason());
    }

    private static Path overridesPath(Path workspaceRoot) {
        return workspaceRoot.toAbsolutePath().normalize().resolve("config").resolve("krucible-component-overrides.json");
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Boolean> readToggleOverrides(Path workspaceRoot) throws IOException {
        Path file = overridesPath(workspaceRoot);
        if (!Files.isRegularFile(file)) {
            return Map.of();
        }
        Map<String, Object> raw = MAPPER.readValue(file.toFile(), Map.class);
        Map<String, Boolean> out = new LinkedHashMap<>();
        Object toggles = raw.get("components");
        if (toggles instanceof Map<?, ?> map) {
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (entry.getKey() != null && entry.getValue() instanceof Boolean b) {
                    out.put(entry.getKey().toString(), b);
                }
            }
        }
        return out;
    }

    private static void writeToggleOverrides(Path workspaceRoot, Map<String, Boolean> overrides) throws IOException {
        Path file = overridesPath(workspaceRoot);
        Files.createDirectories(file.getParent());
        Path tmp = file.getParent().resolve(".krucible-component-overrides.json.tmp");
        Map<String, Object> envelope = new LinkedHashMap<>();
        envelope.put("schemaVersion", "krucible.component-overrides.v1");
        envelope.put("components", overrides);
        Files.writeString(tmp, MAPPER.writeValueAsString(envelope) + "\n", StandardCharsets.UTF_8);
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }
}
