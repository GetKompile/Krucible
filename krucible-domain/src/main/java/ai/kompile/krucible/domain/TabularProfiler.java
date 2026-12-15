package ai.kompile.krucible.domain;

import ai.kompile.krucible.domain.DecisionModels.ColumnProfile;
import ai.kompile.krucible.domain.DecisionModels.TabularProfile;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Deterministic profiler for messy CSV, TSV, JSON, and JSONL operational tables.
 */
public final class TabularProfiler {
    private static final Pattern INT_PATTERN = Pattern.compile("^[+-]?[0-9]+$");
    private static final Pattern DECIMAL_PATTERN = Pattern.compile("^[+-]?([0-9]+\\.[0-9]+|[0-9]{1,3}(,[0-9]{3})+(\\.[0-9]+)?)$");
    private static final Pattern CURRENCY_PATTERN = Pattern.compile("^[$€£¥]\\s*[0-9,]+(\\.[0-9]+)?$");
    private static final Pattern DATE_PATTERN = Pattern.compile("^[0-9]{4}-[0-9]{2}-[0-9]{2}(T.*)?$");
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private TabularProfiler() {}

    public static TabularProfile profileFile(Path path) throws IOException {
        String content = Files.readString(path, StandardCharsets.UTF_8);
        String name = path.getFileName().toString();
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".tsv")) {
            return profileDelimited(name, content, '\t', "tsv");
        }
        if (lower.endsWith(".json") || lower.endsWith(".jsonl") || lower.endsWith(".ndjson")) {
            return profileJson(name, content);
        }
        return profileDelimited(name, content, ',', "csv");
    }

    public static TabularProfile profileText(String sourceName, String content, String formatHint) throws IOException {
        String hint = formatHint == null ? "" : formatHint.trim().toLowerCase(Locale.ROOT);
        if ("tsv".equals(hint)) {
            return profileDelimited(sourceName, content, '\t', "tsv");
        }
        if ("json".equals(hint) || "jsonl".equals(hint)) {
            return profileJson(sourceName, content);
        }
        String trimmed = content == null ? "" : content.trim();
        if (trimmed.startsWith("[") || trimmed.startsWith("{")) {
            return profileJson(sourceName, content);
        }
        char delimiter = detectDelimiter(trimmed);
        return profileDelimited(sourceName, content, delimiter, delimiter == '\t' ? "tsv" : "csv");
    }

    private static char detectDelimiter(String content) {
        int newline = content.indexOf('\n');
        String firstLine = newline >= 0 ? content.substring(0, newline) : content;
        long tabs = firstLine.chars().filter(c -> c == '\t').count();
        long commas = firstLine.chars().filter(c -> c == ',').count();
        return tabs > commas ? '\t' : ',';
    }

    private static TabularProfile profileJson(String sourceName, String content) throws IOException {
        List<Map<String, String>> rows = new ArrayList<>();
        Set<String> headers = new LinkedHashSet<>();
        String trimmed = content == null ? "" : content.trim();
        if (!trimmed.isEmpty()) {
            if (trimmed.startsWith("[")) {
                JsonNode array = MAPPER.readTree(trimmed);
                for (JsonNode item : array) {
                    if (item.isObject()) {
                        rows.add(flattenObject(item, headers));
                    }
                }
            } else {
                for (String line : trimmed.split("\\r?\\n")) {
                    String l = line.trim();
                    if (l.isEmpty()) continue;
                    JsonNode item = MAPPER.readTree(l);
                    if (item.isObject()) {
                        rows.add(flattenObject(item, headers));
                    }
                }
            }
        }
        return buildProfile(sourceName, trimmed.startsWith("[") ? "json" : "jsonl", new ArrayList<>(headers), rows);
    }

    private static Map<String, String> flattenObject(JsonNode node, Set<String> headers) {
        Map<String, String> row = new LinkedHashMap<>();
        node.fields().forEachRemaining(entry -> {
            headers.add(entry.getKey());
            JsonNode val = entry.getValue();
            row.put(entry.getKey(), val == null || val.isNull() ? "" : (val.isValueNode() ? val.asText() : val.toString()));
        });
        return row;
    }

    private static TabularProfile profileDelimited(String sourceName, String content, char delimiter, String format) {
        List<List<String>> parsed = parseDelimitedRows(content == null ? "" : content, delimiter);
        if (parsed.isEmpty()) {
            return new TabularProfile(sourceName, format, 0, 0, List.of(), List.of(), List.of("Source is empty"));
        }
        List<String> headers = new ArrayList<>();
        for (int i = 0; i < parsed.get(0).size(); i++) {
            String h = parsed.get(0).get(i).trim();
            headers.add(h.isEmpty() ? "column_" + (i + 1) : h);
        }
        List<Map<String, String>> rows = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        for (int r = 1; r < parsed.size(); r++) {
            List<String> values = parsed.get(r);
            if (values.stream().allMatch(v -> v == null || v.isBlank())) {
                continue;
            }
            if (values.size() != headers.size()) {
                warnings.add("Row " + (r + 1) + " has " + values.size() + " columns (expected " + headers.size() + ")");
            }
            Map<String, String> row = new LinkedHashMap<>();
            for (int c = 0; c < headers.size(); c++) {
                row.put(headers.get(c), c < values.size() ? values.get(c) : "");
            }
            rows.add(row);
        }
        TabularProfile base = buildProfile(sourceName, format, headers, rows);
        if (warnings.isEmpty()) {
            return base;
        }
        List<String> mergedWarnings = new ArrayList<>(warnings);
        mergedWarnings.addAll(base.warnings());
        return new TabularProfile(
                base.sourceName(), base.format(), base.rowCount(), base.columnCount(),
                base.columns(), base.duplicateKeyCandidates(), Collections.unmodifiableList(mergedWarnings));
    }

    private static TabularProfile buildProfile(
            String sourceName, String format, List<String> headers, List<Map<String, String>> rows) {
        List<ColumnProfile> columns = new ArrayList<>();
        List<String> duplicateKeyCandidates = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        for (String header : headers) {
            int nonEmpty = 0;
            int nulls = 0;
            int ints = 0;
            int decimals = 0;
            int booleans = 0;
            int dates = 0;
            int currencies = 0;
            int whitespaceIssues = 0;
            Set<String> distinct = new LinkedHashSet<>();
            Map<String, Integer> normalizedCounts = new LinkedHashMap<>();

            for (Map<String, String> row : rows) {
                String raw = row.getOrDefault(header, "");
                if (raw == null || raw.isBlank() || "null".equalsIgnoreCase(raw.trim()) || "N/A".equalsIgnoreCase(raw.trim())) {
                    nulls++;
                    continue;
                }
                nonEmpty++;
                if (!raw.equals(raw.trim())) {
                    whitespaceIssues++;
                }
                String v = raw.trim();
                distinct.add(v);
                String norm = v.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "");
                normalizedCounts.merge(norm, 1, Integer::sum);

                if (INT_PATTERN.matcher(v).matches()) ints++;
                else if (DECIMAL_PATTERN.matcher(v).matches()) decimals++;
                else if (CURRENCY_PATTERN.matcher(v).matches()) currencies++;
                else if ("true".equalsIgnoreCase(v) || "false".equalsIgnoreCase(v)) booleans++;
                else if (DATE_PATTERN.matcher(v).matches()) dates++;
            }

            String inferredType = inferType(nonEmpty, ints, decimals, currencies, booleans, dates);
            List<String> anomalies = new ArrayList<>();
            if (whitespaceIssues > 0) {
                anomalies.add("Leading/trailing whitespace in " + whitespaceIssues + " row(s)");
            }
            if (currencies > 0 && (ints + decimals) > 0) {
                anomalies.add("Mixed currency-formatted and plain numeric values");
            }
            if (nulls > 0 && nonEmpty > 0) {
                anomalies.add(nulls + " missing/null value(s)");
            }

            String lowerHeader = header.toLowerCase(Locale.ROOT);
            boolean idLike = lowerHeader.contains("id") || lowerHeader.contains("sku")
                    || lowerHeader.contains("code") || lowerHeader.contains("invoice") || lowerHeader.contains("po");
            if (idLike && nonEmpty > distinct.size()) {
                duplicateKeyCandidates.add(header + " (" + (nonEmpty - distinct.size()) + " duplicate value(s))");
                anomalies.add("Duplicate identifier values detected");
            } else if (idLike && distinct.size() > normalizedCounts.size()) {
                duplicateKeyCandidates.add(header + " (case/punctuation alias variants detected)");
                anomalies.add("Case/punctuation formatting variants on identifier column");
            }

            List<String> samples = distinct.stream().limit(5).toList();
            columns.add(new ColumnProfile(header, inferredType, nonEmpty, nulls, distinct.size(), samples, anomalies));
        }

        if (rows.isEmpty()) {
            warnings.add("Header row parsed with 0 data rows");
        }
        return new TabularProfile(sourceName, format, rows.size(), headers.size(), columns, duplicateKeyCandidates, warnings);
    }

    private static String inferType(int nonEmpty, int ints, int decimals, int currencies, int booleans, int dates) {
        if (nonEmpty == 0) return "empty";
        if (ints == nonEmpty) return "integer";
        if (ints + decimals == nonEmpty) return "decimal";
        if (currencies == nonEmpty || (currencies > 0 && ints + decimals + currencies == nonEmpty)) return "currency";
        if (booleans == nonEmpty) return "boolean";
        if (dates == nonEmpty) return "date";
        return "string";
    }

    public static List<List<String>> parseDelimitedRows(String content, char delimiter) {
        List<List<String>> rows = new ArrayList<>();
        List<String> currentRow = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        int len = content.length();

        for (int i = 0; i < len; i++) {
            char c = content.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < len && content.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    field.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == delimiter) {
                    currentRow.add(field.toString());
                    field.setLength(0);
                } else if (c == '\r') {
                    if (i + 1 < len && content.charAt(i + 1) == '\n') {
                        i++;
                    }
                    currentRow.add(field.toString());
                    field.setLength(0);
                    rows.add(currentRow);
                    currentRow = new ArrayList<>();
                } else if (c == '\n') {
                    currentRow.add(field.toString());
                    field.setLength(0);
                    rows.add(currentRow);
                    currentRow = new ArrayList<>();
                } else {
                    field.append(c);
                }
            }
        }
        if (field.length() > 0 || !currentRow.isEmpty()) {
            currentRow.add(field.toString());
            rows.add(currentRow);
        }
        return rows;
    }
}
