import { defineConfig } from 'vitepress'

const base = process.env.DOCS_BASE || '/krucible-harness/'

const analystSidebar = [
  {
    text: 'For Analysts & Ops Teams',
    collapsed: false,
    items: [
      { text: 'How Krucible Works', link: '/how-it-works' },
      { text: 'Start Here (Analyst Guide)', link: '/analysts/' },
      { text: '11 Read-Only ERP Integrations', link: '/analysts/erp-integrations' },
      { text: 'Contextual Intelligence (:8083)', link: '/analysts/contextual-intelligence' },
      { text: 'Obsidian Decision Vault Plugin', link: '/analysts/obsidian' },
      { text: 'Read-Only Ops Channels (Slack/Discord)', link: '/analysts/channels' },
      { text: 'Quick Start & Smoke Test', link: '/getting-started/' }
    ]
  },
  {
    text: 'Pre-Done Decision Playbooks',
    collapsed: false,
    items: [
      { text: 'Playbooks Overview', link: '/playbooks/' }
    ]
  },
  {
    text: 'Developer Side',
    collapsed: true,
    items: [
      { text: 'Switch to For Developers →', link: '/developers/' },
      { text: 'Component Profile & Loaders →', link: '/concepts/component-profile' },
      { text: 'Pre-Done Architecture Decisions →', link: '/concepts/pre-done-decisions' },
      { text: '27 Bundled MCP Tools →', link: '/reference/mcp-tools' }
    ]
  }
]

const developerSidebar = [
  {
    text: 'For Developers & Integrators',
    collapsed: false,
    items: [
      { text: 'Developer Overview', link: '/developers/' },
      { text: 'Quick Start & Smoke Test', link: '/getting-started/' },
      { text: 'Installation, Builds & Spins', link: '/getting-started/installation' },
      { text: 'Upstream Kompile Harness', link: '/getting-started/upstream-kompile' }
    ]
  },
  {
    text: 'Architecture & Contracts',
    collapsed: false,
    items: [
      { text: 'Component Profile & Loaders', link: '/concepts/component-profile' },
      { text: 'Pre-Done Decisions & Spin Design', link: '/concepts/pre-done-decisions' },
      { text: 'CLI & Launcher Reference', link: '/reference/cli-and-launcher' },
      { text: 'Bundled MCP Tools & API', link: '/reference/mcp-tools' }
    ]
  },
  {
    text: 'Upstream Kompile Docs',
    collapsed: false,
    items: [
      { text: 'Contextual Intelligence Walkthrough (:8083)', link: 'https://getkompile.github.io/kompile/getting-started/contextual-intelligence-walkthrough' },
      { text: 'Graphs & Grounded Reasoning', link: 'https://getkompile.github.io/kompile/concepts/graphs-and-reasoning' },
      { text: 'Ontologies & Fuzzy Types', link: 'https://getkompile.github.io/kompile/concepts/ontologies-and-type-schemas' },
      { text: 'Reasoning Traces & Explainability', link: 'https://getkompile.github.io/kompile/concepts/reasoning-traces' },
      { text: 'Kompile Spins', link: 'https://getkompile.github.io/kompile/cli/spins' }
    ]
  },
  {
    text: 'Analyst Side',
    collapsed: true,
    items: [
      { text: '← Back to Analysts & Ops', link: '/analysts/' },
      { text: 'Pre-Done Playbooks', link: '/playbooks/' },
      { text: 'Obsidian Plugin', link: '/analysts/obsidian' }
    ]
  }
]

export default defineConfig({
  lang: 'en-US',
  title: 'Krucible',
  description:
    'Local-first decision support harness for messy operational data — forge spreadsheets, PDFs, ERPs, and workspace feeds into verifiable .kgraph decision briefs with proof traces.',
  base,
  cleanUrls: true,
  lastUpdated: true,

  srcExclude: ['node_modules/**'],

  head: [
    ['link', { rel: 'icon', type: 'image/svg+xml', href: `${base}krucible-favicon.svg` }],
    ['meta', { property: 'og:image', content: `https://getkompile.github.io${base}images/logo/krucible-logo.jpg` }],
    ['link', { rel: 'preconnect', href: 'https://fonts.googleapis.com' }],
    ['link', { rel: 'preconnect', href: 'https://fonts.gstatic.com', crossorigin: '' }],
    [
      'link',
      {
        rel: 'stylesheet',
        href: 'https://fonts.googleapis.com/css2?family=Inter:wght@100..900&family=Lexend:wght@400;500;600;700&display=swap'
      }
    ]
  ],

  themeConfig: {
    logo: {
      src: '/images/logo/krucible-logo.jpg',
      alt: 'Krucible'
    },
    siteTitle: 'Krucible',

    search: {
      provider: 'local'
    },

    nav: [
      { text: 'How It Works', link: '/how-it-works' },
      { text: 'Analysts & Ops', link: '/analysts/', activeMatch: '^/(analysts|getting-started)/' },
      { text: '11 ERPs', link: '/analysts/erp-integrations' },
      { text: 'Playbooks', link: '/playbooks/' },
      { text: 'Obsidian Plugin', link: '/analysts/obsidian' },
      {
        text: 'For Developers',
        link: '/developers/',
        activeMatch: '^/(developers|concepts|reference|getting-started/(installation|upstream-kompile))'
      },
      {
        text: 'Upstream Kompile',
        link: 'https://getkompile.github.io/kompile/'
      }
    ],

    sidebar: {
      '/developers/': developerSidebar,
      '/concepts/': developerSidebar,
      '/reference/': developerSidebar,
      '/getting-started/installation': developerSidebar,
      '/getting-started/upstream-kompile': developerSidebar,
      '/': analystSidebar
    },

    socialLinks: [
      { icon: 'github', link: 'https://github.com/GetKompile/krucible-harness' }
    ],

    editLink: {
      pattern: 'https://github.com/GetKompile/krucible-harness/edit/main/docs/:path',
      text: 'Edit this page on GitHub'
    },

    footer: {
      message: 'Krucible — Local-First Decision Support Harness (powered by Kompile). Released under the Apache-2.0 License.',
      copyright: 'Copyright © 2026 Kompile Inc.'
    }
  }
})
