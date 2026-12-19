/* =============================================================
 * 따닥 Figma 값 (기준: Figma 파일 "DDD Web 1팀 따닥" 파운데이션 페이지)
 * - 값은 Figma 변수의 기본 모드 값이에요. Figma를 바꾸면 같은 날 이 파일도 고쳐요.
 * - draft: true 는 12/19에 빈 역할을 채우려고 더한 초안이에요(DS-03).
 * - code 는 client/src/index.css 의 CSS 변수 이름이에요. 없으면 코드에 아직 없어요.
 * - contrast 는 흰 바탕(#FFFFFF) 기준 WCAG 대비예요.
 * ============================================================= */
window.TDS = window.TDS || {};

TDS.figma = {
  fileUrl: 'https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=105-495',
  componentsUrl: 'https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/',
  updated: '2026-12-19',
};

TDS.semantic = [
  {
    id: 'text', title: 'Text', ko: '글자', scope: '글자 칠(TEXT_FILL)',
    tokens: [
      { name: 'Text/Primary', hex: '#1A1A1A', use: '제목·본문', contrast: 17.4, code: '--text-color-primary' },
      { name: 'Text/Secondary', hex: '#6B6B6B', use: '설명·보조 본문', contrast: 5.33, code: '--text-color-secondary' },
      { name: 'Text/Tertiary', hex: '#9A9A9A', use: '자리표시·비활성 안내 (DS-02)', contrast: 2.81, code: '--text-color-tertiary' },
      { name: 'Text/Disabled', hex: '#C8C8C8', use: '비활성 글자', contrast: 1.67, code: '--text-color-disabled' },
      { name: 'Text/White', hex: '#FFFFFF', use: '어두운 면 위 글자', code: '--color-white' },
    ],
  },
  {
    id: 'icon', title: 'Icon', ko: '아이콘', scope: '도형 칠·선(SHAPE_FILL, STROKE_COLOR)',
    tokens: [
      { name: 'Icon/Primary', hex: '#1A1A1A', alias: 'Text/Primary', use: '기본 아이콘', contrast: 17.4, draft: true },
      { name: 'Icon/Secondary', hex: '#6B6B6B', alias: 'Text/Secondary', use: '보조 아이콘', contrast: 5.33, draft: true },
      { name: 'Icon/Tertiary', hex: '#767676', alias: 'Palette/Gray/500', use: '흐린 아이콘(대비 4.5:1을 넘는 가장 밝은 회색)', contrast: 4.54, draft: true },
      { name: 'Icon/White', hex: '#FFFFFF', alias: 'Text/White', use: '어두운 면 위 아이콘', draft: true },
      { name: 'Icon/Disabled', hex: '#C8C8C8', alias: 'Text/Disabled', use: '비활성 아이콘', contrast: 1.67, draft: true },
    ],
  },
  {
    id: 'background', title: 'Background', ko: '바탕', scope: '틀·도형 칠(FRAME_FILL, SHAPE_FILL)',
    tokens: [
      { name: 'Background/Default', hex: '#FFFFFF', use: '화면 바탕', code: '--background-color-default' },
      { name: 'Background/Subtle', hex: '#F6F6F6', use: '구역 바탕', code: '--background-color-subtle' },
      { name: 'Background/Muted', hex: '#F0F0F0', alias: 'Palette/Gray/100', use: '카드·입력 칸 바탕', draft: true },
      { name: 'Background/Disabled', hex: '#D6D6D6', alias: 'Palette/Gray/250', use: '비활성 버튼 바탕', draft: true },
      { name: 'Background/Inverse', hex: '#101010', alias: 'Base/Black', use: '어두운 면(토스트 등)', draft: true },
    ],
  },
  {
    id: 'border', title: 'Border', ko: '선', scope: '선(STROKE_COLOR)',
    tokens: [
      { name: 'Border/Default', hex: '#E6E6E6', use: '기본 선', code: '--border-color-default' },
      { name: 'Border/Strong', hex: '#D9D9D9', use: '눈에 띄어야 하는 선', code: '--border-color-strong' },
      { name: 'Border/Subtle', hex: '#EEEEEE', alias: 'Palette/Gray/150', use: '흐린 구분선', draft: true },
    ],
  },
  {
    id: 'brand', title: 'Brand', ko: '브랜드', scope: '6개는 모든 속성(ALL_SCOPES, DS-04), 나머지 1개는 확인 못 함',
    tokens: [
      { name: 'Brand/Primary', hex: '#FF8D23', use: '중요한 누르는 것(주황)', contrast: 2.31, code: '--color-brand' },
      { name: 'Brand/Primary Dark', hex: '#D9680A', use: '주황 눌림', contrast: 3.54, code: '--color-brand-dark' },
      { name: 'Brand/Primary Soft', hex: '#FFB067', use: '주황 흐린 면', code: '--color-brand-soft' },
      { name: 'Brand/Primary Light', hex: '#FFF1E3', use: '주황 바탕', code: '--color-brand-light' },
      { name: 'Brand/Secondary', hex: '#9361E5', use: '부가 상태 테두리(보라)', contrast: 4.13, code: '--color-accent' },
      { name: 'Brand/Secondary Dark', hex: '#6E3CC9', use: '보라 글자', contrast: 6.66, code: '--color-accent-dark' },
      { name: 'Brand/Secondary Light', hex: '#F1EBFC', use: '보라 바탕', code: '--color-accent-light' },
    ],
  },
  {
    id: 'status', title: 'Status', ko: '상태', scope: '모든 칠·선',
    note: '글자에 쓸 때는 대비 4.5:1을 넘는 값을 써요. 오류 글자만 Status/Error 대신 Status/Error Text를 써요.',
    tokens: [
      { name: 'Status/Error', hex: '#E5484D', use: '오류 아이콘·테두리', contrast: 3.91, code: '--color-error' },
      { name: 'Status/Error Text', hex: '#C8242B', alias: 'Palette/Red/700', use: '오류 글자', contrast: 5.61, draft: true },
      { name: 'Status/Error Light', hex: '#FFEBEB', use: '오류 바탕', code: '--color-error-light' },
      { name: 'Status/Success', hex: '#1A7F37', alias: 'Palette/Green/700', use: '성공 아이콘·글자', contrast: 5.08, draft: true },
      { name: 'Status/Success Light', hex: '#EAF6EE', alias: 'Palette/Green/50', use: '성공 바탕', draft: true },
      { name: 'Status/Warning', hex: '#946200', alias: 'Palette/Yellow/700', use: '주의 아이콘·글자', contrast: 5.24, draft: true },
      { name: 'Status/Warning Light', hex: '#FFF6DB', alias: 'Palette/Yellow/50', use: '주의 바탕', draft: true },
      { name: 'Status/Info', hex: '#1D64D8', alias: 'Palette/Blue/700', use: '안내 아이콘·글자', contrast: 5.43, draft: true },
      { name: 'Status/Info Light', hex: '#EAF2FE', alias: 'Palette/Blue/50', use: '안내 바탕', draft: true },
    ],
  },
  {
    id: 'hint', title: 'Hint', ko: '초성 힌트', scope: '글자 칠 · 틀 칠',
    note: '빈칸의 초성 힌트(LOG-809)에 써요. Hint/Text를 Hint/Background 위에 올리면 대비 5.72:1이에요.',
    tokens: [
      { name: 'Hint/Text', hex: '#6E3CC9', alias: 'Brand/Secondary Dark', use: '초성 힌트 글자', contrast: 6.66, draft: true },
      { name: 'Hint/Background', hex: '#F1EBFC', alias: 'Brand/Secondary Light', use: '초성 힌트 바탕', draft: true },
    ],
  },
  {
    id: 'etc', title: 'Base · Overlay', ko: '그 밖', scope: 'Base 2개는 모든 속성(ALL_SCOPES, DS-04), Overlay는 확인 못 함',
    tokens: [
      { name: 'Base/Black', hex: '#101010', use: '검정', contrast: 19.03, code: '--color-black' },
      { name: 'Base/Pure Black', hex: '#000000', use: '순수 검정 30%(투명)', code: '--color-pure-black' },
      { name: 'Overlay/Backdrop', hex: '#797979', use: '모달 뒤 덮개 78%(투명)', code: '--color-backdrop' },
    ],
  },
];

/* 원색. 역할 변수가 가리키는 값이라 화면에 직접 칠하지 않아요 */
TDS.palette = [
  { name: 'Gray', steps: [['50', '#FAFAFA'], ['100', '#F0F0F0'], ['150', '#EEEEEE'], ['200', '#EAEAEA'], ['250', '#D6D6D6'], ['300', '#CFCFCF'], ['350', '#C6C6C6'], ['500', '#767676', true], ['600', '#666666'], ['750', '#444444'], ['1000', '#000000']] },
  { name: 'Orange', steps: [['150', '#FFD2A8'], ['200', '#FFCF9E'], ['600', '#FC800A'], ['700', '#EB7100'], ['900', '#723700']] },
  { name: 'Purple', steps: [['100', '#E9E4F7'], ['150', '#E9E1FB'], ['200', '#D9C8F7'], ['700', '#7B4BE0']] },
  { name: 'Red', steps: [['50', '#FEECEB'], ['500', '#F04438'], ['700', '#C8242B', true]] },
  { name: 'Green', steps: [['50', '#EAF6EE', true], ['700', '#1A7F37', true]] },
  { name: 'Yellow', steps: [['50', '#FFF6DB', true], ['700', '#946200', true]] },
  { name: 'Blue', steps: [['50', '#EAF2FE', true], ['700', '#1D64D8', true]] },
];

/* 대비 기준(흰 바탕 글자 4.5:1, 24px 이상·18.67px 이상 굵은 글자 3:1)을 넘지 못하는 조합 */
TDS.contrastIssues = [
  { pair: '흰 글자 on Brand/Primary #FF8D23', fg: '#FFFFFF', bg: '#FF8D23', ratio: 2.31, decide: 'DS-01. 검정 글자 #101010이면 8.23:1, 배경을 Primary Dark로 바꾸면 3.54:1(큰 글자만 통과)' },
  { pair: 'Text/Tertiary #9A9A9A on 흰 바탕', fg: '#9A9A9A', bg: '#FFFFFF', ratio: 2.81, decide: 'DS-02. 읽어야 하는 글자에 쓸지' },
  { pair: 'Status/Error #E5484D 글자', fg: '#E5484D', bg: '#FFFFFF', ratio: 3.91, decide: '글자는 Status/Error Text(5.61:1)를 써요' },
  { pair: 'Brand/Secondary #9361E5 글자', fg: '#9361E5', bg: '#FFFFFF', ratio: 4.13, decide: '글자는 Brand/Secondary Dark(6.66:1)를 써요' },
];

/* 텍스트 스타일 22개 중 정리 대상 3개를 뺀 19개. 모두 Pretendard Variable, 자간 0 */
TDS.typeStyles = [
  { name: 'Heading/48 Bold', size: 48, weight: 700, lh: 160, code: 'text-heading-48', sample: '따닥' },
  { name: 'Heading/40 Bold', size: 40, weight: 700, lh: 160, code: 'text-heading-40', sample: '따닥' },
  { name: 'Heading/36 Bold', size: 36, weight: 700, lh: 160, code: 'text-heading-36', sample: '따닥' },
  { name: 'Heading/32 Bold', size: 32, weight: 700, lh: 160, code: 'text-heading-32', sample: '따닥' },
  { name: 'Body/Transcription 28 Bold', size: 28, weight: 700, lh: 160, code: 'text-transcription-28', sample: '따라 쓰기' },
  { name: 'Body/Transcription 28 Medium', size: 28, weight: 500, lh: 160, code: 'text-transcription-28', sample: '따라 쓰기' },
  { name: 'Body/24 Bold', size: 24, weight: 700, lh: 160, code: 'text-body-24', sample: '본문' },
  { name: 'Body/24 Bold Underline', size: 24, weight: 700, lh: 160, underline: true, code: 'text-body-24 underline', sample: '본문' },
  { name: 'Body/24 Medium', size: 24, weight: 500, lh: 160, code: 'text-body-24', sample: '본문' },
  { name: 'Title/20 Bold', size: 20, weight: 700, lh: 160, code: 'text-title-20', sample: '카드 제목' },
  { name: 'Title/20 Medium', size: 20, weight: 500, lh: 160, code: 'text-title-20', sample: '카드 제목' },
  { name: 'Caption/18 Bold', size: 18, weight: 700, lh: 180, code: 'text-caption-18', sample: '라벨' },
  { name: 'Caption/18 Bold Underline', size: 18, weight: 700, lh: 160, underline: true, code: 'text-caption-18 underline', sample: '라벨' },
  { name: 'Caption/16 SemiBold', size: 16, weight: 600, lh: 160, code: 'text-caption-16', sample: '라벨' },
  { name: 'Caption/16 Medium', size: 16, weight: 500, lh: 160, code: 'text-caption-16', sample: '설명' },
  { name: 'Caption/14 SemiBold', size: 14, weight: 600, lh: 160, code: 'text-caption-14', sample: '설명' },
  { name: 'Caption/14 Medium', size: 14, weight: 500, lh: 160, code: 'text-caption-14', sample: '설명' },
  { name: 'Caption/12 SemiBold', size: 12, weight: 600, lh: 160, code: 'text-caption-12', sample: '배지' },
  { name: 'Caption/12 Medium', size: 12, weight: 500, lh: 160, code: 'text-caption-12', sample: '배지' },
];
TDS.typeIssues = [
  { name: 'Heading/36 Bold (중복)', now: 'Heading/36 Bold와 값이 같음', decide: '지울지' },
  { name: '18 Bold', now: '이름은 Bold인데 실제 굵기는 Medium, 행간 180%. 묶음 없음', decide: '이름을 고칠지, Caption/18 Bold로 합칠지' },
  { name: '16 Bold', now: '묶음 없음. Caption/16에 Bold가 없음', decide: 'Caption/16 Bold로 옮길지' },
  { name: 'Caption/18 Bold · Caption/18 Bold Underline', now: '행간이 180%와 160%로 다름', decide: '행간을 맞출지' },
];

TDS.spacing = [2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22, 24, 28, 30, 32, 36, 40, 48, 60, 64, 72, 80, 88, 96, 176];
TDS.radius = [2, 3, 4, 5, 6, 8, 10, 12, 14, 15, 16, 20, 24, 28, 32, 40, 'Full'];
TDS.radiusUse = { 15: '파운데이션의 버튼 예시', 16: '공통 버튼(컴포넌트 페이지)', 20: '목록', 40: '큰 박스', Full: 'outline 버튼' };
TDS.stroke = [
  { name: 'Stroke/Thin', value: 1 },
  { name: 'Stroke/Regular', value: 1.5, use: 'secondary·outline 버튼 테두리' },
  { name: 'Stroke/Bold', value: 2 },
];
TDS.looseVars = [
  { name: '15', value: '15', now: '묶음 없음, 모든 속성에 뜸', decide: '지울지, Radius/15·Spacing으로 옮길지' },
  { name: 'Misc/0', value: '0', now: '모든 속성에 뜸', decide: '지울지' },
  { name: 'Size/1920', value: '1920', now: '화면 폭', decide: 'Layout/ 묶음으로 옮길지' },
  { name: 'Size/80', value: '80', now: '쓰는 곳 확인 못 함', decide: '쓰는 곳을 적을지' },
  { name: 'Size/100%', value: '100', now: '쓰는 곳 확인 못 함', decide: '쓰는 곳을 적을지' },
  { name: 'Misc/Status Number · Misc/1 · Misc/2', value: '0 · 1 · 2', now: 'Color 컬렉션 안의 숫자 변수', decide: '지울지, 다른 컬렉션으로 옮길지' },
];

/* 효과 스타일 14개 + 그라데이션 5개 */
TDS.shadows = [
  { name: 'Shadow/Small', kind: '바깥 그림자', color: '#000000', alpha: 12, x: 0, y: 12, blur: 32, spread: 0, css: '0 12px 32px rgba(0,0,0,.12)' },
  { name: 'Shadow/Default', kind: '바깥 그림자', color: '#000000', alpha: 18, x: 0, y: 8, blur: 24, spread: 0, css: '0 8px 24px rgba(0,0,0,.18)', code: 'shadow-toast (같은 값)' },
  { name: 'Shadow/Medium', kind: '바깥 그림자', color: '#000000', alpha: 14, x: 0, y: 16, blur: 40, spread: 0, css: '0 16px 40px rgba(0,0,0,.14)', code: 'shadow-drag' },
  { name: 'Shadow/Large', kind: '바깥 그림자', color: '#000000', alpha: 16, x: 0, y: 20, blur: 60, spread: 0, css: '0 20px 60px rgba(0,0,0,.16)' },
  { name: 'Glow/Orange', kind: '바깥 빛', color: '#FF8D23', alpha: 22, x: 0, y: 0, blur: 48, spread: 12, css: '0 0 48px 12px rgba(255,141,35,.22)', code: 'shadow-glow-brand' },
  { name: 'Glow/Red', kind: '바깥 빛', color: '#E5484D', alpha: 22, x: 0, y: 0, blur: 48, spread: 12, css: '0 0 48px 12px rgba(229,72,77,.22)', code: 'shadow-glow-error' },
  { name: 'Focus/Orange', kind: '테두리 고리', color: '#FF8D23', alpha: 18, x: 0, y: 0, blur: 0, spread: 4, css: '0 0 0 4px rgba(255,141,35,.18)' },
  { name: 'Focus/Purple', kind: '테두리 고리', color: '#9361E5', alpha: 100, x: 0, y: 0, blur: 0, spread: 3, css: '0 0 0 3px #9361E5', code: 'ring-3 ring-accent' },
  { name: 'Button/Inner Shadow Orange', kind: '안쪽 그림자', color: '#D9680A', alpha: 75, x: 0, y: -2, blur: 1.5, spread: 0, css: 'inset 0 -2px 1.5px rgba(217,104,10,.75)' },
  { name: 'Button/Inner Shadow Black', kind: '안쪽 그림자', color: '#2D2D2D', alpha: 100, x: 0, y: -2, blur: 1.5, spread: 0, css: 'inset 0 -2px 1.5px #2D2D2D' },
];
TDS.blurs = [
  { name: 'Blur/1', kind: '레이어 흐림', value: 1 },
  { name: 'Blur/4', kind: '레이어 흐림', value: 4 },
  { name: 'Blur/15', kind: '배경 흐림', value: 15, issue: true },
  { name: 'background blur 15', kind: '배경 흐림', value: 15, issue: true },
];
TDS.gradients = [
  { name: 'Gradient/Background Orange', kind: '원형' },
  { name: 'Gradient/Background Orange 2', kind: '원형' },
  { name: 'Gradient/Keycap Top', kind: '직선' },
  { name: 'Gradient/Keycap Middle', kind: '직선' },
  { name: 'Gradient/Keycap Bottom', kind: '직선' },
];

/* 코드의 애니메이션 토큰 (client/docs/specs/client-design-layout.md "애니메이션") */
TDS.motion = [
  { code: 'animate-keypress', value: 'keypress 0.667s ease-in-out infinite', figma: '로딩 인디케이터 모션', use: '키캡 칸이 차례로 눌리는 모양' },
  { code: 'animate-split-progress', value: 'split-progress 3.6s ease-in-out infinite', figma: '3.1 진행 채움', use: '회차 나누는 중 진행 막대' },
  { code: 'animate-skeleton', value: 'skeleton 1.2s ease-in-out infinite', figma: '3.1 자리 카드', use: '나누는 중·내 자료 로딩의 자리 카드 깜빡임' },
  { code: 'animate-pop-shake', value: 'pop-shake 2s infinite both', figma: '3.3 X 그림', use: '나누기 실패 그림이 2초마다 튀어 오르며 흔들림' },
  { code: 'animate-rise', value: 'rise 0.32s cubic-bezier(0.22, 1, 0.36, 1) both', figma: '3.3 본문', use: '실패 화면 글·버튼이 차례로 올라옴(한 번)' },
  { code: 'animate-keycap-drop', value: 'keycap-drop 0.7s both', figma: '0.2.2.3.11 키캡', use: '백지 완료 키캡이 위에서 떨어져 살짝 튐(한 번)' },
  { code: 'animate-keycap-shadow', value: 'keycap-shadow 0.45s ease-in both', figma: '0.2.2.3.11 키캡 그림자', use: '키캡이 다가올수록 그림자가 진해짐' },
  { code: 'animate-glow-spread', value: 'glow-spread 0.9s cubic-bezier(0.22, 1, 0.36, 1) both', figma: '0.2.2.3.11 배경', use: '가운데부터 주황 그라데이션이 번짐' },
  { code: 'animate-tutorial-rise', value: 'tutorial-rise 0.5s cubic-bezier(0.22, 1, 0.36, 1) both', figma: '4.1.1 처음 안내', use: '안내 카드·시작 버튼이 차례로 떠오름(한 번)' },
];

/* 화면 틀과 버튼 크기 (client/docs/specs/client-design-layout.md) */
TDS.layout = {
  frame: [
    { name: '화면 기준', value: '1920 × 1080', note: 'Figma Size/1920' },
    { name: '헤더 높이', value: '80' },
    { name: '좌우 마진', value: '220' },
    { name: '1280보다 좁은 화면', value: '미결정', note: '위키에서 정하지 않아 토큰이 없어요' },
  ],
  buttons: [
    { size: '소', h: 40, px: 18, where: '헤더 로그인·로그아웃' },
    { size: '중', h: 44, px: 24, where: '기본' },
    { size: '대', h: 50, px: 24, where: '결과·안내·빈 화면' },
  ],
};
