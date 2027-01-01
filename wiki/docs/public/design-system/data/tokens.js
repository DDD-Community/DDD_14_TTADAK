/* =============================================================
 * 따닥 Figma 값 (기준: Figma 파일 "DDD Web 1팀 따닥" 파운데이션 페이지, 2사이클 디자인)
 * - 값은 2027-01-02에 Figma 변수 · 스타일에서 읽은 값이에요. Figma를 바꾸면 같은 날 이 파일도 고쳐요.
 * - css 는 Figma 변수에 적힌 웹 이름(code syntax)이에요. 정해 둔 이름이에요. 글꼴(--font-sans)과 라운드(--radius-*)는 코드에도 같은 이름이 있고, 색 · 글자 크기 이름은 아직 없어요.
 * - code 는 지금 client/src/index.css 에서 같은 자리를 맡은 CSS 변수예요. 없으면 코드에 아직 없어요.
 * - was 는 그 코드 변수에 지금 들어 있는 옛 값이에요. was 가 없으면 Figma와 값이 같아요.
 * - contrast 는 흰 바탕(#FFFFFF) 기준 WCAG 대비예요. 셋째 자리부터 버려요.
 * ============================================================= */
window.TDS = window.TDS || {};

TDS.figma = {
  fileUrl: 'https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=105-495',
  componentsUrl: 'https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3462-19777',
  screensUrl: 'https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3065-13400',
  updated: '2027-01-02',
};

/* Figma 변수 이름 → 웹 이름. 슬래시와 빈칸을 -로 바꾸고 소문자로 써요 */
TDS.cssName = (name) => '--' + name.replace(/^\*/, '').toLowerCase().replace(/[\/ ]+/g, '-');

TDS.semantic = [
  {
    id: 'text', title: 'Text', ko: '글자', scope: '글자 칠(TEXT_FILL)',
    tokens: [
      { name: 'Text/Primary', hex: '#1A1A1A', alias: 'Palette/Gray/900', use: '제목 · 본문', contrast: 17.4, code: '--text-color-primary' },
      { name: 'Text/Secondary', hex: '#5C5C5C', alias: 'Palette/Gray/600', use: '설명 · 보조 정보', contrast: 6.68, code: '--text-color-secondary', was: '#6B6B6B' },
      { name: 'Text/Tertiary', hex: '#767676', alias: 'Palette/Gray/500', use: '캡션 · 안내 문구 · 시작 전 칩 글자', contrast: 4.54, code: '--text-color-tertiary', was: '#9A9A9A' },
      { name: 'Text/Disabled', hex: '#C8C8C8', alias: 'Palette/Gray/300', use: '비활성 글자 · 흐린 앞 문장', contrast: 1.67, code: '--text-color-disabled' },
      { name: 'Text/White', hex: '#FFFFFF', alias: 'Palette/Base/White', use: '파랑 · 어두운 바탕 위 글자', code: '--color-white' },
    ],
  },
  {
    id: 'icon', title: 'Icon', ko: '아이콘', scope: '도형 칠 · 선(SHAPE_FILL, STROKE_COLOR)',
    tokens: [
      { name: 'Icon/Primary', hex: '#1A1A1A', alias: 'Palette/Gray/900', use: '기본 아이콘', contrast: 17.4 },
      { name: 'Icon/Secondary', hex: '#5C5C5C', alias: 'Palette/Gray/600', use: '보조 아이콘', contrast: 6.68 },
      { name: 'Icon/Tertiary', hex: '#767676', alias: 'Palette/Gray/500', use: '연한 아이콘', contrast: 4.54 },
      { name: 'Icon/White', hex: '#FFFFFF', alias: 'Palette/Base/White', use: '어두운 바탕 위 아이콘' },
      { name: 'Icon/Disabled', hex: '#C8C8C8', alias: 'Palette/Gray/300', use: '비활성 아이콘', contrast: 1.67 },
    ],
  },
  {
    id: 'background', title: 'Background', ko: '바탕', scope: '틀 · 도형 칠(FRAME_FILL, SHAPE_FILL)',
    tokens: [
      { name: 'Background/Default', hex: '#FFFFFF', alias: 'Palette/Base/White', use: '기본 바탕', code: '--background-color-default' },
      { name: 'Background/Subtle', hex: '#F7F7F7', alias: 'Palette/Gray/50', use: '구역 구분 · 빈칸 · 시작 전 칩', code: '--background-color-subtle', was: '#F6F6F6' },
      { name: 'Background/Muted', hex: '#EEEEEE', alias: 'Palette/Gray/100', use: '카드 · 입력 칸 바탕' },
      { name: 'Background/Disabled', hex: '#E2E2E2', alias: 'Palette/Gray/200', use: '비활성 버튼 바탕' },
      { name: 'Background/Inverse', hex: '#1A1A1A', alias: 'Palette/Gray/900', use: '어두운 바탕. 지금 컴포넌트에서는 켠 토글' },
    ],
  },
  {
    id: 'border', title: 'Border', ko: '선', scope: '선(STROKE_COLOR)',
    tokens: [
      { name: 'Border/Default', hex: '#E2E2E2', alias: 'Palette/Gray/200', use: '기본 선 · 카드 테두리', code: '--border-color-default', was: '#E6E6E6' },
      { name: 'Border/Strong', hex: '#C8C8C8', alias: 'Palette/Gray/300', use: '입력 칸 테두리 · 강조 구분선', code: '--border-color-strong', was: '#D9D9D9' },
      { name: 'Border/Subtle', hex: '#EEEEEE', alias: 'Palette/Gray/100', use: '아주 연한 구분선' },
    ],
  },
  {
    id: 'brand', title: 'Brand', ko: '브랜드', scope: '모든 속성(ALL_SCOPES)',
    note: '흰 글자는 Brand/Primary 위에서 3.10:1이라 Bold 19px 이상일 때만, 작은 글자는 Brand/Primary Strong 위에 올려요(파운데이션의 규칙). 지금 버튼이 이 규칙과 맞지 않는 점은 Usage 탭의 DS-11에 적었어요.',
    tokens: [
      { name: 'Brand/Primary', hex: '#1395FF', alias: 'Palette/Primary/500', use: '메인 버튼 · 진행 막대 · 현재 위치 · 로고 글자', contrast: 3.1, code: '--color-brand', was: '#FF8D23' },
      { name: 'Brand/Primary Strong', hex: '#0F77CC', alias: 'Palette/Primary/600', use: '작은 흰 글자가 올라가는 버튼', contrast: 4.63 },
      { name: 'Brand/Primary Subtle', hex: '#E7F4FF', alias: 'Palette/Primary/50', use: '선택된 카드 · 영역의 연한 바탕' },
      { name: 'Brand/Secondary', hex: '#4F616F', alias: 'Palette/Sub/500', use: '선택된 탭 · 칩, 로고 심볼', contrast: 6.41, code: '--color-accent', was: '#9361E5' },
    ],
  },
  {
    id: 'status', title: 'Status', ko: '상태', scope: 'Error는 모든 칠 · 선, Error Light는 틀 · 도형 칠, Error Text는 글자 칠',
    note: '오류 글자는 Status/Error(3.91:1) 대신 Status/Error Text(5.61:1)를 써요. 성공 · 주의 · 안내 색 변수는 2사이클 Figma에 없어요.',
    tokens: [
      { name: 'Status/Error', hex: '#E5484D', alias: 'Palette/Red/500', use: '오류 표시 · 테두리', contrast: 3.91, code: '--color-error' },
      { name: 'Status/Error Light', hex: '#FEECEB', alias: 'Palette/Red/50', use: '오류 영역 바탕', code: '--color-error-light', was: '#FFEBEB' },
      { name: 'Status/Error Text', hex: '#C8242B', alias: 'Palette/Red/700', use: '오류 안내 글자', contrast: 5.61 },
    ],
  },
  {
    id: 'overlay', title: 'Overlay', ko: '덮개', scope: '모든 칠 · 선 · 효과',
    tokens: [
      { name: 'Overlay/Backdrop', hex: '#1A1A1A', alpha: 40, use: '모달 · 가이드 뒤를 덮는 막', code: '--color-backdrop', was: '#797979' },
    ],
  },
];

/* 원색. 역할 변수가 가리키는 값이라 화면에 직접 칠하지 않아요.
 * steps: [단계, 값, 코드 변수?, 코드에 든 옛 값?] */
TDS.palette = [
  {
    id: 'primary', name: 'Primary', note: '대표 색 파랑. 강조 · 메인 버튼 · 진행 막대 · 현재 위치. 25는 이어서 할 자료 카드와 회차 줄 바탕이에요.',
    steps: [['25', '#F6FAFF'], ['50', '#E7F4FF'], ['100', '#D0EAFF'], ['200', '#A1D5FF'], ['300', '#71BFFF'], ['400', '#42AAFF'], ['500', '#1395FF'], ['600', '#0F77CC'], ['700', '#0B5999'], ['800', '#083C66'], ['900', '#041E33']],
  },
  {
    id: 'sub', name: 'Sub', note: '보조 색 슬레이트. 선택된 탭 · 칩, 로고 심볼, 보조 정보에 써요.',
    steps: [['50', '#F6F7F8'], ['100', '#EDEFF1'], ['200', '#D3D8DB'], ['300', '#B0B8BE'], ['400', '#84909A'], ['500', '#4F616F'], ['600', '#41505B'], ['700', '#333E47'], ['800', '#242D33'], ['900', '#181D21']],
  },
  {
    id: 'gray', name: 'Gray', note: '순수 회색. 900이 기본 글자고, 흰 바탕의 작은 글자는 500부터 쓸 수 있어요.',
    steps: [['50', '#F7F7F7', '--color-gray-50', '#FAFAFA'], ['100', '#EEEEEE', '--color-gray-100', '#F0F0F0'], ['200', '#E2E2E2', '--color-gray-200', '#EAEAEA'], ['300', '#C8C8C8', '--color-gray-300', '#CFCFCF'], ['400', '#9E9E9E'], ['500', '#767676'], ['600', '#5C5C5C', '--color-gray-600', '#666666'], ['700', '#434343'], ['800', '#2B2B2B'], ['900', '#1A1A1A']],
  },
  {
    id: 'red', name: 'Red', note: '오류 · 오답. 작은 흰 글자는 600 이상 위에 올려요.',
    steps: [['50', '#FEECEB', '--color-red-50'], ['100', '#FCD3D4'], ['200', '#F6B0B2'], ['300', '#F18E91'], ['400', '#EB6B6F'], ['500', '#E5484D', '--color-red-500', '#F04438'], ['600', '#D7363C'], ['700', '#C8242B'], ['800', '#8F1A1F'], ['900', '#4A0D10']],
  },
  { id: 'base', name: 'Base', note: '', steps: [['White', '#FFFFFF', '--color-white']] },
];

/* 효과에만 쓰는 색(EFFECT_COLOR). 투명도까지 변수에 들어 있어요 */
TDS.shadowColors = [
  { name: 'Shadow Color/Dialog', hex: '#000000', alpha: 16, use: '설정 창' },
  { name: 'Shadow Color/Menu', hex: '#000000', alpha: 10, use: '사용자 메뉴' },
  { name: 'Shadow Color/Sidebar', hex: '#000000', alpha: 12, use: '떠 있는 사이드바' },
  { name: 'Shadow Color/Login', hex: '#124D99', alpha: 10, use: '로그인 상자' },
  { name: 'Shadow Color/Feature Card', hex: '#124D99', alpha: 6, use: '랜딩 기능 소개 카드' },
  { name: 'Shadow Color/Landing Note', hex: '#123366', alpha: 18, use: '랜딩 미리보기 · 따라 쓰기 노트' },
  { name: 'Shadow Color/Landing Blank', hex: '#123366', alpha: 16, use: '랜딩 미리보기 · 빈칸' },
  { name: 'Shadow Color/Correct', hex: '#A1D5FF', alpha: 50, use: '빈칸 정답 빛' },
  { name: 'Shadow Color/Wrong', hex: '#E5484D', alpha: 25, use: '빈칸 오답 빛' },
];

/* 대비 기준(글자 4.5:1, 24px 이상 · 18.67px 이상 굵은 글자 3:1)을 넘지 못하는 조합. 비활성은 기준 밖이라 뺐어요 */
TDS.contrastIssues = [
  { pair: '흰 글자 on Brand/Primary', fg: '#FFFFFF', bg: '#1395FF', ratio: 3.1, where: '버튼 primary(14 · 16 · 18 Medium), 단계 버튼 파랑(12 · 10), 여기서 나누기(10), 힌트 말풍선(12), 랜딩 버튼 primary(18 Bold), size-12 blue(12 Bold)', item: 'DS-11' },
  { pair: 'Brand/Primary 글자 on Brand/Primary Subtle', fg: '#1395FF', bg: '#E7F4FF', ratio: 2.77, where: '버튼/round 10 완료표기(10)', item: 'DS-12' },
  { pair: 'Brand/Primary 글자 on 흰 바탕', fg: '#1395FF', bg: '#FFFFFF', ratio: 3.1, where: '자료 카드 처리 중(14)', item: 'DS-12' },
  { pair: 'Primary/600 글자 on Primary/50', fg: '#0F77CC', bg: '#E7F4FF', ratio: 4.14, where: '버튼 tertiary(14 · 16 · 18 Medium)', item: 'DS-12' },
  { pair: '흰 글자 on Status/Error', fg: '#FFFFFF', bg: '#E5484D', ratio: 3.91, where: '버튼 · 위험 danger, 스낵바 경고(14), 1,800자 나누기(10)', item: 'DS-13' },
  { pair: 'Status/Error 글자 on 흰 바탕', fg: '#E5484D', bg: '#FFFFFF', ratio: 3.91, where: '버튼 · 위험 danger-outline, 계정 탈퇴 링크(14), 자료 카드 처리 실패(14)', item: 'DS-13' },
  { pair: 'Text/Tertiary 글자 on Background/Subtle', fg: '#767676', bg: '#F7F7F7', ratio: 4.23, where: '시작 전 칩(12), 완료한 회차 줄의 번호 · 시간(12)', item: 'DS-14' },
  { pair: 'Text/Tertiary 글자 on Primary/25', fg: '#767676', bg: '#F6FAFF', ratio: 4.33, where: '이어서 할 자료 카드(14) · 지금 회차 줄(12)', item: 'DS-14' },
];

/* 글자 변수 30개(*Typography 컬렉션) */
TDS.typeVars = {
  family: { name: '*Font Family/Sans', value: 'Pretendard Variable', css: '--font-sans' },
  weights: [['Medium', 500], ['Bold', 700]],
  /* [크기, 줄 높이, 쓰는 곳] */
  sizes: [
    [8, 12, '요약본 PDF의 머리글과 쪽 번호. 화면에는 쓰지 않아요'],
    [10, 16, '회차 칩 · 회차 목록의 상태 글자(시작, 다시하기, 이어서)'],
    [12, 18, '키캡 · 단계 칩 · 헤더의 회차 제목 · 남은 문단 · 작은 설명'],
    [14, 21, '본문 · 버튼 · 설명 · 안내 문구'],
    [16, 24, '회차 카드 제목 · 완료 화면의 회차 이름 · 구글 로그인 버튼'],
    [18, 28, '자료 카드 제목 · 모달과 설정 창 제목'],
    [20, null, '화면에는 없고 Figma 메모에만 있어요'],
    [24, 36, '페이지 · 카드 · 모달 제목, 원문 문장. 모달 컴포넌트의 제목은 18이에요'],
    [28, 42, '단계 완료 제목'],
    [32, null, '화면에는 없고 Figma 메모에만 있어요'],
    [44, 57, '랜딩 핵심 문구 · 1470'],
    [60, 78, '랜딩 핵심 문구 · 1920'],
  ],
  letterSpacing: [['Default', 0, '기본'], ['Hint', 6, '초성 힌트'], ['Hint Wide', 12, '초성 힌트(넓게)']],
};

/* 텍스트 스타일 39개. lh: 숫자px 또는 비율. screens: 2사이클 최종본 페이지에서 쓴 글자 수(2027-01-02, 1920 · 1470 합계) */
TDS.typeStyles = [
  { group: '*Text', name: '*Text/24 Bold', size: 24, weight: 700, lh: '36px', screens: 14 },
  { group: '*Text', name: '*Text/24 Medium', size: 24, weight: 500, lh: '36px', screens: 116 },
  { group: '*Text', name: '*Text/18 Bold', size: 18, weight: 700, lh: '28px', screens: 38 },
  { group: '*Text', name: '*Text/18 Medium', size: 18, weight: 500, lh: '28px', screens: 0 },
  { group: '*Text', name: '*Text/14 Bold', size: 14, weight: 700, lh: '21px', screens: 110 },
  { group: '*Text', name: '*Text/14 Medium', size: 14, weight: 500, lh: '21px', screens: 347 },
  { group: '*Text', name: '*Text/12 Bold', size: 12, weight: 700, lh: '18px', screens: 166 },
  { group: '*Text', name: '*Text/12 Medium', size: 12, weight: 500, lh: '18px', screens: 1066 },
  { group: 'Display', name: 'Display/60 Bold', size: 60, weight: 700, lh: '130%', ls: '-2%', screens: 0 },
  { group: 'Display', name: 'Display/44 Bold', size: 44, weight: 700, lh: '130%', ls: '-2%', screens: 0 },
  { group: 'Heading', name: 'Heading/48 Bold', size: 48, weight: 700, lh: '160%', screens: 0 },
  { group: 'Heading', name: 'Heading/40 Bold', size: 40, weight: 700, lh: '160%', screens: 0 },
  { group: 'Heading', name: 'Heading/36 Bold', size: 36, weight: 700, lh: '160%', screens: 0 },
  { group: 'Heading', name: 'Heading/36 Bold (중복)', size: 36, weight: 700, lh: '160%', screens: 0 },
  { group: 'Heading', name: 'Heading/32 Bold', size: 32, weight: 700, lh: '160%', screens: 0 },
  { group: 'Body', name: 'Body/Transcription 28 Bold', size: 28, weight: 700, lh: '160%', screens: 0 },
  { group: 'Body', name: 'Body/Transcription 28 Medium', size: 28, weight: 500, lh: '160%', screens: 0 },
  { group: 'Body', name: 'Body/24 Bold', size: 24, weight: 700, lh: '36px', screens: 46 },
  { group: 'Body', name: 'Body/24 Bold Underline', size: 24, weight: 700, lh: '160%', underline: true, screens: 0 },
  { group: 'Body', name: 'Body/24 Medium', size: 24, weight: 500, lh: '36px', screens: 56 },
  { group: 'Title', name: 'Title/20 Bold', size: 20, weight: 700, lh: '160%', screens: 0 },
  { group: 'Title', name: 'Title/20 Medium', size: 20, weight: 500, lh: '160%', screens: 0 },
  { group: 'Caption', name: 'Caption/18 Bold', size: 18, weight: 700, lh: '180%', screens: 0 },
  { group: 'Caption', name: 'Caption/18 Bold Underline', size: 18, weight: 700, lh: '160%', underline: true, screens: 0 },
  { group: 'Caption', name: 'Caption/16 SemiBold', size: 16, weight: 600, lh: '160%', screens: 0 },
  { group: 'Caption', name: 'Caption/16 Medium', size: 16, weight: 500, lh: '24px', screens: 0 },
  { group: 'Caption', name: 'Caption/14 SemiBold', size: 14, weight: 600, lh: '160%', screens: 1 },
  { group: 'Caption', name: 'Caption/14 Medium', size: 14, weight: 500, lh: '21px', screens: 523 },
  { group: 'Caption', name: 'Caption/12 SemiBold', size: 12, weight: 600, lh: '160%', screens: 0 },
  { group: 'Caption', name: 'Caption/12 Medium', size: 12, weight: 500, lh: '18px', screens: 43 },
  { group: '묶음 없음', name: '24 SemiBold', size: 24, weight: 600, lh: '160%', screens: 0 },
  { group: '묶음 없음', name: '18 SemiBold', size: 18, weight: 600, lh: '자동', screens: 0 },
  { group: '묶음 없음', name: '18 Medium', size: 18, weight: 500, lh: '28px', screens: 64 },
  { group: '묶음 없음', name: '16 Bold', size: 16, weight: 700, lh: '24px', screens: 29, same: '같은 이름 2개 합계' },
  { group: '묶음 없음', name: '16 Bold', size: 16, weight: 700, lh: '24px', screens: 29, same: '같은 이름 2개 합계' },
  { group: '묶음 없음', name: '16 SemiBold', size: 16, weight: 600, lh: '160%', screens: 0 },
  { group: '묶음 없음', name: '16 Medium', size: 16, weight: 500, lh: '24px', screens: 1 },
  { group: '묶음 없음', name: '14 Regular', size: 14, weight: 400, lh: '140%', screens: 0 },
  { group: '묶음 없음', name: 'text/10 Medium', size: 10, weight: 500, lh: '16px', screens: 251 },
];
/* 2사이클 최종본 페이지의 글자 10,701개 가운데 스타일 없이 크기 · 굵기를 바로 준 글자 */
TDS.typeUsage = { total: 10701, noStyle: 7810, mixed: 20 };

TDS.typeIssues = [
  { name: 'Heading/36 Bold (중복) · 16 Bold 2개', now: '값이 같은 스타일이 두 개씩 있음', decide: '하나를 지울지', item: 'DS-06' },
  { name: '*Text와 Caption · Body · 묶음 없음', now: '14 · 12 · 24 · 18 · 16이 이름만 다르고 값이 같음', decide: '어느 묶음을 남길지', item: 'DS-17' },
  { name: 'SemiBold 6개 · Regular 1개 · Display/44 Bold', now: '굵기는 Medium · Bold만 쓰기로 했는데 남아 있음. Display/44는 글꼴이 Pretendard Variable이 아니라 Pretendard', decide: '지울지, 바꿀지', item: 'DS-18' },
  { name: '*Text 8개', now: '굵기 변수는 Medium · Bold인데 스타일에 저장된 굵기 이름은 Regular', decide: '다시 저장할지', item: 'DS-19' },
  { name: 'Font Size/20 · 32', now: '짝이 되는 Line Height 변수가 없음', decide: '지울지, 줄 높이를 더할지', item: 'DS-21' },
];

/* 간격 26개. use 는 파운데이션 페이지의 "Spacing · Layout · Size"에 적힌 쓰는 곳 */
TDS.spacing = [
  [2, '시작 화면'], [3, '힌트 버튼 Tab 키 위아래 여백'], [4, '알약 버튼 · 키캡'], [5, '사이드바 자료 목록 사이'], [6, '40px 버튼의 아이콘과 글자 사이'],
  [8, '목록 줄 · 배지 · 사이드바'], [9, '로그인 상자 로고 간격'], [10, '힌트 버튼'], [12, '필사 바 · 스낵바 · 입력 칸 좌우'], [14, '일부 자리'],
  [16, '40px 버튼 좌우 · 스낵바 · 문장 사이'], [18, '일부 자리'], [20, '필사 바와 진행 막대 사이'], [22, '일부 자리'], [24, '카드 사이 · 제목과 본문 사이 · 50px 버튼 좌우'],
  [28, '필사 바와 진행 막대 사이(1470) · 랜딩 내비 왼쪽'], [32, '큰 덩어리 사이 · 모달 · 설정 창 여백'], [36, '시작 화면'], [40, '로그인 상자 · 따라 쓰기 · 빈칸 카드 위 여백'],
  [48, '요약본 단 사이 · 카드 좌우 · 아래'], [64, '확인 못 함'], [72, '파일 올리는 영역'], [80, '확인 못 함'], [135, '1470 화면 좌우 여백'], [143, '1920 학습 화면 아래 여백'], [360, '1920 화면 좌우 여백'],
];

/* 라운드 13개. count 는 파운데이션에 적힌 쓰인 횟수("2사이클 UI - 작업 중" 화면 320개) */
TDS.radius = [
  { r: 2, count: 64, use: '스크롤 막대' },
  { r: 3, art: true, use: '그림 전용. UI에서는 쓰지 않아요' },
  { r: 4, count: 1559, use: '키캡 · 체크박스' },
  { r: 5, art: true, use: '그림 전용. UI에서는 쓰지 않아요' },
  { r: 6, count: 1028, use: '본문 속 빈칸 · 회차 수정 · 사이드바 자료 이름' },
  { r: 8, count: 1947, use: '기본 버튼(40) · 아이콘 버튼 · 입력 칸 · 힌트 말풍선 · 문단 줄' },
  { r: 10, count: 630, use: '이동 버튼 · 힌트 버튼 · 단계 버튼' },
  { r: 12, count: 359, use: '스낵바 · 50px 버튼 · 작은 카드 · 사용자 메뉴 · 업로드 영역 · 넣는 방법 토글' },
  { r: 15, art: true, use: '그림 전용. UI에서는 쓰지 않아요' },
  { r: 16, count: 483, use: '큰 카드(자료 · 따라 쓰기 · 빈칸) · 모달 · 설정 창' },
  { r: 28, count: 4, use: '로그인 상자' },
  { r: 32, count: 16, use: '프로필 그림(64px)' },
  { r: 'Full', count: 2018, use: '알약 버튼 · 회차 배지 · 진행 막대 · 구글 로그인 · 랜딩 버튼' },
];
/* 2사이클 Figma에는 없고 코드에만 남은 라운드 */
TDS.radiusOnlyCode = [14, 20, 24, 40];

TDS.stroke = [
  { name: 'Stroke/Thin', value: 1, count: 3201, use: '기본 선 · 카드와 버튼 테두리' },
  { name: 'Stroke/Regular', value: 1.5, count: 1925, use: '아이콘 선 · 체크박스 · 입력 중 빈칸' },
  { name: 'Stroke/Bold', value: 2, count: 192, use: '틀린 빈칸' },
  { name: 'Stroke/Focus', value: 3, count: 0, use: '버튼 포커스 테두리. 컴포넌트의 포커스 상태에만 있어요' },
];

/* 화면 · 컴포넌트에 걸린 그림자. style 이 없으면 Figma 효과 스타일로 등록하지 않은 값이에요 */
TDS.shadowsInUse = [
  { name: '설정 창', color: 'Shadow Color/Dialog', value: '0 16px 48px', css: '0 16px 48px rgba(0,0,0,.16)' },
  { name: '사용자 메뉴', color: 'Shadow Color/Menu', value: '0 5px 20px', css: '0 5px 20px rgba(0,0,0,.10)' },
  { name: '떠 있는 사이드바', color: 'Shadow Color/Sidebar', value: '0 8px 24px', css: '0 8px 24px rgba(0,0,0,.12)', note: '컴포넌트에만 있어요. 최종본 화면에는 없어요' },
  { name: '로그인 상자', color: 'Shadow Color/Login', value: '0 20px 48px -12px', css: '0 20px 48px -12px rgba(18,77,153,.10)', note: '배경 흐림 16을 같이 써요' },
  { name: '빈칸 카드 · 정답', color: 'Shadow Color/Correct', value: '0 0 15px 7px', css: '0 0 15px 7px rgba(161,213,255,.50)', style: '정답 백그라운드 블러' },
  { name: '빈칸 카드 · 오답', color: 'Shadow Color/Wrong', value: '0 0 15px 7px', css: '0 0 15px 7px rgba(229,72,77,.25)', style: '오답 백그라운드 블러 · red drow shadow' },
];

/* 효과 스타일 17개. screens: 2사이클 최종본 페이지에서 쓴 곳 수. old: 옛 주황 · 보라 체계의 이름이나 색 */
TDS.effectStyles = [
  { name: '정답 백그라운드 블러', kind: '바깥 빛', color: '#A1D5FF', alpha: 50, xy: '0, 0', blur: 15, spread: 7, css: '0 0 15px 7px rgba(161,213,255,.50)', screens: 0 },
  { name: '오답 백그라운드 블러', kind: '바깥 빛', color: '#E5484D', alpha: 25, xy: '0, 0', blur: 15, spread: 7, css: '0 0 15px 7px rgba(229,72,77,.25)', screens: 4 },
  { name: 'red drow shadow', kind: '바깥 빛', color: '#E5484D', alpha: 25, xy: '0, 0', blur: 15, spread: 7, css: '0 0 15px 7px rgba(229,72,77,.25)', screens: 12, memo: '오답 백그라운드 블러와 같은 값' },
  { name: 'Shadow/Small', kind: '바깥 그림자', color: '#000000', alpha: 12, xy: '0, 12', blur: 32, spread: 0, css: '0 12px 32px rgba(0,0,0,.12)', screens: 0 },
  { name: 'Shadow/Default', kind: '바깥 그림자', color: '#000000', alpha: 18, xy: '0, 8', blur: 24, spread: 0, css: '0 8px 24px rgba(0,0,0,.18)', screens: 0, code: 'shadow-toast' },
  { name: 'Shadow/Medium', kind: '바깥 그림자', color: '#000000', alpha: 14, xy: '0, 16', blur: 40, spread: 0, css: '0 16px 40px rgba(0,0,0,.14)', screens: 0, code: 'shadow-drag' },
  { name: 'Shadow/Large', kind: '바깥 그림자', color: '#000000', alpha: 16, xy: '0, 20', blur: 60, spread: 0, css: '0 20px 60px rgba(0,0,0,.16)', screens: 0 },
  { name: 'Glow/Red', kind: '바깥 빛', color: '#E5484D', alpha: 22, xy: '0, 0', blur: 48, spread: 12, css: '0 0 48px 12px rgba(229,72,77,.22)', screens: 0, code: 'shadow-glow-error' },
  { name: 'Glow/Orange', kind: '바깥 빛', color: '#FF8D23', alpha: 22, xy: '0, 0', blur: 48, spread: 12, css: '0 0 48px 12px rgba(255,141,35,.22)', screens: 0, code: 'shadow-glow-brand', old: true },
  { name: 'Focus/Orange', kind: '테두리 고리', color: '#FF8D23', alpha: 18, xy: '0, 0', blur: 0, spread: 4, css: '0 0 0 4px rgba(255,141,35,.18)', screens: 0, old: true },
  { name: 'Focus/Purple', kind: '테두리 고리', color: '#9361E5', alpha: 100, xy: '0, 0', blur: 0, spread: 3, css: '0 0 0 3px #9361E5', screens: 0, code: 'ring-3 ring-accent', old: true },
  { name: 'Button/Inner Shadow Orange', kind: '안쪽 그림자', color: '#D9680A', alpha: 75, xy: '0, -2', blur: 1.5, spread: 0, css: 'inset 0 -2px 1.5px rgba(217,104,10,.75)', screens: 0, old: true },
  { name: 'Button/Inner Shadow Black', kind: '안쪽 그림자', color: '#2D2D2D', alpha: 100, xy: '0, -2', blur: 1.5, spread: 0, css: 'inset 0 -2px 1.5px #2D2D2D', screens: 0, old: true },
];
TDS.blurs = [
  { name: 'Blur/1', kind: '레이어 흐림', value: 1 },
  { name: 'Blur/4', kind: '레이어 흐림', value: 4 },
  { name: 'Blur/15', kind: '배경 흐림', value: 15, issue: true },
  { name: 'background blur 15', kind: '배경 흐림', value: 15, issue: true },
];
/* 칠 스타일 4개 */
TDS.gradients = [
  { name: 'key_side', kind: '각도형', value: '#47ACFF → #1486F5', css: 'conic-gradient(#47ACFF, #1486F5)' },
  { name: 'blue background', kind: '원형', value: '#B8DFFF 50% → 0%', css: 'radial-gradient(rgba(184,223,255,.5), rgba(184,223,255,0))' },
  { name: 'linear1', kind: '단색 + 직선', value: '#71BFFF 위에 흰색 · 남색을 겹침' },
  { name: 'linear2', kind: '단색 + 직선', value: '#D0EAFF 위에 흰색 · 남색을 겹침' },
];

/* 코드의 애니메이션 토큰 (client/docs/specs/client-design-layout.md "애니메이션"). 1사이클 화면 번호예요 */
TDS.motion = [
  { code: 'animate-keypress', value: 'keypress 0.667s ease-in-out infinite', figma: '로딩 인디케이터 모션', use: '키캡 칸이 차례로 눌리는 모양' },
  { code: 'animate-split-progress', value: 'split-progress 3.6s ease-in-out infinite', figma: '3.1 진행 채움', use: '회차 나누는 중 진행 막대' },
  { code: 'animate-skeleton', value: 'skeleton 1.2s ease-in-out infinite', figma: '3.1 자리 카드', use: '나누는 중·내 자료 로딩의 자리 카드 깜빡임' },
  { code: 'animate-pop-shake', value: 'pop-shake 2s infinite both', figma: '3.3 X 그림', use: '나누기 실패 그림이 2초마다 튀어 오르며 흔들림' },
  { code: 'animate-rise', value: 'rise 0.32s cubic-bezier(0.22, 1, 0.36, 1) both', figma: '3.3 본문', use: '실패 화면 글·버튼이 차례로 올라옴(한 번)' },
  { code: 'animate-keycap-drop', value: 'keycap-drop 0.7s both', figma: '0.2.2.3.11 키캡', use: '백지 완료 키캡이 위에서 떨어져 살짝 튐(한 번)' },
  { code: 'animate-keycap-shadow', value: 'keycap-shadow 0.45s ease-in both', figma: '0.2.2.3.11 키캡 그림자', use: '키캡이 다가올수록 그림자가 진해짐' },
  { code: 'animate-glow-spread', value: 'glow-spread 0.9s cubic-bezier(0.22, 1, 0.36, 1) both', figma: '0.2.2.3.11 배경', use: '가운데부터 그라데이션이 번짐(코드 색은 옛 주황)' },
  { code: 'animate-tutorial-rise', value: 'tutorial-rise 0.5s cubic-bezier(0.22, 1, 0.36, 1) both', figma: '4.1.1 처음 안내', use: '안내 카드·시작 버튼이 차례로 떠오름(한 번)' },
];
/* Figma 아이콘/에셋 페이지에 있는 2사이클 모션 그림(320 × 320) */
TDS.motionFigma = ['체크 D', '단계 완료(키캡)', 'X D', '자료 넣기', '폴더 flat', '폴더/회차 구분하는 중', '올릴 수 없는 파일'];

/* 화면 틀과 컴포넌트 크기 (파운데이션 페이지 "Spacing · Layout · Size") */
TDS.layout = {
  /* [항목, 1920 × 1080, 1470 × 760, 메모] */
  frame: [
    ['콘텐츠 폭', '1200', '1200', '두 크기 모두 고정'],
    ['좌우 여백', '360', '135', ''],
    ['헤더 높이', '56', '56', ''],
    ['헤더 → 홈 본문', '56', '40', ''],
    ['학습 화면 위 여백 · 빈칸', '32', '24', ''],
    ['학습 화면 위 여백 · 따라 쓰기', '24', '24', ''],
    ['자료 넣기 위 여백', '48', '32', ''],
    ['학습 화면 아래 여백', '143', '24', ''],
    ['사이드바', '240', '240', '안쪽 여백 8'],
    ['사이드바를 열었을 때 본문', '1200', '1104', ''],
    ['자료 카드', '384 × 222, 3열', '사이드바를 열면 너비 352', '카드 사이 24'],
    ['태블릿 · 모바일', '없음', '없음', '화면이 아직 없어요'],
  ],
  /* code: 지금 client/src/shared/ui 의 크기 */
  buttons: [
    { size: '작은', h: 32, r: 8, px: '8 · 16', gap: 8, where: '문단 고치는 중의 취소 · 적용' },
    { size: '기본', h: 40, r: 8, px: '16', gap: 6, where: '카드 · 모달의 버튼' },
    { size: '중간', h: 44, r: 10, px: '20', gap: 6, where: '버튼 컴포넌트의 size=44' },
    { size: '큰', h: 50, r: 12, px: '24', gap: 8, where: '홈의 샘플로 먼저 체험하기 · 단계 완료 화면의 버튼' },
    { size: '단계 버튼', h: 44, r: 10, px: '16', gap: 8, where: '회차 카드의 따라 쓰기 · 빈칸' },
    { size: '랜딩', h: 50, r: 'Full', px: '24', gap: 8, where: '시작 화면' },
    { size: '알약 12px', h: 28, r: 'Full', px: '8', gap: 4, where: '헤더의 단계 칩' },
    { size: '알약 10px', h: 24, r: 'Full', px: '8', gap: 4, where: '완료표기 · 요약본 · 사용 방법 · 파일명' },
    { size: '구글 로그인', h: 48, r: 'Full', px: '24', gap: 8, where: '로그인 상자. 너비 318' },
    { size: '이동', h: 40, r: 10, px: '8', gap: 8, where: '따라 쓰기 · 빈칸 화면' },
    { size: '힌트', h: 40, r: 10, px: '왼쪽 14 · 오른쪽 10', gap: 10, where: '빈칸 화면' },
  ],
  others: [
    ['입력 칸', '높이 40 · Radius/8 · 좌우 12'],
    ['아이콘 버튼', '32 × 32 · Radius/8'],
    ['키캡', '높이 24 · Radius/4 · 좌우 8'],
    ['스낵바', '높이 53 · Radius/12 · 여백 16 · 간격 12'],
    ['모달', 'Radius/16 · 여백 32 · 간격 24'],
    ['설정 창', '720 × 480 · Radius/16 (왼쪽 200 + 오른쪽 520)'],
    ['로그인 상자', '너비 400 · Radius/28 · 여백 40 · 간격 40'],
    ['따라 쓰기 · 빈칸 카드', 'Radius/16 · 위 40, 나머지 48'],
  ],
};

/* 아이콘 24개(Figma 아이콘/에셋 페이지 386:8160). file 은 assets/icons/v2/ 에 Figma에서 내보낸 SVG예요 */
TDS.icons = [
  { name: '아이콘/경고', file: 'alert', node: '3398:17993', size: 16 },
  { name: '아이콘/다시 시도', file: 'retry', node: '3402:18695', size: 16 },
  { name: '아이콘/더하기', file: 'add', node: '3397:17987', size: 16 },
  { name: '아이콘/로그아웃', file: 'logout', node: '2224:13091', size: 16 },
  { name: '아이콘/로딩', file: 'loading', node: '3397:17991', size: 16 },
  { name: '아이콘/사이드바', file: 'sidebar', node: '2224:13020', size: 16 },
  { name: '아이콘/설정', file: 'settings', node: '2224:13058', size: 16 },
  { name: '아이콘/시계', file: 'clock', node: '3397:17995', size: 16 },
  { name: '아이콘/아래', file: 'chevron-down', node: '2224:13054', size: 16 },
  { name: '아이콘/알림함', file: 'inbox', node: '2224:13048', size: 16 },
  { name: '아이콘/업데이트 노트', file: 'update-note', node: '2224:13044', size: 16 },
  { name: '아이콘/업로드', file: 'upload', node: '3416:20405', size: 16 },
  { name: '아이콘/연필', file: 'pencil', node: '2245:14501', size: 16 },
  { name: '아이콘/오른쪽', file: 'chevron-right', node: '2224:13051', size: 16 },
  { name: '아이콘/자료', file: 'material', node: '2224:13034', size: 16 },
  { name: '아이콘/체크', file: 'check-16', node: '2224:13094', size: 16 },
  { name: '아이콘/프로필', file: 'profile', node: '2814:8973', size: 16 },
  { name: '아이콘/홈', file: 'home', node: '2224:13028', size: 16 },
  { name: '아이콘/휴지통', file: 'trash', node: '2245:14493', size: 16 },
  { name: '아이콘/닫기 20', file: 'close-20', node: '3361:17290', size: 20 },
  { name: 'icon-check', file: 'check-24', node: '1182:5610', size: 24 },
  { name: 'icon-lightbulb', file: 'lightbulb-24', node: '1182:5622', size: 24 },
  { name: 'icon-plus', file: 'plus-24', node: '1536:2173', size: 24 },
  { name: '아이콘/닫기', file: 'close-27', node: '1061:10812', size: 27.5 },
];

/* 토큰 이름 → 값. 'Brand/Primary', 'Palette/Primary/500' 둘 다 돼요 */
TDS.hexOf = (name) => {
  const t = TDS.semantic.reduce((a, g) => a.concat(g.tokens), []).find((x) => x.name === name);
  if (t) return t.hex;
  const m = /^Palette\/([^/]+)\/(.+)$/.exec(name || '');
  const f = m && TDS.palette.find((x) => x.name === m[1]);
  const step = f && f.steps.find((x) => x[0] === m[2]);
  return step ? step[1] : undefined;
};
