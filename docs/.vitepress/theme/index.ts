import type { Theme } from 'vitepress'
import DefaultTheme from 'vitepress/theme'
import { h } from 'vue'
import CommunityCta from './components/CommunityCta.vue'
import CommunityCtaBanner from './components/CommunityCtaBanner.vue'
import InstallWidget from './components/InstallWidget.vue'
import { initDocsPostHog } from './posthog'
import './custom.css'

export default {
  extends: DefaultTheme,
  Layout() {
    return h(DefaultTheme.Layout, null, {
      'nav-bar-content-after': () => h(CommunityCta, { placement: 'navbar' }),
      'nav-screen-content-after': () => h(CommunityCta, { placement: 'drawer' }),
      'doc-after': () => h(CommunityCtaBanner)
    })
  },
  enhanceApp({ app, router }) {
    app.component('InstallWidget', InstallWidget)
    app.component('CommunityCta', CommunityCta)
    initDocsPostHog(router, 'krucible_docs')
  }
} satisfies Theme
