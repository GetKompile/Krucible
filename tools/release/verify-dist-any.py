#!/usr/bin/env python3
"""Verify a self-contained Krucible Harness portable any-platform (JBang) archive."""
import argparse
import json
import os
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path

REQUIRED_ENTRIES = [
    "bin/krucible",
    "bin/krucible-server.cmd",
    "libexec/krucible-server",
    "install.sh",
    "jbang-catalog.json",
    "jbang/Krucible.java",
    "LICENSE",
    "README.md",
    "lib/krucible-mcp-server.jar",
    "share/krucible/VERSION",
    "share/krucible/spin/components.json",
    "share/krucible/harness/.mcp.json",
    "share/krucible/harness/product-mcp.json",
    "share/krucible/harness/product-chat-policy.json",
    "share/krucible/harness/AGENTS.md",
    "share/krucible/harness/.kompile/roles/krucible-analyst.md",
    "share/krucible/harness/.kompile/agents/krucible-ops-channel.md",
    "share/krucible/harness/.kompile/skills/krucible-ingest.md",
    "share/krucible/harness/.kompile/skills/krucible-reconcile.md",
    "share/krucible/harness/.kompile/skills/krucible-verify.md",
    "share/krucible/harness/.kompile/skills/krucible-audit.md",
    "share/krucible/harness/.kompile/skills/krucible-brief.md",
    "share/krucible/harness/.kompile/skills/krucible-erp.md",
    "share/krucible/harness/.web/index.html",
    "share/krucible/harness/.web/main.js",
    "share/krucible/harness/.web/styles.css",
    "share/krucible/integrations/obsidian/krucible-obsidian-bridge/manifest.json",
    "share/krucible/integrations/obsidian/krucible-obsidian-bridge/main.js",
    "share/krucible/integrations/erp/erp-crawl-presets.json",
    "share/krucible/config/krucible-profile.json",
    "share/krucible/config/processing-route-config.json",
    "share/krucible/config/graph-extraction-config.json",
    "share/krucible/config/crawl-presets.json",
    "share/krucible/config/model-presets.json",
    "share/krucible/config/nd4j-environment-config.json",
]


def verify(archive: Path, expect_bundled_kompile: bool) -> None:
    if not archive.is_file():
        raise SystemExit(f"error: archive not found: {archive}")

    with zipfile.ZipFile(archive) as zf:
        bad = zf.testzip()
        if bad is not None:
            raise SystemExit(f"error: corrupt zip entry: {bad}")
        names = set(zf.namelist())
        top_dirs = {n.split("/", 1)[0] for n in names if "/" in n}
        if len(top_dirs) != 1:
            raise SystemExit(f"error: expected single top-level directory, found {sorted(top_dirs)}")
        root_name = next(iter(top_dirs))

        for rel in REQUIRED_ENTRIES:
            full = f"{root_name}/{rel}"
            if full not in names:
                raise SystemExit(f"error: archive missing required entry: {full}")

        if expect_bundled_kompile:
            if f"{root_name}/runtime/kompile/bin/kompile" not in names:
                raise SystemExit("error: archive missing bundled runtime/kompile/bin/kompile")

        policy = json.loads(zf.read(f"{root_name}/share/krucible/harness/product-chat-policy.json").decode("utf-8"))
        if policy.get("schemaVersion") != "kompile.product-chat-policy.v1":
            raise SystemExit(f"error: unexpected product-chat-policy schemaVersion: {policy.get('schemaVersion')}")

        with tempfile.TemporaryDirectory(prefix="krucible-verify-") as td:
            dest = Path(td)
            for info in zf.infolist():
                target = (dest / info.filename).resolve()
                if not str(target).startswith(str(dest.resolve())):
                    raise SystemExit(f"error: unsafe archive entry: {info.filename}")
                zf.extract(info, dest)
                mode = (info.external_attr >> 16) & 0o777
                if mode and not info.is_dir():
                    os.chmod(target, mode)

            unpacked = dest / root_name
            env = dict(os.environ)
            env["KRUCIBLE_DIST_HOME"] = str(unpacked)
            env["KRUCIBLE_HOME"] = str(dest / "home")
            env["KRUCIBLE_WORKSPACE"] = str(dest / "workspace")

            proc = subprocess.run(
                [str(unpacked / "bin/krucible"), "version"],
                env=env, capture_output=True, text=True, check=False
            )
            if proc.returncode != 0 or "Krucible" not in proc.stdout:
                raise SystemExit(f"error: krucible version failed: {proc.stdout}\n{proc.stderr}")

            # Smoke-test real stdio MCP server handshake + tool listing
            mcp_req = (
                '{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2024-11-05"}}\n'
                '{"jsonrpc":"2.0","id":2,"method":"tools/list","params":{}}\n'
            )
            srv = subprocess.run(
                [str(unpacked / "bin/krucible"), "server", "--transport", "stdio", "--port", "0"],
                input=mcp_req, env=env, capture_output=True, text=True, timeout=30, check=False
            )
            if srv.returncode != 0:
                raise SystemExit(f"error: krucible server stdio smoke failed ({srv.returncode}):\n{srv.stderr}")
            lines = [ln for ln in srv.stdout.splitlines() if ln.strip()]
            if len(lines) != 2:
                raise SystemExit(f"error: expected 2 JSON-RPC responses, got {len(lines)}:\n{srv.stdout}")
            tools_msg = json.loads(lines[1])
            tool_count = len(tools_msg.get("result", {}).get("tools", []))
            if tool_count < 27:
                raise SystemExit(f"error: expected >= 27 bundled MCP tools, got {tool_count}")

    print(f"Verified {archive.name}: {len(names)} entries, {tool_count} bundled MCP tools OK")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("archive", type=Path)
    parser.add_argument("--no-bundled-kompile", action="store_true")
    args = parser.parse_args()
    verify(args.archive, expect_bundled_kompile=not args.no_bundled_kompile)
    return 0


if __name__ == "__main__":
    sys.exit(main())
