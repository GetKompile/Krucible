package ai.kompile.krucible.domain;

import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Authoritative catalog and fail-closed validator for all 11 read-only ERP profiles
 * supported by Kompile's folder-local Camel HTTP ERP crawler ({@code kompile-source-erp}).
 *
 * <p>Krucible never stores or accepts literal ERP secrets in tool payloads; credentials
 * are managed via {@code krucible erp auth} / {@code kompile auth source erp} into the
 * owner-private local CredentialStore.</p>
 */
public final class ErpIntegrationCatalog {
    private static final Pattern SAFE_ENTITY_SET = Pattern.compile("^[A-Za-z_][A-Za-z0-9_]*$");
    private static final Pattern SAFE_ODOO_MODEL = Pattern.compile("^[A-Za-z_][A-Za-z0-9_.]*$");
    private static final Pattern SAFE_CONNECTION_NAME = Pattern.compile("^[A-Za-z0-9][A-Za-z0-9._-]{0,63}$");
    private static final Pattern SAP_CLIENT_PATTERN = Pattern.compile("^[0-9]{3}$");

    private ErpIntegrationCatalog() {}

    public enum AuthMode {
        BASIC_ONLY,
        BEARER_ONLY,
        BASIC_OR_BEARER
    }

    public record ErpProfile(
            String sourceType,
            String displayName,
            String protocolSummary,
            AuthMode authMode,
            String requiredRootHint,
            boolean tenantRequired,
            boolean tenantOptional,
            String tenantHeaderDescription,
            boolean selectRequired,
            boolean keyFieldsRequired,
            boolean filterSupported,
            boolean orderBySupported,
            boolean dottedEntitySetAllowed,
            boolean sapClientSupported,
            List<String> exampleEntitySets,
            String sampleServiceRoot
    ) {}

    public record ErpCrawlPlanRequest(
            String sourceType,
            String connectionName,
            String serviceRoot,
            String entitySet,
            String select,
            String filter,
            String orderBy,
            String keyFields,
            String tenant,
            String sapClient,
            int maxRecords,
            int pageSize,
            int maxPages
    ) {}

    public record ErpCrawlPlan(
            String sourceType,
            String connectionName,
            String sourceUri,
            String authCommandTemplate,
            Map<String, Object> crawlDocumentsPayload,
            List<String> notes
    ) {}

    private static final List<ErpProfile> PROFILES = List.of(
            new ErpProfile(
                    "SAP_NETWEAVER",
                    "SAP NetWeaver / Gateway (OData V2)",
                    "SAP Gateway OData V2 JSON (d.results / d.__next) via bounded Camel HTTP GET",
                    AuthMode.BASIC_ONLY,
                    "/sap/opu/odata/sap/<service>/",
                    false, false, "",
                    false, false, true, true, false, true,
                    List.of("Orders", "A_PurchaseOrder", "A_SupplierInvoice", "A_Product"),
                    "https://sap.example.com/sap/opu/odata/sap/ZORDERS_SRV/"
            ),
            new ErpProfile(
                    "ODATA",
                    "Generic OData V4 ERP",
                    "Standard OData V4 JSON (value / @odata.nextLink) for any OData-exposing ERP",
                    AuthMode.BASIC_OR_BEARER,
                    "/odata/",
                    false, true, "Optional tenant scope bound to the named connection",
                    false, false, true, true, false, false,
                    List.of("Orders", "Invoices", "Products", "Vendors"),
                    "https://erp.example.com/odata/"
            ),
            new ErpProfile(
                    "DYNAMICS365",
                    "Microsoft Dynamics 365 Finance & Operations",
                    "Dynamics 365 F&O OData V4 (not Dataverse)",
                    AuthMode.BEARER_ONLY,
                    "/data/",
                    false, true, "Optional F&O tenant identifier",
                    false, false, true, true, false, false,
                    List.of("CustomersV3", "VendorsV2", "ReleasedProductsV2", "PurchaseOrderHeadersV2"),
                    "https://org.operations.dynamics.com/data/"
            ),
            new ErpProfile(
                    "NETSUITE",
                    "Oracle NetSuite REST Record API",
                    "NetSuite REST record v1 collection + bounded per-record detail GETs",
                    AuthMode.BEARER_ONLY,
                    "/services/rest/record/v1/",
                    false, false, "",
                    false, false, false, false, false, false,
                    List.of("customer", "vendor", "purchaseOrder", "vendorBill", "inventoryItem"),
                    "https://123456.suitetalk.api.netsuite.com/services/rest/record/v1/"
            ),
            new ErpProfile(
                    "ODOO",
                    "Odoo 19 (JSON-2 API)",
                    "Odoo 19 JSON-2 search_read (id auto-projected; fixed domain/order)",
                    AuthMode.BEARER_ONLY,
                    "/json/2/",
                    false, true, "Optional X-Odoo-Database header via --tenant",
                    true, false, false, false, true, false,
                    List.of("res.partner", "product.product", "purchase.order", "account.move", "stock.quant"),
                    "https://erp.example.com/json/2/"
            ),
            new ErpProfile(
                    "SALESFORCE",
                    "Salesforce REST Query",
                    "Read-only generated SOQL query/queryMore (Id auto-projected)",
                    AuthMode.BEARER_ONLY,
                    "/services/data/v<major.minor>/",
                    false, false, "",
                    true, false, false, false, false, false,
                    List.of("Account", "Order", "Product2", "Opportunity", "Contract"),
                    "https://myorg.my.salesforce.com/services/data/v60.0/"
            ),
            new ErpProfile(
                    "ORACLE_FUSION",
                    "Oracle Fusion Cloud Financials",
                    "Fusion Cloud REST collections (items / hasMore with local limit/offset)",
                    AuthMode.BASIC_OR_BEARER,
                    "/fscmRestApi/resources/<version>/",
                    false, false, "",
                    false, true, false, true, false, false,
                    List.of("invoices", "purchaseOrders", "suppliers", "inventoryBalances"),
                    "https://fa-example.fa.ocs.oraclecloud.com/fscmRestApi/resources/11.13.18.05/"
            ),
            new ErpProfile(
                    "ORACLE_EBS",
                    "Oracle E-Business Suite 12.2 (ISG)",
                    "EBS 12.2 Integrated SOA Gateway deployed open-interface table/view GETs",
                    AuthMode.BASIC_ONLY,
                    "/webservices/rest/<deployed_alias>/",
                    false, false, "",
                    false, true, false, false, false, false,
                    List.of("RA_INTERFACE_LINES_ALL", "AP_INVOICES_INTERFACE", "PO_HEADERS_INTERFACE"),
                    "https://ebs.example.com/webservices/rest/finance/"
            ),
            new ErpProfile(
                    "JD_EDWARDS",
                    "Oracle JD Edwards EnterpriseOne (AIS v2)",
                    "EnterpriseOne AIS v2 Simple Table GET (bounded sample)",
                    AuthMode.BASIC_OR_BEARER,
                    "/jderest/v2/dataservice/table/",
                    false, false, "",
                    false, true, false, false, false, false,
                    List.of("F0101", "F4101", "F4301", "F0411"),
                    "https://jde.example.com/jderest/v2/dataservice/table/"
            ),
            new ErpProfile(
                    "INFOR_MONGOOSE",
                    "Infor Mongoose / CloudSuite (ION)",
                    "Mongoose REST v2 IDO LoadCollection through ION",
                    AuthMode.BEARER_ONLY,
                    "/IDORequestService/ido/",
                    true, false, "Required X-Infor-MongooseConfig application-server configuration name via --tenant",
                    true, true, false, false, false, false,
                    List.of("SLItems", "SLVendors", "SLPos", "UserNames"),
                    "https://mingle-ionapi.inforcloudsuite.com/TENANT/CSI/IDORequestService/ido/"
            ),
            new ErpProfile(
                    "ACUMATICA",
                    "Acumatica Contract-Based REST",
                    "Contract-based REST endpoint collection GETs with wrapped fields",
                    AuthMode.BEARER_ONLY,
                    "/entity/<endpoint>/<version>/",
                    false, false, "",
                    false, true, false, false, false, false,
                    List.of("Customer", "Vendor", "StockItem", "PurchaseOrder", "Bill"),
                    "https://erp.example.com/entity/Default/24.200.001/"
            )
    );

    public static List<ErpProfile> listProfiles() {
        return PROFILES;
    }

    public static Optional<ErpProfile> findProfile(String sourceType) {
        if (sourceType == null || sourceType.isBlank()) return Optional.empty();
        String norm = sourceType.trim().toUpperCase(Locale.ROOT).replace('-', '_');
        return PROFILES.stream().filter(p -> p.sourceType().equals(norm)).findFirst();
    }

    public static String buildAuthCommand(
            String sourceType,
            String connectionName,
            String serviceRoot,
            String username,
            String tenant,
            String secretSourceMode,
            String secretRef) {
        ErpProfile profile = findProfile(sourceType)
                .orElseThrow(() -> new IllegalArgumentException("Unsupported ERP sourceType: " + sourceType));
        validateConnectionName(connectionName);
        String cleanRoot = validateServiceRoot(profile, serviceRoot);

        boolean hasUser = username != null && !username.isBlank();
        if (profile.authMode() == AuthMode.BEARER_ONLY && hasUser) {
            throw new IllegalArgumentException(profile.sourceType() + " requires an externally provisioned bearer token/API key; --username is rejected.");
        }
        if (profile.authMode() == AuthMode.BASIC_ONLY && !hasUser) {
            throw new IllegalArgumentException(profile.sourceType() + " requires basic auth credentials (--username is required).");
        }
        if (profile.tenantRequired() && (tenant == null || tenant.isBlank())) {
            throw new IllegalArgumentException(profile.sourceType() + " requires --tenant (" + profile.tenantHeaderDescription() + ").");
        }

        StringBuilder cmd = new StringBuilder();
        cmd.append("krucible erp auth --name ").append(connectionName.trim())
                .append(" --source-type ").append(profile.sourceType())
                .append(" --service-root ").append(cleanRoot);
        if (hasUser) {
            cmd.append(" --username ").append(username.trim());
        }
        if (tenant != null && !tenant.isBlank()) {
            cmd.append(" --tenant ").append(tenant.trim());
        }
        String mode = secretSourceMode == null ? "env" : secretSourceMode.trim().toLowerCase(Locale.ROOT);
        String ref = (secretRef == null || secretRef.isBlank())
                ? profile.sourceType() + "_TOKEN"
                : secretRef.trim();
        switch (mode) {
            case "env" -> cmd.append(" --secret-from-env ").append(ref);
            case "file" -> cmd.append(" --secret-file ").append(ref);
            case "stdin" -> cmd.append(" --secret-stdin");
            default -> throw new IllegalArgumentException("Unsupported secretSourceMode: " + mode + " (use env, file, or stdin; never pass literal secrets)");
        }
        return cmd.toString();
    }

    public static ErpCrawlPlan validateAndBuildCrawlPlan(ErpCrawlPlanRequest req) {
        if (req == null) throw new IllegalArgumentException("ERP crawl request is required");
        ErpProfile profile = findProfile(req.sourceType())
                .orElseThrow(() -> new IllegalArgumentException("Unsupported ERP sourceType: " + req.sourceType()));
        validateConnectionName(req.connectionName());
        String cleanRoot = validateServiceRoot(profile, req.serviceRoot());
        String entitySet = validateEntitySet(profile, req.entitySet());

        boolean hasSelect = req.select() != null && !req.select().isBlank();
        boolean hasFilter = req.filter() != null && !req.filter().isBlank();
        boolean hasOrderBy = req.orderBy() != null && !req.orderBy().isBlank();
        boolean hasKeyFields = req.keyFields() != null && !req.keyFields().isBlank();
        boolean hasTenant = req.tenant() != null && !req.tenant().isBlank();
        boolean hasSapClient = req.sapClient() != null && !req.sapClient().isBlank();

        if (profile.selectRequired() && !hasSelect) {
            throw new IllegalArgumentException(profile.sourceType() + " requires explicit `select` projection fields.");
        }
        if (profile.keyFieldsRequired() && !hasKeyFields) {
            throw new IllegalArgumentException(profile.sourceType() + " requires explicit `keyFields` for stable record provenance.");
        }
        if (profile.tenantRequired() && !hasTenant) {
            throw new IllegalArgumentException(profile.sourceType() + " requires `tenant` (" + profile.tenantHeaderDescription() + ").");
        }
        if (!profile.filterSupported() && hasFilter) {
            throw new IllegalArgumentException(profile.sourceType() + " does not accept `filter` queries.");
        }
        if (!profile.orderBySupported() && hasOrderBy) {
            throw new IllegalArgumentException(profile.sourceType() + " does not accept `orderBy` clauses.");
        }
        if (hasSapClient) {
            if (!profile.sapClientSupported()) {
                throw new IllegalArgumentException("`sapClient` is only valid for SAP_NETWEAVER.");
            }
            if (!SAP_CLIENT_PATTERN.matcher(req.sapClient().trim()).matches()) {
                throw new IllegalArgumentException("`sapClient` must be exactly three digits (e.g. 100).");
            }
        }

        int maxRecords = req.maxRecords() <= 0 ? 200 : Math.min(req.maxRecords(), 5000);
        int pageSize = req.pageSize() <= 0 ? Math.min(50, maxRecords) : Math.min(req.pageSize(), Math.min(maxRecords, 500));
        int maxPages = req.maxPages() <= 0 ? 10 : Math.min(req.maxPages(), 100);

        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("connectionName", req.connectionName().trim());
        properties.put("serviceRoot", cleanRoot);
        properties.put("entitySet", entitySet);
        if (hasSelect) properties.put("select", req.select().trim());
        if (hasFilter) properties.put("filter", req.filter().trim());
        if (hasOrderBy) properties.put("orderBy", req.orderBy().trim());
        if (hasKeyFields) properties.put("keyFields", req.keyFields().trim());
        if (hasTenant) properties.put("tenant", req.tenant().trim());
        if (hasSapClient) properties.put("sapClient", req.sapClient().trim());
        properties.put("maxRecords", maxRecords);
        properties.put("pageSize", pageSize);
        properties.put("maxPages", maxPages);

        Map<String, Object> docEntry = new LinkedHashMap<>();
        docEntry.put("sourceType", profile.sourceType());
        docEntry.put("url", cleanRoot);
        docEntry.put("maxDocuments", maxRecords);
        docEntry.put("properties", properties);

        Map<String, Object> payload = Map.of("documents", List.of(docEntry));
        String sourceUri = "erp:" + profile.sourceType().toLowerCase(Locale.ROOT).replace('_', '-') + ":" + req.connectionName().trim();

        String defaultUser = profile.authMode() == AuthMode.BASIC_ONLY ? "reporting" : null;
        String authTemplate = buildAuthCommand(
                profile.sourceType(),
                req.connectionName().trim(),
                cleanRoot,
                defaultUser,
                hasTenant ? req.tenant().trim() : null,
                "env",
                profile.sourceType() + "_SECRET"
        );

        List<String> notes = new ArrayList<>();
        notes.add("Runs through Kompile's folder-local Camel HTTP 4.4.0 ERP crawler (read-only GET/search_read; no SAP RFC/BAPI or vendor SDKs).");
        notes.add("Materialized Markdown records preserve stable per-record provenance under data/crawls/kompile-harness-knowledge/graph.kgraph.");
        if (profile.sourceType().equals("NETSUITE")) {
            notes.add("NetSuite performs one bounded detail GET per listed record; keep maxRecords conservative.");
        }
        if (profile.sourceType().equals("ODOO")) {
            notes.add("Requires Odoo 19 JSON-2 API access; `id` is automatically projected.");
        }
        return new ErpCrawlPlan(profile.sourceType(), req.connectionName().trim(), sourceUri, authTemplate, payload, List.copyOf(notes));
    }

    private static void validateConnectionName(String name) {
        if (name == null || !SAFE_CONNECTION_NAME.matcher(name.trim()).matches()) {
            throw new IllegalArgumentException("connectionName must be 1-64 alphanumeric/._- characters (e.g. prod, finance, sap-reader)");
        }
    }

    private static String validateEntitySet(ErpProfile profile, String entitySet) {
        if (entitySet == null || entitySet.isBlank()) {
            throw new IllegalArgumentException("entitySet is required (e.g. " + String.join(", ", profile.exampleEntitySets()) + ")");
        }
        String trimmed = entitySet.trim();
        Pattern pat = profile.dottedEntitySetAllowed() ? SAFE_ODOO_MODEL : SAFE_ENTITY_SET;
        if (!pat.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("entitySet must be a single safe identifier (no paths, slashes, or functions): " + trimmed);
        }
        return trimmed;
    }

    private static String validateServiceRoot(ErpProfile profile, String rawRoot) {
        if (rawRoot == null || rawRoot.isBlank()) {
            throw new IllegalArgumentException("serviceRoot is required (expected suffix " + profile.requiredRootHint() + ")");
        }
        String trimmed = rawRoot.trim();
        URI uri;
        try {
            uri = URI.create(trimmed);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid serviceRoot URI: " + trimmed);
        }
        String scheme = uri.getScheme();
        if (scheme == null || (!scheme.equalsIgnoreCase("https") && !scheme.equalsIgnoreCase("http"))) {
            throw new IllegalArgumentException("serviceRoot must use https:// (or http:// for local testing): " + trimmed);
        }
        if (uri.getHost() == null || uri.getHost().isBlank()) {
            throw new IllegalArgumentException("serviceRoot must include a host: " + trimmed);
        }
        if (uri.getRawQuery() != null || uri.getRawFragment() != null) {
            throw new IllegalArgumentException("serviceRoot must not contain query parameters or fragments: " + trimmed);
        }
        String normalized = trimmed.endsWith("/") ? trimmed : trimmed + "/";
        String path = URI.create(normalized).getPath();
        boolean suffixOk = switch (profile.sourceType()) {
            case "DYNAMICS365" -> path.endsWith("/data/");
            case "NETSUITE" -> path.endsWith("/services/rest/record/v1/");
            case "ODOO" -> path.endsWith("/json/2/");
            case "SALESFORCE" -> path.matches(".*/services/data/v[0-9]+\\.[0-9]+/$");
            case "ORACLE_FUSION" -> path.matches(".*/fscmRestApi/resources/[^/]+/$");
            case "ORACLE_EBS" -> path.matches(".*/webservices/rest/[^/]+/$");
            case "JD_EDWARDS" -> path.endsWith("/jderest/v2/dataservice/table/");
            case "INFOR_MONGOOSE" -> path.endsWith("/IDORequestService/ido/");
            case "ACUMATICA" -> path.matches(".*/entity/[^/]+/[^/]+/$");
            default -> true; // SAP_NETWEAVER & ODATA accept vendor-configured service roots
        };
        if (!suffixOk) {
            throw new IllegalArgumentException(profile.sourceType() + " serviceRoot must end with " + profile.requiredRootHint() + " (got " + normalized + ")");
        }
        return normalized;
    }
}
