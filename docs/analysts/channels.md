# Read-Only Ops Channels (Slack & Discord)

Krucible ships a locked-down channel agent (**`krucible-ops-channel`**) configured via `product-chat-channels.json` so operations, finance, and logistics teams can verify claims directly from allowlisted Slack or Discord channels without exposing raw files, credentials, or mutation tools.

## How the Boundary Works

- **Allowed tools:** `mcp_tool_search`, `mcp_tool_call`, `knowledge_status`, `knowledge_search`, `rag_search`, `graph_search`, `graph_reason`, `graph_reasoning_query`, `ask_graph_verify`, `ask_graph_query`, `ask_graph_explain`.
- **Explicitly denied tools:** `bash`, `read`, `write`, `edit`, `patch`, `crawl_*`, `pipeline`, `process`, `browser`, `memory`.
- **Host-only mutations:** Conflict resolutions, Fact Sheet crawls, and vault exports can only happen locally via `krucible web`, `krucible chat`, or Contextual Intelligence (`:8083`).

## Enable in `krucible web`

When `build-dist.sh` targets a Kompile runtime with product-host channel support (`tools/release/kompile_capabilities.py`), `product-chat-policy.json` automatically enables the **Chat Channels** page with `defaultAgent: "krucible-ops-channel"`. Connect your allowlisted Slack or Discord channel there and ask questions like:

> *"Is HolidayBox-12 cleared to ship from WH-NE-02 today?"*
> *"Why is Invoice INV-8841 on payment hold?"*
