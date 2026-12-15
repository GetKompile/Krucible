#!/usr/bin/env python3
"""
Validate and package the Obsidian `krucible-obsidian-bridge` plugin into
deterministic install artifacts for GitHub Pages and release distribution:
  - docs/public/obsidian/manifest.json
  - docs/public/obsidian/krucible-obsidian-bridge.zip
  - docs/public/obsidian/krucible-obsidian-bridge.zip.sha256
"""

import hashlib
import json
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
PLUGIN_SRC = ROOT / "integrations" / "obsidian" / "krucible-obsidian-bridge"
DEFAULT_OUT = ROOT / "docs" / "public" / "obsidian"

INCLUDE_FILES = [
    "manifest.json",
    "main.js",
    "styles.css",
    "README.md",
    "scripts/acp-client.mjs",
]

FIXED_ZIP_TIME = (2026, 1, 1, 0, 0, 0)


def validate_manifest(manifest_path: Path) -> dict:
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    for field in ("id", "name", "version", "minAppVersion", "description"):
        if not manifest.get(field):
            raise SystemExit(f"error: manifest.json missing required field: {field}")
    if manifest["id"] != "krucible-obsidian-bridge":
        raise SystemExit(f"error: unexpected plugin id: {manifest['id']}")
    return manifest


def package_plugin(out_dir: Path) -> None:
    manifest = validate_manifest(PLUGIN_SRC / "manifest.json")
    out_dir.mkdir(parents=True, exist_ok=True)

    zip_path = out_dir / f"{manifest['id']}.zip"
    manifest_out = out_dir / "manifest.json"
    sha_out = out_dir / f"{manifest['id']}.zip.sha256"

    with zipfile.ZipFile(zip_path, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as zf:
        for rel in INCLUDE_FILES:
            src = PLUGIN_SRC / rel
            if not src.is_file():
                raise SystemExit(f"error: missing plugin file: {src}")
            arcname = f"{manifest['id']}/{rel}"
            info = zipfile.ZipInfo(arcname, date_time=FIXED_ZIP_TIME)
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = (0o644 & 0xFFFF) << 16
            zf.writestr(info, src.read_bytes())

    manifest_out.write_bytes((PLUGIN_SRC / "manifest.json").read_bytes())
    digest = hashlib.sha256(zip_path.read_bytes()).hexdigest()
    sha_out.write_text(f"{digest}  {zip_path.name}\n", encoding="utf-8")

    print(f"Packaged Obsidian plugin {manifest['id']} v{manifest['version']}")
    print(f"  manifest: {manifest_out}")
    print(f"  zip:      {zip_path} ({zip_path.stat().st_size} bytes)")
    print(f"  sha256:   {digest}")


if __name__ == "__main__":
    target = Path(sys.argv[1]).resolve() if len(sys.argv) > 1 else DEFAULT_OUT
    package_plugin(target)
