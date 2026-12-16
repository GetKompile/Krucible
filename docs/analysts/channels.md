# Read-Only Ops Channels (Slack & Discord)

Operations, finance, and warehouse managers constantly ping analysts in Slack or Discord with the same recurring questions: *"Why is this invoice on hold?"* or *"Is this bundle cleared to ship?"*

Krucible's built-in **read-only ops channel** (`krucible-ops-channel`) lets teammates ask those questions directly in allowlisted Slack or Discord channels — getting cited **`SUPPORTED`**, **`REFUTED`**, or **`UNKNOWN`** answers while keeping your source files, ERP credentials, and approval decisions strictly locked down.

## What Teammates Can and Cannot Do in Chat

- **Allowed (read-only lookup & verification):** Search the verified evidence base, verify claims with source citations, inspect why a record is flagged, and report open discrepancies or missing approvals.
- **Blocked by design:** No shell access, no file reads or writes, no ERP credential access, no running new crawls, and no editing or resolving conflicts from chat.
- **Analysts stay in control:** Uploading new documents, pulling fresh ERP snapshots, resolving discrepancies, and exporting decision briefs happen only inside the analyst's own `krucible web`, `krucible chat`, or Contextual Intelligence (`:8083`) workspace.

## Connecting Your Slack or Discord Channel

1. Open the **Chat Channels** page inside `krucible web`.
2. Select the pre-configured **`krucible-ops-channel`** read-only agent and connect your allowlisted Slack or Discord channel.
3. Teammates can immediately ask grounded operational questions such as:

> *"Is HolidayBox-12 cleared to ship from WH-NE-02 today?"*
> *"Why is Invoice INV-8841 on payment hold, and what paperwork is missing?"*

- **Looking for the exact allowlist/denylist tool policy and build flags?** See [For Developers](/developers/) and [Pre-Done Decisions & Spin Design](/concepts/pre-done-decisions).
