package ai.kompile.krucible.domain;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Immutable domain contracts for Krucible's local-first decision support harness.
 */
public final class DecisionModels {
    private DecisionModels() {}

    public enum VerdictStatus {
        SUPPORTED,
        REFUTED,
        UNKNOWN
    }

    public enum ConflictStatus {
        OPEN,
        RESOLVED,
        DEFERRED
    }

    public record EvidenceCitation(
            String source,
            String location,
            String excerpt,
            boolean contradicts
    ) {}

    public record ReasoningStep(
            int step,
            String rule,
            String conclusion,
            List<String> citations
    ) {}

    public record ClaimVerdict(
            String claimId,
            String claim,
            VerdictStatus status,
            double confidence,
            String summary,
            List<EvidenceCitation> evidence,
            List<ReasoningStep> trace,
            List<String> missingDataGaps,
            Instant evaluatedAt
    ) {}

    public record FuzzyTypeMembership(
            String entityId,
            String entityName,
            String crispType,
            Map<String, Double> fuzzyTypes,
            List<String> aliases,
            List<String> sources
    ) {}

    public record ConflictRecord(
            String conflictId,
            String entityId,
            String attribute,
            Map<String, String> sourceValues,
            ConflictStatus status,
            String chosenValue,
            String resolutionNote,
            Instant detectedAt,
            Instant resolvedAt
    ) {}

    public record CounterfactualResult(
            String scenarioId,
            String caseId,
            String assumption,
            VerdictStatus baselineStatus,
            VerdictStatus counterfactualStatus,
            boolean verdictChanged,
            String explanation,
            List<String> impactedEntities,
            Instant evaluatedAt
    ) {}

    public record DecisionCase(
            String caseId,
            String title,
            String domain,
            String factSheetName,
            String status,
            List<String> sourceFiles,
            List<ClaimVerdict> verdicts,
            List<ConflictRecord> conflicts,
            List<FuzzyTypeMembership> entities,
            List<CounterfactualResult> counterfactuals,
            Instant createdAt,
            Instant updatedAt
    ) {}

    public record DecisionPackSummary(
            String id,
            String title,
            String domain,
            String description,
            List<String> sampleSources,
            List<String> sampleQuestions
    ) {}

    public record ColumnProfile(
            String name,
            String inferredType,
            int nonEmptyCount,
            int nullCount,
            int distinctCount,
            List<String> sampleValues,
            List<String> anomalies
    ) {}

    public record TabularProfile(
            String sourceName,
            String format,
            int rowCount,
            int columnCount,
            List<ColumnProfile> columns,
            List<String> duplicateKeyCandidates,
            List<String> warnings
    ) {}

    public record WorkspaceState(
            int schemaVersion,
            String activeCaseId,
            List<DecisionCase> cases,
            Instant updatedAt
    ) {}
}
