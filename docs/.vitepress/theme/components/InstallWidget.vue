<script setup lang="ts">
import { withBase } from 'vitepress'
import { computed, onMounted, ref } from 'vue'

type Platform = 'unix' | 'windows'
type Channel = 'stable' | 'prerelease'

const platform = ref<Platform>('unix')
const channel = ref<Channel>('stable')
const copied = ref(false)
const latestStable = ref<string | null>(null)
const latestPrerelease = ref<string | null>(null)

const command = computed(() => {
  if (platform.value === 'unix') {
    const base = 'curl -fsSL https://raw.githubusercontent.com/GetKompile/krucible-harness/main/install.sh | bash'
    return channel.value === 'prerelease' ? `${base} -s -- --channel prerelease` : base
  }
  if (channel.value === 'prerelease') {
    return '& ([scriptblock]::Create((irm https://raw.githubusercontent.com/GetKompile/krucible-harness/main/install.ps1))) -Channel prerelease'
  }
  return 'irm https://raw.githubusercontent.com/GetKompile/krucible-harness/main/install.ps1 | iex'
})

const activeVersion = computed(() =>
  channel.value === 'stable' ? latestStable.value : latestPrerelease.value
)

const releaseUrl = computed(() =>
  activeVersion.value
    ? `https://github.com/GetKompile/krucible-harness/releases/tag/${activeVersion.value}`
    : 'https://github.com/GetKompile/krucible-harness/releases'
)

async function copyCommand() {
  try {
    await navigator.clipboard.writeText(command.value)
    copied.value = true
    window.setTimeout(() => { copied.value = false }, 1800)
  } catch {
    copied.value = false
  }
}

onMounted(async () => {
  if (typeof navigator !== 'undefined' && /Win/i.test(navigator.userAgent)) {
    platform.value = 'windows'
  }
  try {
    const res = await fetch('https://api.github.com/repos/GetKompile/krucible-harness/releases?per_page=20', {
      headers: { Accept: 'application/vnd.github+json' }
    })
    if (!res.ok) return
    const releases = await res.json()
    if (!Array.isArray(releases)) return
    for (const rel of releases) {
      if (!rel || rel.draft) continue
      const tag = String(rel.tag_name || '').trim()
      if (!tag) continue
      const isPre = Boolean(rel.prerelease) || tag.includes('-')
      if (!latestPrerelease.value) latestPrerelease.value = tag
      if (!isPre && !latestStable.value) latestStable.value = tag
    }
  } catch {
    // Offline or API rate limit — fall back cleanly.
  }
})
</script>

<template>
  <div class="krucible-install-card">
    <div class="krucible-install-header">
      <div class="krucible-install-tabs" role="tablist" aria-label="Operating system">
        <button type="button" class="krucible-tab-btn" :class="{ active: platform === 'unix' }" @click="platform = 'unix'">
          macOS &amp; Linux
        </button>
        <button type="button" class="krucible-tab-btn" :class="{ active: platform === 'windows' }" @click="platform = 'windows'">
          Windows (PowerShell)
        </button>
      </div>

      <div class="krucible-channel-controls" aria-label="Release channel">
        <span>Channel:</span>
        <button type="button" class="krucible-channel-pill" :class="{ active: channel === 'stable' }" @click="channel = 'stable'">
          stable
        </button>
        <button type="button" class="krucible-channel-pill" :class="{ active: channel === 'prerelease' }" @click="channel = 'prerelease'">
          prerelease
        </button>
      </div>
    </div>

    <div class="krucible-install-body">
      <div class="krucible-cmd-row">
        <code>{{ command }}</code>
        <button type="button" class="krucible-copy-btn" @click="copyCommand">
          {{ copied ? 'Copied' : 'Copy' }}
        </button>
      </div>

      <div class="krucible-install-meta">
        <div>
          <a v-if="activeVersion" class="krucible-release-badge" :href="releaseUrl" target="_blank" rel="noopener noreferrer">
            {{ activeVersion }}
          </a>
          <span> Installs isolated under <code>~/.krucible</code> (never touches <code>~/.kompile</code>)</span>
        </div>
        <div>
          <a :href="withBase('/getting-started/installation')">All install &amp; JBang options →</a>
        </div>
      </div>
    </div>
  </div>
</template>
