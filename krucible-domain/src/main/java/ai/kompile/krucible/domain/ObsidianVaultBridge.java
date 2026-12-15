package ai.kompile.krucible.domain;

import ai.kompile.krucible.domain.DecisionModels.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Bidirectional Obsidian Decision Vault bridge:
 * - Imports Markdown notes (with YAML frontmatter + wikilinks) into Krucible's managed Fact Sheet root.
 * - Exports verifiable decision briefs and proof-trace callouts cleanly into an Obsidian vault.
 */
public final class ObsidianVaultBridge {
    private static final Pattern WIKILINK = Pattern.compile("\\[\\[([^\\]|#]+)(?:#[^\\]|]+)?(?:\\|[^\\]]+)?\\]\\]");

    private ObsidianVaultBridge() {}

    public record ImportReport(
            String vaultPath,
            String targetDir,
            int notesImported,
            List<String> importedFiles,
            List<String> discoveredWikilinks
    ) {}

    public static ImportReport importVaultFolder(Path vaultDir, Path managedInputRoot, String factSheetFolder) throws IOException {
        if (!Files.isDirectory(vaultDir)) {
            throw new IllegalArgumentException("Obsidian vault directory does not exist: " + vaultDir);
        }
        String safeFolder = (factSheetFolder == null || factSheetFolder.isBlank())
                ? "obsidian"
                : factSheetFolder.trim().replaceAll("[^A-Za-z0-9._-]+", "-");
        Path destRoot = managedInputRoot.resolve("obsidian").resolve(safeFolder);
        Files.createDirectories(destRoot);

        List<String> imported = new ArrayList<>();
        List<String> links = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(vaultDir, 6)) {
            List<Path> mdFiles = walk
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".md"))
                    .filter(p -> !p.toString().contains("/.obsidian/") && !p.toString().contains("\\.obsidian\\"))
                    .sorted()
                    .toList();

            for (Path md : mdFiles) {
                Path rel = vaultDir.relativize(md);
                Path out = destRoot.resolve(rel);
                Files.createDirectories(out.getParent());
                String text = Files.readString(md, StandardCharsets.UTF_8);
                Matcher m = WIKILINK.matcher(text);
                while (m.find()) {
                    String target = m.group(1).trim();
                    if (!target.isEmpty() && !links.contains(target)) {
                        links.add(target);
                    }
                }
                Files.writeString(out, text, StandardCharsets.UTF_8);
                imported.add(out.toAbsolutePath().normalize().toString());
            }
        }
        return new ImportReport(
                vaultDir.toAbsolutePath().normalize().toString(),
                destRoot.toAbsolutePath().normalize().toString(),
                imported.size(),
                List.copyOf(imported),
                List.copyOf(links)
        );
    }

    public static Path exportDecisionBriefToVault(DecisionCase decisionCase, Path vaultDir, String subFolder) throws IOException {
        if (!Files.isDirectory(vaultDir)) {
            throw new IllegalArgumentException("Obsidian vault directory does not exist: " + vaultDir);
        }
        String safeSub = (subFolder == null || subFolder.isBlank()) ? "Krucible Decisions" : subFolder.trim();
        Path targetDir = vaultDir.resolve(safeSub);
        Files.createDirectories(targetDir);
        String filename = decisionCase.caseId().replaceAll("[^A-Za-z0-9._-]+", "-") + ".md";
        Path targetFile = targetDir.resolve(filename);
        Path tmp = targetDir.resolve("." + filename + ".tmp");
        Files.writeString(tmp, renderObsidianMarkdown(decisionCase), StandardCharsets.UTF_8);
        Files.move(tmp, targetFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        return targetFile.toAbsolutePath().normalize();
    }

    public static String renderObsidianMarkdown(DecisionCase dc) {
        StringBuilder sb = new StringBuilder();
        sb.append("---\n");
        sb.append("krucible_case_id: ").append(dc.caseId()).append('\n');
        sb.append("krucible_domain: \"").append(dc.domain().replace("\"", "\\\"")).append("\"\n");
        sb.append("krucible_fact_sheet: \"").append(dc.factSheetName().replace("\"", "\\\"")).append("\"\n");
        sb.append("krucible_status: ").append(dc.status()).append('\n');
        sb.append("updated_at: ").append(dc.updatedAt() != null ? dc.updatedAt() : Instant.now()).append('\n');
        sb.append("tags: [krucible, decision-brief, kgraph]\n");
        sb.append("---\n\n");
        sb.append("# ").append(dc.title()).append("\n\n");
        sb.append("- **Case ID:** `").append(dc.caseId()).append("`\n");
        sb.append("- **Fact Sheet:** `").append(dc.factSheetName()).append("`\n");
        sb.append("- **Status:** `").append(dc.status()).append("`\n\n");

        sb.append("## Claim Verdicts & Proof Traces\n\n");
        for (ClaimVerdict v : dc.verdicts()) {
            String callout = switch (v.status()) {
                case SUPPORTED -> "check";
                case REFUTED -> "failure";
                case UNKNOWN -> "question";
            };
            sb.append("> [!").append(callout).append("] ").append(v.status()).append(" — ").append(v.claim()).append('\n');
            sb.append("> **Confidence:** ").append(String.format("%.0f%%", v.confidence() * 100.0)).append("  \n");
            sb.append("> ").append(v.summary()).append("\n\n");
            if (!v.trace().isEmpty()) {
                sb.append("### Derivation Trace\n");
                for (ReasoningStep step : v.trace()) {
                    sb.append(step.step()).append(". `").append(step.rule()).append("` → ").append(step.conclusion());
                    if (!step.citations().isEmpty()) {
                        sb.append(" _(").append(String.join(", ", step.citations())).append(")_");
                    }
                    sb.append('\n');
                }
                sb.append('\n');
            }
            if (!v.missingDataGaps().isEmpty()) {
                sb.append("**Missing-Data Gaps:**\n");
                for (String gap : v.missingDataGaps()) {
                    sb.append("- ").append(gap).append('\n');
                }
                sb.append('\n');
            }
        }

        if (!dc.conflicts().isEmpty()) {
            sb.append("## Source Conflicts\n\n");
            sb.append("| Conflict | Entity | Attribute | Status | Values |\n");
            sb.append("| --- | --- | --- | --- | --- |\n");
            for (ConflictRecord c : dc.conflicts()) {
                String vals = c.sourceValues().entrySet().stream()
                        .map(e -> "`" + e.getKey() + "`=" + e.getValue())
                        .reduce((a, b) -> a + "; " + b)
                        .orElse("");
                sb.append("| `").append(c.conflictId()).append("` | [[").append(c.entityId()).append("]] | `")
                        .append(c.attribute()).append("` | `").append(c.status()).append("` | ").append(vals).append(" |\n");
            }
            sb.append('\n');
        }

        if (!dc.entities().isEmpty()) {
            sb.append("## Reconciled Entities & Fuzzy Types\n\n");
            for (FuzzyTypeMembership e : dc.entities()) {
                sb.append("- **[[").append(e.entityId()).append("]]** (`").append(e.crispType()).append("`)");
                if (!e.fuzzyTypes().isEmpty()) {
                    String fuzzy = e.fuzzyTypes().entrySet().stream()
                            .map(ft -> ft.getKey() + ": " + String.format("%.2f", ft.getValue()))
                            .reduce((a, b) -> a + ", " + b)
                            .orElse("");
                    sb.append(" — Fuzzy: ").append(fuzzy);
                }
                sb.append('\n');
            }
        }
        return sb.toString();
    }

    public static Map<String, Object> syncStatus(Path managedInputRoot) throws IOException {
        Path obsidianDir = managedInputRoot.resolve("obsidian");
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("managedObsidianRoot", obsidianDir.toAbsolutePath().normalize().toString());
        if (!Files.isDirectory(obsidianDir)) {
            status.put("importedCount", 0);
            status.put("files", List.of());
            return status;
        }
        try (Stream<Path> walk = Files.walk(obsidianDir, 6)) {
            List<String> files = walk.filter(Files::isRegularFile).map(p -> obsidianDir.relativize(p).toString()).sorted().toList();
            status.put("importedCount", files.size());
            status.put("files", files);
        }
        return status;
    }
}
