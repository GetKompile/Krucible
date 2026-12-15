package ai.kompile.krucible.mcp;

import ai.kompile.krucible.domain.DecisionModels.ConflictRecord;
import ai.kompile.krucible.domain.DecisionModels.DecisionCase;
import ai.kompile.krucible.domain.DecisionPacks;
import ai.kompile.krucible.domain.ErpIntegrationCatalog;
import ai.kompile.krucible.domain.ErpIntegrationCatalog.ErpCrawlPlanRequest;
import ai.kompile.krucible.domain.KrucibleWorkspaceService;
import ai.kompile.krucible.domain.SpinProfileCatalog;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executors;

/**
 * Localhost-only HTTP domain API serving declarative routes declared in product-chat-policy.json
 * for the zero-Angular Krucible web decision panels.
 */
public final class KrucibleHttpApiServer implements AutoCloseable {
    private final KrucibleWorkspaceService workspace;
    private final ObjectMapper mapper;
    private final String runtimeId;
    private final HttpServer server;

    public KrucibleHttpApiServer(KrucibleWorkspaceService workspace, ObjectMapper mapper, String runtimeId, int port) throws IOException {
        this.workspace = workspace;
        this.mapper = mapper;
        this.runtimeId = runtimeId;
        this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        this.server.setExecutor(Executors.newFixedThreadPool(4));
        this.server.createContext("/api/krucible/", this::handleRequest);
        this.server.start();
    }

    public int port() {
        return server.getAddress().getPort();
    }

    public String baseUrl() {
        return "http://127.0.0.1:" + port();
    }

    public Map<String, Object> connectionMetadata() {
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("schema", "krucible.connection.v1");
        meta.put("status", "READY");
        meta.put("runtimeId", runtimeId);
        meta.put("apiBaseUrl", baseUrl());
        meta.put("contextualIntelligenceUrl", System.getenv().getOrDefault("KRUCIBLE_CI_URL", "http://localhost:8083"));
        return meta;
    }

    private void handleRequest(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            String headerRuntimeId = exchange.getRequestHeaders().getFirst("X-Krucible-Runtime-Id");
            if (headerRuntimeId != null && !headerRuntimeId.isBlank() && !headerRuntimeId.equals(runtimeId)) {
                sendJson(exchange, 409, Map.of("error", "Runtime ID mismatch"));
                return;
            }

            if ("GET".equals(method) && "/api/krucible/health".equals(path)) {
                sendJson(exchange, 200, Map.of("status", "ok", "runtimeId", runtimeId));
                return;
            }
            if ("GET".equals(method) && "/api/krucible/dashboard".equals(path)) {
                sendJson(exchange, 200, workspace.buildDashboard());
                return;
            }
            if ("GET".equals(method) && "/api/krucible/cases".equals(path)) {
                sendJson(exchange, 200, Map.of("cases", workspace.listCases()));
                return;
            }
            if ("GET".equals(method) && path.startsWith("/api/krucible/cases/")) {
                String caseId = path.substring("/api/krucible/cases/".length());
                Optional<DecisionCase> dc = workspace.getCase(caseId);
                if (dc.isEmpty()) {
                    sendJson(exchange, 404, Map.of("error", "Case not found: " + caseId));
                } else {
                    sendJson(exchange, 200, dc.get());
                }
                return;
            }
            if ("GET".equals(method) && "/api/krucible/conflicts".equals(path)) {
                List<ConflictRecord> conflicts = workspace.listCases().stream()
                        .flatMap(c -> c.conflicts().stream())
                        .toList();
                sendJson(exchange, 200, Map.of("conflicts", conflicts));
                return;
            }
            if ("POST".equals(method) && path.startsWith("/api/krucible/conflicts/") && path.endsWith("/resolve")) {
                String middle = path.substring("/api/krucible/conflicts/".length(), path.length() - "/resolve".length());
                JsonNode body = readJsonBody(exchange);
                String chosen = body.path("chosenValue").asText("");
                if (chosen.isBlank()) {
                    sendJson(exchange, 400, Map.of("error", "chosenValue is required"));
                    return;
                }
                ConflictRecord resolved = workspace.resolveConflict(
                        body.path("caseId").asText(null),
                        middle,
                        chosen,
                        body.path("resolutionNote").asText(""));
                sendJson(exchange, 200, resolved);
                return;
            }
            if ("GET".equals(method) && "/api/krucible/packs".equals(path)) {
                sendJson(exchange, 200, Map.of("packs", DecisionPacks.listSummaries()));
                return;
            }
            if ("POST".equals(method) && path.startsWith("/api/krucible/packs/") && path.endsWith("/load")) {
                String packId = path.substring("/api/krucible/packs/".length(), path.length() - "/load".length());
                DecisionCase loaded = workspace.loadDecisionPack(packId);
                sendJson(exchange, 200, loaded);
                return;
            }
            if ("GET".equals(method) && "/api/krucible/erp/profiles".equals(path)) {
                sendJson(exchange, 200, Map.of("profiles", ErpIntegrationCatalog.listProfiles()));
                return;
            }
            if ("POST".equals(method) && "/api/krucible/erp/plan".equals(path)) {
                JsonNode body = readJsonBody(exchange);
                var plan = ErpIntegrationCatalog.validateAndBuildCrawlPlan(new ErpCrawlPlanRequest(
                        body.path("sourceType").asText(""),
                        body.path("connectionName").asText(""),
                        body.path("serviceRoot").asText(""),
                        body.path("entitySet").asText(""),
                        body.path("select").asText(null),
                        body.path("filter").asText(null),
                        body.path("orderBy").asText(null),
                        body.path("keyFields").asText(null),
                        body.path("tenant").asText(null),
                        body.path("sapClient").asText(null),
                        body.path("maxRecords").asInt(200),
                        body.path("pageSize").asInt(50),
                        body.path("maxPages").asInt(10)));
                sendJson(exchange, 200, plan);
                return;
            }
            if ("GET".equals(method) && "/api/krucible/profile".equals(path)) {
                sendJson(exchange, 200, SpinProfileCatalog.loadProfile(workspace.workspaceRoot()));
                return;
            }
            if ("POST".equals(method) && "/api/krucible/profile/toggle".equals(path)) {
                JsonNode body = readJsonBody(exchange);
                String cid = body.path("componentId").asText("");
                if (cid.isBlank() || !body.has("enabled")) {
                    sendJson(exchange, 400, Map.of("error", "componentId and boolean enabled are required"));
                    return;
                }
                sendJson(exchange, 200, SpinProfileCatalog.setComponentEnabled(
                        workspace.workspaceRoot(), cid, body.path("enabled").asBoolean()));
                return;
            }
            sendJson(exchange, 404, Map.of("error", "Not found: " + method + " " + path));
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, Map.of("error", e.getMessage()));
        } catch (Exception e) {
            sendJson(exchange, 500, Map.of("error", e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
        }
    }

    private JsonNode readJsonBody(HttpExchange exchange) throws IOException {
        byte[] raw = exchange.getRequestBody().readAllBytes();
        if (raw.length == 0) return mapper.createObjectNode();
        return mapper.readTree(raw);
    }

    private void sendJson(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] payload = mapper.writeValueAsBytes(body);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.getResponseHeaders().set("X-Krucible-Runtime-Id", runtimeId);
        exchange.sendResponseHeaders(status, payload.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(payload);
        }
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
