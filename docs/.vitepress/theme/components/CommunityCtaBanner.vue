<script setup lang="ts">
import { withBase } from 'vitepress'

const REPO_URL = 'https://github.com/GetKompile/Krucible'
const SUBSTACK_URL = 'https://getkompile.substack.com/?utm_source=krucible_docs&utm_medium=doc_footer&utm_campaign=subscribe'
const CLOUD_URL = 'https://www.getkompile.com/#contacts?utm_source=krucible_docs&utm_medium=doc_footer'
const DISCORD_URL = 'https://discord.gg/wjbxqVZFdF'

function onSubscribeClick() {
  if (typeof window !== 'undefined' && (window as any).posthog?.capture) {
    ;(window as any).posthog.capture(
      'subscribe_cta_clicked',
      {
        site: 'krucible_docs',
        surface: 'doc_footer',
        source_path: window.location.pathname
      },
      { transport: 'sendBeacon', send_instantly: true }
    )
  }
}
</script>

<template>
  <aside class="krucible-doc-cta" aria-label="Try Krucible, subscribe, or request Managed Cloud">
    <div class="krucible-doc-cta-copy">
      <strong>Turn messy spreadsheets, PDFs &amp; ERPs into citation-backed answers</strong>
      <span>Install Apache-2.0 Krucible locally, subscribe to engineering updates, or ask about Managed Cloud &amp; On-Premise.</span>
    </div>
    <div class="krucible-doc-cta-actions">
      <a
        class="krucible-cta-pill krucible-cta-star"
        :href="REPO_URL"
        target="_blank"
        rel="noopener noreferrer"
      >
        <span aria-hidden="true">★</span>
        <span>Star on GitHub</span>
      </a>
      <a
        class="krucible-cta-pill krucible-cta-primary"
        :href="SUBSTACK_URL"
        target="_blank"
        rel="noopener noreferrer"
        @click="onSubscribeClick"
      >
        Subscribe
      </a>
      <a
        class="krucible-doc-cta-link"
        :href="CLOUD_URL"
        target="_blank"
        rel="noopener noreferrer"
      >
        Managed Cloud &amp; On-Prem →
      </a>
      <a
        class="krucible-doc-cta-link"
        :href="DISCORD_URL"
        target="_blank"
        rel="noopener noreferrer"
      >
        Discord
      </a>
      <a class="krucible-doc-cta-link" :href="withBase('/getting-started/')">
        Quick Start →
      </a>
    </div>
  </aside>
</template>

<style scoped>
.krucible-doc-cta {
  margin-top: 32px;
  padding: 18px 20px;
  border-radius: 12px;
  border: 1px solid var(--vp-c-border);
  background: var(--vp-c-bg-soft);
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
}

.krucible-doc-cta-copy {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 220px;
  flex: 1;
}

.krucible-doc-cta-copy strong {
  font-size: 0.96rem;
  color: var(--vp-c-text-1);
}

.krucible-doc-cta-copy span {
  font-size: 0.85rem;
  color: var(--vp-c-text-2);
}

.krucible-doc-cta-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
}

.krucible-cta-pill {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 30px;
  padding: 0 12px;
  border-radius: 999px;
  font-size: 0.8rem;
  font-weight: 600;
  line-height: 1;
  text-decoration: none !important;
  white-space: nowrap;
}

.krucible-cta-star {
  border: 1px solid var(--vp-c-border);
  background: var(--vp-c-bg);
  color: var(--vp-c-text-1) !important;
}

.krucible-cta-primary {
  border: 1px solid transparent;
  background: var(--vp-button-brand-bg, #1E3A8A);
  color: #ffffff !important;
}

.krucible-doc-cta-link {
  font-size: 0.84rem;
  font-weight: 600;
  color: var(--vp-c-brand-1);
  text-decoration: none;
}

.krucible-doc-cta-link:hover {
  text-decoration: underline;
}
</style>
