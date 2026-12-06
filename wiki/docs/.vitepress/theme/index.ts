import DefaultTheme from 'vitepress/theme'
import type { Theme } from 'vitepress'
import Layout from './Layout.vue'
import TryTyping from './TryTyping.vue'
import './style.css'

// 기본 테마의 코드 블록 등만 빌려 쓰고, 화면 틀(Layout)은 위키용으로 새로 만든다.
export default {
  extends: DefaultTheme,
  Layout,
  // 움직여 보기: Markdown에서 <TryTyping /> 로 쓴다
  enhanceApp({ app }) {
    app.component('TryTyping', TryTyping)
  },
} satisfies Theme
