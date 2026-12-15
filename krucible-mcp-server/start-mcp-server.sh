#!/usr/bin/env bash
# Standalone Krucible MCP server launcher used by the dedicated `krucible` harness.
set -euo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
MAIN="ai.kompile.krucible.mcp.KrucibleMcpServerApplication"

usage() {
    cat <<'USAGE'
Usage: krucible server [OPTIONS]

Options:
  --transport stdio|http   MCP transport mode (default: stdio)
  --port PORT              HTTP domain API port (default: 0 for ephemeral)
  --workspace DIR          Krucible workspace directory (default: current directory)
  --version                Print Krucible MCP server version and exit
  -h, --help               Show this help
USAGE
}

TRANSPORT="stdio"
PORT="0"
WORKSPACE="${KRUCIBLE_WORKSPACE:-$(pwd)}"
EXTRA_ARGS=()

while [ "$#" -gt 0 ]; do
    case "$1" in
        --transport)
            TRANSPORT="${2:?--transport requires a value}"
            shift 2
            ;;
        --transport=*)
            TRANSPORT="${1#*=}"
            shift
            ;;
        --port)
            PORT="${2:?--port requires a value}"
            shift 2
            ;;
        --port=*)
            PORT="${1#*=}"
            shift
            ;;
        --workspace)
            WORKSPACE="${2:?--workspace requires a value}"
            shift 2
            ;;
        --workspace=*)
            WORKSPACE="${1#*=}"
            shift
            ;;
        --version)
            EXTRA_ARGS+=("--version")
            shift
            ;;
        -h|--help)
            usage
            exit 0
            ;;
        *)
            EXTRA_ARGS+=("$1")
            shift
            ;;
    esac
done

JAVA_BIN="${KRUCIBLE_JAVA:-${JAVA_HOME:+$JAVA_HOME/bin/java}}"
JAVA_BIN="${JAVA_BIN:-java}"

resolve_classpath() {
    local dist_home="${KRUCIBLE_DIST_HOME:-}"
    if [ -n "$dist_home" ] && [ -f "$dist_home/lib/krucible-mcp-server.jar" ]; then
        printf '%s:%s' "$dist_home/lib/krucible-mcp-server.jar" "$dist_home/lib/deps/*"
        return 0
    fi
    # Installed dist layout: libexec/krucible-server -> ../lib/
    if [ -f "$HERE/../lib/krucible-mcp-server.jar" ]; then
        printf '%s:%s' "$HERE/../lib/krucible-mcp-server.jar" "$HERE/../lib/deps/*"
        return 0
    fi
    # Source checkout layout: krucible-mcp-server/start-mcp-server.sh -> target/
    local jar=""
    shopt -s nullglob
    for candidate in "$HERE"/target/krucible-mcp-server-*.jar; do
        case "$(basename "$candidate")" in
            original-*|*-sources.jar|*-javadoc.jar|*-tests.jar) continue ;;
        esac
        jar="$candidate"
        break
    done
    shopt -u nullglob
    if [ -n "$jar" ] && [ -d "$HERE/target/libs" ]; then
        printf '%s:%s' "$jar" "$HERE/target/libs/*"
        return 0
    fi
    echo "error: krucible-mcp-server JAR not found. Build with: mvn -pl krucible-mcp-server -am package" >&2
    return 1
}

CP="$(resolve_classpath)"
mkdir -p "$WORKSPACE"

exec "$JAVA_BIN" \
    -Dfile.encoding=UTF-8 \
    -Djava.awt.headless=true \
    -Duser.dir="$WORKSPACE" \
    -cp "$CP" \
    "$MAIN" \
    "--mcp.server.transport=$TRANSPORT" \
    "--server.port=$PORT" \
    "--workspace=$WORKSPACE" \
    "${EXTRA_ARGS[@]}"
