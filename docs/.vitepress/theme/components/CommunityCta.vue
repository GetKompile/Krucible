<script setup lang="ts">
import { withBase } from 'vitepress'
import { onBeforeUnmount, onMounted, ref } from 'vue'

defineProps<{ placement?: 'navbar' | 'drawer' }>()

const REPO = 'GetKompile/krucible-harness'
const GITHUB_URL = `https://github.com/${REPO}`
const RELEASES_URL = `${GITHUB_URL}/releases`

const isMounted = ref(false)
const modalOpen = ref(false)
const copiedId = ref<string | null>(null)

const installCommands = [
  {
    id: 'unix',
    label: 'macOS & Linux',
    cmd: 'curl -fsSL https://raw.githubusercontent.com/GetKompile/krucible-harness/main/install.sh | bash'
  },
  {
    id: 'windows',
    label: 'Windows (PowerShell)',
    cmd: 'irm https://raw.githubusercontent.com/GetKompile/krucible-harness/main/install.ps1 | iex'
  },
  {
    id: 'launch',
    label: 'Launch Browser Decision Workbench',
    cmd: 'krucible web --web-port 9183 --open-browser'
  },
  {
    id: 'ci',
    label: 'Launch Contextual Intelligence (:8083)',
    cmd: 'krucible ci'
  }
]

function onKeydown(e: KeyboardEvent) {
  if (e.key === 'Escape') modalOpen.value = false
}

async function copyCommand(id: string, cmd: string) {
  try {
    await navigator.clipboard.writeText(cmd)
    copiedId.value = id
    window.setTimeout(() => { copiedId.value = null }, 1800)
  } catch {
    copiedId.value = null
  }
}

onMounted(() => {
  isMounted.value = true
  window.addEventListener('keydown', onKeydown)
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKeydown)
})
</script>

<template>
  <div class="krucible-cta-group">
    <a class="krucible-cta-star" :href="GITHUB_URL" target="_blank" rel="noopener noreferrer">
      ★ GitHub
    </a>
    <button type="button" class="krucible-cta-download" @click="modalOpen = true">
      Download
    </button>
  </div>

  <Teleport v-if="isMounted" to="body">
    <div v-if="modalOpen" class="krucible-modal-backdrop" role="dialog" aria-modal="true" @click.self="modalOpen = false">
      <div class="krucible-modal-card">
        <div class="krucible-modal-header">
          <h2>Download Krucible</h2>
          <button type="button" class="krucible-modal-close" aria-label="Close" @click="modalOpen = false">&times;</button>
        </div>
        <p style="margin: 0 0 12px; font-size: 13.5px; opacity: 0.85;">
          Self-contained local-first decision support harness under <code>~/.krucible</code> — includes 21 operational MCP tools, 3 pre-done playbooks, web Decision &amp; Proof Trace panels, and the Obsidian Decision Vault plugin.
        </p>
        <div v-for="item in installCommands" :key="item.id" class="krucible-modal-cmd-block">
          <div class="krucible-modal-cmd-label">{{ item.label }}</div>
          <div class="krucible-cmd-row">
            <code>{{ item.cmd }}</code>
            <button type="button" class="krucible-copy-btn" @click="copyCommand(item.id, item.cmd)">
              {{ copiedId === item.id ? 'Copied' : 'Copy' }}
            </button>
          </div>
        </div>
        <div class="krucible-modal-footer">
          <a :href="RELEASES_URL" target="_blank" rel="noopener noreferrer">GitHub Releases ↗</a>
          <a :href="withBase('/playbooks/')" @click="modalOpen = false">Pre-Done Playbooks</a>
          <a :href="withBase('/analysts/obsidian')" @click="modalOpen = false">Obsidian Plugin</a>
          <a :href="withBase('/getting-started/installation')" @click="modalOpen = false">Install Options</a>
        </div>
      </div>
    </div>
  </Teleport>
</template>
