// 위쪽 탭과 탭마다 바뀌는 왼쪽 메뉴.
// 페이지를 더하면 여기에 한 줄을 더한다. 메뉴 순서가 곧 "이전·다음" 순서다.

export interface NavItem { text: string; link: string }
export interface NavGroup { text: string; items: NavItem[] }
export interface Tab {
  key: string
  text: string
  link: string
  icon: string
  // 이 탭에 속하는 주소(메뉴에 없는 페이지도 탭을 고를 수 있게)
  match: string
  groups: NavGroup[]
}

export const tabs: Tab[] = [
  {
    key: 'service',
    text: '서비스',
    link: '/service/overview',
    icon: 'home',
    match: '^/service/',
    groups: [
      {
        text: '서비스',
        items: [
          { text: '서비스 개요', link: '/service/overview' },
          { text: '문제 정의·페르소나', link: '/service/problem' },
          { text: '세부 경험 결정 원칙', link: '/service/principles' },
          { text: '전체 흐름·화면 목록', link: '/service/flow' },
        ],
      },
    ],
  },
  {
    key: 'policy',
    text: '정책서',
    link: '/policy/how-to-read',
    icon: 'doc',
    match: '^/policy/',
    groups: [
      {
        text: '시작하기',
        items: [
          { text: '위키 읽는 법', link: '/policy/how-to-read' },
          { text: '용어집', link: '/policy/glossary' },
        ],
      },
      {
        text: '1 자료 넣기',
        items: [
          { text: '자료 넣기 이해하기', link: '/policy/upload' },
          { text: '받는 파일', link: '/policy/files' },
          { text: '글 뽑기·정리', link: '/policy/extract' },
        ],
      },
      {
        text: '2 회차',
        items: [
          { text: '회차 이해하기', link: '/policy/session' },
          { text: '회차 나누기', link: '/policy/session-split' },
          { text: '회차 확인·조정', link: '/policy/session-review' },
        ],
      },
      {
        text: '3 필사 (내 자료: 따라 쓰기)',
        items: [
          { text: '필사 이해하기', link: '/policy/transcription' },
          { text: '문장 나누기', link: '/policy/sentence-split' },
          { text: '따라 쓰기', link: '/policy/typing' },
          { text: '진행·이어서 하기', link: '/policy/progress' },
          { text: '예상 시간', link: '/policy/time' },
        ],
      },
      {
        text: '4 샘플 체험만',
        items: [
          { text: '빈칸', link: '/policy/blanks' },
          { text: '백지', link: '/policy/recall' },
          { text: '퀴즈', link: '/policy/quiz' },
        ],
      },
      {
        text: '5 홈 · 계정',
        items: [
          { text: '내 자료(홈)', link: '/policy/home' },
          { text: '계정·설정', link: '/policy/account' },
        ],
      },
      {
        text: '6 확인 (QA)',
        items: [{ text: '수용 기준 · 주 경로', link: '/policy/acceptance' }],
      },
      {
        text: '7 약관',
        items: [
          { text: '개인정보 처리방침', link: '/policy/privacy' },
          { text: '서비스 이용약관', link: '/policy/terms' },
        ],
      },
    ],
  },
  {
    key: 'screens',
    text: '화면 설계서',
    link: '/screens/entry',
    icon: 'screen',
    match: '^/screens/|^/guide/wireframe-standard',
    groups: [
      {
        text: '시작하기',
        items: [{ text: '화면 설계 기준', link: '/guide/wireframe-standard' }],
      },
      {
        text: '화면',
        items: [
          { text: '0 진입·샘플 체험', link: '/screens/entry' },
          { text: '1 홈 (내 자료)', link: '/screens/home' },
          { text: '2 자료 넣기', link: '/screens/upload' },
          { text: '3 회차 구분', link: '/screens/session-split' },
          { text: '4 필사', link: '/screens/transcription' },
          { text: '5 퀴즈', link: '/screens/quiz' },
          { text: '0 계정·설정', link: '/screens/account' },
        ],
      },
    ],
  },
  {
    key: 'design',
    text: '디자인 시스템',
    link: '/design/',
    icon: 'design',
    match: '^/design/',
    groups: [
      {
        text: '시작하기',
        items: [{ text: '현황·정할 항목', link: '/design/' }],
      },
      {
        text: '파운데이션',
        items: [
          { text: '색', link: '/design/color' },
          { text: '글자', link: '/design/typography' },
          { text: '간격·라운드·선', link: '/design/spacing' },
          { text: '그림자·효과', link: '/design/effects' },
        ],
      },
    ],
  },
  {
    key: 'later',
    text: '2사이클 이후',
    link: '/later/',
    icon: 'later',
    match: '^/later/',
    groups: [
      {
        text: '1사이클에 만들지 않아요',
        items: [
          { text: '2사이클 이후 모아 보기', link: '/later/' },
          { text: 'AI 없이 회차 나누기', link: '/later/session-split-no-ai' },
          { text: '사용자 자료로 빈칸 만들기', link: '/later/blanks' },
          { text: '닉네임·설정·회원 탈퇴', link: '/later/account' },
        ],
      },
    ],
  },
  {
    key: 'decisions',
    text: '결정 기록',
    link: '/decisions/',
    icon: 'check',
    match: '^/decisions/',
    groups: [{ text: '결정 기록', items: [{ text: '회의별 결정', link: '/decisions/' }] }],
  },
  {
    key: 'changelog',
    text: '갱신 기록',
    link: '/guide/changelog',
    icon: 'clock',
    match: '^/guide/changelog',
    groups: [{ text: '갱신 기록', items: [{ text: '날짜별 갱신 기록', link: '/guide/changelog' }] }],
  },
]

// 사이드바 순서대로 모든 페이지(llms.txt, 이전·다음에 씀)
export const allPages = tabs.flatMap((t) => t.groups.flatMap((g) => g.items.map((i) => ({ ...i, tab: t.text, group: g.text }))))
