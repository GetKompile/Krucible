# Pre-Done Architectural Decisions & Spin Design

Following the same battle-tested spin architecture proven in **`elthoria-harness`**, Krucible locks in these architectural decisions up front so teams can push, release, and extend it cleanly from day one:

1. **Standalone Repository (Never a `kompile` Submodule):** Independent Git history, independent Maven reactor (`ai.kompile.krucible:krucible-parent`), independent GitHub Actions & Releases (`GetKompile/krucible-harness`).
2. **Isolated Install Home (`~/.krucible`):** Installing or upgrading Krucible never modifies `~/.kompile`, credentials, or coding workspaces. Atomic release switching lives under `~/.krucible/components/krucible/releases/`.
3. **Strict Process Boundary:** Kompile owns chat, auth, model routing, Enforcer/Judge, and `.kgraph`/crawl execution; `krucible-mcp-server` owns deterministic operational tools and runs as a child stdio MCP process (`KRUCIBLE_KOMPILE_HARNESS_CHILD=true`).
4. **Zero-Native-Binary Portable Distribution (`krucible-harness-any.zip`):** Pure Java 17 + zero-Angular esbuild web panels keep the release archive compact, platform-neutral, and runnable via `install.sh`, `install.ps1`, or JBang.
5. **Capability-Gated Spin Policy (`kompile_capabilities.py`):** Source `product-chat-policy.json` omits `channels`; `build-dist.sh` injects `product-chat-channels.json` only when the targeted Kompile runtime's CLI and web parsers both support product-host channels.
6. **Fail-Closed Verification Contract:** Claims resolve strictly to `SUPPORTED`, `REFUTED`, or `UNKNOWN`; conflicting source records are surfaced explicitly and never silently overwritten; missing approvals stay `UNKNOWN` with explicit `missingDataGaps`.
7. **Companion Plugin Pattern (`integrations/`):** External host plugins (starting with `krucible-obsidian-bridge` over ACP v1 + MCP client presets) are validated and deterministically packaged into `docs/public/` on every docs build and release.
