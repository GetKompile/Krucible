package ai.kompile.krucible.domain;

import ai.kompile.krucible.domain.DecisionModels.ConflictRecord;
import ai.kompile.krucible.domain.DecisionModels.ConflictStatus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Deterministic entity alias normalization, fuzzy clustering, and cross-source conflict detection.
 */
public final class EntityReconciler {
    private static final Set<String> LEGAL_SUFFIXES = Set.of(
            "inc", "llc", "ltd", "corp", "co", "company", "gmbh", "plc", "sa", "bv");

    private EntityReconciler() {}

    public record AliasCluster(
            String canonicalName,
            String normalizedKey,
            List<String> aliases,
            double similarityScore
    ) {}

    public record SourceAssertion(
            String source,
            String entityId,
            String attribute,
            String value
    ) {}

    public static String normalizeIdentifier(String raw) {
        if (raw == null) return "";
        String cleaned = raw.trim().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
        if (cleaned.isEmpty()) return "";
        List<String> tokens = Arrays.stream(cleaned.split(" "))
                .filter(t -> !t.isBlank() && !LEGAL_SUFFIXES.contains(t))
                .toList();
        return String.join(" ", tokens.isEmpty() ? List.of(cleaned) : tokens);
    }

    public static double similarity(String a, String b) {
        String na = normalizeIdentifier(a);
        String nb = normalizeIdentifier(b);
        if (na.isEmpty() || nb.isEmpty()) return 0.0;
        if (na.equals(nb)) return 1.0;

        String compactA = na.replace(" ", "");
        String compactB = nb.replace(" ", "");
        if (compactA.equals(compactB)) return 0.98;

        Set<String> tokensA = new LinkedHashSet<>(Arrays.asList(na.split(" ")));
        Set<String> tokensB = new LinkedHashSet<>(Arrays.asList(nb.split(" ")));
        long intersection = tokensA.stream().filter(tokensB::contains).count();
        long union = tokensA.size() + tokensB.size() - intersection;
        double jaccard = union == 0 ? 0.0 : (double) intersection / union;

        double levenshteinSim = 1.0 - ((double) levenshtein(compactA, compactB) / Math.max(compactA.length(), compactB.length()));
        return Math.max(jaccard, levenshteinSim * 0.92);
    }

    public static List<AliasCluster> clusterAliases(List<String> rawNames, double threshold) {
        double effectiveThreshold = threshold <= 0.0 || threshold > 1.0 ? 0.72 : threshold;
        List<List<String>> groups = new ArrayList<>();
        for (String name : rawNames) {
            if (name == null || name.isBlank()) continue;
            String trimmed = name.trim();
            boolean placed = false;
            for (List<String> group : groups) {
                double score = similarity(group.get(0), trimmed);
                if (score >= effectiveThreshold) {
                    if (!group.contains(trimmed)) {
                        group.add(trimmed);
                    }
                    placed = true;
                    break;
                }
            }
            if (!placed) {
                List<String> next = new ArrayList<>();
                next.add(trimmed);
                groups.add(next);
            }
        }
        List<AliasCluster> clusters = new ArrayList<>();
        for (List<String> group : groups) {
            String canonical = group.stream()
                    .sorted((x, y) -> Integer.compare(y.length(), x.length()))
                    .findFirst()
                    .orElse(group.get(0));
            double minScore = 1.0;
            for (String member : group) {
                minScore = Math.min(minScore, similarity(canonical, member));
            }
            clusters.add(new AliasCluster(
                    canonical,
                    normalizeIdentifier(canonical),
                    List.copyOf(group),
                    Math.round(minScore * 1000.0) / 1000.0));
        }
        return clusters;
    }

    public static List<ConflictRecord> detectConflicts(List<SourceAssertion> assertions) {
        Map<String, Map<String, String>> grouped = new LinkedHashMap<>();
        Map<String, String[]> keys = new LinkedHashMap<>();
        for (SourceAssertion a : assertions) {
            if (a == null || a.entityId() == null || a.attribute() == null || a.value() == null) continue;
            String entity = a.entityId().trim();
            String attr = a.attribute().trim();
            String key = entity.toLowerCase(Locale.ROOT) + "::" + attr.toLowerCase(Locale.ROOT);
            keys.putIfAbsent(key, new String[]{entity, attr});
            grouped.computeIfAbsent(key, k -> new LinkedHashMap<>()).put(a.source().trim(), a.value().trim());
        }

        List<ConflictRecord> conflicts = new ArrayList<>();
        Instant now = Instant.now();
        int idx = 1;
        for (Map.Entry<String, Map<String, String>> entry : grouped.entrySet()) {
            Set<String> distinctNormalized = entry.getValue().values().stream()
                    .map(EntityReconciler::normalizeIdentifier)
                    .collect(Collectors.toCollection(LinkedHashSet::new));
            if (distinctNormalized.size() > 1) {
                String[] pair = keys.get(entry.getKey());
                String conflictId = "CONF-" + String.format("%03d", idx++) + "-" + pair[0].replaceAll("[^A-Za-z0-9]+", "");
                conflicts.add(new ConflictRecord(
                        conflictId,
                        pair[0],
                        pair[1],
                        Map.copyOf(entry.getValue()),
                        ConflictStatus.OPEN,
                        null,
                        null,
                        now,
                        null));
            }
        }
        return conflicts;
    }

    private static int levenshtein(String a, String b) {
        int[] prev = new int[b.length() + 1];
        int[] curr = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) prev[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            curr[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                curr[j] = Math.min(Math.min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }
        return prev[b.length()];
    }
}
