#!/usr/bin/env bash
# Build the self-contained portable JBang / any-platform JVM distribution for Krucible Harness.
# Bundles Kompile's public cli-harness-any runtime, Krucible MCP server + deps, analyst role/skills,
# zero-Angular Decision & Proof Trace panels, and Obsidian Decision Vault plugin in one archive.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
VARIANT="harness-any"
VERSION=""
OUTPUT_DIR="${ROOT}/target/dist"
KOMPILE_VERSION="${KRUCIBLE_KOMPILE_VERSION:-0.1.0-rc.3}"
KOMPILE_REPO="${KRUCIBLE_KOMPILE_REPO:-GetKompile/kompile}"
KOMPILE_ZIP=""
KOMPILE_HOME="${KRUCIBLE_KOMPILE_HOME:-}"
SKIP_TESTS=false
SKIP_FRONTEND=false
SKIP_MAVEN=false

usage() {
    cat <<'USAGE'
Usage: ./build-dist.sh [any|harness-any] [OPTIONS]

Options:
  --version VERSION          Version embedded in archives and VERSION metadata (default: root pom.xml version)
  --output-dir DIR           Directory for built archives and .sha256 checksums (default: target/dist)
  --kompile-version VERSION  Public GetKompile/kompile release version to bundle (default: 0.1.0-rc.3)
  --kompile-zip PATH         Use a pre-downloaded kompile-dist-*-cli-harness-any.zip instead of downloading
  --kompile-home DIR         Do not bundle Kompile: build for the installed Kompile at DIR (e.g. ~/.kompile).
                             For local installs; the launcher resolves that engine at run time.
  --skip-tests               Skip frontend and Maven unit tests during packaging
  --skip-frontend            Reuse already-built frontend/apps/krucible-decision-panels/dist assets
  --skip-maven               Reuse already-built krucible-mcp-server/target JARs
  -h, --help                 Show this help
USAGE
}

while [ "$#" -gt 0 ]; do
    case "$1" in
        any|harness-any|jbang) VARIANT="harness-any"; shift ;;
        --version) VERSION="${2:?--version requires a value}"; shift 2 ;;
        --version=*) VERSION="${1#*=}"; shift ;;
        --output-dir) OUTPUT_DIR="${2:?--output-dir requires a value}"; shift 2 ;;
        --output-dir=*) OUTPUT_DIR="${1#*=}"; shift ;;
        --kompile-version) KOMPILE_VERSION="${2:?--kompile-version requires a value}"; shift 2 ;;
        --kompile-version=*) KOMPILE_VERSION="${1#*=}"; shift ;;
        --kompile-zip) KOMPILE_ZIP="${2:?--kompile-zip requires a value}"; shift 2 ;;
        --kompile-zip=*) KOMPILE_ZIP="${1#*=}"; shift ;;
        --kompile-home) KOMPILE_HOME="${2:?--kompile-home requires a value}"; shift 2 ;;
        --kompile-home=*) KOMPILE_HOME="${1#*=}"; shift ;;
        --skip-tests) SKIP_TESTS=true; shift ;;
        --skip-frontend) SKIP_FRONTEND=true; shift ;;
        --skip-maven) SKIP_MAVEN=true; shift ;;
        -h|--help) usage; exit 0 ;;
        *) echo "error: unsupported argument: $1" >&2; usage >&2; exit 2 ;;
    esac
done

if [ -z "${VERSION}" ]; then
    VERSION="$(python3 -c 'import xml.etree.ElementTree as ET, sys; root=ET.parse(sys.argv[1]).getroot(); ns={"m":"http://maven.apache.org/POM/4.0.0"}; print(root.findtext("m:version", namespaces=ns).strip())' "${ROOT}/pom.xml")"
fi

if [[ ! "${VERSION}" =~ ^[A-Za-z0-9][A-Za-z0-9._-]*$ ]]; then
    echo "error: invalid version: ${VERSION}" >&2
    exit 2
fi

BUNDLE_KOMPILE=true
if [ -n "${KOMPILE_HOME}" ]; then
    if [ -n "${KOMPILE_ZIP}" ]; then
        echo "error: --kompile-home cannot be combined with --kompile-zip" >&2
        exit 2
    fi
    KOMPILE_HOME="$(cd "${KOMPILE_HOME}" 2>/dev/null && pwd || true)"
    if [ -z "${KOMPILE_HOME}" ] || [ ! -x "${KOMPILE_HOME}/bin/kompile" ]; then
        echo "error: --kompile-home must be a Kompile installation containing bin/kompile" >&2
        exit 1
    fi
    BUNDLE_KOMPILE=false
    KOMPILE_VERSION="installed"
fi

if [ "${BUNDLE_KOMPILE}" = "true" ]; then
    echo "==> Building self-contained Krucible Harness (${VARIANT}) version=${VERSION} (bundling Kompile ${KOMPILE_VERSION})"
else
    echo "==> Building Krucible Harness (${VARIANT}) version=${VERSION} for installed Kompile at ${KOMPILE_HOME}"
fi

# 1. Resolve & SHA-256 verify public Kompile cli-harness-any runtime
if [ "${BUNDLE_KOMPILE}" = "true" ]; then
    if [ -z "${KOMPILE_ZIP}" ]; then
        CACHE_DIR="${KRUCIBLE_BUILD_CACHE_DIR:-${RUNNER_TEMP:-${HOME}/.cache/krucible-build}/kompile}"
        mkdir -p "${CACHE_DIR}"
        KOMPILE_ASSET="kompile-dist-${KOMPILE_VERSION}-cli-harness-any.zip"
        KOMPILE_ZIP="${CACHE_DIR}/${KOMPILE_ASSET}"
        KOMPILE_SHA="${KOMPILE_ZIP}.sha256"
        KOMPILE_URL="https://github.com/${KOMPILE_REPO}/releases/download/v${KOMPILE_VERSION}/${KOMPILE_ASSET}"
        if [ ! -f "${KOMPILE_ZIP}" ] || [ ! -f "${KOMPILE_SHA}" ]; then
            echo "==> Downloading public Kompile runtime ${KOMPILE_ASSET}..."
            curl -fsSL -o "${KOMPILE_ZIP}.part" "${KOMPILE_URL}"
            curl -fsSL -o "${KOMPILE_SHA}.part" "${KOMPILE_URL}.sha256"
            mv "${KOMPILE_ZIP}.part" "${KOMPILE_ZIP}"
            mv "${KOMPILE_SHA}.part" "${KOMPILE_SHA}"
        fi
        (cd "${CACHE_DIR}" && sha256sum -c "$(basename "${KOMPILE_SHA}")")
    elif [ ! -f "${KOMPILE_ZIP}" ]; then
        echo "error: --kompile-zip not found: ${KOMPILE_ZIP}" >&2
        exit 1
    fi
fi

# 2. Build zero-Angular frontend SDK + Decision Panels
if [ "${SKIP_FRONTEND}" != "true" ]; then
    if [ ! -d "${ROOT}/frontend/node_modules" ] || [ "${CI:-}" = "true" ]; then
        npm --prefix "${ROOT}/frontend" ci --no-audit --no-fund
    fi
    if [ "${SKIP_TESTS}" = "true" ]; then
        npm --prefix "${ROOT}/frontend" run build
    else
        npm --prefix "${ROOT}/frontend" test
    fi
fi

PANELS_DIST="${ROOT}/frontend/apps/krucible-decision-panels/dist"
for req in "${PANELS_DIST}/index.html" "${PANELS_DIST}/main.js" "${PANELS_DIST}/styles.css"; do
    if [ ! -f "${req}" ]; then
        echo "error: missing built web panel asset: ${req}" >&2
        exit 1
    fi
done

# 3. Package Obsidian Decision Vault plugin & run launcher boundary tests
python3 "${ROOT}/tools/release/package-obsidian-plugin.py" "${OUTPUT_DIR}/obsidian"
if [ "${SKIP_TESTS}" != "true" ]; then
    python3 "${ROOT}/tools/release/test_launcher_artifact_boundary.py" -v
fi

# 4. Build Krucible MCP Server + pure-Java dependencies
if [ "${SKIP_MAVEN}" != "true" ]; then
    MVN_BIN="${MVN_BIN:-mvn}"
    if ! command -v "${MVN_BIN}" >/dev/null 2>&1 && [ -x "/home/agibsonccc/dev-apps/mvn/bin/mvn" ]; then
        MVN_BIN="/home/agibsonccc/dev-apps/mvn/bin/mvn"
    fi
    MVN_ARGS=(-B -ntp -pl krucible-mcp-server -am package)
    if [ "${SKIP_TESTS}" = "true" ]; then
        MVN_ARGS+=(-DskipTests)
    fi
    (cd "${ROOT}" && "${MVN_BIN}" "${MVN_ARGS[@]}")
fi

shopt -s nullglob
launcher_candidates=("${ROOT}"/krucible-mcp-server/target/krucible-mcp-server-*.jar)
shopt -u nullglob
LAUNCHER_JAR=""
for candidate in "${launcher_candidates[@]}"; do
    case "$(basename "${candidate}")" in
        original-*|*-sources.jar|*-javadoc.jar|*-tests.jar) continue ;;
    esac
    LAUNCHER_JAR="${candidate}"
    break
done
if [ -z "${LAUNCHER_JAR}" ] || [ ! -f "${LAUNCHER_JAR}" ]; then
    echo "error: missing built krucible-mcp-server JAR under krucible-mcp-server/target" >&2
    exit 1
fi
LIBS_DIR="${ROOT}/krucible-mcp-server/target/libs"
if [ ! -d "${LIBS_DIR}" ]; then
    echo "error: missing krucible-mcp-server runtime libs directory: ${LIBS_DIR}" >&2
    exit 1
fi

# 5. Stage portable distribution tree
BASE="krucible-harness-${VERSION}-any"
STAGE_PARENT="${OUTPUT_DIR}/.staging"
STAGE_ROOT="${STAGE_PARENT}/${BASE}"
rm -rf "${STAGE_ROOT}"
mkdir -p "${OUTPUT_DIR}" \
    "${STAGE_ROOT}/bin" \
    "${STAGE_ROOT}/libexec" \
    "${STAGE_ROOT}/jbang" \
    "${STAGE_ROOT}/lib/deps" \
    "${STAGE_ROOT}/share/krucible/harness/.kompile/roles" \
    "${STAGE_ROOT}/share/krucible/harness/.kompile/skills" \
    "${STAGE_ROOT}/share/krucible/harness/.kompile/agents" \
    "${STAGE_ROOT}/share/krucible/harness/.web" \
    "${STAGE_ROOT}/share/krucible/integrations/obsidian/krucible-obsidian-bridge" \
    "${STAGE_ROOT}/share/krucible/integrations/erp" \
    "${STAGE_ROOT}/share/krucible/integrations/mcp-clients" \
    "${STAGE_ROOT}/share/krucible/config" \
    "${STAGE_ROOT}/share/krucible/spin"

KOMPILE_LIB_DIR=""
if [ "${BUNDLE_KOMPILE}" = "true" ]; then
    mkdir -p "${STAGE_ROOT}/runtime/kompile"
    python3 - "${KOMPILE_ZIP}" "${STAGE_ROOT}/runtime/kompile" <<'PY'
import os, sys, zipfile
from pathlib import Path
src, dst = Path(sys.argv[1]), Path(sys.argv[2]).resolve()
with zipfile.ZipFile(src) as zf:
    names = [i.filename for i in zf.infolist() if i.filename.strip('/')]
    prefix = names[0].split('/')[0] + '/' if names and all(n.startswith(names[0].split('/')[0] + '/') for n in names) else ''
    for info in zf.infolist():
        rel = info.filename[len(prefix):] if prefix and info.filename.startswith(prefix) else info.filename
        if not rel:
            continue
        target = (dst / rel).resolve()
        if not str(target).startswith(str(dst)):
            raise SystemExit(f"error: blocked unsafe kompile zip entry: {info.filename}")
        if info.is_dir():
            target.mkdir(parents=True, exist_ok=True)
        else:
            target.parent.mkdir(parents=True, exist_ok=True)
            with zf.open(info) as rf, open(target, "wb") as wf:
                wf.write(rf.read())
            mode = (info.external_attr >> 16) & 0o777
            if mode:
                os.chmod(target, mode)
PY
    KOMPILE_LIB_DIR="${STAGE_ROOT}/runtime/kompile/lib"
else
    KOMPILE_LIB_DIR="${KOMPILE_HOME}/lib"
fi

cp "${ROOT}/krucible-mcp-server/krucible" "${STAGE_ROOT}/bin/krucible"
cp "${ROOT}/krucible-mcp-server/krucible-server.cmd" "${STAGE_ROOT}/bin/krucible-server.cmd"
cp "${ROOT}/krucible-mcp-server/start-mcp-server.sh" "${STAGE_ROOT}/libexec/krucible-server"
cp "${ROOT}/krucible-mcp-server/install.sh" "${STAGE_ROOT}/install.sh"
chmod 755 "${STAGE_ROOT}/bin/krucible" "${STAGE_ROOT}/libexec/krucible-server" "${STAGE_ROOT}/install.sh"

cp "${LAUNCHER_JAR}" "${STAGE_ROOT}/lib/krucible-mcp-server.jar"
cp "${LIBS_DIR}"/*.jar "${STAGE_ROOT}/lib/deps/"
cp "${ROOT}/jbang-catalog.json" "${STAGE_ROOT}/jbang-catalog.json"
cp "${ROOT}/jbang/Krucible.java" "${STAGE_ROOT}/jbang/Krucible.java"
cp "${ROOT}/LICENSE" "${STAGE_ROOT}/LICENSE"
cp "${ROOT}/README.md" "${STAGE_ROOT}/README.md"

printf '%s\n' "${VERSION}" > "${STAGE_ROOT}/share/krucible/VERSION"
cp "${ROOT}/krucible-mcp-server/src/main/spin/components.json" "${STAGE_ROOT}/share/krucible/spin/components.json"
cp "${ROOT}/krucible-mcp-server/src/main/harness/.mcp.json" "${STAGE_ROOT}/share/krucible/harness/.mcp.json"
cp "${ROOT}/krucible-mcp-server/src/main/harness/product-mcp.json" "${STAGE_ROOT}/share/krucible/harness/product-mcp.json"
cp "${ROOT}/krucible-mcp-server/src/main/harness/product-chat-policy.json" "${STAGE_ROOT}/share/krucible/harness/product-chat-policy.json"
cp "${ROOT}/krucible-mcp-server/src/main/harness/AGENTS.md" "${STAGE_ROOT}/share/krucible/harness/AGENTS.md"
cp "${ROOT}/krucible-mcp-server/src/main/harness/.kompile/roles/krucible-analyst.md" "${STAGE_ROOT}/share/krucible/harness/.kompile/roles/krucible-analyst.md"
cp "${ROOT}/krucible-mcp-server/src/main/harness/.kompile/agents/krucible-ops-channel.md" "${STAGE_ROOT}/share/krucible/harness/.kompile/agents/krucible-ops-channel.md"
cp "${ROOT}/krucible-mcp-server/src/main/harness/.kompile/skills"/krucible-*.md "${STAGE_ROOT}/share/krucible/harness/.kompile/skills/"

if [ -d "${KOMPILE_LIB_DIR}" ] && python3 "${ROOT}/tools/release/kompile_capabilities.py" product-channels "${KOMPILE_LIB_DIR}"; then
    python3 - "${STAGE_ROOT}/share/krucible/harness/product-chat-policy.json" \
        "${ROOT}/krucible-mcp-server/src/main/harness/product-chat-channels.json" <<'PY'
import json, sys
from pathlib import Path
policy_path, channels_path = Path(sys.argv[1]), Path(sys.argv[2])
policy = json.loads(policy_path.read_text(encoding="utf-8"))
channels = json.loads(channels_path.read_text(encoding="utf-8"))
if "channels" in policy:
    raise SystemExit("error: source product-chat-policy.json must not declare channels; use product-chat-channels.json")
staged = {}
for k, v in policy.items():
    staged[k] = v
    if k == "mcpServers":
        staged["channels"] = channels
staged.setdefault("channels", channels)
policy_path.write_text(json.dumps(staged, indent=2) + "\n", encoding="utf-8")
PY
    echo "==> Targeted Kompile supports product-host channels: enabled Chat Channels in product-chat-policy.json"
else
    echo "==> Targeted Kompile lacks product-host channels: product-chat-policy.json ships without channels"
fi

cp "${PANELS_DIST}/index.html" "${PANELS_DIST}/main.js" "${PANELS_DIST}/styles.css" \
    "${STAGE_ROOT}/share/krucible/harness/.web/"
cp -a "${ROOT}/integrations/obsidian/krucible-obsidian-bridge/." \
    "${STAGE_ROOT}/share/krucible/integrations/obsidian/krucible-obsidian-bridge/"
cp -a "${ROOT}/integrations/erp/." \
    "${STAGE_ROOT}/share/krucible/integrations/erp/"
cp -a "${ROOT}/integrations/mcp-clients/." \
    "${STAGE_ROOT}/share/krucible/integrations/mcp-clients/"
cp "${ROOT}/krucible-mcp-server/src/main/config"/*.json \
    "${STAGE_ROOT}/share/krucible/config/"

# 6. Create release archives & checksums
MAIN_ZIP="${OUTPUT_DIR}/${BASE}.zip"
LATEST_ZIP="${OUTPUT_DIR}/krucible-harness-any.zip"
PANELS_ZIP="${OUTPUT_DIR}/krucible-decision-panels.zip"
OBSIDIAN_ZIP="${OUTPUT_DIR}/krucible-obsidian-bridge.zip"
OUT_JAR="${OUTPUT_DIR}/krucible-mcp-server.jar"

rm -f "${MAIN_ZIP}" "${LATEST_ZIP}" "${PANELS_ZIP}" "${OBSIDIAN_ZIP}" "${OUT_JAR}" "${OUTPUT_DIR}"/*.sha256

python3 - "${STAGE_PARENT}" "${BASE}" "${MAIN_ZIP}" "${PANELS_DIST}" "${PANELS_ZIP}" <<'PY'
import os, sys, zipfile
from pathlib import Path

stage_parent, base, main_zip, panels_dist, panels_zip = sys.argv[1:6]
root = Path(stage_parent) / base
with zipfile.ZipFile(main_zip, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as zf:
    for p in sorted(root.rglob("*")):
        if p.is_dir():
            continue
        arc = f"{base}/{p.relative_to(root).as_posix()}"
        info = zipfile.ZipInfo(arc, date_time=(2026, 1, 1, 0, 0, 0))
        info.compress_type = zipfile.ZIP_DEFLATED
        mode = 0o755 if os.access(p, os.X_OK) else 0o644
        info.external_attr = (mode & 0xFFFF) << 16
        zf.writestr(info, p.read_bytes())

pdist = Path(panels_dist)
with zipfile.ZipFile(panels_zip, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as zf:
    for p in sorted(pdist.rglob("*")):
        if p.is_dir():
            continue
        arc = p.relative_to(pdist).as_posix()
        info = zipfile.ZipInfo(arc, date_time=(2026, 1, 1, 0, 0, 0))
        info.compress_type = zipfile.ZIP_DEFLATED
        info.external_attr = (0o644 & 0xFFFF) << 16
        zf.writestr(info, p.read_bytes())
PY

cp "${MAIN_ZIP}" "${LATEST_ZIP}"
cp "${OUTPUT_DIR}/obsidian/krucible-obsidian-bridge.zip" "${OBSIDIAN_ZIP}"
cp "${LAUNCHER_JAR}" "${OUT_JAR}"
rm -rf "${OUTPUT_DIR}/obsidian" "${STAGE_PARENT}"

(
    cd "${OUTPUT_DIR}"
    for f in "${BASE}.zip" "krucible-harness-any.zip" "krucible-decision-panels.zip" "krucible-obsidian-bridge.zip" "krucible-mcp-server.jar"; do
        sha256sum "${f}" > "${f}.sha256"
    done
)

# 7. Verify built distribution archive
VERIFY_ARGS=("${MAIN_ZIP}")
if [ "${BUNDLE_KOMPILE}" != "true" ]; then
    VERIFY_ARGS+=(--no-bundled-kompile)
fi
python3 "${ROOT}/tools/release/verify-dist-any.py" "${VERIFY_ARGS[@]}"

echo "==> Built Krucible Harness distribution in ${OUTPUT_DIR}"
ls -lh "${OUTPUT_DIR}"
