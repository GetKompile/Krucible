#!/usr/bin/env python3
"""Verify Krucible launcher and spin artifact boundaries using isolated fixtures."""
import json
import os
import stat
import subprocess
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
LAUNCHER = ROOT / "krucible-mcp-server/start-mcp-server.sh"
CLI = ROOT / "krucible-mcp-server/krucible"
POLICY = ROOT / "krucible-mcp-server/src/main/harness/product-chat-policy.json"
CHANNELS = ROOT / "krucible-mcp-server/src/main/harness/product-chat-channels.json"
COMPONENTS = ROOT / "krucible-mcp-server/src/main/spin/components.json"


class KrucibleLauncherBoundaryTests(unittest.TestCase):
    def test_source_policy_omits_channels_and_declares_domain_proxy(self):
        policy = json.loads(POLICY.read_text(encoding="utf-8"))
        self.assertEqual(policy["schemaVersion"], "kompile.product-chat-policy.v1")
        self.assertNotIn("channels", policy, "Source product-chat-policy.json must omit channels (injected conditionally by build-dist.sh)")
        self.assertEqual(policy["domainProxy"]["runtimeHeader"], "X-Krucible-Runtime-Id")
        self.assertEqual(policy["domainProxy"]["connectionSchema"], "krucible.connection.v1")
        self.assertGreaterEqual(len(policy["domainProxy"]["routes"]), 7)

        channels = json.loads(CHANNELS.read_text(encoding="utf-8"))
        self.assertEqual(channels["defaultAgent"], "krucible-ops-channel")

    def test_spin_components_manifest_declares_krucible_identity(self):
        comp = json.loads(COMPONENTS.read_text(encoding="utf-8"))
        self.assertEqual(comp["id"], "krucible")
        self.assertEqual(comp["command"], "krucible")
        self.assertEqual(comp["entrypoint"], "components/krucible/bin/krucible")

    def test_start_mcp_server_uses_dist_home_with_stub_java(self):
        with tempfile.TemporaryDirectory(prefix="krucible-stub-") as td:
            tmp = Path(td)
            dist = tmp / "dist"
            (dist / "lib" / "deps").mkdir(parents=True)
            (dist / "lib" / "krucible-mcp-server.jar").write_bytes(b"stub")
            stub_java = tmp / "fake-java"
            stub_java.write_text("#!/usr/bin/env bash\nprintf '%s\\n' \"$@\"\n", encoding="utf-8")
            stub_java.chmod(stub_java.stat().st_mode | stat.S_IXUSR)

            env = dict(os.environ)
            env["KRUCIBLE_DIST_HOME"] = str(dist)
            env["KRUCIBLE_JAVA"] = str(stub_java)
            proc = subprocess.run(
                ["bash", str(LAUNCHER), "--transport", "stdio", "--port", "0", "--workspace", str(tmp / "ws")],
                env=env, capture_output=True, text=True, check=True
            )
            self.assertIn("ai.kompile.krucible.mcp.KrucibleMcpServerApplication", proc.stdout)
            self.assertIn("--mcp.server.transport=stdio", proc.stdout)
            self.assertIn(str(dist / "lib/krucible-mcp-server.jar"), proc.stdout)

    def test_cli_version_and_help(self):
        proc = subprocess.run(["bash", str(CLI), "version"], capture_output=True, text=True, check=True)
        self.assertIn("Krucible", proc.stdout)
        help_proc = subprocess.run(["bash", str(CLI), "--help"], capture_output=True, text=True, check=True)
        self.assertIn("Contextual Intelligence (:8083)", help_proc.stdout)


if __name__ == "__main__":
    unittest.main()
