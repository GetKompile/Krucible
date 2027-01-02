# Read-Only Team Chat (Slack & Discord)

Operations, merchandising, finance, and warehouse managers constantly ping analysts in Slack or Discord with the same recurring questions: *"Which warehouse has this SKU?"*, *"Why is this invoice on hold?"*, or *"Is this bundle cleared to ship?"*

Krucible's built-in **read-only team chat agent** (`krucible-ops-channel`) lets teammates ask those questions directly in allowlisted Slack or Discord channels — getting cited **`SUPPORTED`**, **`REFUTED`**, or **`UNKNOWN`** answers while keeping your source files, ERP logins, and approval decisions strictly locked down.

---

## What Teammates Can and Cannot Do in Chat

- **Allowed (read-only lookup & verification):** Search your cleaned catalog and evidence base, verify claims with exact row/page citations, inspect why an item is flagged, and report open conflicts or missing approvals.
- **Blocked by design:** No shell access, no reading or editing files on your machine, no access to ERP logins, no running new pulls, and no resolving or overwriting conflicts from chat.
- **Analysts stay in control:** Uploading new spreadsheets, pulling fresh ERP snapshots, resolving conflicts, and exporting decision briefs happen only inside your own `krucible web`, `krucible chat`, or Visual Catalog Explorer (`krucible ci`).

---

## Connecting Your Slack or Discord Channel

1. Open the **Chat Channels** page inside `krucible web`.
2. Select the pre-configured **`krucible-ops-channel`** read-only agent and connect your allowlisted Slack or Discord channel.
3. Teammates can immediately ask grounded questions such as:

> *"Is HolidayBox-12 cleared to ship from WH-NE-02 today?"*
> *"Why is Invoice INV-8841 on payment hold, and what paperwork is missing?"*

- **For Developers:** Looking for the exact tool allowlist/denylist policy and channel build flags? See [For Developers](/developers/) and [Pre-Done Decisions & Spin Design](/concepts/pre-done-decisions).
