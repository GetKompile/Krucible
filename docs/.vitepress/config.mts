import { defineConfig } from 'vitepress'

const base = process.env.DOCS_BASE || '/'
const siteOrigin = (process.env.DOCS_SITE_ORIGIN || 'https://krucible.getkompile.com').replace(/\/+$/, '')
const siteUrl = `${siteOrigin}${base}`

const analystSidebar = [
  {
    text: 'For Analysts & Ops Teams',
    collapsed: false,
    items: [
      { text: '← Home', link: '/' },
      { text: 'Key Concepts (Plain English)', link: '/analysts/key-concepts' },
      { text: 'How Krucible Works', link: '/how-it-works' },
      { text: 'Start Here (Analyst Guide)', link: '/analysts/' },
      { text: 'Excel, PDFs & Messy Tables', link: '/analysts/spreadsheets-and-pdfs' },
      { text: '11 Read-Only ERP Integrations', link: '/analysts/erp-integrations' },
      { text: 'AI Providers & Local Models', link: '/analysts/providers-and-models' },
      { text: 'Visual Catalog Explorer', link: '/analysts/contextual-intelligence' },
      { text: 'Obsidian Notes Plugin', link: '/analysts/obsidian' },
      { text: 'Read-Only Team Chat (Slack/Discord)', link: '/analysts/channels' },
      { text: 'Benchmarks by Domain (118 Suites)', link: '/concepts/benchmarks-by-domain' },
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
    text: 'Developer & Integrator Docs',
    collapsed: true,
    items: [
      { text: 'Switch to For Developers →', link: '/developers/' }
    ]
  }
]

const developerSidebar = [
  {
    text: 'For Developers & Integrators',
    collapsed: false,
    items: [
      { text: 'Developer Overview', link: '/developers/' },
      { text: 'Installation, Builds & Spins', link: '/getting-started/installation' },
      { text: 'Upstream Kompile Harness', link: '/getting-started/upstream-kompile' },
      { text: 'ERP Endpoint & Auth Specs', link: '/developers/erp-endpoints' }
    ]
  },
  {
    text: 'Architecture Deep Dives',
    collapsed: false,
    items: [
      { text: 'Verification & Proof Traces', link: '/concepts/verification-and-proof-traces' },
      { text: 'Benchmarks by Domain (118 Suites)', link: '/concepts/benchmarks-by-domain' },
      { text: 'Component Profile & Messy-Data Loaders', link: '/concepts/component-profile' },
      { text: 'Pre-Done Decisions & Spin Design', link: '/concepts/pre-done-decisions' }
    ]
  },
  {
    text: 'CLI, MCP & Integration',
    collapsed: false,
    items: [
      { text: 'CLI & Launcher Reference', link: '/reference/cli-and-launcher' },
      { text: '28 Bundled MCP Tools & HTTP API', link: '/reference/mcp-tools' },
      { text: 'Changelog', link: '/changelog' }
    ]
  },
  {
    text: 'Upstream Kompile Docs',
    collapsed: false,
    items: [
      { text: 'Contextual Intelligence Walkthrough (:8083)', link: 'https://docs.getkompile.com/getting-started/contextual-intelligence-walkthrough' },
      { text: 'Graphs & Grounded Reasoning', link: 'https://docs.getkompile.com/concepts/graphs-and-reasoning' },
      { text: 'Graph & RAG Benchmarks (118 Suites)', link: 'https://docs.getkompile.com/concepts/graph-benchmarks' },
      { text: 'Ontologies & Fuzzy Types', link: 'https://docs.getkompile.com/concepts/ontologies-and-type-schemas' },
      { text: 'Reasoning Traces & Explainability', link: 'https://docs.getkompile.com/concepts/reasoning-traces' },
      { text: 'Local Models (local-runtime)', link: 'https://docs.getkompile.com/local-models/' },
      { text: 'Kompile Spins & Extensions', link: 'https://docs.getkompile.com/cli/spins' }
    ]
  },
  {
    text: 'Analyst Side',
    collapsed: false,
    items: [
      { text: '← Back to Analysts & Ops', link: '/analysts/' },
      { text: 'Key Concepts (Plain English)', link: '/analysts/key-concepts' },
      { text: 'Excel, PDFs & Messy Tables', link: '/analysts/spreadsheets-and-pdfs' },
      { text: '11 Read-Only ERP Integrations', link: '/analysts/erp-integrations' },
      { text: 'Step-by-Step Playbooks', link: '/playbooks/' }
    ]
  }
]

export default defineConfig({
  lang: 'en-US',
  title: 'Krucible',
  description:
    'Organize messy product catalogs, large SKU and parts lists, spreadsheets, scanned PDFs, and live ERP exports into clear, citation-backed answers — right on your own computer.',
  base,
  cleanUrls: true,
  lastUpdated: true,
  sitemap: {
    hostname: siteUrl
  },

  rewrites: {
    ':dir/README.md': ':dir/index.md',
    ':dir/:sub/README.md': ':dir/:sub/index.md'
  },

  srcExclude: ['node_modules/**'],

  head: [
    ['link', { rel: 'icon', type: 'image/svg+xml', href: `${base}krucible-favicon.svg` }],
    ['meta', { name: 'theme-color', content: '#EA580C' }],
    ['meta', { property: 'og:type', content: 'website' }],
    ['meta', { property: 'og:title', content: 'Krucible — Organize Messy Catalogs, Parts & Operational Data' }],
    [
      'meta',
      {
        property: 'og:description',
        content:
          'Turn messy product catalogs, thousands of SKUs and parts, supplier spreadsheets, scanned PDFs, and 11 live ERPs into clear, citation-backed answers — right on your own computer.'
      }
    ],
    ['meta', { property: 'og:image', content: `${siteOrigin}${base}images/logo/krucible-logo.jpg` }],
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
      { text: 'Key Concepts', link: '/analysts/key-concepts' },
      { text: 'How It Works', link: '/how-it-works' },
      { text: 'Analyst Guide', link: '/analysts/', activeMatch: '^/(analysts|getting-started)/' },
      { text: 'Excel & PDFs', link: '/analysts/spreadsheets-and-pdfs' },
      { text: '11 ERPs', link: '/analysts/erp-integrations' },
      { text: 'Playbooks', link: '/playbooks/' },
      {
        text: 'For Developers',
        link: '/developers/',
        activeMatch: '^/(developers|concepts|reference|getting-started/(installation|upstream-kompile))'
      },
      {
        text: 'Kompile',
        link: 'https://docs.getkompile.com/'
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
      { icon: 'github', link: 'https://github.com/GetKompile/Krucible' },
      { icon: 'discord', link: 'https://discord.gg/wjbxqVZFdF' }
    ],

    editLink: {
      pattern: 'https://github.com/GetKompile/Krucible/edit/main/docs/:path',
      text: 'Edit this page on GitHub'
    },

    footer: {
      message: `Krucible — Local-First Workbench for Messy Catalogs & Operational Data (powered by Kompile). <a href="${base}changelog">Changelog</a> · <a href="${base}llms.txt">llms.txt</a> · <a href="${base}openapi.json">OpenAPI</a> · <a href="https://discord.gg/wjbxqVZFdF">Discord</a> · Apache-2.0 License.`,
      copyright: 'Copyright © 2026–2027 Kompile Inc.'
    }
  }
})
