package ai.kompile.krucible.domain;

import ai.kompile.krucible.domain.ErpIntegrationCatalog.ErpCrawlPlan;
import ai.kompile.krucible.domain.ErpIntegrationCatalog.ErpCrawlPlanRequest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ErpIntegrationCatalogTest {

    @Test
    void listsAllElevenSupportedKompileErpProfiles() {
        List<String> ids = ErpIntegrationCatalog.listProfiles().stream()
                .map(ErpIntegrationCatalog.ErpProfile::sourceType)
                .toList();
        assertEquals(11, ids.size());
        assertTrue(ids.containsAll(List.of(
                "SAP_NETWEAVER", "ODATA", "DYNAMICS365", "NETSUITE", "ODOO",
                "SALESFORCE", "ORACLE_FUSION", "ORACLE_EBS", "JD_EDWARDS",
                "INFOR_MONGOOSE", "ACUMATICA")));
    }

    @Test
    void validatesOdooAndBuildsSafeAuthAndCrawlEnvelope() {
        ErpCrawlPlan plan = ErpIntegrationCatalog.validateAndBuildCrawlPlan(new ErpCrawlPlanRequest(
                "ODOO", "prod", "https://erp.example.com/json/2/", "product.product",
                "default_code,name,list_price", null, null, null, "acme_prod", null, 200, 50, 4));
        assertEquals("ODOO", plan.sourceType());
        assertEquals("erp:odoo:prod", plan.sourceUri());
        assertTrue(plan.authCommandTemplate().contains("krucible erp auth --name prod --source-type ODOO"));
        assertTrue(plan.authCommandTemplate().contains("--tenant acme_prod"));
        assertTrue(plan.authCommandTemplate().contains("--secret-from-env ODOO_SECRET"));
        assertFalse(plan.authCommandTemplate().contains("--username"));
        assertTrue(plan.crawlDocumentsPayload().containsKey("documents"));
    }

    @Test
    void enforcesVendorProfileConstraintsFailClosed() {
        // Odoo requires select
        assertThrows(IllegalArgumentException.class, () ->
                ErpIntegrationCatalog.validateAndBuildCrawlPlan(new ErpCrawlPlanRequest(
                        "ODOO", "prod", "https://erp.example.com/json/2/", "res.partner",
                        null, null, null, null, null, null, 100, 50, 2)));

        // NetSuite forbids filter/orderBy and requires /services/rest/record/v1/
        assertThrows(IllegalArgumentException.class, () ->
                ErpIntegrationCatalog.validateAndBuildCrawlPlan(new ErpCrawlPlanRequest(
                        "NETSUITE", "ns1", "https://123.suitetalk.api.netsuite.com/services/rest/record/v1/", "vendorBill",
                        null, "status eq 'Open'", null, null, null, null, 50, 25, 2)));

        // Dynamics 365 F&O rejects wrong suffix (e.g. Dataverse /api/data/)
        assertThrows(IllegalArgumentException.class, () ->
                ErpIntegrationCatalog.validateAndBuildCrawlPlan(new ErpCrawlPlanRequest(
                        "DYNAMICS365", "fo", "https://org.crm.dynamics.com/api/data/v9.2/", "CustomersV3",
                        null, null, null, null, null, null, 50, 25, 2)));

        // Infor Mongoose requires tenant + select + keyFields
        assertThrows(IllegalArgumentException.class, () ->
                ErpIntegrationCatalog.validateAndBuildCrawlPlan(new ErpCrawlPlanRequest(
                        "INFOR_MONGOOSE", "ion", "https://ion.example.com/T1/CSI/IDORequestService/ido/", "SLItems",
                        "Item,Description", null, null, "Item", null, null, 50, 25, 2)));

        // SAP NetWeaver requires 3-digit sapClient when provided & basic auth username
        assertThrows(IllegalArgumentException.class, () ->
                ErpIntegrationCatalog.buildAuthCommand(
                        "SAP_NETWEAVER", "sap", "https://sap.example.com/sap/opu/odata/sap/ZORDERS_SRV/",
                        null, null, "env", "SAP_PASS"));
        assertThrows(IllegalArgumentException.class, () ->
                ErpIntegrationCatalog.buildAuthCommand(
                        "ODOO", "prod", "https://erp.example.com/json/2/",
                        "admin", null, "env", "ODOO_KEY"));

        // Valid SAP NetWeaver plan with 3-digit sapClient
        ErpCrawlPlan sapPlan = ErpIntegrationCatalog.validateAndBuildCrawlPlan(new ErpCrawlPlanRequest(
                "SAP_NETWEAVER", "sap-reader", "https://sap.example.com/sap/opu/odata/sap/ZORDERS_SRV/", "Orders",
                "OrderId,Total", "Status eq 'Open'", "OrderId", "OrderId", null, "100", 200, 50, 10));
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> docs = (List<Map<String, Object>>) sapPlan.crawlDocumentsPayload().get("documents");
        @SuppressWarnings("unchecked")
        Map<String, Object> props = (Map<String, Object>) docs.get(0).get("properties");
        assertEquals("100", props.get("sapClient"));
    }
}
