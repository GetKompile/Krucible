# Krucible 11-ERP Connector Presets

Krucible pairs with Kompile's folder-local Camel HTTP 4.4.0 ERP crawler (`kompile-source-erp`) to ingest read-only operational collections from all **11 supported ERP profiles** directly into Krucible's `.kgraph`:

`SAP_NETWEAVER` · `ODATA` · `DYNAMICS365` · `NETSUITE` · `ODOO` · `SALESFORCE` · `ORACLE_FUSION` · `ORACLE_EBS` · `JD_EDWARDS` · `INFOR_MONGOOSE` · `ACUMATICA`

## Quick Setup (Zero Secrets in Config)

```bash
# Interactive credential wizard (stored in owner-private CredentialStore)
krucible erp auth

# Example: Odoo 19 JSON-2
krucible erp auth --name prod --source-type ODOO \
  --service-root https://erp.example.com/json/2/ \
  --tenant acme_prod --secret-from-env ODOO_API_KEY

# Example: SAP NetWeaver Gateway OData V2 (Basic auth)
krucible erp auth --name sap-reader --source-type SAP_NETWEAVER \
  --service-root https://sap.example.com/sap/opu/odata/sap/ZORDERS_SRV/ \
  --username reporting --secret-file /private/path/sap-password

# Inspect saved connections
krucible erp list
```

See `erp-crawl-presets.json` for ready-to-adapt `crawl_documents` envelopes for all 11 ERPs, or run `/krucible-erp` inside `krucible chat` / `krucible web`.
