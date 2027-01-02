# Walkthrough 4: Reconciling Live ERP Data With Local Spreadsheets

**Audience:** Operations, Catalog, Finance, Supply Chain & ERP Analysts  
**Supported Platforms:** All **11** read-only ERP connectors (SAP NetWeaver, OData, Dynamics 365 F&O, NetSuite, Odoo, Salesforce, Oracle Fusion, Oracle EBS, JD Edwards, Infor Mongoose, and Acumatica).

This walkthrough shows how to pull a bounded, read-only snapshot of products/SKUs, purchase orders, invoices, or inventory from your ERP and cross-check it directly against messy local Excel workbooks and vendor PDFs.

---

## Built-In Safety Guardrails

- **Strictly read-only:** Krucible only reads records — it never writes, updates, or posts anything back to your ERP.
- **Credentials stay private on your machine:** Logins are saved locally under `~/.krucible` and referenced only by a friendly connection name; passwords and tokens never appear in chat or exported briefs.
- **Validated before pulling:** Krucible checks your connection settings, required fields, and record caps up front so you never accidentally pull an unbounded table.

---

## Step 1: Check Requirements for Your ERP

In `krucible web`, open the **ERP Connectors (11)** panel — or in `krucible chat`, run `/krucible-erp`:

> *"Show me the connection requirements and starter records available for NetSuite (or SAP NetWeaver)."*

Krucible shows the sign-in method, required fields, and common business records (purchase orders, invoices, goods receipts, inventory, vendors) for your ERP.

---

## Step 2: Save Your Read-Only Login Once

Run the interactive credential wizard in your terminal (never paste passwords or API keys into chat):

```bash
# Guided interactive wizard (prompts step by step for your ERP)
krucible erp auth

# Or specify a named SAP NetWeaver connection directly
krucible erp auth --name prod-sap-ro --source-type SAP_NETWEAVER

# List saved connections (never displays secret values)
krucible erp list
```

Need exact flags for your ERP? Ask in chat with `/krucible-erp` or check **[11 Read-Only ERP Integrations](/analysts/erp-integrations)**.

---

## Step 3: Preview & Pull a Bounded Snapshot

Ask Krucible to preview the pull first so you can verify the exact record types and row limit before fetching:

> *"Preview a read-only ERP pull using `prod-sap-ro` for open purchase orders and goods receipts, capped at 500 records."*

Once it looks right, run the pull with `/krucible-erp` (using the default `spreadsheets-and-erp` preset) to bring those ERP records straight into your local workspace with their original ERP IDs preserved.

---

## Step 4: Cross-Check ERP Records Against Local Excel & PDFs

1. Drop your supplier price workbook (`.xlsx`) and scanned invoices (`.pdf`) into `data/input_documents/krucible/`.
2. Run `/krucible-ingest` — Krucible reads Excel formulas, PDF tables, and scanned pages automatically alongside your ERP records.
3. Run `/krucible-reconcile` to match vendor and SKU name variations across ERP + Excel and surface every price, quantity, or shipping-class discrepancy side by side.
4. Run `/krucible-verify` and `/krucible-brief` to export an audit-ready reconciliation report citing exact ERP record IDs and spreadsheet cells.

- **Full ERP Reference:** [11 Read-Only ERP Integrations →](/analysts/erp-integrations)
- **Spreadsheets & PDFs Guide:** [Excel, PDFs & Messy Tables →](/analysts/spreadsheets-and-pdfs)
