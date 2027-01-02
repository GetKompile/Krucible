# 11 Read-Only ERP Integrations

Krucible connects directly to **11 enterprise ERP platforms** in strict **read-only mode** — letting you pull live product and SKU masters, parts lists, purchase orders, invoices, suppliers, goods receipts, and inventory snapshots straight into your local workspace without cloud warehouse migrations or IT middleware projects.

---

## Supported ERP Platforms

| ERP System | Sign-In Style | Typical Records Analysts Pull |
| --- | --- | --- |
| **SAP NetWeaver** | Username & password | Products, purchase orders, supplier invoices, sales orders |
| **Standard OData Feeds** | Username/password or API token | Products, orders, invoices, vendors |
| **Microsoft Dynamics 365 F&O** | API token | Released products, vendors, customers, purchase orders |
| **Oracle NetSuite** | API token | Items, purchase orders, vendor bills, vendors, customers |
| **Odoo 19** | API token | Products & SKUs, partners/vendors, invoices & bills |
| **Salesforce** | API token | Products, accounts, orders, contracts |
| **Oracle Fusion Cloud** | Username/password or API token | Suppliers, purchase orders, invoices |
| **Oracle EBS 12.2** | Username & password | AP/AR invoice and order interface tables |
| **JD Edwards** | Username/password or token | Item master, supplier master, purchase orders, vouchers |
| **Infor Mongoose** | API token + tenant | Items, vendors, purchase orders |
| **Acumatica** | API token | Stock items, vendors, customers, bills |

*(Need exact REST URL suffixes, technical `sourceType` codes, or required key fields for your IT team? See the developer page **[ERP Endpoint & Auth Specifications →](/developers/erp-endpoints)**.)*

---

## Built-In Safety Guardrails

- **Strictly read-only:** Krucible only reads records — it never writes, edits, or posts anything back to your ERP.
- **Logins stay private on your own computer:** Credentials are saved locally under `~/.krucible` and referenced only by a friendly connection name. Passwords and API keys never appear in chat, exported briefs, or shared `.kgraph` files.
- **Bounded previews before pulling:** Before fetching anything, Krucible checks your connection settings, chosen fields, and row limits so you never accidentally pull an unbounded table.

---

## 1. Save Your Read-Only ERP Login Once

Run the interactive setup wizard in your terminal (never paste passwords or API tokens into chat):

```bash
# Guided interactive wizard — prompts you step by step
krucible erp auth

# View or remove saved connections anytime (never prints secret values)
krucible erp list
krucible erp remove --source-type ODOO --name odoo-prod --yes
```

*(Prefer a visual screen? You can also set up and test ERP connections inside the [Visual Catalog Explorer](/analysts/contextual-intelligence) via `krucible ci`.)*

---

## 2. Preview & Pull Records Into Your Workspace (`/krucible-erp`)

Inside `krucible web` or `krucible chat`, run **`/krucible-erp`** and describe what you want in plain English:

> *"Preview a read-only pull from `odoo-prod` for up to 200 products (SKU code, name, list price, and standard cost) so I can cross-check them against our Q4 supplier price workbook."*

Every pulled ERP record lands in your local workspace with its original ERP record ID preserved — ready to match directly against local Excel price books, parts CSVs, scanned PDFs, emails, and Obsidian notes with exact **`SUPPORTED`**, **`REFUTED`**, or **`UNKNOWN`** citations.

---

- **Step-by-step walkthrough:** [Playbook 4: Live Read-Only ERP Reconciliation →](/playbooks/erp-live-reconciliation)
- **For IT & Developers:** [ERP Endpoint & Auth Specifications →](/developers/erp-endpoints) · [28 Bundled MCP Tools & HTTP API →](/reference/mcp-tools)
