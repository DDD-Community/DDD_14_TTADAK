/* =============================================================
 * 컴포넌트
 * - figmaSets: Figma "컴포넌트" 페이지의 컴포넌트 세트 35개(괄호는 변형 수). 모두 "현행만"에서 시작해요.
 * - code: client/src/shared/ui 공용 컴포넌트(client/docs/specs/client-ui-components.md).
 *   page id 는 data/pages.js 에 같은 이름으로 있어요.
 * ============================================================= */
window.TDS = window.TDS || {};

TDS.figmaSets = [
  { group: '버튼', sets: ['버튼(69)', '랜딩 버튼(27)', '버튼/Google 로그인(3)', '미니 클릭(3)', '더보기 버튼(4)', '버튼/회차 구분 삭제(2)'] },
  { group: '입력', sets: ['입력 칸/한 줄(3)', '계정/닉네임 입력창(2)', '체크박스(3)', '칩(5)'] },
  { group: '머리·진행', sets: ['헤더/기본(3)', '헤더/퀴즈(2)', '진행(6)', '로딩 인디케이터(4)', '페이지 상태(1)', '토스트(3)'] },
  { group: '홈·자료 넣기', sets: ['홈/자료 카드(6)', '자료 넣기/방법 탭(2)', '자료 넣기/업로드 영역(4)', '자료 올리기 / 진행 막대 채움(2)'] },
  { group: '회차', sets: ['회차 카드_(4)', '원문 편집(2)', '원문/문단 사이 나누기(2)', '스크롤스파이(6종)'] },
  { group: '필사·퀴즈', sets: ['퀴즈/빈칸(7)', '퀴즈/입력 칸(3)', '퀴즈/피드백(3)', '퀴즈 결과/문제 칸(2)', '오답 카드(3)', '백지비교(2)'] },
];

/* group: Components 사이드바 묶음 — 원본(빙글 디자인 시스템 문서)과 같은 이름 · 순서. 항목이 없는 묶음은 메뉴에 안 보여요 */
TDS.componentGroups = [
  { id: 'actions', title: 'Actions', ko: '액션' },
  { id: 'inputs', title: 'Inputs', ko: '입력' },
  { id: 'selection', title: 'Selection', ko: '선택' },
  { id: 'navigation', title: 'Navigation', ko: '내비게이션' },
  { id: 'feedback', title: 'Feedback', ko: '피드백' },
  { id: 'overlays', title: 'Overlays', ko: '오버레이' },
  { id: 'content', title: 'Content', ko: '콘텐츠' },
  { id: 'layout', title: 'Layout', ko: '레이아웃' },
  { id: 'service', title: 'Service Components', ko: '서비스 컴포넌트' },
];

TDS.codeComponents = [
  {
    id: 'button', name: 'Button', group: 'actions', file: 'Button.tsx', figma: '버튼 (143:678)',
    summary: '화면의 주요·보조 동작 버튼이에요.',
    props: ['variant: primary · secondary · outline · text · destructive', 'size: sm 40 · md 44 · lg 50', 'loading, icon, disabled'],
    rules: [
      '글자는 Caption/16 SemiBold. 라운드는 Radius/16, outline만 Full이에요.',
      'pressed는 색이 진해지고 2px 아래로 내려가요(Figma 버튼 설명).',
      'loading은 색을 그대로 두고 글자 앞에 스피너를 보여 주며 클릭을 막아요(aria-busy).',
      'focus는 Focus/Purple(보라 3px 고리)이에요.',
      '화면을 옮기는 링크를 버튼 모양으로 그릴 때는 buttonClassName({ variant, size })를 써요.',
    ],
    colors: [
      ['primary', 'bg-brand text-white', 'bg-orange-700', 'bg-brand-dark', 'bg-gray-250'],
      ['secondary', 'bg-default border-strong text-primary', 'bg-subtle', '–', 'border-default text-disabled'],
      ['outline', 'bg-default border-brand-outline text-primary', 'bg-brand-outline-light', '–', 'border-default text-disabled'],
      ['text', 'text-secondary', 'text-primary', '–', '–'],
      ['destructive', 'bg-error text-white', '–', '–', 'bg-gray-250'],
    ],
    a11y: ['포커스는 보라 3px 고리(ring-3 ring-accent)예요', 'loading 동안 aria-busy를 주고 누르지 못하게 막아요', '아이콘만 있는 버튼은 없어요. 높이 40 · 44 · 50'],
    open: [['디자인 결정', '종류 5개(primary · secondary · outline · text · destructive) 가운데 v1에 남길 것 — outline만 Full 라운드인 것을 맞출지'], ['디자인 결정', 'primary 글자색 — 흰 글자는 주황 위 2.31:1(Color 남은 결정과 같이 정해요)'], ['디자인 결정', 'destructive의 마우스 올림 · 눌림 색(지금 없음)'], ['디자인 결정', 'Figma 버튼 세트 변형 69개를 크기 × 종류 × 상태로 다시 묶을지']],
  },
  {
    id: 'more-button', name: 'MoreButton', group: 'actions', file: 'MoreButton.tsx', figma: '더보기 버튼 (143:717)',
    summary: '⋯ 버튼이에요. DropdownMenu의 기본 열기 버튼이에요.',
    props: ['aria-label 필수', '열린 상태는 aria-expanded'],
    a11y: ['aria-label이 꼭 있어야 해요(글자 없는 버튼)', 'DropdownMenu 열기 버튼으로 쓰면 열린 상태를 aria-expanded로 알려요', '포커스는 보라 3px 고리'],
    open: [['디자인 결정', '원본의 Icon Button처럼 아이콘만 있는 버튼 묶음으로 넓힐지(닫기 · 뒤로 등)'], ['디자인 결정', '누르는 영역 최소 크기(접근성 기준과 같이)']],
  },
  {
    id: 'input', name: 'Input', group: 'inputs', file: 'Input.tsx', figma: '입력 칸/한 줄 (730:2606), 계정/닉네임 입력창 (730:2615)',
    summary: '한 줄 글자 입력 칸이에요.',
    props: ['size: md 48 · lg 64', 'label, error, helperText', 'maxLength + showCount(n/max)'],
    rules: ['오류·도움말은 aria-describedby로 입력 칸에 이어요.'],
    a11y: ['오류 · 도움말을 aria-describedby로 입력 칸에 이어요', '라벨(label)을 입력 칸과 묶어요'],
    open: [['디자인 결정', '크기 md 48 · lg 64의 라운드(15 · 20)와 좌우 여백(16 · 24)을 단계 규칙으로 맞출지'], ['디자인 결정', '포커스 표시 — 지금 주황 테두리, 버튼은 보라 고리. 하나로 맞출지'], ['디자인 결정', '마우스 올림 상태를 둘지']],
  },
  {
    id: 'dropdown-menu', name: 'DropdownMenu', group: 'inputs', file: 'DropdownMenu.tsx', figma: '더보기 메뉴 (1165:9918), 정렬 메뉴 (1165:14968), 회차 카드 ⋯ 메뉴 (1464:17242)',
    summary: '⋯ 버튼이나 정렬 버튼을 누르면 뜨는 메뉴예요.',
    props: ['items: { label, onSelect, destructive?, selected?, icon?, dividerBefore? }[]', 'type: action(기본) · radio', 'label, renderTrigger, align, menuClassName'],
    rules: [
      'Enter·Space·↓로 열고, ↑↓·Home·End로 옮기고, Enter로 골라요.',
      'ESC는 닫고 열기 버튼으로 포커스를 돌려줘요. Tab·밖 클릭은 닫아요.',
      '아이콘이 있으면 폭 220·높이 44·아이콘 16px이에요.',
      '알려진 한계: portal 없이 떠서 overflow-hidden 부모 안에서는 잘려요.',
    ],
    a11y: ['Enter · Space · ↓로 열고 ↑↓ · Home · End로 옮겨요', 'ESC로 닫으면 열기 버튼으로 포커스가 돌아가요', '고르는 메뉴(radio)는 선택한 항목에 체크를 보여요'],
    open: [['디자인 결정', '메뉴 라운드 14 · 16과 폭 182 · 220을 하나로 맞출지'], ['디자인 결정', '선택 표시(주황 글자 · 바탕 · 체크)를 State의 선택 규칙으로 둘지'], ['코드 반영', 'portal로 띄워 overflow-hidden 부모 안에서 잘리는 문제 고치기']],
  },
  {
    id: 'chip', name: 'Chip', group: 'selection', file: 'Chip.tsx', figma: '진행 (241:4527) 시작 전·진행 중·완료',
    summary: '학습 단계(따라쓰기·빈칸·백지)를 보여 주는 칩이에요. 누를 수 없어요.',
    props: ['tone: idle 회색 · current 주황 테두리 · done 주황 바탕·체크', 'statusLabel: 스크린리더에 함께 읽힘'],
    a11y: ['statusLabel(시작 전 · 진행 중 · 완료)을 스크린 리더가 함께 읽어요', '누를 수 없는 표시라 버튼 역할이 없어요'],
    open: [['디자인 결정', '원본의 Chip / Tag처럼 누를 수 있는 칩(필터 등)을 둘지'], ['디자인 결정', 'Figma 칩 세트(5)와 진행 세트(6)를 하나로 묶을지']],
  },
  {
    id: 'dialog', name: 'Dialog', group: 'feedback', file: 'Dialog.tsx · dialog-store.ts · DialogHost.tsx', figma: '확인 모달 (1165:14508)',
    summary: '확인을 받는 창이에요. 선언형 Dialog와 함수형 dialog()가 있어요.',
    props: ['open · onOpenChange, title, description, icon', 'confirmLabel, onConfirm, onCancelClick, destructive, confirmLoading', "dialog({ title, … }) → Promise<boolean>. <DialogHost />는 App에 한 번"],
    rules: [
      '열면 첫 버튼(취소)에 포커스가 가고, 포커스는 창 안에 갇혀요.',
      'ESC·취소·뒤 배경 클릭으로 닫혀요. confirmLoading 동안은 닫히지 않아요.',
      '그림자는 0 12px 40px 12%, 뒤 배경은 검정 60%와 흐림 10px이에요.',
    ],
    a11y: ['열면 첫 버튼(취소)에 포커스가 가고 창 안에 갇혀요', 'ESC · 취소 · 뒤 배경 클릭으로 닫혀요. 확인 중에는 닫히지 않아요', '제목 · 설명을 창 이름 · 설명으로 이어요'],
    open: [['디자인 결정', '버튼 배치 — 취소 · 확인 순서와 폭(같은 폭 둘)을 규칙으로 둘지'], ['디자인 결정', '아이콘 있는 다이얼로그를 둘지'], ['디자인 결정', '되돌릴 수 없는 동작의 문구 규칙(Writing과 같이)']],
  },
  {
    id: 'toast', name: 'Toast', group: 'feedback', file: 'toast-store.ts · Toast.tsx', figma: '토스트 (1473:6768)',
    summary: '잠깐 떴다 사라지는 알림이에요. 경고는 빨강, 안내는 주황이에요.',
    props: ['toast({ message, warning?, action?, duration? })', '기본 3초, action이 있으면 5초', '화면 아래에서 60px'],
    rules: [
      '마우스를 올리거나 포커스가 있으면 시간이 멈춰요.',
      'action 버튼은 한 번 누르면 토스트를 닫아요. 한꺼번에 3개까지 쌓여요.',
      '모달 Dialog가 열려 있으면 그 안으로 옮겨 그려요.',
    ],
    a11y: ['마우스를 올리거나 포커스가 있으면 사라지는 시간이 멈춰요', 'action 버튼은 보라 3px 포커스 고리', '알림 묶음에 role="status" · aria-live="polite"를 줘서 스크린 리더가 읽어요'],
    open: [['디자인 결정', '안내를 주황 바탕 · 흰 글자로 둘지 — 대비 2.31:1(Color 남은 결정과 같이)'], ['디자인 결정', '보이는 시간(3초 · action 5초)과 위치(아래 60px)'], ['디자인 결정', '그림자를 둘지(Elevation 남은 결정과 같이)']],
  },
  {
    id: 'loading-indicator', name: 'LoadingIndicator', group: 'feedback', file: 'LoadingIndicator.tsx', figma: '로딩 인디케이터 (731:2744)',
    summary: '키캡 칸 4개가 차례로 눌리는 로딩 표시예요.',
    props: ['label: 스크린리더 문구', 'role="status"'],
    rules: ['4단계 색이 0.667초마다 돌아요(animate-keypress).'],
    a11y: ['role="status"와 label로 불러오는 중임을 알려요', '움직임 줄이기 설정이면 애니메이션을 멈춰요(motion-reduce)'],
    open: [['디자인 결정', '키캡 로딩과 스켈레톤(목록 자리) 가운데 언제 무엇을 쓸지 — Feedback 패턴과 같이'], ['디자인 결정', '크기 단계']],
  },
  {
    id: 'progress-bar', name: 'ProgressBar', group: 'feedback', file: 'ProgressBar.tsx', figma: '자료 올리기 / 진행 막대 채움 (681:381)',
    summary: '회색 트랙 위에 주황으로 채우는 진행 막대예요.',
    props: ['value, max, label', 'role="progressbar"'],
    a11y: ['role="progressbar"와 value · max · label을 줘요'],
    open: [['디자인 결정', '자료 올리기 · 필사 진행 막대를 하나로 맞출지'], ['디자인 결정', '높이 · 라운드 단계']],
  },
  {
    id: 'state-view', name: 'StateView', group: 'feedback', file: 'StateView.tsx', figma: '내 자료 빈 화면·조회 실패',
    summary: '빈 화면과 불러오기 실패 화면의 가운데 묶음이에요.',
    props: ['icon, title, description?, action?'],
    rules: ['아이콘·글·버튼 사이 24px, 제목과 설명 사이 8px이에요.', '오류면 role="alert"를 넘겨요.'],
    a11y: ['오류일 때 role="alert"를 넘겨요'],
    open: [['디자인 결정', '원본의 Empty State처럼 빈 화면 · 오류 화면의 그림 · 문구 · 버튼 규칙'], ['디자인 결정', '그림을 쓰는 곳과 아이콘을 쓰는 곳 나누기']],
  },
  {
    id: 'header', name: 'Header', group: 'navigation', file: 'Header.tsx', figma: '헤더/기본 (753:1793)',
    summary: '화면 맨 위 머리예요. 높이 80이에요.',
    props: ['tabs: { key, label, href, icon?, active? }[]', 'loggedIn, homeHref, onLoginClick, onLogoutClick', 'trailing: 학습 단계 탭 자리, renderLink'],
    rules: ['지금 탭 밑줄은 aria-current="page"로 그려요.'],
    a11y: ['지금 탭은 aria-current="page"', '로그인 · 로그아웃 버튼 포커스는 보라 3px 고리'],
    open: [['디자인 결정', '높이 80과 탭 밑줄 표현을 Layout · State 규칙으로 옮길지'], ['디자인 결정', '퀴즈 헤더(Figma 헤더/퀴즈)를 같은 컴포넌트 변형으로 둘지']],
  },
  {
    id: 'tutorial-overlay', name: 'TutorialOverlay', group: 'overlays', file: 'TutorialOverlay.tsx', figma: '4.1.1 따라쓰기_튜토리얼 (4.2.1 빈칸·0.2.2.1.1 체험 튜토리얼과 같은 구조)',
    summary: '처음 들어온 사람에게 화면 요소를 차례로 짚어 주는 안내 덮개예요.',
    props: ['open, steps: { target, title, description, placement, align? }[]', 'actionLabel, actionTarget, onClose, label'],
    rules: [
      '화면을 검정 30%로 덮고 강조할 요소 자리에 주황 2px 테두리를 둘러요.',
      '안내 카드는 번호 차례로 아래에서 떠올라요(animate-tutorial-rise).',
      '아무 키를 떼거나 아무 곳 클릭이 끝날 때 닫혀요.',
    ],
    a11y: ['라벨(label)로 안내 덮개 이름을 줘요', '아무 키나 클릭으로 닫혀요', '열면 시작 버튼에 포커스가 가요(포커스 고리는 키보드로 열 때만 보여요)', 'role="dialog" · aria-modal과 설명(aria-describedby)을 줘요'],
    open: [['디자인 결정', '덮개 검정 30%를 다이얼로그 뒤 배경(60%)과 다른 값으로 둘지'], ['디자인 결정', '강조 테두리(주황 2px)를 포커스 규칙과 맞출지']],
  },
  {
    id: 'icon-component', name: 'Icon', group: 'content', file: 'Icon.tsx', figma: '아이콘/에셋 (386:8160)',
    summary: '한 색 SVG 아이콘을 글자 색으로 칠해 그려요. 장식용(aria-hidden)이에요.',
    props: ['src: shared/assets/icon-*.svg', 'className: 크기 size-*, 색 text-*'],
    rules: ['아이콘 크기·선 굵기·색 규칙은 아직 없어요. Icon 페이지의 남은 결정을 봐요.'],
    a11y: ['장식용이라 aria-hidden이에요. 뜻이 있는 아이콘은 옆에 글자를 둬요'],
    open: [['디자인 결정', '크기 단계 · 색 — Icon 페이지 남은 결정을 따라요']],
  },
  {
    id: 'file-icon-cluster', name: 'FileIconCluster', group: 'content', file: 'FileIconCluster.tsx', figma: '파일 아이콘 (166×84)',
    summary: '파일 아이콘 세 개 묶음이에요. 끌어다 놓기 덮개와 조회 실패에서 써요.',
    props: ['props 없음. 글자 색을 따라요'],
    a11y: ['장식용 그림이에요'],
    open: [['디자인 결정', '그림(일러스트) 묶음으로 옮길지, 컴포넌트로 남길지']],
  },
  {
    id: 'infinite-scroll', name: 'InfiniteScrollTrigger', group: 'layout', file: 'InfiniteScrollTrigger.tsx', figma: '–',
    summary: '목록 끝에 두면 다음 페이지를 받아 와요.',
    props: ['hasNextPage, isFetchingNextPage, fetchNextPage, isFetchNextPageError', 'rootMargin(기본 200px)'],
    rules: ['받는 동안 LoadingIndicator를 보여 줘요. 실패하면 "더 불러오지 못했어요"와 다시 시도 버튼이에요.'],
    a11y: ['받는 동안 LoadingIndicator(role="status")를 보여 줘요', '실패하면 다시 시도 버튼을 보여 줘요'],
    open: [['디자인 결정', '원본의 Layout 유틸처럼 간격 · 목록 유틸과 같이 정리할지'], ['디자인 결정', '"더 불러오지 못했어요" 문구를 Writing 규칙에 넣을지']],
  },
];

/* 서비스 컴포넌트 — 한 기능 화면에서만 쓰는 묶음(원본의 Service Components 자리). 코드는 features/ · pages/ 아래에 있어요 */
TDS.serviceComponents = [
  {
    id: 'svc-material-card', name: 'Material Card', ko: '자료 카드', group: 'service',
    file: 'pages/home/components/MaterialCard.tsx · MaterialCardItem.tsx · MaterialSortMenu.tsx', figma: '홈/자료 카드 (6)',
    summary: '"내 자료" 목록의 카드예요. 제목 · 회차 수 · 더보기 메뉴가 있어요.',
    open: [['디자인 결정', '카드 라운드 40을 Radius 큰 박스 단계로 둘지'], ['디자인 결정', '처리 중 · 실패 · 확인 전 상태의 표현'], ['화면에서 확인', '정렬 메뉴와 더보기 메뉴를 같은 DropdownMenu로 그리는지']],
  },
  {
    id: 'svc-upload', name: 'Upload', ko: '자료 넣기', group: 'service',
    file: 'features/upload/components/FileDropzone.tsx · FileList.tsx · PasteTextField.tsx · UploadBottomBar.tsx · FileDragOverlay.tsx · FileCheckAlert.tsx', figma: '자료 넣기/방법 탭 (2) · 자료 넣기/업로드 영역 (4)',
    summary: '파일을 끌어 놓거나 고르고, 글을 붙여 넣어 자료를 만드는 묶음이에요.',
    open: [['디자인 결정', '업로드 영역의 기본 · 끌어 놓는 중 · 오류 상태 표현'], ['디자인 결정', '올릴 수 없는 파일 안내(PPT · hwp · 사진 등) 문구를 Writing 규칙으로'], ['화면에서 확인', '2사이클 업로드 개선안과 맞추기']],
  },
  {
    id: 'svc-section-split', name: 'Section Split', ko: '회차 나누기', group: 'service',
    file: 'features/section-split/components/SectionCard.tsx · DraftReview.tsx · ContentEditor.tsx · TitleEditor.tsx · SplitProgress.tsx', figma: '회차 카드_ (4) · 원문 편집 (2) · 원문/문단 사이 나누기 (2)',
    summary: '자료를 회차로 나누고, 회차 카드를 끌어 순서를 바꾸고 고치는 묶음이에요.',
    open: [['디자인 결정', '회차 카드 라운드 28과 끄는 중 그림자(shadow-drag)를 규칙으로 둘지'], ['디자인 결정', '회차 카드 메뉴(제목 수정 · 직접 내용 수정 · 이 회차 빼기)의 위험 동작 표현']],
  },
  {
    id: 'svc-transcription', name: 'Transcription', ko: '필사', group: 'service',
    file: 'features/transcription/components/TraceCard.tsx · BlankText.tsx · RecallInput.tsx · StepIndicator.tsx · TraceProgressBar.tsx', figma: '퀴즈/빈칸 (7) · 퀴즈/입력 칸 (3) · 퀴즈/피드백 (3) · 진행 (6)',
    summary: '따라 쓰기 · 빈칸 · 떠올려 쓰기 화면의 필사 카드와 입력 칸이에요.',
    open: [['디자인 결정', '필사 카드 상태(입력 중 · 틀림 · 100% 완료)와 빛(glow) 표현을 State로 둘지'], ['디자인 결정', '빈칸 글자 수 고정 · 초성 힌트 표현'], ['디자인 결정', '필사 글자 스타일(Body/Transcription 28)을 Typography에 둘지']],
  },
];
