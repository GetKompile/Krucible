# Running Krucible Harness via JBang

Krucible ships a portable `jbang-catalog.json` so you can run the decision-support
workbench, terminal analyst, Contextual Intelligence (`:8083`), or standalone MCP
server on any OS/architecture with automatic Java 17+ provisioning:

```bash
# Install JBang once (https://www.jbang.dev/)
jbang app install krucible@GetKompile/krucible-harness

# Or run aliases directly:
jbang krucible-web@GetKompile/krucible-harness
jbang krucible-chat@GetKompile/krucible-harness
jbang krucible-ci@GetKompile/krucible-harness
jbang krucible-server@GetKompile/krucible-harness --transport stdio --port 0
```

By default, `jbang/Krucible.java` reuses any existing `~/.krucible/components/krucible/current`
installation or downloads and SHA-256 verifies `krucible-harness-any.zip` from
`https://github.com/GetKompile/krucible-harness/releases`.
