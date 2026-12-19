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
      { id: 'g-typography', title: 'Typography', page: 'typography', display: 'tabs', children: ['type-scale'] },
      { id: 'g-elevation', title: 'Elevation', page: 'elevation', display: 'tabs', children: ['elevation-tokens'] },
      'icon',
      { id: 'g-spacing', title: 'Spacing', page: 'spacing', display: 'tabs', children: ['spacing-tokens'] },
      { id: 'g-radius', title: 'Radius', page: 'radius', display: 'tabs', children: ['radius-tokens'] },
      'stroke',
      'layout',
      'motion',
    ],
  },
  {
    id: 'components',
    title: 'Components',
    layout: 'wide',
    overviewGrouping: 'groups',
    children: ['components-overview', 'figma-sets'].concat(
      (TDS.componentGroups || []).map((g) => ({
        id: 'cg-' + g.id,
        title: g.title,
        children: TDS.codeComponents.filter((c) => c.group === g.id).map((c) => c.id),
      }))
    ),
  },
  {
    id: 'resources',
    title: 'Resources',
    layout: 'doc',
    overviewGrouping: 'flat',
    children: ['resources-overview', 'figma-file', 'code-tokens', 'changelog', 'contributing'],
  },
];
