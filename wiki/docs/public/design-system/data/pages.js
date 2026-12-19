/* =============================================================
 * 페이지 정보. 본문은 content/pages/*.jsx 에 같은 id로 있어요.
 *   title        제목(탭 그룹이면 탭 문서의 제목)
 *   navLabel     사이드바 이름(없으면 title)
 *   tabLabel     탭 이름
 *   kind         'overview' 이면 카드 목록 페이지
 *   description  제목 아래 한두 문장
 *   meta         설명 아래 작은 줄(기준·기준일)
 *   design/code  상태 key (data/statuses.js) · designNote/codeNote 는 배지 옆 짧은 말
 *   origin       값의 출처(사이트맵 정보에 보임)
 *   disabled     아직 쓸 내용이 없어 메뉴만 흐리게 보임
 *   thumb        Overview 카드 그림: { swatches: [...] } 또는 { text }
 * ============================================================= */
window.TDS = window.TDS || {};

const FIGMA_SRC = 'Figma 파운데이션 페이지 (변수·스타일)';
const CODE_SRC = 'client/src/index.css · client/docs/specs/client-design-*.md';
const UI_SRC = 'client/src/shared/ui · client/docs/specs/client-ui-components.md';

TDS.pages = {
  /* ---------- Progress Board ---------- */
  'progress-board': {
    title: 'Progress Board', tabLabel: 'Overview',
    description: '디자인 시스템 리뉴얼을 디자인 → 코드 → 점검 순서로 진행해요. 앞으로 할 일은 로드맵에, 지금까지 만든 초안은 "출발점"에, 정할 항목은 "결정 남은 항목"에 모았어요.',
    descriptionInTabs: true, toc: false,
    origin: '이 사이트의 페이지 상태 · data/statuses.js',
  },
  screens: {
    title: 'Screens', tabLabel: 'Screens',
    description: '리뉴얼한 디자인 시스템을 화면마다 입혔는지 추적해요. 화면 목록은 위키 화면 설계서에서 왔어요.',
    descriptionInTabs: true, toc: false,
    origin: '위키 화면 설계서 (wiki/docs/screens/*.md)',
  },

  /* ---------- Foundations ---------- */
  'foundations-overview': {
    title: 'Foundations', kind: 'overview',
    description: '색·글자·간격·라운드·그림자처럼 화면을 그리는 바탕 값이에요. 기준은 Figma 변수와 스타일이에요.',
  },
  'design-tokens': {
    title: 'Design Tokens',
    description: 'Figma 변수·스타일이 어떤 묶음으로 나뉘고, 코드의 어떤 이름으로 옮겨지는지 봐요.',
    meta: '기준 Figma 2026-12-19',
    design: 'review', code: 'applied', codeNote: '12/19 초안 26개는 미반영',
    origin: FIGMA_SRC + ' · ' + CODE_SRC,
    thumb: { text: 'Aa / #' },
  },
  color: {
    title: 'Color', tabLabel: 'Overview',
    description: '역할(글자·아이콘·바탕·선·브랜드·상태·힌트)로 색을 골라요. 원색 팔레트는 역할 변수가 가리키는 값이라 화면에 직접 칠하지 않아요.',
    meta: 'Light Mode · 기준 Figma 2026-12-19',
    design: 'review', designNote: '12/19 초안 26개 검토 전', code: 'applied', codeNote: '초안 26개는 코드에 없음',
    origin: FIGMA_SRC + ' Color 컬렉션',
    thumb: { swatches: ['#FF8D23', '#9361E5', '#1A1A1A', '#F6F6F6'] },
  },
  'color-semantic': {
    title: 'Color · Semantic', tabLabel: 'Semantic',
    design: 'review', designNote: '초안 26개 검토 전', code: 'applied', codeNote: '초안 26개는 코드에 없음',
    origin: FIGMA_SRC + ' Color 컬렉션',
  },
  'color-palette': {
    title: 'Color · Palette', tabLabel: 'Palette',
    design: 'review', code: 'applied', codeNote: '초안 8개는 코드에 없음',
    origin: FIGMA_SRC + ' Palette/*',
  },
  'color-usage': {
    title: 'Color · Usage', tabLabel: 'Usage',
    design: 'undecided', designNote: '주황 버튼 글자색 · 회색 글자 대비 결정 전', code: 'notApplicable',
    origin: FIGMA_SRC + ' Color 메모 · WCAG 계산',
  },
  typography: {
    title: 'Typography', tabLabel: 'Overview',
    description: '글꼴은 Pretendard Variable 하나예요. 크기·굵기·행간은 Figma 텍스트 스타일 22개가 기준이에요.',
    meta: '기준 Figma 텍스트 스타일 22개 · 2026-12-19',
    design: 'review', designNote: '겹치는 스타일 3개 정리 전', code: 'applied',
    origin: FIGMA_SRC + ' 텍스트 스타일',
    thumb: { text: '가 Aa' },
  },
  'type-scale': {
    title: 'Type Scale', tabLabel: 'Type Scale',
    design: 'review', code: 'applied',
    origin: FIGMA_SRC + ' 텍스트 스타일 · client-design-typography.md',
  },
  'type-matrix': {
    title: 'Type Matrix', tabLabel: 'Type Matrix',
    description: '크기 × 굵기로 어떤 스타일이 있는지 한눈에 봐요. 빈칸은 Figma에 스타일이 없는 조합이에요.',
    descriptionInTabs: true,
    design: 'review', code: 'applied',
    origin: FIGMA_SRC + ' 텍스트 스타일',
  },
  states: {
    title: 'State', tabLabel: 'Overview',
    description: '누를 수 있는 요소가 기본 · 마우스 올림 · 눌림 · 비활성 · 선택 · 포커스일 때 어떻게 달라지는지예요. 지금은 버튼과 입력 칸에만 현행 값이 있어요.',
    meta: '기준 Figma 버튼 설명 · client-ui-components.md',
    design: 'currentOnly', designNote: '상태 6종 정의 전', code: 'applied', codeNote: '버튼 · 입력 칸만',
    origin: FIGMA_SRC + ' · ' + UI_SRC,
    thumb: { text: 'hover · pressed' },
  },
  'states-tokens': {
    title: 'State · Tokens', tabLabel: 'Tokens',
    description: '상태를 그릴 때 쓰는 색과 효과예요. 상태 전용 토큰은 아직 없고, 역할 색을 빌려 써요.',
    descriptionInTabs: true,
    design: 'currentOnly', code: 'applied',
    origin: FIGMA_SRC + ' · ' + UI_SRC,
  },
  'states-usage': {
    title: 'State · Usage', tabLabel: 'Usage',
    description: '컴포넌트마다 어떤 상태가 있고 어떻게 그리는지예요.',
    descriptionInTabs: true,
    design: 'notDefined', designNote: '상태별 규칙 정하기 전', code: 'notApplicable',
    origin: UI_SRC,
  },
  elevation: {
    title: 'Elevation', tabLabel: 'Overview',
    description: '화면 위에 무엇이 어떤 순서로 겹치고, 어떻게 떠 보이게 하는지예요. 그림자·빛·포커스·흐림 스타일은 있고, 요소별로 어느 것을 쓸지는 정하기 전이에요.',
    meta: '기준 Figma 효과 스타일 14개 · 칠 스타일(그라데이션) 5개',
    design: 'currentOnly', designNote: '요소별 쓰임 결정 전', code: 'applied', codeNote: '그림자 4개 · 포커스',
    origin: FIGMA_SRC + ' 효과 스타일',
    thumb: { shadow: true },
  },
  'elevation-tokens': {
    title: 'Elevation · Tokens', tabLabel: 'Tokens',
    design: 'currentOnly', designNote: '같은 값 흐림 2개 정리 전', code: 'applied',
    origin: FIGMA_SRC + ' 효과 스타일 · client-design-layout.md "그림자"',
  },
  'elevation-usage': {
    title: 'Elevation · Usage', tabLabel: 'Usage',
    description: '그림자를 언제 쓰고 언제 쓰지 않는지예요.',
    descriptionInTabs: true,
    design: 'notDefined', designNote: '그림자 쓰는 기준 정하기 전', code: 'notApplicable',
    origin: UI_SRC,
  },
  spacing: {
    title: 'Spacing', tabLabel: 'Overview',
    description: 'auto layout의 간격과 안쪽 여백에 거는 값이에요. 4의 배수가 기본이고, 2·6·10·14·18·22·30은 작은 조정용이에요.',
    meta: '기준 Figma Spacing & Radius 컬렉션',
    design: 'review', code: 'applied',
    origin: FIGMA_SRC + ' Spacing/*',
    thumb: { bars: [8, 16, 24, 32] },
  },
  'spacing-tokens': {
    title: 'Spacing · Tokens', tabLabel: 'Tokens',
    design: 'review', designNote: '이름 없는 변수 5개 정리 전', code: 'applied',
    origin: FIGMA_SRC + ' Spacing/* · client-design-layout.md "간격"',
  },
  'spacing-usage': {
    title: 'Spacing · Usage', tabLabel: 'Usage',
    description: '어떤 간격을 어디에 쓰는지예요.',
    descriptionInTabs: true,
    design: 'notDefined', designNote: '자리별 간격 규칙 정하기 전', code: 'notApplicable',
    origin: FIGMA_SRC + ' 화면',
  },
  radius: {
    title: 'Radius', tabLabel: 'Overview',
    description: '모서리에 거는 값이에요. 화면마다 Figma에 적힌 Radius 변수를 그대로 써요.',
    meta: '기준 Figma Spacing & Radius 컬렉션',
    design: 'review', designNote: '홀수 라운드 3·5·15 정리 전', code: 'applied',
    origin: FIGMA_SRC + ' Radius/*',
    thumb: { radius: true },
  },
  'radius-tokens': {
    title: 'Radius · Tokens', tabLabel: 'Tokens',
    design: 'review', code: 'applied',
    origin: FIGMA_SRC + ' Radius/* · client-design-layout.md "라운드"',
  },
  'radius-usage': {
    title: 'Radius · Usage', tabLabel: 'Usage',
    description: '어떤 라운드를 어느 요소에 쓰는지예요.',
    descriptionInTabs: true,
    design: 'currentOnly', designNote: '요소별 단계 정하기 전', code: 'applied',
    origin: 'client-design-layout.md "라운드"',
  },
  stroke: {
    title: 'Stroke',
    description: '선 굵기 변수 3개예요.',
    design: 'review', code: 'notApplied', codeNote: '토큰 없음',
    origin: FIGMA_SRC + ' Stroke/*',
    thumb: { text: '— — —' },
  },
  icon: {
    title: 'Icon', tabLabel: 'Overview',
    description: '아이콘은 Figma "아이콘/에셋" 페이지에 있어요. 크기 · 선 굵기 · 색 규칙은 아직 없어요.',
    design: 'notDefined', designNote: '크기 · 색 규칙 정하기 전', code: 'applied', codeNote: 'Icon 컴포넌트',
    origin: 'Figma 아이콘/에셋 페이지 (386:8160)',
    thumb: { text: '◎ ✓ ✕' },
  },
  'icon-usage': {
    title: 'Icon · Usage', tabLabel: 'Usage',
    description: '아이콘을 어디에, 어떤 크기와 색으로 쓰는지예요.',
    descriptionInTabs: true,
    design: 'notDefined', designNote: '쓰는 규칙 정하기 전', code: 'notApplicable',
    origin: 'Figma 아이콘/에셋 페이지 · Icon 컴포넌트',
  },
  'icon-library': {
    title: 'Icon · Library', tabLabel: 'Library',
    description: '따닥에서 쓰는 아이콘 목록이에요.',
    descriptionInTabs: true,
    design: 'notDefined', designNote: '목록 정리 전', code: 'applied', codeNote: 'shared/assets',
    origin: 'Figma 아이콘/에셋 페이지 (386:8160) · client/src/shared/assets',
  },
  layout: {
    title: 'Layout',
    description: '화면 크기와 머리·마진, 버튼 크기예요. 코드 문서에 있는 값을 옮겼어요.',
    design: 'currentOnly', code: 'applied',
    origin: 'client/docs/specs/client-design-layout.md',
    thumb: { text: '1920 × 1080' },
  },
  motion: {
    title: 'Motion',
    description: 'Figma 프로토타입을 코드로 옮긴 애니메이션이에요. 움직임 규칙(길이·곡선 단계)은 아직 없어요.',
    design: 'currentOnly', code: 'applied', codeNote: '토큰 9개',
    origin: 'client/docs/specs/client-design-layout.md "애니메이션"',
    thumb: { text: '0.32s' },
  },

  /* 시작 전: 사이드바·Overview 카드에서 회색으로 눌리지 않아요 */
  'voice-and-tone': { title: 'Voice and Tone', disabled: true, description: '따닥다운 말투 원칙' },
  writing: { title: 'Writing', disabled: true, description: '버튼 · 오류 · 안내 문구 규칙' },
  feedback: { title: 'Feedback', disabled: true, description: '토스트 · 다이얼로그 · 빈 화면 · 로딩 쓰임 구분' },

  /* ---------- Components ---------- */
  'components-overview': {
    title: 'Components', kind: 'overview',
    description: '여러 화면이 함께 쓰는 공용 컴포넌트와, 한 기능에서만 쓰는 서비스 컴포넌트예요. 모두 "현행만"에서 시작해요.',
  },
  'figma-sets': {
    title: 'Figma Sets',
    description: 'Figma "컴포넌트" 페이지의 컴포넌트 세트 35개예요. 화면을 그리며 만든 것이라 모두 "현행만"에서 시작해요.',
    design: 'currentOnly', code: 'notApplicable',
    origin: 'Figma 컴포넌트 페이지',
    thumb: { text: '35' },
  },

  /* ---------- Resources ---------- */
  'resources-overview': {
    title: 'Resources', kind: 'overview',
    description: '원본 파일과 코드, 바뀐 기록, 이 사이트를 고치는 법이에요.',
  },
  'migration-guide': { title: 'Migration Guide', disabled: true, description: '지금 코드 → 리뉴얼 토큰 · 컴포넌트로 바꾸는 방법' },
  glossary: { title: 'Glossary', disabled: true, description: 'Primitive · Semantic · 현행 · 초안 같은 말의 뜻' },
  'figma-file': {
    title: 'Figma File',
    description: '값의 기준인 Figma 파일에서 어디를 보면 되는지 적었어요.',
    origin: 'Figma 파일',
  },
  'code-tokens': {
    title: 'Code Tokens',
    description: 'Figma 변수가 코드(client/src/index.css)의 어떤 토큰으로 들어가 있는지 봐요.',
    origin: CODE_SRC,
  },
  changelog: {
    title: 'Changelog',
    description: '이 사이트와 Figma 값이 바뀐 기록이에요.',
  },
  contributing: {
    title: 'Contributing',
    description: '이 사이트를 고치는 법이에요. 디자이너도 Claude에 이 페이지를 주고 고칠 수 있어요.',
    origin: 'wiki/docs/public/design-system/',
  },
};

/* 컴포넌트 페이지는 data/components.js 에서 만들어요 */
(TDS.codeComponents || []).concat(TDS.serviceComponents || []).forEach((c) => {
  TDS.pages[c.id] = {
    title: c.name,
    navLabel: c.ko ? c.name + ' · ' + c.ko : undefined,
    description: c.summary,
    design: 'currentOnly', code: 'applied',
    origin: c.group === 'service' ? 'client/src/' + c.file.split(' · ')[0] : UI_SRC,
  };
});
