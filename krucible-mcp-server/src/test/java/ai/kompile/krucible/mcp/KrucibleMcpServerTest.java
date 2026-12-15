package ai.kompile.krucible.mcp;

import ai.kompile.krucible.domain.KrucibleWorkspaceService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class KrucibleMcpServerTest {

    @Test
    void servesFullStdioMcpHandshakeToolsResourcesAndPrompts(@TempDir Path tmp) throws Exception {
        KrucibleWorkspaceService workspace = new KrucibleWorkspaceService(tmp.resolve("kompile-harness"));
        final KrucibleHttpApiServer[] apiRef = new KrucibleHttpApiServer[1];
        KrucibleToolRegistry registry = new KrucibleToolRegistry(workspace, () -> apiRef[0].connectionMetadata());

        try (KrucibleHttpApiServer httpApi = new KrucibleHttpApiServer(workspace, registry.mapper(), "krucible-test", 0)) {
            apiRef[0] = httpApi;
            String input = String.join("\n", List.of(
                    "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\",\"params\":{\"protocolVersion\":\"2024-11-05\"}}",
                    "{\"jsonrpc\":\"2.0\",\"method\":\"notifications/initialized\"}",
                    "{\"jsonrpc\":\"2.0\",\"id\":2,\"method\":\"tools/list\",\"params\":{}}",
                    "{\"jsonrpc\":\"2.0\",\"id\":3,\"method\":\"tools/call\",\"params\":{\"name\":\"load_decision_pack\",\"arguments\":{\"packId\":\"sku-cold-chain-fulfillment\"}}}",
                    "{\"jsonrpc\":\"2.0\",\"id\":4,\"method\":\"tools/call\",\"params\":{\"name\":\"get_krucible_connection\",\"arguments\":{}}}",
                    "{\"jsonrpc\":\"2.0\",\"id\":5,\"method\":\"resources/read\",\"params\":{\"uri\":\"krucible://dashboard\"}}",
                    "{\"jsonrpc\":\"2.0\",\"id\":6,\"method\":\"prompts/get\",\"params\":{\"name\":\"krucible-verify\",\"arguments\":{\"topic\":\"HolidayBox-12\"}}}"
            )) + "\n";

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            KrucibleMcpServerApplication.serveStdio(
                    registry,
                    new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                    out
            );

            String[] lines = out.toString(StandardCharsets.UTF_8).trim().split("\\r?\\n");
            assertEquals(6, lines.length, "Notification should not emit a response");

            ObjectMapper mapper = registry.mapper();
            JsonNode toolsResp = mapper.readTree(lines[1]);
            assertEquals(27, toolsResp.path("result").path("tools").size());

            JsonNode loadResp = mapper.readTree(lines[2]);
            assertFalse(loadResp.path("result").path("isError").asBoolean());
            assertTrue(loadResp.path("result").path("content").get(0).path("text").asText().contains("case-sku-cold-chain-fulfillment"));

            JsonNode connResp = mapper.readTree(lines[3]);
            assertTrue(connResp.path("result").path("content").get(0).path("text").asText().contains("krucible.connection.v1"));

            // Exercise the live localhost HTTP domain proxy API
            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> dash = client.send(
                    HttpRequest.newBuilder(URI.create(httpApi.baseUrl() + "/api/krucible/dashboard"))
                            .header("X-Krucible-Runtime-Id", "krucible-test")
                            .GET()
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, dash.statusCode());
            assertTrue(dash.body().contains("case-sku-cold-chain-fulfillment"));

            HttpResponse<String> resolve = client.send(
                    HttpRequest.newBuilder(URI.create(httpApi.baseUrl() + "/api/krucible/conflicts/CONF-SKU4410-SHIPPING/resolve"))
                            .header("Content-Type", "application/json")
                            .header("X-Krucible-Runtime-Id", "krucible-test")
                            .POST(HttpRequest.BodyPublishers.ofString("{\"chosenValue\":\"2-8C ColdChain\",\"resolutionNote\":\"Q4 bulletin wins\"}"))
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, resolve.statusCode());
            assertTrue(resolve.body().contains("\"status\":\"RESOLVED\""));

            HttpResponse<String> erpProfiles = client.send(
                    HttpRequest.newBuilder(URI.create(httpApi.baseUrl() + "/api/krucible/erp/profiles"))
                            .header("X-Krucible-Runtime-Id", "krucible-test")
                            .GET()
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, erpProfiles.statusCode());
            assertEquals(11, mapper.readTree(erpProfiles.body()).path("profiles").size());

            HttpResponse<String> erpPlan = client.send(
                    HttpRequest.newBuilder(URI.create(httpApi.baseUrl() + "/api/krucible/erp/plan"))
                            .header("Content-Type", "application/json")
                            .header("X-Krucible-Runtime-Id", "krucible-test")
                            .POST(HttpRequest.BodyPublishers.ofString("{\"sourceType\":\"ODOO\",\"connectionName\":\"prod\",\"serviceRoot\":\"https://erp.example.com/json/2/\",\"entitySet\":\"product.product\",\"select\":\"default_code,name\"}"))
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, erpPlan.statusCode());
            assertTrue(erpPlan.body().contains("erp:odoo:prod"));

            HttpResponse<String> profileResp = client.send(
                    HttpRequest.newBuilder(URI.create(httpApi.baseUrl() + "/api/krucible/profile"))
                            .header("X-Krucible-Runtime-Id", "krucible-test")
                            .GET()
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, profileResp.statusCode());
            assertTrue(profileResp.body().contains("excel-formula-graph"));
            assertTrue(profileResp.body().contains("spreadsheets-and-erp"));

            HttpResponse<String> toggleResp = client.send(
                    HttpRequest.newBuilder(URI.create(httpApi.baseUrl() + "/api/krucible/profile/toggle"))
                            .header("Content-Type", "application/json")
                            .header("X-Krucible-Runtime-Id", "krucible-test")
                            .POST(HttpRequest.BodyPublishers.ofString("{\"componentId\":\"step.LEARNING\",\"enabled\":true}"))
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, toggleResp.statusCode());
            assertTrue(toggleResp.body().contains("\"enabled\":true"));
        }
    }
}
