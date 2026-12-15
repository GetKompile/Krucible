'use strict';

const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { pathToFileURL } = require('node:url');

const api = require('../packages/decision-api/dist/index.cjs');

test('decision-api builds proxy URLs and sends X-Krucible-Runtime-Id header', async () => {
  assert.equal(api.KRUCIBLE_PANELS_PROTOCOL, 'krucible.decision-panels.v1');
  assert.equal(
    api.normalizeProxyUrl('/api/agents/chat/product/', '/api/krucible/dashboard'),
    '/api/agents/chat/product/api/krucible/dashboard'
  );

  let capturedUrl = '';
  let capturedHeaders = {};
  const client = new api.KruciblePanelClient('/api/agents/chat/product/', 'rt-123', async (url, init) => {
    capturedUrl = String(url);
    capturedHeaders = init.headers;
    return {
      ok: true,
      status: 200,
      async json() {
        return {
          schema: 'krucible.decision-dashboard.v1',
          caseCount: 1,
          openConflictCount: 1,
          verdictCount: 1,
          availablePackCount: 3,
          knowledgeWorkspace: {
            workspaceRoot: '/tmp/ws',
            knowledgeBaseId: 'kompile-harness-knowledge',
            managedInputRoot: '/tmp/ws/data/input_documents/krucible',
            graphPath: '/tmp/ws/data/crawls/kompile-harness-knowledge/graph.kgraph',
            graphExists: false,
            contextualIntelligenceUrl: 'http://localhost:8083'
          }
        };
      }
    };
  });

  const dash = await client.getDashboard();
  assert.equal(capturedUrl, '/api/agents/chat/product/api/krucible/dashboard');
  assert.equal(capturedHeaders['X-Krucible-Runtime-Id'], 'rt-123');
  assert.equal(dash.availablePackCount, 3);
});

test('decision panels dist assets are built and zero-Angular', () => {
  const distDir = path.resolve(__dirname, '../apps/krucible-decision-panels/dist');
  for (const file of ['index.html', 'main.js', 'styles.css']) {
    const full = path.join(distDir, file);
    assert.ok(fs.existsSync(full), `Expected built asset ${file}`);
  }
  const bundle = fs.readFileSync(path.join(distDir, 'main.js'), 'utf8');
  assert.ok(bundle.includes('krucible.decision-panels.v1'));
  assert.ok(bundle.includes('api/krucible/erp/profiles'));
  assert.ok(bundle.includes('api/krucible/profile/toggle'));
  assert.ok(!bundle.includes('@angular/core'));
});

test('obsidian ACP bridge client normalizes URLs and formats Obsidian callouts', async () => {
  const modPath = path.resolve(__dirname, '../../integrations/obsidian/krucible-obsidian-bridge/scripts/acp-client.mjs');
  const acp = await import(pathToFileURL(modPath).href);

  assert.equal(
    acp.normalizeAcpUrl('ws://127.0.0.1:9189/acp', 'secret-token'),
    'ws://127.0.0.1:9189/acp?token=secret-token'
  );
  assert.throws(() => acp.normalizeAcpUrl('http://127.0.0.1:9189/acp'), /Unsupported ACP protocol/);

  const callout = acp.formatObsidianCallout('REFUTED', 'INV-8841 can be paid', 'Price drift +10.9%.');
  assert.ok(callout.startsWith('> [!failure] REFUTED — INV-8841 can be paid'));
  assert.ok(callout.includes('> Price drift +10.9%.'));
});
