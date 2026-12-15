# Walkthrough 4: Live Read-Only ERP Reconciliation

**Domain:** Cross-System ERP + Local Spreadsheets & PDFs  
**Supported ERPs:** All **11** Kompile read-only ERP connectors (`SAP_NETWEAVER`, `ODATA`, `DYNAMICS365`, `NETSUITE`, `ODOO`, `SALESFORCE`, `ORACLE_FUSION`, `ORACLE_EBS`, `JD_EDWARDS`, `INFOR_MONGOOSE`, `ACUMATICA`).

This walkthrough shows how to pull bounded, read-only records from an enterprise ERP and reconcile them against messy local Excel workbooks and vendor PDFs inside one local `.kgraph` workspace.

---

## Security Boundary First

- **Read-only by construction:** Every connector performs bounded GET/query extraction only — Krucible never writes back to your ERP.
- **Zero secrets in chat or logs:** Credentials live exclusively in your owner-private credential store under `~/.krucible` and are referenced by `connectionName`.
- **Fail-closed validation:** `krucible` validates required URLs, tenant/realm/account IDs, and connection names before launching any crawl.

---

## Step 1: Discover Your ERP Profile

In `krucible web`, open the **ERP Connectors (11)** panel — or in `krucible chat`, run `/krucible-erp`:

> *"List the available ERP connectors and show me the required parameters for NetSuite (or SAP NetWeaver)."*

Behind the scenes, Krucible calls `list_erp_profiles` and returns every connector's auth mode, required fields, and curated starter entities (purchase orders, invoices, goods receipts, inventory, suppliers).

---

## Step 2: Store Owner-Private Credentials Once

Run the interactive credential wizard in your terminal (never paste tokens into chat):

```bash
# Example: store a named read-only SAP NetWeaver or OData V4 connection
krucible erp auth --connection prod-sap-ro --type SAP_NETWEAVER

# Check configured ERP connections (never prints secret values)
krucible erp list
```

Need exact flags for your ERP? Ask Krucible in chat (`build_erp_auth_command`) or check **[11 Read-Only ERP Integrations](/analysts/erp-integrations)**.

---

## Step 3: Plan & Run a Bounded Read-Only Crawl

Ask Krucible to plan a dry-run crawl first (`plan_erp_crawl`) so you see the exact entity set and row cap before fetching:

> *"Plan a read-only ERP crawl using connection `prod-sap-ro` for open purchase orders and goods receipts, capped at 500 records."*

Once satisfied, execute the crawl with `/krucible-erp` (using the bundled `spreadsheets-and-erp` crawl preset) to ingest the ERP entities straight into your workspace's Fact Sheets and `.kgraph`.

---

## Step 4: Reconcile ERP Records Against Local Excel & PDFs

1. Drop your vendor price list (`.xlsx`) and scanned invoices (`.pdf`) into `data/input_documents/krucible/`.
2. Run `/krucible-ingest` — Krucible's pre-enabled **Excel Formula Graph**, **Tabula PDF Tables**, and **AUTO** scanned-PDF routing extract every table alongside your ERP records.
3. Run `/krucible-reconcile` to cluster vendor/SKU aliases across ERP + Excel and surface every price, quantity, or shipping-class conflict.
4. Run `/krucible-verify` and `/krucible-brief` to ship an auditable reconciliation report with exact ERP IDs and spreadsheet cell citations.

- **Full ERP Reference:** [11 Read-Only ERP Integrations →](/analysts/erp-integrations)
- **Spreadsheets & PDFs Guide:** [Excel, PDFs & Messy Tables →](/analysts/spreadsheets-and-pdfs)
