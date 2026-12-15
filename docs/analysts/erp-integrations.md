# 11 Read-Only ERP Integrations

Krucible connects directly to all **11 read-only ERP profiles** powered by Kompile's folder-local Camel HTTP 4.4.0 crawler — pulling live SKU masters, purchase orders, AP/AR invoices, suppliers, and inventory snapshots straight into your `.kgraph` without cloud warehouses, SAP RFC/BAPI plugins, or vendor SDKs.

## Supported ERP Profiles

| Profile (`sourceType`) | Auth Mode | Required Service-Root Suffix | Key Constraints | Example Collections |
| --- | --- | --- | --- | --- |
| `SAP_NETWEAVER` | Basic | `/sap/opu/odata/sap/<service>/` | Optional 3-digit `sapClient`; OData V2 `filter`/`select`/`orderBy` | `Orders`, `A_PurchaseOrder`, `A_SupplierInvoice` |
| `ODATA` | Basic or Bearer | `/odata/` | Standard OData V4 (`value` / `@odata.nextLink`) | `Orders`, `Invoices`, `Products`, `Vendors` |
| `DYNAMICS365` | Bearer | `/data/` | Finance & Operations OData V4 (**not** Dataverse) | `CustomersV3`, `VendorsV2`, `ReleasedProductsV2` |
| `NETSUITE` | Bearer | `/services/rest/record/v1/` | Per-record detail GETs; no `filter`/`select`/`orderBy` | `customer`, `vendor`, `purchaseOrder`, `vendorBill` |
| `ODOO` | Bearer | `/json/2/` | Odoo **19** JSON-2; `select` required; optional `--tenant` (`X-Odoo-Database`) | `res.partner`, `product.product`, `account.move` |
| `SALESFORCE` | Bearer | `/services/data/v<ver>/` | Generated read-only SOQL; `select` required; `Id` auto-projected | `Account`, `Order`, `Product2`, `Contract` |
| `ORACLE_FUSION` | Basic or Bearer | `/fscmRestApi/resources/<ver>/` | `keyFields` required; `onlyData=true` with `limit`/`offset` | `invoices`, `purchaseOrders`, `suppliers` |
| `ORACLE_EBS` | Basic | `/webservices/rest/<alias>/` | EBS 12.2 ISG interface table/view; `keyFields` required | `RA_INTERFACE_LINES_ALL`, `AP_INVOICES_INTERFACE` |
| `JD_EDWARDS` | Basic or AIS JWT | `/jderest/v2/dataservice/table/` | AIS v2 bounded table sample; row-alias `keyFields` required | `F0101`, `F4101`, `F4301`, `F0411` |
| `INFOR_MONGOOSE` | Bearer (ION) | `/IDORequestService/ido/` | `tenant` (`X-Infor-MongooseConfig`), `select`, and `keyFields` required | `SLItems`, `SLVendors`, `SLPos`, `UserNames` |
| `ACUMATICA` | Bearer | `/entity/<endpoint>/<ver>/` | Contract-based REST; business `keyFields` required | `Customer`, `Vendor`, `StockItem`, `Bill` |

## 1. Save Owner-Private Credentials Locally (`krucible erp auth`)

Secrets are stored in Kompile's owner-private local `CredentialStore` and bound to normalized `sourceType`, `serviceRoot`, `tenant`, and auth mode. Never paste passwords or tokens into chat or JSON files.

```bash
# Interactive wizard
krucible erp auth

# Non-interactive examples (env var, private file, or stdin)
krucible erp auth --name odoo-prod --source-type ODOO \
  --service-root https://erp.example.com/json/2/ \
  --tenant acme_prod --secret-from-env ODOO_API_KEY

krucible erp auth --name sap-reader --source-type SAP_NETWEAVER \
  --service-root https://sap.example.com/sap/opu/odata/sap/ZORDERS_SRV/ \
  --username reporting --secret-file /private/path/sap-password

# Inspect or remove saved connections
krucible erp list
krucible erp status --source-type ODOO --name odoo-prod
krucible erp remove --source-type ODOO --name odoo-prod --yes
```

*(You can also configure and test ERP connections visually in Contextual Intelligence `:8083` → `/#/fact-sheets` → **Sources → Connector**.)*

## 2. Validate & Crawl Into `.kgraph` (`/krucible-erp`)

Inside `krucible chat` or `krucible web`, use the built-in **`/krucible-erp`** skill or call `plan_erp_crawl` directly. Krucible validates vendor-specific constraints fail-closed (for example rejecting `--username` on Bearer-only vendors or missing `keyFields` on Oracle/Acumatica/JDE/Infor) and emits the exact `crawl_documents` envelope:

```json
{
  "documents": [{
    "sourceType": "ODOO",
    "url": "https://erp.example.com/json/2/",
    "maxDocuments": 200,
    "properties": {
      "connectionName": "odoo-prod",
      "serviceRoot": "https://erp.example.com/json/2/",
      "entitySet": "product.product",
      "select": "default_code,name,list_price,standard_price",
      "tenant": "acme_prod",
      "maxRecords": 200,
      "pageSize": 50,
      "maxPages": 10
    }
  }]
}
```

Crawled ERP records land as Markdown documents with stable per-record provenance inside `graph.kgraph`, ready to reconcile against supplier PDFs, spreadsheets, emails, and Obsidian notes with full `SUPPORTED` / `REFUTED` / `UNKNOWN` proof traces.

Ready-to-adapt templates for all 11 ERPs ship in [`integrations/erp/erp-crawl-presets.json`](https://github.com/GetKompile/krucible-harness/blob/main/integrations/erp/erp-crawl-presets.json) and inside your installed `~/.krucible` distribution under `share/krucible/integrations/erp/`.
