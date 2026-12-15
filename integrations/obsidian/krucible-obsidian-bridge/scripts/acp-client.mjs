/**
 * Pure-JS ACP v1 WebSocket client for Krucible's Obsidian Decision Vault plugin.
 * Connects to `krucible acp --ws --port 9189`.
 */

export function normalizeAcpUrl(rawUrl, token) {
  const base = String(rawUrl || 'ws://127.0.0.1:9189/acp').trim();
  const parsed = new URL(base);
  if (parsed.protocol !== 'ws:' && parsed.protocol !== 'wss:') {
    throw new Error(`Unsupported ACP protocol: ${parsed.protocol}`);
  }
  if (token && !parsed.searchParams.has('token')) {
    parsed.searchParams.set('token', String(token).trim());
  }
  return parsed.toString();
}

export function buildVerifyClaimPrompt(claim, noteTitle, excerpt) {
  const lines = [
    'Verify the following operational claim using Krucible conflicts and .kgraph reasoning (ask_graph_verify / ask_graph_explain):',
    `Claim: ${String(claim || '').trim()}`
  ];
  if (noteTitle) {
    lines.push(`Obsidian Note: ${noteTitle}`);
  }
  if (excerpt) {
    lines.push(`Note Context:\n${String(excerpt).slice(0, 2000)}`);
  }
  lines.push('Return SUPPORTED, REFUTED, or UNKNOWN with cited evidence, derivation steps, and missing-data gaps as an Obsidian callout.');
  return lines.join('\n\n');
}

export function formatObsidianCallout(status, claim, summary) {
  const normalized = String(status || 'UNKNOWN').toUpperCase();
  const kind = normalized === 'SUPPORTED' ? 'check' : normalized === 'REFUTED' ? 'failure' : 'question';
  const body = String(summary || '').trim().split('\n').map((line) => `> ${line}`).join('\n');
  return `> [!${kind}] ${normalized} — ${String(claim || '').trim()}\n${body}\n`;
}

export class KrucibleAcpClient {
  constructor(options = {}) {
    this.url = normalizeAcpUrl(options.url || 'ws://127.0.0.1:9189/acp', options.token);
    this.WebSocketImpl = options.WebSocketImpl || globalThis.WebSocket;
    this.ws = null;
    this.nextId = 1;
    this.pending = new Map();
    this.sessionId = null;
  }

  connect() {
    if (!this.WebSocketImpl) {
      return Promise.reject(new Error('WebSocket implementation unavailable'));
    }
    return new Promise((resolve, reject) => {
      const ws = new this.WebSocketImpl(this.url);
      this.ws = ws;
      ws.onopen = () => resolve(this);
      ws.onerror = (err) => reject(err instanceof Error ? err : new Error('ACP WebSocket connection error'));
      ws.onmessage = (event) => this._handleMessage(event.data);
      ws.onclose = () => {
        for (const [, waiter] of this.pending) {
          waiter.reject(new Error('ACP WebSocket closed'));
        }
        this.pending.clear();
      };
    });
  }

  sendRpc(method, params = {}) {
    if (!this.ws) {
      return Promise.reject(new Error('ACP client is not connected'));
    }
    const id = this.nextId++;
    const payload = JSON.stringify({ jsonrpc: '2.0', id, method, params });
    return new Promise((resolve, reject) => {
      this.pending.set(id, { resolve, reject });
      this.ws.send(payload);
    });
  }

  async prompt(text) {
    if (!this.sessionId) {
      const init = await this.sendRpc('session/new', { role: 'krucible-analyst' });
      this.sessionId = init?.sessionId || 'default';
    }
    return this.sendRpc('session/prompt', { sessionId: this.sessionId, prompt: text });
  }

  disconnect() {
    if (this.ws) {
      this.ws.close();
      this.ws = null;
    }
  }

  _handleMessage(raw) {
    try {
      const msg = JSON.parse(String(raw));
      if (msg.id != null && this.pending.has(msg.id)) {
        const waiter = this.pending.get(msg.id);
        this.pending.delete(msg.id);
        if (msg.error) {
          waiter.reject(new Error(msg.error.message || 'ACP RPC error'));
        } else {
          waiter.resolve(msg.result);
        }
      }
    } catch {
      // Ignore malformed frames
    }
  }
}
