# 11 Read-Only ERP Integrations

Krucible connects directly to **11 enterprise ERP platforms** in strict **read-only mode** — letting you pull live SKU masters, purchase orders, AP/AR invoices, suppliers, goods receipts, and inventory snapshots straight into your local workspace without cloud warehouse migrations, IT middleware projects, or vendor SDK installs.

## Supported ERP Systems & Typical Records

| ERP System (`sourceType`) | Sign-In Method | Service URL Ending | Notes & Requirements | Common Records Analysts Pull |
| --- | --- | --- | --- | --- |
| **SAP NetWeaver** (`SAP_NETWEAVER`) | Basic | `/sap/opu/odata/sap/<service>/` | Optional 3-digit `sapClient`; supports filtering & sorting | `Orders`, `A_PurchaseOrder`, `A_SupplierInvoice` |
| **Standard OData V4** (`ODATA`) | Basic or Bearer | `/odata/` | Works with standard OData V4 feeds | `Orders`, `Invoices`, `Products`, `Vendors` |
| **Dynamics 365 F&O** (`DYNAMICS365`) | Bearer | `/data/` | Finance & Operations OData V4 (**not** Dataverse) | `CustomersV3`, `VendorsV2`, `ReleasedProductsV2` |
| **NetSuite** (`NETSUITE`) | Bearer | `/services/rest/record/v1/` | Fetches full record details per item | `customer`, `vendor`, `purchaseOrder`, `vendorBill` |
| **Odoo 19** (`ODOO`) | Bearer | `/json/2/` | Specify fields to pull (`select`); optional `--tenant` database | `res.partner`, `product.product`, `account.move` |
| **Salesforce** (`SALESFORCE`) | Bearer | `/services/data/v<ver>/` | Read-only queries; specify fields (`select`) | `Account`, `Order`, `Product2`, `Contract` |
| **Oracle Fusion** (`ORACLE_FUSION`) | Basic or Bearer | `/fscmRestApi/resources/<ver>/` | Requires business key fields (`keyFields`) | `invoices`, `purchaseOrders`, `suppliers` |
| **Oracle EBS 12.2** (`ORACLE_EBS`) | Basic | `/webservices/rest/<alias>/` | Interface tables/views; requires `keyFields` | `RA_INTERFACE_LINES_ALL`, `AP_INVOICES_INTERFACE` |
| **JD Edwards** (`JD_EDWARDS`) | Basic or AIS JWT | `/jderest/v2/dataservice/table/` | Bounded table sample; requires `keyFields` | `F0101`, `F4101`, `F4301`, `F0411` |
| **Infor Mongoose** (`INFOR_MONGOOSE`) | Bearer (ION) | `/IDORequestService/ido/` | Requires `tenant`, `select`, and `keyFields` | `SLItems`, `SLVendors`, `SLPos`, `UserNames` |
| **Acumatica** (`ACUMATICA`) | Bearer | `/entity/<endpoint>/<ver>/` | Contract-based REST; requires `keyFields` | `Customer`, `Vendor`, `StockItem`, `Bill` |

## 1. Save Your Read-Only ERP Login Privately (`krucible erp auth`)

Credentials are encrypted locally on your own machine and referenced only by a friendly connection name. Passwords and API tokens never appear in chat, briefs, or logs.

```bash
# Guided interactive setup
krucible erp auth

# Examples (reading the secret from an environment variable or private file)
krucible erp auth --name odoo-prod --source-type ODOO \
  --service-root https://erp.example.com/json/2/ \
  --tenant acme_prod --secret-from-env ODOO_API_KEY

krucible erp auth --name sap-reader --source-type SAP_NETWEAVER \
  --service-root https://sap.example.com/sap/opu/odata/sap/ZORDERS_SRV/ \
  --username reporting --secret-file /private/path/sap-password

# View, check, or remove saved connections
krucible erp list
krucible erp status --source-type ODOO --name odoo-prod
krucible erp remove --source-type ODOO --name odoo-prod --yes
```

*(Prefer a visual screen? You can also configure and test ERP connections in Contextual Intelligence `:8083` → `/#/fact-sheets` → **Sources → Connector**.)*

## 2. Preview & Pull Records Into Your Workspace (`/krucible-erp`)

Inside `krucible web` or `krucible chat`, run **`/krucible-erp`** and describe what you need in plain English:

> *"Plan a read-only pull from connection `odoo-prod` for up to 200 products (`default_code`, `name`, `list_price`, `standard_price`) so I can cross-check them against our Q4 supplier price workbook."*

Before fetching anything, Krucible checks that your connection settings, required fields, and record limits are valid so you never accidentally pull an unbounded table or run into mid-sync errors.

Every pulled ERP record lands in your local workspace with its original ERP record ID preserved — ready to reconcile directly against local Excel workbooks, vendor PDFs, emails, and Obsidian notes with full **`SUPPORTED`**, **`REFUTED`**, or **`UNKNOWN`** citations.

Ready-to-adapt starter templates for all 11 ERPs ship in [`integrations/erp/erp-crawl-presets.json`](https://github.com/GetKompile/Krucible/blob/main/integrations/erp/erp-crawl-presets.json) and inside your local `~/.krucible` installation under `share/krucible/integrations/erp/`.

- **Walkthrough:** [Playbook 4: Live Read-Only ERP Reconciliation →](/playbooks/erp-live-reconciliation)
- **Technical reference:** [27 Bundled MCP Tools & HTTP API →](/reference/mcp-tools)
