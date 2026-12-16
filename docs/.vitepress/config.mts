import { defineConfig } from 'vitepress'

const base = process.env.DOCS_BASE || '/Krucible/'

const analystSidebar = [
  {
    text: 'For Analysts & Ops Teams',
    collapsed: false,
    items: [
      { text: '← Home', link: '/' },
      { text: 'How Krucible Works', link: '/how-it-works' },
      { text: 'Start Here (Analyst Guide)', link: '/analysts/' },
      { text: 'Excel, PDFs & Messy Tables', link: '/analysts/spreadsheets-and-pdfs' },
      { text: '11 Read-Only ERP Integrations', link: '/analysts/erp-integrations' },
      { text: 'AI Providers & Local Models', link: '/analysts/providers-and-models' },
      { text: 'Contextual Intelligence (:8083)', link: '/analysts/contextual-intelligence' },
      { text: 'Obsidian Decision Vault Plugin', link: '/analysts/obsidian' },
      { text: 'Read-Only Ops Channels (Slack/Discord)', link: '/analysts/channels' },
      { text: 'Quick Start & First Check', link: '/getting-started/' }
    ]
  },
  {
    text: 'Step-by-Step Playbooks',
    collapsed: false,
    items: [
      { text: 'Playbooks Overview', link: '/playbooks/' },
      { text: '1. SKU Cold-Chain Fulfillment', link: '/playbooks/sku-cold-chain' },
      { text: '2. AP Invoice 3-Way Match', link: '/playbooks/invoice-three-way-match' },
      { text: '3. Vendor Tariff & Waiver Audit', link: '/playbooks/tariff-contract-audit' },
      { text: '4. Live Read-Only ERP Reconciliation', link: '/playbooks/erp-live-reconciliation' }
    ]
  },
  {
    text: 'Developer Side',
    collapsed: true,
    items: [
      { text: 'Switch to For Developers →', link: '/developers/' },
      { text: 'Verification & Proof Traces →', link: '/concepts/verification-and-proof-traces' },
      { text: 'Component Profile & Loaders →', link: '/concepts/component-profile' },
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
    text: 'Architecture Deep Dives',
    collapsed: false,
    items: [
      { text: 'Verification & Proof Traces', link: '/concepts/verification-and-proof-traces' },
      { text: 'Component Profile & Messy-Data Loaders', link: '/concepts/component-profile' },
      { text: 'Pre-Done Decisions & Spin Design', link: '/concepts/pre-done-decisions' }
    ]
  },
  {
    text: 'CLI, MCP & Integration',
    collapsed: false,
    items: [
      { text: 'CLI & Launcher Reference', link: '/reference/cli-and-launcher' },
      { text: '27 Bundled MCP Tools & HTTP API', link: '/reference/mcp-tools' }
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
      { text: 'Local Models (local-runtime)', link: 'https://getkompile.github.io/kompile/local-models/' },
      { text: 'Kompile Spins & Extensions', link: 'https://getkompile.github.io/kompile/cli/spins' }
    ]
  },
  {
    text: 'Analyst Side',
    collapsed: false,
    items: [
      { text: '← Back to Analysts & Ops', link: '/analysts/' },
      { text: 'Excel, PDFs & Messy Tables', link: '/analysts/spreadsheets-and-pdfs' },
      { text: '11 Read-Only ERP Integrations', link: '/analysts/erp-integrations' },
      { text: 'Step-by-Step Playbooks', link: '/playbooks/' },
      { text: 'Obsidian Decision Vault Plugin', link: '/analysts/obsidian' }
    ]
  }
]

export default defineConfig({
  lang: 'en-US',
  title: 'Krucible',
  description:
    'Audit-ready decision support for analysts and operations teams — reconcile conflicting Excel workbooks, scanned PDFs, emails, and live ERP exports with exact cell, row, and page citations.',
  base,
  cleanUrls: true,
  lastUpdated: true,

  rewrites: {
    ':dir/README.md': ':dir/index.md',
    ':dir/:sub/README.md': ':dir/:sub/index.md'
  },

  srcExclude: ['node_modules/**'],

  head: [
    ['link', { rel: 'icon', type: 'image/svg+xml', href: `${base}krucible-favicon.svg` }],
    ['meta', { name: 'theme-color', content: '#EA580C' }],
    ['meta', { property: 'og:type', content: 'website' }],
    ['meta', { property: 'og:title', content: 'Krucible — Audit-Ready Decision Support for Messy Operational Data' }],
    [
      'meta',
      {
        property: 'og:description',
        content:
          'Turn conflicting spreadsheets, scanned PDFs, emails, and 11 live ERPs into clear, citation-backed decisions — right on your own machine.'
      }
    ],
    ['meta', { property: 'og:image', content: `https://getkompile.github.io${base}images/logo/krucible-logo.jpg` }],
    ['meta', { name: 'twitter:card', content: 'summary_large_image' }],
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
      { text: 'Home', link: '/' },
      { text: 'How It Works', link: '/how-it-works' },
      { text: 'Analyst Guide', link: '/analysts/', activeMatch: '^/(analysts|getting-started)/' },
      { text: 'Excel & PDFs', link: '/analysts/spreadsheets-and-pdfs' },
      { text: '11 ERPs', link: '/analysts/erp-integrations' },
      { text: 'Playbooks', link: '/playbooks/' },
      { text: 'Obsidian', link: '/analysts/obsidian' },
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
      { icon: 'github', link: 'https://github.com/GetKompile/Krucible' }
    ],

    editLink: {
      pattern: 'https://github.com/GetKompile/Krucible/edit/main/docs/:path',
      text: 'Edit this page on GitHub'
    },

    footer: {
      message: 'Krucible — Local-First Decision Support Harness (powered by Kompile). Released under the Apache-2.0 License.',
      copyright: 'Copyright © 2026 Kompile Inc.'
    }
  }
})
