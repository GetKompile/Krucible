# Key Concepts in Plain English

If you have ever tried to reconcile **10,000 SKUs**, **supplier price books**, **industrial parts lists**, or **bills of materials (BOMs)** across spreadsheets, PDFs, and ERP exports, you already understand the problems Krucible solves.

This 3-minute guide explains the few specialized terms you will see in Krucible — using everyday product catalog and parts examples — so nothing feels like mysterious jargon.

---

## 1. Source Folder *(Fact Sheet)*

A **Fact Sheet** is simply a project folder inside Krucible where you group all the messy files for one catalog, product line, or audit:

- Multi-tab Excel price sheets (`.xlsx`, `.xls`, `.xlsm`)
- CSV exports from a storefront, warehouse, or PLM/ERP system
- Supplier PDFs, spec sheets, invoices, and scanned compliance notices
- Emails or Obsidian notes with exceptions

Instead of merging everything into one giant master spreadsheet by hand, you drop the original files into a Fact Sheet and let Krucible keep track of where every single row and cell came from.

---

## 2. Name & Part Matching *(Alias Reconciliation)*

In real catalogs, the same part, product, or supplier almost always shows up under different spellings:

- `M6-20 SS Bolt` in a supplier price book vs. `Bolt M6x20 Stainless` in a BOM vs. `PART-88412` in a warehouse CSV
- `SKU-4410` vs. `Cab Sauv 750ml`
- `APEX IND. SUPP. LLC` on an invoice vs. `Apex Industrial Supply Inc` on a purchase order

Krucible compares punctuation, abbreviations, legal suffixes (`LLC`, `Inc`, `Ltd`), and formatting to group those variations under one clean item — showing you the match score so you can confirm or adjust it instead of writing fragile `VLOOKUP` or regex scripts.

---

## 3. Category Trees & Inherited Rules *(What "Ontology" Means Here)*

You may occasionally hear the word **ontology** in data tools. In Krucible, an ontology is simply a **shared family tree of product categories, part families, and business rules**.

Why does a tree beat a single "Category" column in Excel?

Suppose your catalog contains:
- `SKU-4410` — labeled only as `"Cab Sauv 750ml"` in a vendor CSV
- `SKU-9022` — labeled only as `"24V Li-Ion Impact Driver Kit"` in a merchant feed

Neither row explicitly mentions `"Age-Restricted"`, `"Cold-Chain"`, or `"No Air Freight"`. With a category tree:

```text
Product
 ├── Beverage → Wine → Red Wine ──► inherits "Age-Restricted (21+)"
 │                         └── SKU-4410 ("Cab Sauv 750ml")
 └── Electronics → Battery-Powered Tool ──► inherits "Lithium Battery / No Air Freight"
                                   └── SKU-9022 ("24V Li-Ion Impact Driver Kit")
```

- **One item can wear multiple hats:** A gift box can be a *Bundle*, *Red Wine*, *Age-Restricted*, and *Cold-Chain Required* all at once.
- **Rules carry upward automatically:** Asking *"Which holiday bundles contain any air-freight-restricted part?"* finds `SKU-9022` even though the bundle spreadsheet never wrote `"No Air Freight"`.
- **You never have to write schemas from scratch:** Krucible drafts an initial category tree from your spreadsheets and lets you review or edit it in plain tables.

---

## 4. Confidence Scores for Gray Areas *(What "Fuzzy Types" Means Here)*

Real operational data is rarely 100% black-and-white. Sometimes a supplier email *implies* a part needs special handling or a SKU is at fulfillment risk without an explicit yes/no code in the ERP.

Instead of forcing every item into rigid yes/no buckets — which hides borderline problems — Krucible attaches **percentage confidence scores** alongside crisp categories:

- Crisp category: `SKU`, `Bundle`, `Vendor`, `Part`
- Graded confidence score: `Cold-Chain Likely: 88%`, `Fulfillment Risk: 96%`, `Price Variance High: 94%`

That way, uncertain or high-risk SKUs float straight to the top of your review list instead of slipping through silently.

---

## 5. Side-by-Side Conflicts *(Why Nothing Gets Silently Overwritten)*

When two files disagree — for example, a legacy storefront CSV lists `SKU-4410` as `StandardShip` while a supplier's Q4 PDF bulletin requires `2-8C ColdChain` — most pipelines quietly keep whichever file loaded last.

Krucible does the opposite:
1. It preserves **both** values and opens a side-by-side **Conflict**.
2. You inspect both source rows, click **Accept** on the authoritative source, and add a short rationale.
3. Your decision is saved in the audit trail while the superseded value remains visible for reference.

---

## 6. Three Clear Verdicts & Citation Trails *(Proof Traces)*

When you ask Krucible a question across your catalog or invoices, it refuses to give vague, unverified summaries. Every claim resolves to one of three explicit verdicts:

| Verdict | What it means | Example |
| --- | --- | --- |
| **`SUPPORTED`** | The linked files and rules prove the claim with no unresolved contradiction | `HolidayBox-12` is at cold-chain fulfillment risk across 4 linked files |
| **`REFUTED`** | Authoritative records directly contradict the claim | Invoice `INV-8841` fails 3-way match because unit price and received quantity disagree with the PO and receipt |
| **`UNKNOWN`** | Key paperwork or approvals are missing, so Krucible refuses to guess | Order `ORD-7719` has an informal email waiver, but is missing the VP-signed addendum required by contract |

Alongside every verdict, Krucible displays a **Citation Trail** *(also called a proof trace)* showing the exact workbook, sheet, row, or PDF page behind each step — plus a concrete list of any missing documents needed to clear an `UNKNOWN` hold.

---

## 7. Portable Saved Catalog *(What a `.kgraph` File Is)*

Once Krucible reads your files, matches duplicate names, and links items to categories and rules, it saves everything into a single self-contained file on your machine with a **`.kgraph`** extension.

Think of a `.kgraph` file like a portable, queryable snapshot of your cleaned catalog and its source citations:
- It stays on your own computer — no cloud database or data warehouse migration required.
- You can copy or version it, test **"what-if"** changes safely without altering your baseline, or share it with a teammate.
- Even if you switch AI models later (for example, from Claude to ChatGPT or an offline local model), your cleaned catalog and citations stay intact.

---

## 8. Connecting Other AI Tools *(What "MCP" Means)*

If you work with developers or use AI assistants like Claude Code, Codex, or Cursor, you may see the acronym **MCP** *(Model Context Protocol)*.

In plain English, **MCP is a standard plug-in format that lets other AI tools ask Krucible for verified answers** — so a coding agent or internal bot can check whether a SKU is restricted or an invoice is approved without ever getting access to your raw spreadsheets or ERP passwords.

You don't need to know anything about MCP to use Krucible as an analyst. If a developer on your team wants to wire Krucible into other tools, point them to **[For Developers →](/developers/)**.

---

## Ready to Try It?

- **[How Krucible Works →](/how-it-works)** — see the 4-step daily workflow
- **[Start Here: Analyst Guide →](/analysts/)** — try a built-in SKU catalog case in under 3 minutes
- **[Excel, PDFs & Messy Tables →](/analysts/spreadsheets-and-pdfs)** — bring in your own spreadsheets and supplier PDFs
