#!/usr/bin/env bash
# Install a staged Krucible distribution atomically into ~/.krucible (never modifying ~/.kompile).
set -euo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DIST_ROOT="${1:-$HERE}"
KRUCIBLE_ROOT="${KRUCIBLE_INSTALL_DIR:-$HOME/.krucible}"
KOMPILE_ROOT="${KOMPILE_INSTALL_DIR:-$HOME/.kompile}"

required=(
    "bin/krucible"
    "lib/krucible-mcp-server.jar"
    "libexec/krucible-server"
    "share/krucible/VERSION"
    "share/krucible/harness/.mcp.json"
    "share/krucible/harness/product-chat-policy.json"
    "share/krucible/harness/product-mcp.json"
    "share/krucible/harness/AGENTS.md"
    "share/krucible/harness/.kompile/roles/krucible-analyst.md"
    "share/krucible/harness/.kompile/agents/krucible-ops-channel.md"
    "share/krucible/harness/.kompile/skills/krucible-ingest.md"
    "share/krucible/harness/.kompile/skills/krucible-reconcile.md"
    "share/krucible/harness/.kompile/skills/krucible-verify.md"
    "share/krucible/harness/.kompile/skills/krucible-audit.md"
    "share/krucible/harness/.kompile/skills/krucible-brief.md"
    "share/krucible/harness/.kompile/skills/krucible-erp.md"
)

if [ -x "$DIST_ROOT/runtime/kompile/bin/kompile" ]; then
    KOMPILE_ROOT="$DIST_ROOT/runtime/kompile"
elif [ ! -x "$KOMPILE_ROOT/bin/kompile" ]; then
    echo "error: Kompile runtime not found (neither bundled in $DIST_ROOT/runtime/kompile nor at $KOMPILE_ROOT)" >&2
    echo "Build the self-contained distribution with ./build-dist.sh any, or set KOMPILE_INSTALL_DIR." >&2
    exit 1
fi

for relative in "${required[@]}"; do
    if [ ! -e "$DIST_ROOT/$relative" ]; then
        echo "error: incomplete Krucible distribution; missing $relative" >&2
        exit 1
    fi
done

"$DIST_ROOT/bin/krucible" verify-artifact "$DIST_ROOT/lib/krucible-mcp-server.jar"

version="$(tr -d '\r\n' < "$DIST_ROOT/share/krucible/VERSION")"
if [ -z "$version" ] || [[ "$version" == */* ]]; then
    echo "error: invalid Krucible distribution version: $version" >&2
    exit 1
fi

component_root="$KRUCIBLE_ROOT/components/krucible"
release_id="$version-$(date +%Y%m%d%H%M%S)-$$"
release_dir="$component_root/releases/$release_id"
mkdir -p "$release_dir" "$KRUCIBLE_ROOT/bin"

if cp --help 2>&1 | grep -q -- '--reflink'; then
    cp -a --reflink=auto "$DIST_ROOT/." "$release_dir/"
else
    cp -a "$DIST_ROOT/." "$release_dir/"
fi
chmod 755 "$release_dir/bin/krucible" "$release_dir/libexec/krucible-server"

KOMPILE_INSTALL_DIR="$KOMPILE_ROOT" KRUCIBLE_HOME="$KRUCIBLE_ROOT" \
    KRUCIBLE_DIST_HOME="$release_dir" "$release_dir/bin/krucible" doctor

current_tmp="$component_root/.current.$release_id"
binary_tmp="$KRUCIBLE_ROOT/bin/.krucible.$release_id"
ln -s "$release_dir" "$current_tmp"
python3 -c 'import os,sys; os.replace(sys.argv[1], sys.argv[2])' \
    "$current_tmp" "$component_root/current"
ln -s "../components/krucible/current/bin/krucible" "$binary_tmp"
python3 -c 'import os,sys; os.replace(sys.argv[1], sys.argv[2])' \
    "$binary_tmp" "$KRUCIBLE_ROOT/bin/krucible"

"$KRUCIBLE_ROOT/bin/krucible" doctor

echo "Installed Krucible $version"
echo "  component: $release_dir"
echo "  command:   $KRUCIBLE_ROOT/bin/krucible"
