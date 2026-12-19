/* =============================================================
 * 사이트맵. 최상위 섹션이 머리 탭이 되고, children 이 사이드바가 돼요.
 *   섹션: { id, title, layout: 'doc' | 'wide' | 'overview', sidebar?, overviewGrouping?: 'flat' | 'groups', children }
 *   탭 그룹: { id, title, page, display: 'tabs', children: [다른 탭 페이지 id] } → 사이드바에는 링크 하나, 페이지 안에서 탭
 *   묶음: { id, title, children } → 사이드바에서 접고 펴요
 * ============================================================= */
window.TDS = window.TDS || {};

TDS.navigation = [
  {
    id: 'progress',
    title: 'Progress Board',
    layout: 'overview',
    sidebar: false,
    children: [
      { id: 'progress-tabs', title: 'Progress Board', page: 'progress-board', display: 'tabs', children: ['screens'] },
    ],
  },
  {
    id: 'foundations',
    title: 'Foundations',
    layout: 'wide',
    overviewGrouping: 'flat',
    children: [
      'foundations-overview',
      'design-tokens',
      { id: 'g-color', title: 'Color', page: 'color', display: 'tabs', children: ['color-semantic', 'color-palette', 'color-usage'] },
      { id: 'g-typography', title: 'Typography', page: 'typography', display: 'tabs', children: ['type-scale', 'type-matrix'] },
      /* 탭 양식은 원본과 같아요: Overview · Tokens · Usage (Icon만 Overview · Usage · Library) */
      { id: 'g-states', title: 'State', page: 'states', display: 'tabs', children: ['states-tokens', 'states-usage'] },
      { id: 'g-elevation', title: 'Elevation', page: 'elevation', display: 'tabs', children: ['elevation-tokens', 'elevation-usage'] },
      { id: 'g-icon', title: 'Icon', page: 'icon', display: 'tabs', children: ['icon-usage', 'icon-library'] },
      { id: 'g-spacing', title: 'Spacing', page: 'spacing', display: 'tabs', children: ['spacing-tokens', 'spacing-usage'] },
      { id: 'g-radius', title: 'Radius', page: 'radius', display: 'tabs', children: ['radius-tokens', 'radius-usage'] },
      'stroke',
      'layout',
      'motion',
      /* 시작 전: 사이드바에 회색으로만 보여요(pages.js 의 disabled) */
      'voice-and-tone',
      'writing',
      'feedback',
    ],
  },
  {
    id: 'components',
    title: 'Components',
    layout: 'wide',
    overviewGrouping: 'groups',
    children: ['components-overview'].concat(
      (TDS.componentGroups || [])
        .map((g) => ({
          id: 'cg-' + g.id,
          title: g.title,
          children: TDS.codeComponents.concat(TDS.serviceComponents || []).filter((c) => c.group === g.id).map((c) => c.id),
        }))
        .filter((g) => g.children.length)
    ),
  },
  {
    id: 'resources',
    title: 'Resources',
    layout: 'doc',
    overviewGrouping: 'flat',
    children: ['resources-overview', 'migration-guide', 'figma-file', 'figma-sets', 'code-tokens', 'changelog', 'glossary', 'contributing'],
  },
];
