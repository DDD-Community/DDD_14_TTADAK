/* Resources · Figma File / Code Tokens / Changelog / Contributing */

TDS.register('resources.jsx', 'figma-file', {
  sections: [
    {
      id: 'where', title: '어디를 보나요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>곳</th><th>있는 것</th><th>링크</th></tr></thead>
            <tbody>
              <tr><td><b>파운데이션 페이지</b></td><td className="sub">변수(Color · Spacing & Radius · *Typography)와 쓰는 곳, 개발자 가이드. 값의 기준</td><td><a className="link" href={TDS.figma.fileUrl} target="_blank" rel="noopener">열기</a></td></tr>
              <tr><td><b>컴포넌트 페이지</b></td><td className="sub">컴포넌트 {FIGMA_COMPONENT_LIST.length}개. 이 사이트의 <a href="#figma-sets">Figma Components</a>에 옮겨 적었어요</td><td><a className="link" href={TDS.figma.componentsUrl} target="_blank" rel="noopener">열기</a></td></tr>
              <tr><td><b>(d) 2사이클 UI - 최종본</b></td><td className="sub">화면과 문구의 기준. "최종본 2" · "1사이클 UI - 개선안"은 기준이 아니에요</td><td><a className="link" href={TDS.figma.screensUrl} target="_blank" rel="noopener">열기</a></td></tr>
              <tr><td><b>아이콘/에셋</b></td><td className="sub">아이콘 SVG와 모션 그림</td><td><a className="link" href={figmaNode('386:8160')} target="_blank" rel="noopener">열기</a></td></tr>
            </tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'access', title: '누가 고칠 수 있나요',
      body: () => (
        <ul className="dash">
          <li>Figma 파일을 고치려면 그 파일이 있는 팀의 편집 권한이 있어야 해요. 보기 권한으로는 값을 볼 수만 있어요.</li>
          <li>이 사이트는 GitHub 저장소의 파일이라 Figma 좌석과 상관없이 PR로 고쳐요(<a href="#contributing">Contributing</a>).</li>
        </ul>
      ),
    },
  ],
});

TDS.register('resources.jsx', 'code-tokens', {
  sections: [
    {
      id: 'color', title: '색 · 역할 변수',
      description: '웹 이름은 Figma 변수에 적힌 이름이에요. 아직 코드에는 없어요',
      body: () => (
        <>
          <p>값이 같은 것 {CODE_SAME}개, 코드에 1사이클 값이 든 것 {CODE_OLD}개, 코드에 변수가 없는 것 {CODE_NONE}개예요.</p>
          <div className="table-wrap">
            <table className="data-table">
              <thead><tr><th>Figma</th><th>Figma 값</th><th>웹 이름</th><th>지금 코드</th></tr></thead>
              <tbody>
                {SEMANTIC_ALL.map((t) => (
                  <tr key={t.name}><td><div className="tok-cell"><Swatch hex={t.hex} size="sm" /><b className="small">{t.name}</b></div></td><td><span className="alias__hex">{t.hex}{t.alpha ? ' · ' + t.alpha + '%' : ''}</span></td><td><Tok>{TDS.cssName(t.name)}</Tok></td><td><CodeCell code={t.code} was={t.was} /></td></tr>
                ))}
              </tbody>
            </table>
          </div>
          <p className="small">팔레트는 <a href="#color-palette--code">Palette</a> 탭에서 봐요.</p>
        </>
      ),
    },
    {
      id: 'only-code', title: '코드에만 있는 색',
      description: '2사이클 Figma에 없는 1사이클 색이에요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>코드</th><th>값</th><th>1사이클 쓰임</th></tr></thead>
            <tbody>
              {[
                ['--color-brand-light', '#FFF1E3', '주황 계열 옅은 바탕'],
                ['--color-brand-dark', '#D9680A', '주황 버튼 눌림'],
                ['--color-brand-soft', '#FFB067', '주황 계열 옅은 색'],
                ['--color-brand-pale', '#FFDFBF', '로딩 인디케이터의 칸 하나'],
                ['--color-brand-outline', '#FF8C24', 'outline 버튼 테두리'],
                ['--color-brand-outline-light', '#FFF2E3', 'outline 버튼 올림 바탕'],
                ['--color-orange-150 ~ 900', '#FFD2A8 ~ #723700', '주황 단계 5개'],
                ['--color-accent · -light · -dark', '#9361E5 · #F1EBFC · #6E3CC9', '보라 강조색 · 포커스'],
                ['--color-purple-100 ~ 700', '#E9E4F7 ~ #7B4BE0', '보라 단계 4개'],
                ['--color-black · --color-pure-black', '#101010 · #000000', '검정'],
                ['--color-gray-150 · 250 · 350 · 750 · 1000', '#EEEEEE ~ #000000', '2사이클에 없는 회색 단계'],
              ].map(([c, v, u]) => <tr key={c}><td><Tok>{c}</Tok></td><td><span className="alias__hex">{v}</span></td><td className="sub">{u}</td></tr>)}
            </tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'others', title: '글자 · 라운드 · 그림자',
      body: () => (
        <ul className="dash">
          <li>글자: <code>text-heading-48</code> ~ <code>text-caption-12</code> 11개. 줄 높이가 비율(1.6 · 1.8)이라 2사이클의 px 줄 높이와 달라요(<a href="#typography--sizes">Typography</a>).</li>
          <li>라운드: <code>rounded-2</code> ~ <code>rounded-40</code>, <code>rounded-full</code>. 2사이클 13개가 모두 있고 {TDS.radiusOnlyCode.join(' · ')}은 지울 대상이에요(<a href="#radius-tokens">Radius · Tokens</a>).</li>
          <li>그림자: <code>shadow-dialog</code> · <code>menu</code> · <code>toast</code> · <code>drag</code> · <code>glow-error</code> · <code>glow-brand</code>. 모두 1사이클 값이에요(<a href="#elevation-tokens--code">Elevation · Tokens</a>).</li>
          <li>문서: <code>client/docs/specs/client-design-system.md</code>에서 색 · 타이포 · 레이아웃 문서로 이어져요.</li>
        </ul>
      ),
    },
  ],
});

const CHANGES = [
  ['2026-12-05', '코드', 'Figma 파운데이션에서 색 · 글꼴 · 글자 크기 · 라운드 토큰을 처음 옮김'],
  ['2026-12-06', '코드', 'Figma 색 변수 41개를 모두 옮기고 Caption/18을 더함. 라운드를 Radius/* 변수 이름으로 바꿈'],
  ['2026-12-08', '코드', '그림자 · 애니메이션 · brand-pale 토큰을 더하고 공용 UI 컴포넌트 문서를 만듦'],
  ['2026-12-19', 'Figma', '빈 역할을 채우는 색 변수 26개를 초안으로 더하고, 파운데이션에 "디자인 시스템 · 위키 동기화" 섹션을 만듦'],
  ['2026-12-19', '위키', '디자인 시스템 탭을 만들고 Figma 값을 옮겨 적음. 정할 항목 10개(DS-01–10)를 정리'],
  ['2026-12-20', '사이트', '디자인 시스템을 위키와 나란한 별도 사이트로 옮김. 위키 왼쪽 위 제목으로 오가요'],
  ['2026-12-20', '사이트', '리뉴얼 시작: 지금까지의 값을 "출발점 초안"으로 두고 로드맵을 STEP 1부터 다시 짬. State · Icon Usage · Library 등 원본과 같은 탭을 더하고, 화면별 작업 현황 표를 만듦'],
  ['2026-12-20', '사이트', 'Components를 원본과 같은 묶음 9개로 나누고, 컴포넌트 페이지를 개요 · 구조 · 변형과 상태 · 사용 토큰 · 코드 · 접근성 · 변경 기록 · 진행 상태로 맞춤. 서비스 컴포넌트 4개를 더하고 Figma Sets는 Resources로 옮김'],
  ['2027-01-02', '사이트', '값의 기준을 2사이클 Figma로 바꿈. 색(주황 · 보라 → 파랑 · 슬레이트) · 글자 · 간격 · 라운드 · 선 · 그림자 · 아이콘 · 상태 · 화면 틀을 새로 옮기고 대비를 다시 계산'],
  ['2027-01-02', '사이트', 'Figma 컴포넌트 52개의 크기 · 라운드 · 글자 · 색을 옮기고, 컴포넌트 페이지에서 Figma(2사이클)와 코드(1사이클)를 나눠 적음'],
  ['2027-01-02', '사이트', 'Screens 목록을 "(d) 2사이클 UI - 최종본"의 화면 번호로 바꿈'],
  ['2027-01-02', '사이트', '정할 항목 6개(DS-01 · 02 · 03 · 05 · 07 · 09)를 확정으로 바꾸고 15개(DS-11–25)를 더함. 코드 반영 상태를 미반영으로 고침'],
];
TDS.register('resources.jsx', 'changelog', {
  sections: [
    {
      id: 'log', title: '변경 기록',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>날짜</th><th>어디</th><th>변경</th></tr></thead>
            <tbody>{CHANGES.slice().reverse().map((c, i) => <tr key={i}><td className="nowrap">{c[0]}</td><td className="nowrap sub">{c[1]}</td><td>{c[2]}</td></tr>)}</tbody>
          </table>
        </div>
      ),
    },
  ],
});

TDS.register('resources.jsx', 'contributing', {
  sections: [
    {
      id: 'files', title: '파일 구조',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>파일</th><th>고칠 때</th></tr></thead>
            <tbody>
              <tr><td><Tok>data/tokens.js</Tok></td><td className="sub">Figma 값(색 · 글자 · 간격 · 라운드 · 효과 · 아이콘 · 화면 틀)이 바뀌었을 때. 코드 값(code · was)은 index.css를 보고 적어요</td></tr>
              <tr><td><Tok>data/statuses.js</Tok></td><td className="sub">정할 항목(DS-01–25)의 상태가 바뀌었거나 새 항목이 생겼을 때</td></tr>
              <tr><td><Tok>data/pages.js</Tok></td><td className="sub">페이지 제목 · 설명 · 디자인 상태 · 코드 반영을 바꿀 때</td></tr>
              <tr><td><Tok>data/navigation.js</Tok></td><td className="sub">메뉴에 페이지를 더하거나 순서를 바꿀 때</td></tr>
              <tr><td><Tok>data/components.js</Tok></td><td className="sub">Figma 컴포넌트나 코드 공용 컴포넌트가 바뀌었을 때</td></tr>
              <tr><td><Tok>data/screens.js</Tok></td><td className="sub">Figma 최종본의 화면이 바뀌었거나, 화면별 작업 현황을 적을 때</td></tr>
              <tr><td><Tok>content/pages/*.jsx</Tok></td><td className="sub">페이지 본문(규칙 카드 · 표 · 진행 상태)</td></tr>
              <tr><td><Tok>styles/*.css · layout/ · components/</Tok></td><td className="sub">사이트 틀. 바꾸면 모든 페이지가 바뀌어요</td></tr>
            </tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'how', title: '고치는 순서',
      body: () => (
        <ul className="dash">
          <li>Figma를 먼저 고쳐요. 값의 기준은 Figma예요.</li>
          <li><code>main</code>에서 브랜치를 따서 위 파일을 고쳐요. Claude에 이 페이지 주소와 바꿀 내용을 주면 돼요.</li>
          <li>미리 보기: <code>cd wiki && npm run build && npx vitepress preview docs</code> 뒤 <code>/DDD_14_TTADAK/design-system/</code>를 열어요.</li>
          <li>PR을 올려요. 병합은 사람이 해요. 병합하면 위키와 함께 배포돼요.</li>
        </ul>
      ),
    },
    {
      id: 'rules', title: '지킬 것',
      body: () => (
        <ul className="dash">
          <li>Figma에 근거가 없는 쓰임은 지어내지 않고 "확인 못 함"으로 적어요.</li>
          <li>공개 저장소라 팀원 이름을 넣지 않아요.</li>
          <li>DS 번호는 바꾸지 않아요. 정한 항목도 지우지 않고 상태만 바꿔요.</li>
          <li>사이트 틀의 색은 무채색만 써요. 따닥 제품 색은 견본에만 나와요.</li>
        </ul>
      ),
    },
  ],
});
