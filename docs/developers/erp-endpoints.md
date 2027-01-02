# ERP Endpoint & Auth Specifications (11 Connectors)

This technical reference details the exact `sourceType` identifiers, authentication modes, required service-root URL suffixes, and query constraints for all **11 read-only ERP connectors** supported by Krucible (`ErpIntegrationCatalog` / Kompile folder-local ERP crawler).

For the analyst-friendly overview and interactive login steps, see **[11 Read-Only ERP Integrations →](/analysts/erp-integrations)**.

---

## Connector Profile Matrix

| Profile (`sourceType`) | Auth Mode | Required Root Suffix | Required Constraints | Example Collections |
| --- | --- | --- | --- | --- |
| `SAP_NETWEAVER` | Basic | `/sap/opu/odata/sap/<service>/` | Optional 3-digit `sapClient`; supports OData `$filter` & `$orderby` | `Orders`, `A_PurchaseOrder`, `A_SupplierInvoice` |
| `ODATA` | Basic / Bearer | `/odata/` | Standard OData V4 service root | `Orders`, `Invoices`, `Products`, `Vendors` |
| `DYNAMICS365` | Bearer | `/data/` | Finance & Operations OData V4 (**not** Dataverse) | `CustomersV3`, `VendorsV2`, `ReleasedProductsV2` |
| `NETSUITE` | Bearer | `/services/rest/record/v1/` | Fetches full record detail per item | `customer`, `vendor`, `purchaseOrder`, `vendorBill` |
| `ODOO` | Bearer *(+ opt. tenant)* | `/json/2/` | Odoo 19 JSON-2; requires `select` fields; optional `--tenant` DB | `res.partner`, `product.product`, `account.move` |
| `SALESFORCE` | Bearer | `/services/data/v<ver>/` | Read-only SOQL queries; requires `select` fields | `Account`, `Order`, `Product2`, `Contract` |
| `ORACLE_FUSION` | Basic / Bearer | `/fscmRestApi/resources/<ver>/` | Requires business key fields (`keyFields`) | `invoices`, `purchaseOrders`, `suppliers` |
| `ORACLE_EBS` | Basic | `/webservices/rest/<alias>/` | Interface tables/views; requires `keyFields` | `RA_INTERFACE_LINES_ALL`, `AP_INVOICES_INTERFACE` |
| `JD_EDWARDS` | Basic / AIS JWT | `/jderest/v2/dataservice/table/` | Bounded table sample; requires `keyFields` | `F0101`, `F4101`, `F4301`, `F0411` |
| `INFOR_MONGOOSE` | Bearer *(ION, + req. tenant)* | `/IDORequestService/ido/` | Requires `tenant`, `select`, and `keyFields` | `SLItems`, `SLVendors`, `SLPos`, `UserNames` |
| `ACUMATICA` | Bearer | `/entity/<endpoint>/<ver>/` | Contract-based REST; requires `keyFields` | `Customer`, `Vendor`, `StockItem`, `Bill` |

---

## Owner-Private Credential CLI (`krucible erp`)

Credentials are stored locally via `kompile auth source erp` under `~/.krucible` and never echoed into chat transcripts, logs, or crawl JSON payloads:

```bash
# Guided interactive wizard
krucible erp auth

# Non-interactive examples (secret via env var or private file — never literal flags)
krucible erp auth --name odoo-prod --source-type ODOO \
  --service-root https://erp.example.com/json/2/ \
  --tenant acme_prod --secret-from-env ODOO_API_KEY

krucible erp auth --name sap-reader --source-type SAP_NETWEAVER \
  --service-root https://sap.example.com/sap/opu/odata/sap/ZORDERS_SRV/ \
  --username reporting --secret-file /private/path/sap-password

# Inspect or remove named connections
krucible erp list
krucible erp status --source-type ODOO --name odoo-prod
krucible erp remove --source-type ODOO --name odoo-prod --yes
```

---

## Fail-Closed Validation & Crawl Presets

- **MCP / HTTP validation:** `build_erp_auth_command` rejects `--username` on Bearer-only vendors and never accepts literal secret values. `plan_erp_crawl` validates required vendor fields (`select`, `keyFields`, `tenant`, root suffix, and bounded row limits) fail-closed before emitting a `crawl_documents` payload.
- **Starter crawl envelopes:** Ready-to-adapt JSON payloads for all 11 ERPs ship in [`integrations/erp/erp-crawl-presets.json`](https://github.com/GetKompile/Krucible/blob/main/integrations/erp/erp-crawl-presets.json) and in your local install at `~/.krucible/components/krucible/current/share/krucible/integrations/erp/`.
- **Related developer references:** [28 Bundled MCP Tools & HTTP API →](/reference/mcp-tools) · [CLI & Launcher Reference →](/reference/cli-and-launcher)
