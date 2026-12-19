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

/* group: Components 사이드바 묶음 */
TDS.componentGroups = [
  { id: 'actions', title: 'Actions', ko: '누르는 것' },
  { id: 'inputs', title: 'Inputs', ko: '입력' },
  { id: 'feedback', title: 'Feedback', ko: '알림·진행' },
  { id: 'navigation', title: 'Navigation', ko: '이동·안내' },
  { id: 'utilities', title: 'Utilities', ko: '보조' },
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
  },
  {
    id: 'more-button', name: 'MoreButton', group: 'actions', file: 'MoreButton.tsx', figma: '더보기 버튼 (143:717)',
    summary: '⋯ 버튼이에요. DropdownMenu의 기본 열기 버튼이에요.',
    props: ['aria-label 필수', '열린 상태는 aria-expanded'],
  },
  {
    id: 'dropdown-menu', name: 'DropdownMenu', group: 'actions', file: 'DropdownMenu.tsx', figma: '더보기 메뉴 (1165:9918), 정렬 메뉴 (1165:14968), 회차 카드 ⋯ 메뉴 (1464:17242)',
    summary: '⋯ 버튼이나 정렬 버튼을 누르면 뜨는 메뉴예요.',
    props: ['items: { label, onSelect, destructive?, selected?, icon?, dividerBefore? }[]', 'type: action(기본) · radio', 'label, renderTrigger, align, menuClassName'],
    rules: [
      'Enter·Space·↓로 열고, ↑↓·Home·End로 옮기고, Enter로 골라요.',
      'ESC는 닫고 열기 버튼으로 포커스를 돌려줘요. Tab·밖 클릭은 닫아요.',
      '아이콘이 있으면 폭 220·높이 44·아이콘 16px이에요.',
      '알려진 한계: portal 없이 떠서 overflow-hidden 부모 안에서는 잘려요.',
    ],
  },
  {
    id: 'input', name: 'Input', group: 'inputs', file: 'Input.tsx', figma: '입력 칸/한 줄 (730:2606), 계정/닉네임 입력창 (730:2615)',
    summary: '한 줄 글자 입력 칸이에요.',
    props: ['size: md 48 · lg 64', 'label, error, helperText', 'maxLength + showCount(n/max)'],
    rules: ['오류·도움말은 aria-describedby로 입력 칸에 이어요.'],
  },
  {
    id: 'chip', name: 'Chip', group: 'inputs', file: 'Chip.tsx', figma: '진행 (241:4527) 시작 전·진행 중·완료',
    summary: '학습 단계(따라쓰기·빈칸·백지)를 보여 주는 칩이에요. 누를 수 없어요.',
    props: ['tone: idle 회색 · current 주황 테두리 · done 주황 바탕·체크', 'statusLabel: 스크린리더에 함께 읽힘'],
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
  },
  {
    id: 'loading-indicator', name: 'LoadingIndicator', group: 'feedback', file: 'LoadingIndicator.tsx', figma: '로딩 인디케이터 (731:2744)',
    summary: '키캡 칸 4개가 차례로 눌리는 로딩 표시예요.',
    props: ['label: 스크린리더 문구', 'role="status"'],
    rules: ['4단계 색이 0.667초마다 돌아요(animate-keypress).'],
  },
  {
    id: 'progress-bar', name: 'ProgressBar', group: 'feedback', file: 'ProgressBar.tsx', figma: '자료 올리기 / 진행 막대 채움 (681:381)',
    summary: '회색 트랙 위에 주황으로 채우는 진행 막대예요.',
    props: ['value, max, label', 'role="progressbar"'],
  },
  {
    id: 'state-view', name: 'StateView', group: 'feedback', file: 'StateView.tsx', figma: '내 자료 빈 화면·조회 실패',
    summary: '빈 화면과 불러오기 실패 화면의 가운데 묶음이에요.',
    props: ['icon, title, description?, action?'],
    rules: ['아이콘·글·버튼 사이 24px, 제목과 설명 사이 8px이에요.', '오류면 role="alert"를 넘겨요.'],
  },
  {
    id: 'header', name: 'Header', group: 'navigation', file: 'Header.tsx', figma: '헤더/기본 (753:1793)',
    summary: '화면 맨 위 머리예요. 높이 80이에요.',
    props: ['tabs: { key, label, href, icon?, active? }[]', 'loggedIn, homeHref, onLoginClick, onLogoutClick', 'trailing: 학습 단계 탭 자리, renderLink'],
    rules: ['지금 탭 밑줄은 aria-current="page"로 그려요.'],
  },
  {
    id: 'tutorial-overlay', name: 'TutorialOverlay', group: 'navigation', file: 'TutorialOverlay.tsx', figma: '4.1.1 따라쓰기_튜토리얼 (4.2.1 빈칸·0.2.2.1.1 체험 튜토리얼과 같은 구조)',
    summary: '처음 들어온 사람에게 화면 요소를 차례로 짚어 주는 안내 덮개예요.',
    props: ['open, steps: { target, title, description, placement, align? }[]', 'actionLabel, actionTarget, onClose, label'],
    rules: [
      '화면을 검정 30%로 덮고 강조할 요소 자리에 주황 2px 테두리를 둘러요.',
      '안내 카드는 번호 차례로 아래에서 떠올라요(animate-tutorial-rise).',
      '아무 키를 떼거나 아무 곳 클릭이 끝날 때 닫혀요.',
    ],
  },
  {
    id: 'icon-component', name: 'Icon', group: 'utilities', file: 'Icon.tsx', figma: '아이콘/에셋 (386:8160)',
    summary: '한 색 SVG 아이콘을 글자 색으로 칠해 그려요. 장식용(aria-hidden)이에요.',
    props: ['src: shared/assets/icon-*.svg', 'className: 크기 size-*, 색 text-*'],
    rules: ['아이콘 크기·선 굵기·색 규칙은 아직 없어요. Icon 페이지의 남은 결정을 봐요.'],
  },
  {
    id: 'file-icon-cluster', name: 'FileIconCluster', group: 'utilities', file: 'FileIconCluster.tsx', figma: '파일 아이콘 (166×84)',
    summary: '파일 아이콘 세 개 묶음이에요. 끌어다 놓기 덮개와 조회 실패에서 써요.',
    props: ['props 없음. 글자 색을 따라요'],
  },
  {
    id: 'infinite-scroll', name: 'InfiniteScrollTrigger', group: 'utilities', file: 'InfiniteScrollTrigger.tsx', figma: '–',
    summary: '목록 끝에 두면 다음 페이지를 받아 와요.',
    props: ['hasNextPage, isFetchingNextPage, fetchNextPage, isFetchNextPageError', 'rootMargin(기본 200px)'],
    rules: ['받는 동안 LoadingIndicator를 보여 줘요. 실패하면 "더 불러오지 못했어요"와 다시 시도 버튼이에요.'],
  },
];
