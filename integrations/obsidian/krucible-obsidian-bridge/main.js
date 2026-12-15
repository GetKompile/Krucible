'use strict';

const { Plugin, PluginSettingTab, Setting, Notice } = require('obsidian');

const DEFAULT_SETTINGS = {
  acpUrl: 'ws://127.0.0.1:9189/acp',
  authToken: '',
  contextualIntelligenceUrl: 'http://localhost:8083',
  decisionsFolder: 'Krucible Decisions'
};

function buildVerifyPrompt(claim, noteTitle, context) {
  return [
    'Verify this claim with Krucible conflict checks and .kgraph reasoning (ask_graph_verify / ask_graph_explain):',
    `Claim: ${claim}`,
    noteTitle ? `Source Note: ${noteTitle}` : '',
    context ? `Context:\n${context.slice(0, 2000)}` : '',
    'Reply with SUPPORTED, REFUTED, or UNKNOWN plus cited proof trace as an Obsidian callout.'
  ].filter(Boolean).join('\n\n');
}

class KrucibleObsidianBridgePlugin extends Plugin {
  async onload() {
    this.settings = Object.assign({}, DEFAULT_SETTINGS, await this.loadData());

    this.addRibbonIcon('flame', 'Krucible: Verify Selection', () => {
      const view = this.app.workspace.activeEditor;
      if (!view || !view.editor) {
        new Notice('Open a Markdown note to verify a claim in Krucible.');
        return;
      }
      this.verifyEditorSelection(view.editor);
    });

    this.addCommand({
      id: 'krucible-verify-selection',
      name: 'Verify selected claim in Krucible (insert proof-trace callout)',
      editorCallback: (editor) => this.verifyEditorSelection(editor)
    });

    this.addCommand({
      id: 'krucible-send-note-to-fact-sheet',
      name: 'Send current note to Krucible Fact Sheet',
      callback: () => this.sendActiveNote()
    });

    this.addCommand({
      id: 'krucible-open-contextual-intelligence',
      name: 'Open Contextual Intelligence (:8083) in browser',
      callback: () => {
        window.open(this.settings.contextualIntelligenceUrl, '_blank', 'noopener,noreferrer');
      }
    });

    this.addCommand({
      id: 'krucible-check-status',
      name: 'Check Krucible ACP bridge status',
      callback: () => {
        new Notice(`Krucible ACP configured at ${this.settings.acpUrl} (CI: ${this.settings.contextualIntelligenceUrl})`);
      }
    });

    this.addSettingTab(new KrucibleSettingTab(this.app, this));
  }

  async sendAcpPrompt(promptText) {
    const url = new URL(this.settings.acpUrl);
    if (this.settings.authToken && !url.searchParams.has('token')) {
      url.searchParams.set('token', this.settings.authToken.trim());
    }
    return new Promise((resolve, reject) => {
      const ws = new WebSocket(url.toString());
      let sessionId = null;
      ws.onopen = () => {
        ws.send(JSON.stringify({ jsonrpc: '2.0', id: 1, method: 'session/new', params: { role: 'krucible-analyst' } }));
      };
      ws.onerror = () => reject(new Error(`Could not connect to Krucible ACP at ${this.settings.acpUrl}. Start it with: krucible acp --ws --port 9189`));
      ws.onmessage = (ev) => {
        try {
          const msg = JSON.parse(String(ev.data));
          if (msg.id === 1 && msg.result) {
            sessionId = msg.result.sessionId || 'default';
            ws.send(JSON.stringify({ jsonrpc: '2.0', id: 2, method: 'session/prompt', params: { sessionId, prompt: promptText } }));
          } else if (msg.id === 2) {
            ws.close();
            if (msg.error) reject(new Error(msg.error.message || 'ACP error'));
            else resolve(msg.result?.text || JSON.stringify(msg.result || {}));
          }
        } catch (err) {
          ws.close();
          reject(err);
        }
      };
    });
  }

  async verifyEditorSelection(editor) {
    const selection = editor.getSelection().trim() || editor.getLine(editor.getCursor().line).trim();
    if (!selection) {
      new Notice('Highlight a claim or place the cursor on a non-empty line first.');
      return;
    }
    const activeFile = this.app.workspace.getActiveFile();
    new Notice('Verifying claim in Krucible…');
    try {
      const reply = await this.sendAcpPrompt(buildVerifyPrompt(selection, activeFile?.basename || '', editor.getValue()));
      editor.replaceSelection(`${selection}\n\n${reply}\n`);
      new Notice('Inserted Krucible proof trace.');
    } catch (err) {
      new Notice(err instanceof Error ? err.message : String(err));
    }
  }

  async sendActiveNote() {
    const activeFile = this.app.workspace.getActiveFile();
    if (!activeFile) {
      new Notice('No active Markdown note to send.');
      return;
    }
    const content = await this.app.vault.read(activeFile);
    new Notice(`Sending "${activeFile.basename}" to Krucible Fact Sheet…`);
    try {
      await this.sendAcpPrompt(`Stage this Obsidian note "${activeFile.path}" for Krucible reconciliation and profile any embedded tables:\n\n${content}`);
      new Notice(`Sent "${activeFile.basename}" to Krucible.`);
    } catch (err) {
      new Notice(err instanceof Error ? err.message : String(err));
    }
  }
}

class KrucibleSettingTab extends PluginSettingTab {
  constructor(app, plugin) {
    super(app, plugin);
    this.plugin = plugin;
  }

  display() {
    const { containerEl } = this;
    containerEl.empty();
    containerEl.createEl('h2', { text: 'Krucible Decision Vault Bridge' });

    new Setting(containerEl)
      .setName('Krucible ACP WebSocket URL')
      .setDesc('Start locally with: krucible acp --ws --port 9189')
      .addText((text) => text
        .setPlaceholder('ws://127.0.0.1:9189/acp')
        .setValue(this.plugin.settings.acpUrl)
        .onChange(async (value) => {
          this.plugin.settings.acpUrl = value.trim() || DEFAULT_SETTINGS.acpUrl;
          await this.plugin.saveData(this.plugin.settings);
        }));

    new Setting(containerEl)
      .setName('ACP Auth Token (optional)')
      .setDesc('Paste the token printed by krucible acp --ws if not embedded in the URL.')
      .addText((text) => text
        .setPlaceholder('token')
        .setValue(this.plugin.settings.authToken)
        .onChange(async (value) => {
          this.plugin.settings.authToken = value.trim();
          await this.plugin.saveData(this.plugin.settings);
        }));

    new Setting(containerEl)
      .setName('Contextual Intelligence URL')
      .setDesc('Default local Contextual Intelligence workspace (:8083).')
      .addText((text) => text
        .setPlaceholder('http://localhost:8083')
        .setValue(this.plugin.settings.contextualIntelligenceUrl)
        .onChange(async (value) => {
          this.plugin.settings.contextualIntelligenceUrl = value.trim() || DEFAULT_SETTINGS.contextualIntelligenceUrl;
          await this.plugin.saveData(this.plugin.settings);
        }));
  }
}

module.exports = KrucibleObsidianBridgePlugin;
