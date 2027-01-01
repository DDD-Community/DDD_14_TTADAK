/* Foundations · State · Overview / Tokens / Usage
 * 값은 Figma 컴포넌트(버튼 · 버튼 · 위험 · 빈칸 등)에서 왔어요. data/components.js 의 TDS.buttonStates 를 그려요. */
const STATE_KINDS = [
  { id: 'default', name: '기본', what: '아무것도 하지 않은 때', now: '컴포넌트마다 정해진 색' },
  { id: 'hover', name: '마우스 올림', what: '마우스를 올린 때(데스크톱 웹)', now: '채운 버튼은 한 단계 진하게(500 → 600), 흰 버튼 · 글자 버튼은 Gray/50 바탕. danger-outline은 Red/50, tertiary는 Primary/100' },
  { id: 'pressed', name: '눌림', what: '누르고 있는 때', now: '채운 버튼은 두 단계 진하게(500 → 700), 흰 버튼 · 글자 버튼은 Gray/100 바탕. danger-outline은 Red/100, tertiary는 Primary/200' },
  { id: 'focus', name: '포커스', what: '키보드로 옮겨 온 때', now: '포커스 상태가 있는 버튼은 모두 기본 색 + Primary/300 3px 테두리' },
  { id: 'disabled', name: '비활성', what: '누를 수 없는 때', now: '채운 버튼은 Gray/200 바탕 · Gray/500 글자, 나머지는 Gray/300 글자' },
  { id: 'selected', name: '선택', what: '고른 것 · 지금 보고 있는 것', now: '메뉴 항목은 바탕과 굵은 글자, 넣는 방법 토글은 흰 탭과 글자색, 라디오 · 단계 칩은 Brand/Secondary, 체크박스는 Brand/Primary' },
];

function StateBtn({ s, focus }) {
  const [bg, fg, bd] = s.map((n) => (n ? TDS.hexOf(n) : null));
  return (
    <span className="state-btn" style={{ background: bg || 'transparent', color: fg, border: '1px solid ' + (bd || 'transparent'), boxShadow: focus ? '0 0 0 3px ' + TDS.hexOf('Palette/Primary/300') : undefined }}>버튼</span>
  );
}
const shortTok = (n) => (n ? n.replace('Palette/', '') : '없음');

/* 버튼 상태 표. sets 를 주면 그 컴포넌트의 종류만 */
function ButtonStateTable({ sets }) {
  const rows = TDS.buttonStates.filter((b) => !sets || sets.includes(b.set));
  return (
    <div className="table-wrap">
      <table className="data-table state-table">
        <thead><tr><th>종류</th><th>기본</th><th>마우스 올림</th><th>눌림</th><th>포커스</th><th>비활성</th></tr></thead>
        <tbody>
          {rows.map((b) => (
            <tr key={b.v}>
              <td className="nowrap"><b>{b.v}</b></td>
              {[['default'], ['hover'], ['pressed'], ['default', true], ['disabled']].map(([k, f], i) => (
                <td key={i}>
                  <StateBtn s={b[k]} focus={f} />
                  <span className="state-hex">{f ? '선 Primary/300 3px' : <>바탕 {shortTok(b[k][0])}<br />글자 {shortTok(b[k][1])}{b[k][2] && <><br />선 {shortTok(b[k][2])}</>}</>}</span>
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

/* 빈칸 상태 견본 */
const BLANK_STATES = [
  ['비어 있음', '바탕 Background/Subtle', { background: '#F7F7F7' }, ''],
  ['입력 중', '선 Brand/Primary 1.5', { background: '#F7F7F7', border: '1.5px solid #1395FF' }, ''],
  ['힌트 봄', '글자 Text/Tertiary', { background: '#F7F7F7', border: '1.5px solid #1395FF', color: '#767676' }, 'ㄱ _'],
  ['틀림', '선 2px · 글자 Status/Error, 바탕 없음', { border: '2px solid #E5484D', color: '#E5484D' }, '간석'],
  ['채움', '글자 Text/Primary, 바탕 없음', { color: '#1A1A1A' }, '뗀석기'],
];

TDS.register('states.jsx', 'states', {
  sections: [
    {
      id: 'kinds', title: '상태 6종',
      description: 'Figma 컴포넌트에서 보이는 방식이에요. 기본 ~ 비활성 5개는 버튼 컴포넌트의 상태와 같아요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>상태</th><th>언제</th><th>Figma에서</th></tr></thead>
            <tbody>{STATE_KINDS.map((k) => <tr key={k.id}><td className="nowrap"><b>{k.name}</b> <span className="muted cap">{k.id}</span></td><td className="sub">{k.what}</td><td className="sub">{k.now}</td></tr>)}</tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'rules', title: '규칙',
      body: () => (
        <RuleCards rules={[
          {
            visual: <div style={{ display: 'flex', gap: 10 }}>{['default', 'hover', 'pressed'].map((k) => <StateBtn key={k} s={TDS.buttonStates[0][k]} />)}</div>,
            label: '확정 · 채운 버튼', title: '올리면 600, 누르면 700',
            items: ['primary는 Primary, brand는 Sub, danger는 Red 단계를 같은 방식으로 써요'],
          },
          {
            visual: <div style={{ display: 'flex', gap: 14 }}><StateBtn s={TDS.buttonStates[0].default} focus /><StateBtn s={TDS.buttonStates[1].default} focus /></div>,
            label: '확정 · 포커스', title: 'Primary/300 3px 하나',
            items: ['포커스 상태가 있는 버튼은 종류와 상관없이 같은 모습이에요', '지금 코드의 포커스는 1사이클 보라 고리예요'],
          },
          {
            visual: <div style={{ display: 'flex', gap: 10 }}><StateBtn s={TDS.buttonStates[0].disabled} /><StateBtn s={TDS.buttonStates[1].disabled} /></div>,
            label: '확정 · 비활성', title: '채운 것은 회색 면, 선 버튼은 흐린 글자',
            items: ['채운 버튼은 Gray/200 바탕에 Gray/500 글자', '선 · 글자 버튼은 Gray/300 글자'],
          },
        ]} />
      ),
    },
    progressSection([
      ['디자인 결정', '입력 칸의 포커스 · 오류 상태 — Figma 입력 칸은 변형이 하나예요'],
      ['디자인 결정', '선택 표시 — 메뉴는 Background/Subtle과 Sub/100, 라디오는 슬레이트, 체크박스는 파랑으로 달라요. 규칙으로 적을지'],
      ['디자인 결정', '상태 색(올림 · 눌림)이 팔레트에 바로 이어져 있어요. 역할 변수를 더할지(DS-23)'],
      ['코드 반영', 'button-class.ts의 상태 색과 포커스를 바꾸기'],
    ], ['버튼 7종 × 상태 5개', '포커스 하나로 통일(DS-09)', 'danger의 올림 · 눌림 색']),
  ],
});

TDS.register('states.jsx', 'states-tokens', {
  sections: [
    {
      id: 'buttons', title: '버튼 상태 색',
      description: 'Figma "버튼" · "버튼 · 위험" 컴포넌트에 이어진 변수예요. Palette/ 는 줄여 적었어요',
      body: () => <ButtonStateTable />,
    },
    {
      id: 'blank', title: '빈칸 상태',
      description: 'Figma "빈칸" 컴포넌트예요. 높이 40, Radius/6, 24 Medium',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>상태</th><th>견본</th><th>변수</th></tr></thead>
            <tbody>{BLANK_STATES.map(([n, d, st, t]) => <tr key={n}><td className="nowrap"><b>{n}</b></td><td><span style={{ display: 'inline-grid', placeItems: 'center', minWidth: 68, height: 40, padding: '0 8px', boxSizing: 'border-box', borderRadius: 6, fontSize: 24, fontWeight: 500, ...st }}>{t}</span></td><td className="sub">{d}</td></tr>)}</tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'code', title: '지금 코드의 상태 색',
      description: 'client/src/shared/ui/button-class.ts 의 1사이클 값이에요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>상태</th><th>코드</th><th>값</th></tr></thead>
            <tbody>
              <tr><td>마우스 올림</td><td><Tok>bg-orange-700</Tok> <Tok>bg-subtle</Tok> <Tok>bg-brand-outline-light</Tok></td><td className="sub">#EB7100 · #F6F6F6 · #FFF2E3</td></tr>
              <tr><td>눌림</td><td><Tok>bg-brand-dark</Tok> <Tok>--border-color-default</Tok></td><td className="sub">#D9680A · #E6E6E6, 2px 아래로 내려가요</td></tr>
              <tr><td>포커스</td><td><Tok>ring-3 ring-accent</Tok> <Tok>border-brand</Tok></td><td className="sub">#9361E5 3px(버튼) · #FF8D23 테두리(입력 칸)</td></tr>
              <tr><td>비활성</td><td><Tok>bg-gray-250</Tok> <Tok>text-disabled</Tok> <Tok>border-default</Tok></td><td className="sub">#D6D6D6 · #C8C8C8 · #E6E6E6</td></tr>
              <tr><td>오류</td><td><Tok>border-error</Tok> <Tok>bg-error-light</Tok></td><td className="sub">#E5484D · #FFEBEB (입력 칸)</td></tr>
            </tbody>
          </table>
        </div>
      ),
    },
    progressSection([
      ['디자인 결정', '상태 전용 역할 변수를 만들지 — 지금은 팔레트(Primary/600 등)를 바로 써요(DS-23)'],
      ['코드 반영', '위 표의 코드 값을 버튼 상태 색으로 바꾸기'],
    ], ['버튼 · 빈칸 상태 색']),
  ],
});

TDS.register('states.jsx', 'states-usage', {
  sections: [
    {
      id: 'components', title: '컴포넌트별 상태',
      description: 'Figma 컴포넌트에 변형으로 있는 상태예요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>컴포넌트</th><th>있는 상태</th><th>없는 상태</th></tr></thead>
            <tbody>
              {[
                ['버튼 · 버튼 · 위험', '기본 · 올림 · 눌림 · 포커스 · 비활성', '불러오는 중'],
                ['이동 버튼', '기본 · 올림 · 눌림 · 포커스 · 비활성', '—'],
                ['힌트 버튼 · 구글 로그인 버튼 · 랜딩 버튼', '기본 · 올림 · 눌림 · 포커스', '비활성'],
                ['정렬 버튼 · 닫기 버튼 · 계정 탈퇴 링크', '기본 · 올림 · 눌림', '포커스'],
                ['아이콘 버튼', '기본 · 올림', '눌림 · 포커스'],
                ['메뉴 항목', '기본 · 올림 · 선택', '포커스'],
                ['입력 칸', '기본', '포커스 · 오류'],
                ['빈칸', '비어 있음 · 입력 중 · 힌트 봄 · 틀림 · 채움', '—'],
                ['회차 카드', '기본 · 현재 · 완료', '올림'],
                ['체크박스 · 라디오 · 토글', '끔 · 켬', '포커스 · 비활성'],
              ].map(([n, a, b]) => <tr key={n}><td><b>{n}</b></td><td className="sub">{a}</td><td className="sub">{b}</td></tr>)}
            </tbody>
          </table>
        </div>
      ),
    },
    progressSection([
      ['디자인 결정', '없는 상태 가운데 필요한 것 고르기 — 포커스는 키보드로 쓰는 데 필요해요'],
      ['디자인 결정', '상태 이름을 한글 · 영어 가운데 하나로 맞추기(DS-25)'],
    ]),
  ],
});
