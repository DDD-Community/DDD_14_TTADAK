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
const UI_SRC = 'Figma 컴포넌트 페이지 · client/src/shared/ui';

TDS.pages = {
  /* ---------- Progress Board ---------- */
  'progress-board': {
    title: 'Progress Board', tabLabel: 'Overview',
    description: '디자인 시스템 리뉴얼을 디자인 → 코드 → 점검 순서로 진행해요. 2사이클 Figma로 디자인 값은 새로 정해졌고, 코드는 아직 1사이클 값이에요. 정할 항목은 "결정 남은 항목"에 모았어요.',
    descriptionInTabs: true, toc: false,
    origin: '이 사이트의 페이지 상태 · data/statuses.js',
  },
  screens: {
    title: 'Screens', tabLabel: 'Screens',
    description: '2사이클 디자인을 화면마다 입혔는지 추적해요. 화면 목록과 번호는 Figma "(d) 2사이클 UI - 최종본" 페이지에서 왔어요.',
    descriptionInTabs: true, toc: false,
    origin: 'Figma (d) 2사이클 UI - 최종본 (3065:13400)',
  },

  /* ---------- Foundations ---------- */
  'foundations-overview': {
    title: 'Foundations', kind: 'overview',
    description: '색·글자·간격·라운드·그림자처럼 화면을 그리는 바탕 값이에요. 기준은 Figma 변수와 스타일이에요.',
  },
  'design-tokens': {
    title: 'Design Tokens',
    description: 'Figma 변수·스타일이 어떤 묶음으로 나뉘고, 코드의 어떤 이름으로 옮겨지는지 봐요.',
    meta: '기준 Figma 2027-01-02',
    design: 'review', designNote: '쓰임 범위 · 팔레트 직접 사용 정리 전', code: 'notApplied', codeNote: '코드는 1사이클 값',
    thumb: { text: 'Aa / #' },
  },
  color: {
    title: 'Color', tabLabel: 'Overview',
    description: '역할(글자 · 아이콘 · 바탕 · 선 · 브랜드 · 상태 · 덮개)로 색을 골라요. 대표 색은 파랑, 보조 색은 슬레이트예요. 팔레트는 역할 변수가 가리키는 값이라 화면에 직접 칠하지 않아요.',
    meta: 'Light Mode · 기준 Figma 2027-01-02',
    design: 'review', designNote: '글자 대비 · 쓰임 범위 정리 전', code: 'notApplied', codeNote: '역할 26개 중 5개만 같은 값',
    thumb: { swatches: ['#1395FF', '#4F616F', '#1A1A1A', '#F7F7F7'] },
  },
  'color-semantic': {
    title: 'Color · Semantic', tabLabel: 'Semantic',
    design: 'confirmed', designNote: '변수 설명의 옛 말 고치기 전', code: 'notApplied', codeNote: '26개 중 5개만 같은 값',
  },
  'color-palette': {
    title: 'Color · Palette', tabLabel: 'Palette',
    design: 'confirmed', code: 'notApplied', codeNote: '42개 중 2개만 같은 값',
  },
  'color-usage': {
    title: 'Color · Usage', tabLabel: 'Usage',
    design: 'undecided', designNote: '파란 버튼 · 빨간 글자 대비 결정 전', code: 'notApplicable',
    origin: 'Figma 파운데이션 페이지 · WCAG 계산',
  },
  typography: {
    title: 'Typography', tabLabel: 'Overview',
    description: '글꼴은 Pretendard Variable 하나, 굵기는 Medium과 Bold 두 가지예요. 크기마다 줄 높이를 px로 정해 두었어요.',
    meta: '기준 Figma 글자 변수 30개 · 텍스트 스타일 39개 · 2027-01-02',
    design: 'review', designNote: '겹치는 스타일 정리 전', code: 'notApplied', codeNote: '글꼴은 같고 줄 높이가 달라요',
    thumb: { text: '가 Aa' },
  },
  'type-scale': {
    title: 'Type Scale', tabLabel: 'Type Scale',
    design: 'review', designNote: '겹치는 스타일 정리 전', code: 'notApplied', codeNote: '줄 높이가 달라요',
  },
  'type-matrix': {
    title: 'Type Matrix', tabLabel: 'Type Matrix',
    description: '크기 × 굵기로 어떤 스타일이 있는지 한눈에 봐요. 빈칸은 Figma에 스타일이 없는 조합이에요.',
    descriptionInTabs: true,
    design: 'review', designNote: '규칙 밖 굵기 7개 정리 전', code: 'notApplied',
  },
  states: {
    title: 'State', tabLabel: 'Overview',
    description: '누를 수 있는 요소가 기본 · 마우스 올림 · 눌림 · 비활성 · 선택 · 포커스일 때 어떻게 달라지는지예요.',
    meta: '기준 Figma 컴포넌트 페이지 · 2027-01-02',
    design: 'review', designNote: '입력 칸 · 선택 상태 정리 전', code: 'notApplied', codeNote: '코드는 1사이클 상태 색',
    origin: 'Figma 컴포넌트 페이지',
    thumb: { text: 'hover · pressed' },
  },
  'states-tokens': {
    title: 'State · Tokens', tabLabel: 'Tokens',
    description: '버튼과 빈칸의 상태마다 쓰는 색이에요. 상태 전용 역할 변수는 없고 팔레트에 바로 이어져 있어요.',
    descriptionInTabs: true,
    design: 'review', code: 'notApplied',
    origin: 'Figma 컴포넌트 페이지 · client/src/shared/ui/button-class.ts',
  },
  'states-usage': {
    title: 'State · Usage', tabLabel: 'Usage',
    description: '컴포넌트마다 어떤 상태가 있고 무엇이 없는지예요.',
    descriptionInTabs: true,
    design: 'review', designNote: '없는 상태 정하기 전', code: 'notApplicable',
    origin: 'Figma 컴포넌트 페이지',
  },
  elevation: {
    title: 'Elevation', tabLabel: 'Overview',
    description: '화면 위에 무엇이 겹치고 어떻게 떠 보이게 하는지예요. 그림자는 메뉴 · 설정 창 · 로그인 상자 · 떠 있는 사이드바 · 랜딩 카드에 쓰고, 빈칸 카드에는 정답 · 오답 빛이 있어요. 모달과 스낵바에는 없어요.',
    meta: '기준 Figma 효과 스타일 17개 · 칠 스타일(그라데이션) 4개 · 2027-01-02',
    design: 'review', designNote: '스타일 등록 · 쓰는 기준 정리 전', code: 'notApplied', codeNote: '코드는 1사이클 그림자',
    thumb: { shadow: true },
  },
  'elevation-tokens': {
    title: 'Elevation · Tokens', tabLabel: 'Tokens',
    design: 'review', designNote: '옛 효과 · 겹치는 효과 정리 전', code: 'notApplied',
  },
  'elevation-usage': {
    title: 'Elevation · Usage', tabLabel: 'Usage',
    description: '그림자를 어디에 쓰고 어디에 쓰지 않는지예요.',
    descriptionInTabs: true,
    design: 'currentOnly', designNote: '쓰는 기준 정하기 전', code: 'notApplicable',
    origin: 'Figma 최종본 · 컴포넌트 페이지',
  },
  spacing: {
    title: 'Spacing', tabLabel: 'Overview',
    description: 'auto layout의 간격과 안쪽 여백에 거는 값이에요. 8이 가장 많고, 4의 배수가 기본이에요.',
    meta: '기준 Figma Spacing & Radius 컬렉션 · 2027-01-02',
    design: 'confirmed', code: 'applied', codeNote: 'Tailwind 간격 숫자',
    thumb: { bars: [8, 16, 24, 32] },
  },
  'spacing-tokens': {
    title: 'Spacing · Tokens', tabLabel: 'Tokens',
    design: 'confirmed', code: 'applied', codeNote: 'Tailwind 간격 숫자',
  },
  'spacing-usage': {
    title: 'Spacing · Usage', tabLabel: 'Usage',
    description: '컴포넌트마다 어떤 간격을 쓰는지예요.',
    descriptionInTabs: true,
    design: 'confirmed', code: 'notApplied', codeNote: '컴포넌트 여백은 1사이클 값',
    origin: 'Figma 컴포넌트 페이지 · client/src/shared/ui',
  },
  radius: {
    title: 'Radius', tabLabel: 'Overview',
    description: '모서리에 거는 값이에요. 버튼은 높이에 맞춰 8 · 10 · 12, 큰 카드와 모달은 16이에요.',
    meta: '기준 Figma Spacing & Radius 컬렉션 · 2027-01-02',
    design: 'confirmed', code: 'applied', codeNote: '안 쓰는 14 · 20 · 24 · 40이 남아 있음',
    thumb: { radius: true },
  },
  'radius-tokens': {
    title: 'Radius · Tokens', tabLabel: 'Tokens',
    design: 'confirmed', code: 'applied',
  },
  'radius-usage': {
    title: 'Radius · Usage', tabLabel: 'Usage',
    description: '어떤 라운드를 어느 요소에 쓰는지예요.',
    descriptionInTabs: true,
    design: 'confirmed', code: 'notApplied', codeNote: '컴포넌트 라운드는 1사이클 값',
    origin: 'Figma 컴포넌트 페이지 · client/src/shared/ui',
  },
  stroke: {
    title: 'Stroke',
    description: '선 굵기 변수 4개예요.',
    design: 'confirmed', code: 'notApplied', codeNote: '토큰 없음',
    thumb: { text: '— — —' },
  },
  icon: {
    title: 'Icon', tabLabel: 'Overview',
    description: '2사이클 아이콘 24개예요. 기본 크기는 16이고, 색은 Icon/* 변수로 칠해요.',
    design: 'review', designNote: '선 굵기 · 크기 다른 4개 정리 전', code: 'notApplied', codeNote: '코드는 1사이클 아이콘 20개',
    origin: 'Figma 아이콘/에셋 페이지 (386:8160)',
    thumb: { text: '◎ ✓ ✕' },
  },
  'icon-usage': {
    title: 'Icon · Usage', tabLabel: 'Usage',
    description: '아이콘을 어디에, 어떤 크기와 색으로 쓰는지예요.',
    descriptionInTabs: true,
    design: 'review', code: 'notApplied',
    origin: 'Figma 파운데이션 페이지 · Color 컬렉션 Icon/*',
  },
  'icon-library': {
    title: 'Icon · Library', tabLabel: 'Library',
    description: '2사이클 Figma 아이콘과 지금 코드의 아이콘 목록이에요.',
    descriptionInTabs: true,
    design: 'review', designNote: '이름 규칙 정리 전', code: 'notApplied', codeNote: '코드는 1사이클 아이콘 20개',
    origin: 'Figma 아이콘/에셋 페이지 (386:8160) · client/src/shared/assets',
  },
  layout: {
    title: 'Layout',
    description: '1920과 1470 두 화면 크기의 여백, 버튼과 창의 크기예요.',
    meta: '기준 Figma 파운데이션 페이지 · 2027-01-02',
    design: 'confirmed', designNote: '태블릿 · 모바일은 없음', code: 'notApplied',
    origin: 'Figma 파운데이션 페이지 "Spacing · Layout · Size"',
    thumb: { text: '1920 × 1080' },
  },
  motion: {
    title: 'Motion',
    description: '2사이클 모션 그림 목록과, 1사이클 프로토타입을 옮긴 코드 애니메이션이에요. 길이 · 곡선 단계 규칙은 아직 없어요.',
    design: 'currentOnly', code: 'notApplied', codeNote: '코드는 1사이클 애니메이션 9개',
    origin: 'Figma 아이콘/에셋 페이지 · client/docs/specs/client-design-layout.md "애니메이션"',
    thumb: { text: '0.32s' },
  },

  /* 시작 전: 사이드바·Overview 카드에서 회색으로 눌리지 않아요 */
  'voice-and-tone': { title: 'Voice and Tone', disabled: true, description: '따닥다운 말투 원칙' },
  writing: { title: 'Writing', disabled: true, description: '버튼 · 오류 · 안내 문구 규칙' },
  feedback: { title: 'Feedback', disabled: true, description: '스낵바 · 모달 · 빈 화면 · 로딩 쓰임 구분' },

  /* ---------- Components ---------- */
  'components-overview': {
    title: 'Components', kind: 'overview',
    description: '여러 화면이 함께 쓰는 공용 컴포넌트와, 한 기능에서만 쓰는 서비스 컴포넌트예요. 크기 · 변형 · 색은 2사이클 Figma 기준이고, 코드는 아직 1사이클 모습이에요.',
  },
  'figma-sets': {
    title: 'Figma Components',
    description: 'Figma "컴포넌트" 페이지의 컴포넌트 52개예요. 크기 · 라운드 · 글자 · 색을 Figma에서 읽어 적었어요.',
    meta: '기준 Figma 2027-01-02',
    design: 'review', designNote: '이름 방식 정리 전', code: 'notApplicable',
    origin: 'Figma 컴포넌트 페이지 (3462:19777)',
    thumb: { text: '52' },
  },

  /* ---------- Resources ---------- */
  'resources-overview': {
    title: 'Resources', kind: 'overview',
    description: '원본 파일과 코드, 바뀐 기록, 이 사이트를 고치는 법이에요.',
  },
  'migration-guide': { title: 'Migration Guide', disabled: true, description: '지금 코드 → 2사이클 토큰 · 컴포넌트로 바꾸는 방법' },
  glossary: { title: 'Glossary', disabled: true, description: 'Primitive · Semantic · 현행 같은 말의 뜻' },
  'figma-file': {
    title: 'Figma File',
    description: '값의 기준인 Figma 파일에서 어디를 보면 되는지 적었어요.',
    origin: 'Figma 파일',
  },
  'code-tokens': {
    title: 'Code Tokens',
    description: 'Figma 변수가 코드(client/src/index.css)의 어떤 토큰과 이어지고, 값이 얼마나 다른지 봐요.',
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
    /* Figma 컴포넌트가 있으면 코드는 아직 1사이클 모습이라 미반영, 없으면 옮길 것이 없어 해당 없음 */
    design: c.sets.length || c.figmaNote ? 'review' : 'currentOnly', designNote: c.sets.length || c.figmaNote ? undefined : '2사이클 Figma에 없음',
    code: c.sets.length || c.figmaNote ? 'notApplied' : 'notApplicable', codeNote: c.sets.length || c.figmaNote ? '1사이클 모습' : '1사이클 코드만 있음',
    origin: c.group === 'service' ? 'client/src/' + c.file.split(' · ')[0] : UI_SRC,
  };
});
