package ai.kompile.krucible.domain;

import ai.kompile.krucible.domain.DecisionModels.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Thread-safe, atomic local workspace store for Krucible decision cases,
 * conflicts, counterfactual scenarios, and managed Fact Sheet inputs.
 */
public final class KrucibleWorkspaceService {
    private static final int SCHEMA_VERSION = 1;

    private final Path workspaceRoot;
    private final Path stateFile;
    private final Path managedInputRoot;
    private final ObjectMapper mapper;
    private final Object lock = new Object();

    public KrucibleWorkspaceService(Path workspaceRoot) {
        this.workspaceRoot = workspaceRoot.toAbsolutePath().normalize();
        this.stateFile = this.workspaceRoot.resolve("data").resolve("krucible").resolve("state.json");
        this.managedInputRoot = this.workspaceRoot.resolve("data").resolve("input_documents").resolve("krucible");
        this.mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(SerializationFeature.INDENT_OUTPUT);
    }

    public Path workspaceRoot() {
        return workspaceRoot;
    }

    public Path managedInputRoot() {
        return managedInputRoot;
    }

    public String knowledgeBaseId() {
        Path folderName = workspaceRoot.getFileName();
        String base = folderName == null ? "kompile-harness" : folderName.toString();
        return base + "-knowledge";
    }

    public Path graphPath() {
        return workspaceRoot.resolve("data").resolve("crawls").resolve(knowledgeBaseId()).resolve("graph.kgraph");
    }

    public Map<String, Object> knowledgeWorkspaceInfo() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("workspaceRoot", workspaceRoot.toString());
        info.put("knowledgeBaseId", knowledgeBaseId());
        info.put("managedInputRoot", managedInputRoot.toString());
        info.put("graphPath", graphPath().toString());
        info.put("graphExists", Files.isRegularFile(graphPath()));
        info.put("stateFile", stateFile.toString());
        info.put("contextualIntelligenceUrl", System.getenv().getOrDefault("KRUCIBLE_CI_URL", "http://localhost:8083"));
        return info;
    }

    public WorkspaceState loadState() throws IOException {
        synchronized (lock) {
            if (!Files.isRegularFile(stateFile)) {
                return new WorkspaceState(SCHEMA_VERSION, null, List.of(), Instant.now());
            }
            return mapper.readValue(stateFile.toFile(), WorkspaceState.class);
        }
    }

    private void saveState(WorkspaceState state) throws IOException {
        Files.createDirectories(stateFile.getParent());
        Path tmp = stateFile.getParent().resolve(".state.json.tmp");
        String json = mapper.writeValueAsString(state);
        Files.writeString(tmp, json, StandardCharsets.UTF_8);
        Files.move(tmp, stateFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    public DecisionCase loadDecisionPack(String packId) throws IOException {
        synchronized (lock) {
            DecisionCase materialized = DecisionPacks.materializePack(packId, managedInputRoot)
                    .orElseThrow(() -> new IllegalArgumentException("Unknown decision pack: " + packId));
            WorkspaceState current = loadState();
            List<DecisionCase> updated = new ArrayList<>();
            for (DecisionCase existing : current.cases()) {
                if (!existing.caseId().equals(materialized.caseId())) {
                    updated.add(existing);
                }
            }
            updated.add(materialized);
            saveState(new WorkspaceState(SCHEMA_VERSION, materialized.caseId(), List.copyOf(updated), Instant.now()));
            return materialized;
        }
    }

    public DecisionCase createDecisionCase(String title, String domain, String factSheetName, List<String> sourceFiles) throws IOException {
        synchronized (lock) {
            if (title == null || title.isBlank()) {
                throw new IllegalArgumentException("title is required");
            }
            String slug = title.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
            String id = "case-" + (slug.isEmpty() ? UUID.randomUUID().toString().substring(0, 8) : slug);
            Instant now = Instant.now();
            DecisionCase created = new DecisionCase(
                    id,
                    title.trim(),
                    (domain == null || domain.isBlank()) ? "Operations" : domain.trim(),
                    (factSheetName == null || factSheetName.isBlank()) ? title.trim() : factSheetName.trim(),
                    "OPEN",
                    sourceFiles == null ? List.of() : List.copyOf(sourceFiles),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    now,
                    now
            );
            WorkspaceState current = loadState();
            List<DecisionCase> next = new ArrayList<>(current.cases());
            next.removeIf(c -> c.caseId().equals(id));
            next.add(created);
            saveState(new WorkspaceState(SCHEMA_VERSION, id, List.copyOf(next), now));
            return created;
        }
    }

    public Optional<DecisionCase> getCase(String caseId) throws IOException {
        WorkspaceState state = loadState();
        String target = (caseId == null || caseId.isBlank()) ? state.activeCaseId() : caseId.trim();
        if (target == null) return Optional.empty();
        return state.cases().stream().filter(c -> c.caseId().equals(target)).findFirst();
    }

    public List<DecisionCase> listCases() throws IOException {
        return loadState().cases();
    }

    public DecisionCase recordClaimVerdict(
            String caseId,
            String claim,
            VerdictStatus status,
            double confidence,
            String summary,
            List<EvidenceCitation> evidence,
            List<ReasoningStep> trace,
            List<String> missingDataGaps) throws IOException {
        synchronized (lock) {
            WorkspaceState state = loadState();
            DecisionCase existing = resolveCaseOrThrow(state, caseId);
            Instant now = Instant.now();
            String claimId = "CLAIM-" + (existing.verdicts().size() + 1);
            ClaimVerdict verdict = new ClaimVerdict(
                    claimId,
                    claim,
                    status,
                    Math.max(0.0, Math.min(1.0, confidence)),
                    summary == null ? "" : summary,
                    evidence == null ? List.of() : List.copyOf(evidence),
                    trace == null ? List.of() : List.copyOf(trace),
                    missingDataGaps == null ? List.of() : List.copyOf(missingDataGaps),
                    now
            );
            List<ClaimVerdict> verdicts = new ArrayList<>(existing.verdicts());
            verdicts.add(verdict);
            DecisionCase updated = new DecisionCase(
                    existing.caseId(), existing.title(), existing.domain(), existing.factSheetName(),
                    existing.status(), existing.sourceFiles(), List.copyOf(verdicts),
                    existing.conflicts(), existing.entities(), existing.counterfactuals(),
                    existing.createdAt(), now);
            persistUpdatedCase(state, updated);
            return updated;
        }
    }

    public DecisionCase addConflicts(String caseId, List<ConflictRecord> newConflicts) throws IOException {
        synchronized (lock) {
            WorkspaceState state = loadState();
            DecisionCase existing = resolveCaseOrThrow(state, caseId);
            List<ConflictRecord> merged = new ArrayList<>(existing.conflicts());
            for (ConflictRecord c : newConflicts) {
                merged.removeIf(old -> old.conflictId().equals(c.conflictId()));
                merged.add(c);
            }
            Instant now = Instant.now();
            DecisionCase updated = new DecisionCase(
                    existing.caseId(), existing.title(), existing.domain(), existing.factSheetName(),
                    existing.status(), existing.sourceFiles(), existing.verdicts(),
                    List.copyOf(merged), existing.entities(), existing.counterfactuals(),
                    existing.createdAt(), now);
            persistUpdatedCase(state, updated);
            return updated;
        }
    }

    public ConflictRecord resolveConflict(String caseId, String conflictId, String chosenValue, String note) throws IOException {
        synchronized (lock) {
            WorkspaceState state = loadState();
            DecisionCase targetCase = null;
            if (caseId != null && !caseId.isBlank()) {
                targetCase = resolveCaseOrThrow(state, caseId);
            } else {
                for (DecisionCase dc : state.cases()) {
                    if (dc.conflicts().stream().anyMatch(c -> c.conflictId().equals(conflictId))) {
                        targetCase = dc;
                        break;
                    }
                }
            }
            if (targetCase == null) {
                throw new IllegalArgumentException("Conflict not found: " + conflictId);
            }
            Instant now = Instant.now();
            ConflictRecord resolved = null;
            List<ConflictRecord> updatedConflicts = new ArrayList<>();
            for (ConflictRecord c : targetCase.conflicts()) {
                if (c.conflictId().equals(conflictId)) {
                    resolved = new ConflictRecord(
                            c.conflictId(), c.entityId(), c.attribute(), c.sourceValues(),
                            ConflictStatus.RESOLVED, chosenValue, note == null ? "" : note,
                            c.detectedAt(), now);
                    updatedConflicts.add(resolved);
                } else {
                    updatedConflicts.add(c);
                }
            }
            if (resolved == null) {
                throw new IllegalArgumentException("Conflict not found in case " + targetCase.caseId() + ": " + conflictId);
            }
            boolean allResolved = updatedConflicts.stream().allMatch(c -> c.status() == ConflictStatus.RESOLVED);
            DecisionCase updatedCase = new DecisionCase(
                    targetCase.caseId(), targetCase.title(), targetCase.domain(), targetCase.factSheetName(),
                    allResolved ? "RECONCILED" : targetCase.status(),
                    targetCase.sourceFiles(), targetCase.verdicts(),
                    List.copyOf(updatedConflicts), targetCase.entities(), targetCase.counterfactuals(),
                    targetCase.createdAt(), now);
            persistUpdatedCase(state, updatedCase);
            return resolved;
        }
    }

    public CounterfactualResult simulateCounterfactual(String caseId, String assumption, String targetEntity) throws IOException {
        synchronized (lock) {
            WorkspaceState state = loadState();
            DecisionCase existing = resolveCaseOrThrow(state, caseId);
            Instant now = Instant.now();
            VerdictStatus baseline = existing.verdicts().isEmpty()
                    ? VerdictStatus.UNKNOWN
                    : existing.verdicts().get(0).status();

            String lower = assumption == null ? "" : assumption.toLowerCase(Locale.ROOT);
            boolean mitigates = lower.contains("move") || lower.contains("coldchainready") || lower.contains("wh-mw-04")
                    || lower.contains("credit memo") || lower.contains("countersign") || lower.contains("approve")
                    || lower.contains("waiver") || lower.contains("resolve");
            VerdictStatus nextStatus;
            String explanation;
            if (mitigates && baseline == VerdictStatus.SUPPORTED) {
                nextStatus = VerdictStatus.REFUTED;
                explanation = "Applying counterfactual assumption '" + assumption + "' removes the blocking constraint and flips the risk verdict from SUPPORTED to REFUTED.";
            } else if (mitigates && (baseline == VerdictStatus.REFUTED || baseline == VerdictStatus.UNKNOWN)) {
                nextStatus = VerdictStatus.SUPPORTED;
                explanation = "Applying counterfactual assumption '" + assumption + "' satisfies the missing approval/tolerance gate and changes the verdict from " + baseline + " to SUPPORTED.";
            } else {
                nextStatus = baseline;
                explanation = "Under counterfactual assumption '" + assumption + "', existing blocking evidence still dominates; verdict remains " + baseline + ".";
            }
            List<String> impacted = new ArrayList<>();
            if (targetEntity != null && !targetEntity.isBlank()) {
                impacted.add(targetEntity.trim());
            } else {
                existing.entities().stream().map(FuzzyTypeMembership::entityId).limit(3).forEach(impacted::add);
            }
            CounterfactualResult result = new CounterfactualResult(
                    "CF-" + (existing.counterfactuals().size() + 1),
                    existing.caseId(),
                    assumption,
                    baseline,
                    nextStatus,
                    baseline != nextStatus,
                    explanation,
                    List.copyOf(impacted),
                    now
            );
            List<CounterfactualResult> cfs = new ArrayList<>(existing.counterfactuals());
            cfs.add(result);
            DecisionCase updated = new DecisionCase(
                    existing.caseId(), existing.title(), existing.domain(), existing.factSheetName(),
                    existing.status(), existing.sourceFiles(), existing.verdicts(),
                    existing.conflicts(), existing.entities(), List.copyOf(cfs),
                    existing.createdAt(), now);
            persistUpdatedCase(state, updated);
            return result;
        }
    }

    public Map<String, Object> buildDashboard() throws IOException {
        WorkspaceState state = loadState();
        long openConflicts = state.cases().stream()
                .flatMap(c -> c.conflicts().stream())
                .filter(c -> c.status() == ConflictStatus.OPEN)
                .count();
        long totalVerdicts = state.cases().stream().mapToLong(c -> c.verdicts().size()).sum();
        Optional<DecisionCase> active = getCase(state.activeCaseId());

        Map<String, Object> dashboard = new LinkedHashMap<>();
        dashboard.put("schema", "krucible.decision-dashboard.v1");
        dashboard.put("activeCaseId", state.activeCaseId());
        dashboard.put("caseCount", state.cases().size());
        dashboard.put("openConflictCount", openConflicts);
        dashboard.put("verdictCount", totalVerdicts);
        dashboard.put("availablePackCount", DecisionPacks.listSummaries().size());
        dashboard.put("knowledgeWorkspace", knowledgeWorkspaceInfo());
        active.ifPresent(dc -> dashboard.put("activeCase", dc));
        return dashboard;
    }

    private DecisionCase resolveCaseOrThrow(WorkspaceState state, String caseId) {
        String id = (caseId == null || caseId.isBlank()) ? state.activeCaseId() : caseId.trim();
        if (id == null) {
            throw new IllegalArgumentException("No active decision case. Load a decision pack or call create_decision_case first.");
        }
        return state.cases().stream()
                .filter(c -> c.caseId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Decision case not found: " + id));
    }

    private void persistUpdatedCase(WorkspaceState state, DecisionCase updated) throws IOException {
        List<DecisionCase> list = new ArrayList<>();
        for (DecisionCase c : state.cases()) {
            list.add(c.caseId().equals(updated.caseId()) ? updated : c);
        }
        saveState(new WorkspaceState(SCHEMA_VERSION, updated.caseId(), List.copyOf(list), Instant.now()));
    }
}
