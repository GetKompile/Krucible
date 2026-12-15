# Installation, Builds & Spin Packaging

Krucible Harness (`GetKompile/krucible-harness`) is a **100% self-contained** standalone repository built on the same isolated Kompile spin pattern as **Elthoria**.

## 1. One-Command Install (`~/.krucible`)

```bash
# macOS & Linux
curl -fsSL https://raw.githubusercontent.com/GetKompile/krucible-harness/main/install.sh | bash

# Pin a version or prerelease channel
curl -fsSL https://raw.githubusercontent.com/GetKompile/krucible-harness/main/install.sh | bash -s -- --channel prerelease
```

```powershell
# Windows (PowerShell)
irm https://raw.githubusercontent.com/GetKompile/krucible-harness/main/install.ps1 | iex
```

Or run via **JBang** on any platform:

```bash
jbang app install krucible@GetKompile/krucible-harness
```

## 2. Build & Test From Source

No sibling `kompile` checkout is required to compile or test Krucible's Java modules, zero-Angular web panels, Obsidian plugin, or VitePress docs:

```bash
# 1. Build and test Java domain engine + MCP server (21 bundled tools)
mvn test
mvn -pl krucible-mcp-server -am package

# 2. Build and test zero-Angular Decision Panels + Obsidian ACP client
npm --prefix frontend ci
npm --prefix frontend test

# 3. Package Obsidian plugin + build VitePress site
npm --prefix docs ci
npm --prefix docs run build

# 4. Run launcher & artifact boundary verification tests
python3 tools/release/test_launcher_artifact_boundary.py -v
```

## 3. Build the Self-Contained Distribution (`./build-dist.sh any`)

```bash
# Self-contained release archive (downloads & SHA-256 verifies Kompile cli-harness-any)
./build-dist.sh any

# Local development build targeting your installed ~/.kompile (does not re-bundle Kompile)
./build-dist.sh any --kompile-home ~/.kompile
```

`build-dist.sh` probes the target Kompile runtime with `tools/release/kompile_capabilities.py`: product-host **Chat Channels** (`product-chat-channels.json`) are injected into `product-chat-policy.json` only when both the CLI and web harness parsers support them.
