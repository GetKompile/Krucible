#!/usr/bin/env bash
# ──────────────────────────────────────────────────────────────────────────────
# Krucible Harness Installer (macOS & Linux)
#
# Downloads, SHA-256-verifies, and installs the self-contained Krucible Harness
# distribution into ~/.krucible (never modifying ~/.kompile) and adds
# ~/.krucible/bin to your shell PATH.
#
# Usage:
#   curl -fsSL https://raw.githubusercontent.com/GetKompile/krucible-harness/main/install.sh | bash
#   curl -fsSL https://raw.githubusercontent.com/GetKompile/krucible-harness/main/install.sh | bash -s -- --channel prerelease
#   curl -fsSL https://raw.githubusercontent.com/GetKompile/krucible-harness/main/install.sh | bash -s -- --version 0.1.0
# ──────────────────────────────────────────────────────────────────────────────
set -euo pipefail

GITHUB_REPO="${KRUCIBLE_GITHUB_REPO:-GetKompile/krucible-harness}"
INSTALL_DIR="${KRUCIBLE_INSTALL_DIR:-$HOME/.krucible}"
VERSION="${KRUCIBLE_VERSION:-}"
CHANNEL="${KRUCIBLE_CHANNEL:-stable}"
BASE_URL="${KRUCIBLE_BASE_URL:-}"
NO_MODIFY_PATH=false

usage() {
    cat <<'USAGE'
Usage: install.sh [OPTIONS]

Options:
  --version VERSION     Install a specific version (e.g. 0.1.0)
  --channel CHANNEL     Release channel: stable or prerelease (default: stable)
  --stable              Alias for --channel stable
  --prerelease          Alias for --channel prerelease
  --dir DIR             Install root (default: ~/.krucible; never touches ~/.kompile)
  --url BASE_URL        Override download base URL (supports file:// for local testing)
  --no-modify-path      Do not edit shell profile files
  -h, --help            Show this help
USAGE
}

while [ "$#" -gt 0 ]; do
    case "$1" in
        --version) VERSION="${2:?--version requires a value}"; shift 2 ;;
        --version=*) VERSION="${1#*=}"; shift ;;
        --channel) CHANNEL="${2:?--channel requires a value}"; shift 2 ;;
        --channel=*) CHANNEL="${1#*=}"; shift ;;
        --stable) CHANNEL="stable"; shift ;;
        --prerelease) CHANNEL="prerelease"; shift ;;
        --dir) INSTALL_DIR="${2:?--dir requires a value}"; shift 2 ;;
        --dir=*) INSTALL_DIR="${1#*=}"; shift ;;
        --url) BASE_URL="${2:?--url requires a value}"; shift 2 ;;
        --url=*) BASE_URL="${1#*=}"; shift ;;
        --no-modify-path) NO_MODIFY_PATH=true; shift ;;
        -h|--help) usage; exit 0 ;;
        *) echo "error: unknown option: $1" >&2; usage >&2; exit 2 ;;
    esac
done

case "$CHANNEL" in
    stable|prerelease) ;;
    *) echo "error: unsupported channel '$CHANNEL' (expected stable or prerelease)" >&2; exit 2 ;;
esac

sha256_file() {
    if command -v sha256sum >/dev/null 2>&1; then
        sha256sum "$1" | awk '{print $1}'
    elif command -v shasum >/dev/null 2>&1; then
        shasum -a 256 "$1" | awk '{print $1}'
    else
        python3 -c 'import hashlib,sys; print(hashlib.sha256(open(sys.argv[1],"rb").read()).hexdigest())' "$1"
    fi
}

download_file() {
    local url="$1" dest="$2"
    if [[ "$url" == file://* ]]; then
        cp "${url#file://}" "$dest"
    else
        curl -fsSL -H "User-Agent: krucible-installer/1.0" -o "$dest" "$url"
    fi
}

resolve_version() {
    if [ -n "$VERSION" ]; then
        printf '%s' "${VERSION#v}"
        return 0
    fi
    local api_url="https://api.github.com/repos/${GITHUB_REPO}/releases?per_page=50"
    local auth_args=()
    if [ -n "${GITHUB_TOKEN:-${GH_TOKEN:-}}" ]; then
        auth_args=(-H "Authorization: Bearer ${GITHUB_TOKEN:-$GH_TOKEN}")
    fi
    local json
    json="$(curl -fsSL -H "Accept: application/vnd.github+json" -H "User-Agent: krucible-installer/1.0" "${auth_args[@]}" "$api_url")"
    python3 - "$CHANNEL" <<'PY' <<< "$json"
import json, re, sys
channel = sys.argv[1]
releases = json.load(sys.stdin)
pat = re.compile(r"^v?([0-9]+(?:\.[0-9]+)*(?:-[A-Za-z0-9][A-Za-z0-9._-]*)?)$")
for rel in releases:
    if rel.get("draft"):
        continue
    m = pat.match(str(rel.get("tag_name") or "").strip())
    if not m:
        continue
    ver = m.group(1)
    is_pre = bool(rel.get("prerelease")) or ("-" in ver)
    if channel == "stable" and is_pre:
        continue
    print(ver)
    sys.exit(0)
raise SystemExit(f"error: no Krucible Harness release found on channel '{channel}'. Try --channel prerelease or --version.")
PY
}

RESOLVED_VERSION="$(resolve_version)"
ARCHIVE_NAME="krucible-harness-${RESOLVED_VERSION}-any.zip"
if [ -n "$BASE_URL" ]; then
    DOWNLOAD_BASE="${BASE_URL%/}"
else
    DOWNLOAD_BASE="https://github.com/${GITHUB_REPO}/releases/download/v${RESOLVED_VERSION}"
fi

TMP_DIR="$(mktemp -d "${TMPDIR:-/tmp}/krucible-install.XXXXXX")"
trap 'rm -rf "$TMP_DIR"' EXIT

echo "==> Downloading Krucible Harness ${RESOLVED_VERSION}"
echo "  source: ${DOWNLOAD_BASE}/${ARCHIVE_NAME}"
download_file "${DOWNLOAD_BASE}/${ARCHIVE_NAME}" "${TMP_DIR}/${ARCHIVE_NAME}"
download_file "${DOWNLOAD_BASE}/${ARCHIVE_NAME}.sha256" "${TMP_DIR}/${ARCHIVE_NAME}.sha256"

echo "==> Verifying SHA-256 checksum"
EXPECTED_SHA="$(awk '{print tolower($1)}' "${TMP_DIR}/${ARCHIVE_NAME}.sha256" | head -n 1)"
ACTUAL_SHA="$(sha256_file "${TMP_DIR}/${ARCHIVE_NAME}" | tr '[:upper:]' '[:lower:]')"
if [ "$EXPECTED_SHA" != "$ACTUAL_SHA" ]; then
    echo "error: SHA-256 mismatch for ${ARCHIVE_NAME}: expected ${EXPECTED_SHA}, got ${ACTUAL_SHA}" >&2
    exit 1
fi
echo "  verified: ${ACTUAL_SHA}"

echo "==> Extracting and installing into ${INSTALL_DIR}"
EXTRACT_DIR="${TMP_DIR}/extract"
mkdir -p "$EXTRACT_DIR"
python3 - "${TMP_DIR}/${ARCHIVE_NAME}" "$EXTRACT_DIR" <<'PY'
import os, sys, zipfile
from pathlib import Path
src, dst = Path(sys.argv[1]), Path(sys.argv[2]).resolve()
with zipfile.ZipFile(src) as zf:
    for info in zf.infolist():
        target = (dst / info.filename).resolve()
        if not str(target).startswith(str(dst)):
            raise SystemExit(f"error: blocked unsafe archive entry: {info.filename}")
        zf.extract(info, dst)
        mode = (info.external_attr >> 16) & 0o777
        if mode and not info.is_dir():
            os.chmod(target, mode)
PY

SOURCE_ROOT="${EXTRACT_DIR}/krucible-harness-${RESOLVED_VERSION}-any"
if [ ! -d "$SOURCE_ROOT" ]; then
    echo "error: archive missing expected root directory krucible-harness-${RESOLVED_VERSION}-any" >&2
    exit 1
fi

chmod 755 "$SOURCE_ROOT/bin/krucible" "$SOURCE_ROOT/libexec/krucible-server" "$SOURCE_ROOT/install.sh"
KRUCIBLE_INSTALL_DIR="$INSTALL_DIR" "$SOURCE_ROOT/install.sh" "$SOURCE_ROOT"

if [ "$NO_MODIFY_PATH" != "true" ]; then
    PATH_LINE="export PATH=\"${INSTALL_DIR}/bin:\$PATH\""
    for profile in "$HOME/.bashrc" "$HOME/.zshrc" "$HOME/.profile"; do
        if [ -f "$profile" ] && ! grep -Fq "${INSTALL_DIR}/bin" "$profile"; then
            printf '\n# Krucible Harness\n%s\n' "$PATH_LINE" >> "$profile"
        fi
    done
fi

echo ""
echo "Krucible Harness ${RESOLVED_VERSION} is ready."
echo "  Run: ${INSTALL_DIR}/bin/krucible web --web-port 9183 --open-browser"
echo "  Or:  ${INSTALL_DIR}/bin/krucible chat"
echo "  Or:  ${INSTALL_DIR}/bin/krucible ci   # Contextual Intelligence (:8083)"
