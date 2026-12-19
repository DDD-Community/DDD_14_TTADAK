/* Foundations · State · Overview / Tokens / Usage — 원본과 같은 탭 3개
 * 상태 전용 토큰은 아직 없어요. 아래 값은 client/src/shared/ui/button-class.ts · Input.tsx · Chip.tsx 의 현행이에요. */
const STATE_KINDS = [
  { id: 'default', name: '기본', what: '아무것도 하지 않은 때' },
  { id: 'hover', name: '마우스 올림', what: '마우스를 올린 때(데스크톱 웹)' },
  { id: 'pressed', name: '눌림', what: '누르고 있는 때' },
  { id: 'focus', name: '포커스', what: '키보드로 옮겨 온 때' },
  { id: 'disabled', name: '비활성', what: '누를 수 없는 때' },
  { id: 'selected', name: '선택', what: '고른 것 · 지금 보고 있는 것' },
];

/* 버튼 상태 견본: [variant, 기본, 마우스 올림, 눌림, 비활성] — 값은 button-class.ts */
const STATE_BUTTONS = [
  { v: 'primary', d: { bg: '#FF8D23', fg: '#FFFFFF' }, h: { bg: '#EB7100', fg: '#FFFFFF' }, p: { bg: '#D9680A', fg: '#FFFFFF', y: 2 }, x: { bg: '#D6D6D6', fg: '#FFFFFF' } },
  { v: 'secondary', d: { bg: '#FFFFFF', fg: '#1A1A1A', bd: '#D9D9D9' }, h: { bg: '#F6F6F6', fg: '#1A1A1A', bd: '#D9D9D9' }, p: { bg: '#E6E6E6', fg: '#1A1A1A', bd: '#D9D9D9', y: 2 }, x: { bg: '#FFFFFF', fg: '#C8C8C8', bd: '#E6E6E6' } },
  { v: 'outline', d: { bg: '#FFFFFF', fg: '#1A1A1A', bd: '#FF8C24', r: 999 }, h: { bg: '#FFF2E3', fg: '#1A1A1A', bd: '#FF8C24', r: 999 }, p: { bg: '#FFF2E3', fg: '#1A1A1A', bd: '#D9680A', r: 999, y: 2 }, x: { bg: '#FFFFFF', fg: '#C8C8C8', bd: '#E6E6E6', r: 999 } },
  { v: 'destructive', d: { bg: '#E5484D', fg: '#FFFFFF' }, h: null, p: { bg: '#E5484D', fg: '#FFFFFF', y: 2 }, x: { bg: '#D6D6D6', fg: '#FFFFFF' } },
];

function StateBtn({ s }) {
  if (!s) return <span className="muted cap">없음</span>;
  return (
    <span className="state-btn" style={{ background: s.bg, color: s.fg, border: s.bd ? '1.5px solid ' + s.bd : '1.5px solid transparent', borderRadius: s.r || 16, transform: s.y ? 'translateY(' + s.y + 'px)' : undefined }}>버튼</span>
  );
}

TDS.register('states.jsx', 'states', {
  sections: [
    {
      id: 'kinds', title: '상태 6종',
      description: '원본 문서와 같은 상태 이름으로 정리했어요. 따닥 규칙은 아직 정하지 않았어요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>상태</th><th>언제</th><th>지금 코드</th></tr></thead>
            <tbody>
              {STATE_KINDS.map((k) => (
                <tr key={k.id}>
                  <td className="nowrap"><b>{k.name}</b> <span className="muted cap">{k.id}</span></td>
                  <td className="sub">{k.what}</td>
                  <td className="sub">{{
                    default: '컴포넌트마다 정해진 색',
                    hover: '버튼은 한 단계 진한 색, 메뉴 항목은 Background/Subtle',
                    pressed: '버튼은 색이 진해지고 2px 아래로 내려가요',
                    focus: '버튼 · 토스트는 보라 3px 고리(ring-3 ring-accent), 입력 칸은 주황 테두리(border-brand)',
                    disabled: '회색 바탕(gray-250) 또는 비활성 글자(Text/Disabled)',
                    selected: '컴포넌트마다 달라요(진행 칩은 주황 테두리 · 주황 바탕)',
                  }[k.id]}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ),
    },
    { id: 'rules', title: '규칙', body: () => <EmptyState title="상태별 색 · 움직임 규칙은 아직 없어요." /> },
    progressSection([
      ['디자인 결정', '상태 정의 — 위 6종(기본 · 마우스 올림 · 눌림 · 포커스 · 비활성 · 선택)을 따닥의 상태로 확정할지, 오류 · 불러오는 중을 더할지'],
      ['디자인 결정', '상태 색을 만드는 방식 — 지금은 버튼마다 진한 색을 따로 골라요(primary 마우스 올림 #EB7100 · 눌림 #D9680A). 단계 규칙(한 단계 진하게)으로 정할지, 덮는 색(검정 8% 등)으로 정할지'],
      ['디자인 결정', 'destructive 버튼의 마우스 올림 · 눌림 색 — 지금은 없어요'],
      ['디자인 결정', '비활성 — 바탕을 회색으로 바꾸는 방식(primary)과 글자만 흐리게 하는 방식(secondary)이 섞여요. 하나로 맞출지'],
      ['디자인 결정', '포커스 — 버튼은 보라 고리, 입력 칸은 주황 테두리로 달라요. Figma에는 Focus/Purple(보라 3px)와 Focus/Orange(주황 4px, 18%)가 있어요. 하나로 맞출지, 누르는 것 · 입력하는 것으로 나눌지'],
      ['디자인 결정', '선택 — 회차 · 자료처럼 고른 항목을 무엇으로 보여 줄지(테두리 · 바탕 · 체크)'],
      ['코드 반영', '정한 상태 색을 토큰(예: --state-*)으로 만들어 button-class.ts 에서 쓰기'],
    ]),
  ],
});

TDS.register('states.jsx', 'states-tokens', {
  sections: [
    {
      id: 'buttons', title: '버튼 상태 색',
      description: '공통 버튼(button-class.ts)의 현행 값이에요. 포커스는 모든 종류가 보라 3px 고리예요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table state-table">
            <thead><tr><th>종류</th><th>기본</th><th>마우스 올림</th><th>눌림</th><th>비활성</th></tr></thead>
            <tbody>
              {STATE_BUTTONS.map((b) => (
                <tr key={b.v}>
                  <td><b>{b.v}</b></td>
                  {[b.d, b.h, b.p, b.x].map((s, i) => <td key={i}><StateBtn s={s} />{s && <span className="state-hex">{s.bg}{s.bd ? ' · 선 ' + s.bd : ''}</span>}</td>)}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'tokens', title: '빌려 쓰는 토큰',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>상태</th><th>토큰</th><th>값</th></tr></thead>
            <tbody>
              <tr><td>마우스 올림</td><td><Tok>bg-orange-700</Tok> <Tok>bg-subtle</Tok> <Tok>bg-brand-outline-light</Tok></td><td className="sub">#EB7100 · #F6F6F6 · #FFF2E3</td></tr>
              <tr><td>눌림</td><td><Tok>bg-brand-dark</Tok> <Tok>--border-color-default</Tok></td><td className="sub">#D9680A · #E6E6E6</td></tr>
              <tr><td>포커스</td><td><Tok>ring-3 ring-accent</Tok> <Tok>border-brand</Tok></td><td className="sub">보라 #9361E5 3px(버튼) · 주황 #FF8D23 테두리(입력 칸)</td></tr>
              <tr><td>비활성</td><td><Tok>bg-gray-250</Tok> <Tok>text-disabled</Tok> <Tok>border-default</Tok></td><td className="sub">#D6D6D6 · #C8C8C8 · #E6E6E6</td></tr>
              <tr><td>오류</td><td><Tok>border-error</Tok> <Tok>bg-error-light</Tok></td><td className="sub">#E5484D · #FFEBEB (입력 칸)</td></tr>
            </tbody>
          </table>
        </div>
      ),
    },
    progressSection([
      ['디자인 결정', '상태 전용 토큰을 만들지 — 지금은 원색(orange-700) · 역할 색(bg-subtle)을 섞어 빌려 써요'],
      ['디자인 결정', '12/19 초안 Background/Disabled(#D6D6D6)를 비활성 바탕 토큰으로 쓸지'],
      ['디자인 결정', 'Figma 버튼 컴포넌트의 상태 색과 코드 값이 같은지 대조(outline 눌림 테두리는 Figma #D9690A, 코드 #D9680A로 한 단계 달라요)'],
    ]),
  ],
});

TDS.register('states.jsx', 'states-usage', {
  sections: [
    {
      id: 'components', title: '컴포넌트별 상태',
      description: '지금 코드에 있는 상태예요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>컴포넌트</th><th>있는 상태</th><th>없는 상태</th></tr></thead>
            <tbody>
              <tr><td><a className="link" href="#button">Button</a></td><td className="sub">기본 · 마우스 올림 · 눌림 · 포커스 · 비활성 · 불러오는 중</td><td className="sub">destructive의 마우스 올림 · 눌림</td></tr>
              <tr><td><a className="link" href="#input">Input</a></td><td className="sub">기본 · 포커스 · 오류 · 비활성</td><td className="sub">마우스 올림</td></tr>
              <tr><td><a className="link" href="#chip">Chip</a></td><td className="sub">시작 전(회색) · 진행 중(주황 테두리) · 완료(주황 바탕 · 체크)</td><td className="sub">누를 수 없어 마우스 올림 · 눌림 없음</td></tr>
              <tr><td>DropdownMenu</td><td className="sub">항목 마우스 올림 · 포커스(바탕 Subtle), 선택(고르는 메뉴일 때 주황 글자 · Subtle 바탕 · 체크)</td><td className="sub">—</td></tr>
              <tr><td>Toast</td><td className="sub">기본(주황) · 경고(빨강)</td><td className="sub">—</td></tr>
            </tbody>
          </table>
        </div>
      ),
    },
    progressSection([
      ['디자인 결정', 'Foundation에서 정할 상태와 컴포넌트에서 정할 상태 나누기 — 예: 오류 · 불러오는 중은 컴포넌트에서'],
      ['디자인 결정', '필사 카드의 상태(입력 중 · 틀림 · 100% 완료)를 State로 볼지, 필사 카드만의 표현으로 둘지'],
      ['화면에서 확인', '2사이클 화면에서 새로 필요한 상태(예: 선택한 회차) 찾기'],
    ]),
  ],
});
