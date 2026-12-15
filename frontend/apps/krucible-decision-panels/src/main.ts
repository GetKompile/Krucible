import {
  KRUCIBLE_PANELS_PROTOCOL,
  KruciblePanelClient,
  PRODUCT_PROXY_PREFIX,
  verdictBadgeLabel,
  type DecisionDashboard,
  type DecisionPackSummary,
  type ErpProfile,
  type SpinProfileSnapshot
} from '../../../packages/decision-api/src/index';

type TabId = 'verdicts' | 'conflicts' | 'packs' | 'erp' | 'profile';

let activeTab: TabId = 'verdicts';
let dashboard: DecisionDashboard | null = null;
let packs: DecisionPackSummary[] = [];
let erpProfiles: ErpProfile[] = [];
let spinProfile: SpinProfileSnapshot | null = null;
let runtimeId: string | undefined;

function client(): KruciblePanelClient {
  return new KruciblePanelClient(PRODUCT_PROXY_PREFIX, runtimeId);
}

function escapeHtml(text: string): string {
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

function render(): void {
  const titleEl = document.getElementById('case-title');
  const statusEl = document.getElementById('status-pill');
  const body = document.getElementById('panel-body');
  if (!body || !titleEl || !statusEl) return;

  const active = dashboard?.activeCase ?? null;
  titleEl.textContent = active ? active.title : 'No Active Decision Case — Load a Playbook';
  statusEl.textContent = active ? active.status : `${dashboard?.caseCount ?? 0} CASES`;
  statusEl.className = `pill ${active?.status === 'RECONCILED' ? 'RESOLVED' : 'OPEN'}`;

  if (activeTab === 'verdicts') {
    if (!active || active.verdicts.length === 0) {
      body.innerHTML = `<div class="card"><h2>No Claim Verdicts Yet</h2><p class="muted">Switch to <strong>Playbooks &amp; .kgraph</strong> to load a pre-done operational case, or ask Krucible to verify a claim.</p></div>`;
      return;
    }
    body.innerHTML = active.verdicts.map((v) => `
      <section class="card">
        <div class="row">
          <h2>${escapeHtml(v.claim)}</h2>
          <span class="pill ${v.status}">${verdictBadgeLabel(v.status)} · ${Math.round(v.confidence * 100)}%</span>
        </div>
        <p>${escapeHtml(v.summary)}</p>
        ${v.trace.length ? `<ol class="trace-list">${v.trace.map((s) => `<li><code>${escapeHtml(s.rule)}</code> → ${escapeHtml(s.conclusion)} <span class="muted">(${escapeHtml(s.citations.join(', '))})</span></li>`).join('')}</ol>` : ''}
        ${v.missingDataGaps.length ? `<p class="muted"><strong>Missing-data gaps:</strong> ${escapeHtml(v.missingDataGaps.join('; '))}</p>` : ''}
      </section>
    `).join('');
  } else if (activeTab === 'conflicts') {
    const conflicts = active?.conflicts ?? [];
    const entities = active?.entities ?? [];
    const conflictHtml = conflicts.length === 0
      ? '<div class="card"><h2>No Conflicts Detected</h2><p class="muted">All source attributes in the active case are currently aligned.</p></div>'
      : conflicts.map((c) => `
        <section class="card">
          <div class="row">
            <h2><code>${escapeHtml(c.entityId)}</code> · ${escapeHtml(c.attribute)}</h2>
            <span class="pill ${c.status}">${escapeHtml(c.status)}</span>
          </div>
          <ul>
            ${Object.entries(c.sourceValues).map(([src, val]) => `<li><code>${escapeHtml(src)}</code> → <strong>${escapeHtml(val)}</strong> ${c.status === 'OPEN' ? `<button type="button" class="btn resolve-btn" data-conflict="${escapeHtml(c.conflictId)}" data-value="${escapeHtml(val)}">Accept</button>` : ''}</li>`).join('')}
          </ul>
          ${c.chosenValue ? `<p class="muted">Resolved to <strong>${escapeHtml(c.chosenValue)}</strong> (${escapeHtml(c.resolutionNote || 'operator decision')})</p>` : ''}
        </section>
      `).join('');

    const fuzzyHtml = entities.length === 0 ? '' : `
      <section class="card">
        <h2>Reconciled Entities &amp; Fuzzy Types</h2>
        ${entities.map((e) => `
          <div style="margin-bottom:10px;">
            <div class="row"><strong>${escapeHtml(e.entityId)}</strong><span class="pill">${escapeHtml(e.crispType)}</span></div>
            ${Object.entries(e.fuzzyTypes).map(([ft, score]) => `
              <div style="margin-top:4px;">
                <div class="row"><span class="muted">${escapeHtml(ft)}</span><span>${Math.round(score * 100)}%</span></div>
                <div class="fuzzy-bar"><span style="width:${Math.round(score * 100)}%"></span></div>
              </div>
            `).join('')}
          </div>
        `).join('')}
      </section>
    `;
    body.innerHTML = conflictHtml + fuzzyHtml;
    body.querySelectorAll<HTMLButtonElement>('.resolve-btn').forEach((btn) => {
      btn.addEventListener('click', async () => {
        const cid = btn.dataset.conflict || '';
        const val = btn.dataset.value || '';
        await client().resolveConflict(cid, val, 'Accepted in Krucible Decision Panel');
        await refresh();
      });
    });
  } else if (activeTab === 'packs') {
    const kw = dashboard?.knowledgeWorkspace;
    const kwHtml = kw ? `
      <section class="card">
        <h2>.kgraph &amp; Contextual Intelligence (:8083)</h2>
        <p class="muted">Knowledge Base: <code>${escapeHtml(kw.knowledgeBaseId)}</code> · Graph exists: <strong>${kw.graphExists ? 'Yes' : 'Not crawled yet'}</strong></p>
        <p class="muted">Graph path: <code>${escapeHtml(kw.graphPath)}</code></p>
        <p><a href="${escapeHtml(kw.contextualIntelligenceUrl)}" target="_blank" rel="noopener noreferrer" style="color:#fdba74;">Open Contextual Intelligence (${escapeHtml(kw.contextualIntelligenceUrl)}) ↗</a></p>
      </section>
    ` : '';
    const packsHtml = packs.map((p) => `
      <section class="card">
        <div class="row">
          <h2>${escapeHtml(p.title)}</h2>
          <button type="button" class="btn primary load-pack-btn" data-pack="${escapeHtml(p.id)}">Load Playbook</button>
        </div>
        <p class="muted">${escapeHtml(p.domain)} — ${escapeHtml(p.description)}</p>
      </section>
    `).join('');
    body.innerHTML = kwHtml + packsHtml;
    body.querySelectorAll<HTMLButtonElement>('.load-pack-btn').forEach((btn) => {
      btn.addEventListener('click', async () => {
        const pid = btn.dataset.pack || '';
        await client().loadPack(pid);
        activeTab = 'verdicts';
        updateTabButtons();
        await refresh();
      });
    });
  } else if (activeTab === 'erp') {
    const intro = `
      <section class="card">
        <h2>11 Read-Only ERP Connectors (Kompile Camel HTTP)</h2>
        <p class="muted">Configure local owner-private credentials with <code>krucible erp auth</code>, then run <code>/krucible-erp</code> in chat or crawl directly in Contextual Intelligence (<code>:8083</code>).</p>
      </section>
    `;
    const listHtml = erpProfiles.map((p) => {
      const reqs = [
        p.selectRequired ? 'select required' : '',
        p.keyFieldsRequired ? 'keyFields required' : '',
        p.tenantRequired ? 'tenant required' : (p.tenantOptional ? 'tenant optional' : '')
      ].filter(Boolean).join(' · ') || 'standard OData/REST scope';
      return `
        <section class="card">
          <div class="row">
            <h2><code>${escapeHtml(p.sourceType)}</code> — ${escapeHtml(p.displayName)}</h2>
            <span class="pill">${escapeHtml(p.authMode)}</span>
          </div>
          <p class="muted">${escapeHtml(p.protocolSummary)}</p>
          <p class="muted"><strong>Root suffix:</strong> <code>${escapeHtml(p.requiredRootHint)}</code> · <strong>Constraints:</strong> ${escapeHtml(reqs)}</p>
          <p class="muted"><strong>Examples:</strong> ${p.exampleEntitySets.map((e) => `<code>${escapeHtml(e)}</code>`).join(' ')}</p>
        </section>
      `;
    }).join('');
    body.innerHTML = intro + listHtml;
  } else {
    if (!spinProfile) {
      body.innerHTML = `<div class="card"><h2>Loading Component Profile…</h2></div>`;
      return;
    }
    const summaryHtml = `
      <section class="card">
        <h2>Messy-Data Spin Profile (<code>${escapeHtml(spinProfile.profileId)}</code>)</h2>
        <p class="muted">Default preset: <code>${escapeHtml(spinProfile.defaultCrawlPreset)}</code> · Chunker: <code>${escapeHtml(spinProfile.chunkerName)}</code> · PDF routing: <code>${escapeHtml(spinProfile.pdfRoutingMode)}</code> · Graph pass: <code>${escapeHtml(spinProfile.graphPassStrategy)}</code></p>
      </section>
    `;
    const compsHtml = spinProfile.components.map((c) => `
      <section class="card">
        <div class="row">
          <div>
            <strong>${escapeHtml(c.displayName)}</strong>
            <span class="muted"> (<code>${escapeHtml(c.id)}</code> · ${escapeHtml(c.category)})</span>
          </div>
          <div>
            <span class="pill ${c.enabled ? 'SUPPORTED' : 'UNKNOWN'}">${c.enabled ? 'ON' : 'OFF'}</span>
            <button type="button" class="btn toggle-comp-btn" data-id="${escapeHtml(c.id)}" data-next="${c.enabled ? 'false' : 'true'}">${c.enabled ? 'Disable' : 'Enable'}</button>
          </div>
        </div>
        <p class="muted">${escapeHtml(c.reason)}</p>
      </section>
    `).join('');
    const modelsHtml = `
      <section class="card">
        <h2>Recommended Messy-Data Model Presets</h2>
        ${spinProfile.modelPresets.map((m) => `
          <div style="margin-bottom:8px;">
            <div class="row"><strong>${escapeHtml(m.role)}</strong>: <code>${escapeHtml(m.modelId)}</code><span class="pill ${m.enabledByDefault ? 'SUPPORTED' : ''}">${m.enabledByDefault ? 'DEFAULT' : 'OPT-IN'}</span></div>
            <div class="muted">${escapeHtml(m.runtime)} — ${escapeHtml(m.notes)}</div>
          </div>
        `).join('')}
      </section>
    `;
    body.innerHTML = summaryHtml + compsHtml + modelsHtml;
    body.querySelectorAll<HTMLButtonElement>('.toggle-comp-btn').forEach((btn) => {
      btn.addEventListener('click', async () => {
        const cid = btn.dataset.id || '';
        const next = btn.dataset.next === 'true';
        await client().toggleComponent(cid, next);
        await refresh();
      });
    });
  }
}

function updateTabButtons(): void {
  document.querySelectorAll<HTMLButtonElement>('.tab').forEach((btn) => {
    btn.classList.toggle('active', btn.dataset.tab === activeTab);
  });
}

async function refresh(): Promise<void> {
  try {
    [dashboard, packs, erpProfiles, spinProfile] = await Promise.all([
      client().getDashboard(),
      client().listPacks(),
      client().listErpProfiles(),
      client().getProfile()
    ]);
    render();
  } catch (err) {
    const body = document.getElementById('panel-body');
    if (body) {
      body.innerHTML = `<div class="card"><h2>Waiting for Krucible Runtime</h2><p class="muted">${escapeHtml(err instanceof Error ? err.message : String(err))}</p></div>`;
    }
  }
}

window.addEventListener('message', (event) => {
  const data = event.data as { protocol?: string; runtimeId?: string; type?: string } | null;
  if (!data || data.protocol !== KRUCIBLE_PANELS_PROTOCOL) return;
  if (typeof data.runtimeId === 'string' && data.runtimeId) {
    runtimeId = data.runtimeId;
  }
  if (data.type === 'refresh' || data.type === 'scope') {
    void refresh();
  }
});

document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll<HTMLButtonElement>('.tab').forEach((btn) => {
    btn.addEventListener('click', () => {
      activeTab = (btn.dataset.tab as TabId) || 'verdicts';
      updateTabButtons();
      render();
    });
  });
  document.getElementById('refresh-btn')?.addEventListener('click', () => {
    void refresh();
  });
  window.parent?.postMessage({ protocol: KRUCIBLE_PANELS_PROTOCOL, type: 'ready' }, '*');
  void refresh();
});
