import DefaultTheme from 'vitepress/theme'
import type { Theme } from 'vitepress'
import Layout from './Layout.vue'
import Status from './Status.vue'
import './style.css'
import './legacy.css'

// 기본 테마의 검색 창·코드 블록만 빌려 쓰고, 화면 틀(Layout)은 위키용으로 새로 만든다.
export default {
  extends: DefaultTheme,
  Layout,
  enhanceApp({ app }) {
    app.component('Status', Status)
  },
} satisfies Theme
