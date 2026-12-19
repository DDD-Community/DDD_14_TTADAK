/* Foundations · Color · Overview — 규칙 · 변경 기록 · 진행 상태 */
/* 주황(진행 막대 채움)과 보라(테두리 칩). 주황 버튼 글자색은 DS-01이라 견본에 넣지 않아요 */
function BrandSample() {
  return (
    <div style={{ display: 'flex', gap: 14, alignItems: 'center' }}>
      <span style={{ display: 'block', width: 120, height: 8, borderRadius: 999, background: '#EAEAEA', overflow: 'hidden' }}><span style={{ display: 'block', width: '64%', height: '100%', background: '#FF8D23' }} /></span>
      <span style={{ border: '1.5px solid #9361E5', color: '#6E3CC9', fontWeight: 600, padding: '4px 12px', borderRadius: 999, background: '#fff', fontSize: 14 }}>빈칸</span>
    </div>
  );
}

TDS.register('color.jsx', 'color', {
  sections: [
    {
      id: 'rules', title: '규칙',
      body: () => (
        <RuleCards rules={[
          {
            visual: <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}><span className="sw" style={{ background: '#C6C6C6', width: 36, height: 36 }} /><span className="muted">→</span><span style={{ fontWeight: 700 }}>Text/Tertiary</span></div>,
            label: '검토 필요 · 구조', title: '역할 변수 39 · 원색 29',
            items: ['무엇에 칠하는지(글자 · 아이콘 · 바탕 · 선)를 먼저 보고 그 역할 변수를 골라요', '원색(Palette)은 역할 변수가 가리키는 값이라 화면에 직접 칠하지 않아요'],
          },
          {
            visual: <BrandSample />,
            label: '현행만 · 브랜드', title: '주황은 누르는 것, 보라는 부가 상태',
            items: ['주황(Brand/Primary)은 중요한 누르는 것에 써요', '보라(Brand/Secondary)는 상태 같은 부가 요소의 테두리에 써요'],
            why: 'Figma 파운데이션 페이지의 Color 메모: "중요한 누르는 것 - 주황 / 상태 같은 부가적인 요소에 보라색 (테두리)". 주황 버튼의 글자색은 아직 정하지 않아 견본에 넣지 않았어요(DS-01).',
          },
          {
            visual: <div style={{ display: 'flex', gap: 10 }}><span style={{ background: '#FF8D23', color: '#fff', fontWeight: 600, padding: '8px 14px', borderRadius: 8 }}>2.31</span><span style={{ background: '#fff', color: '#9A9A9A', fontWeight: 600, padding: '8px 14px', borderRadius: 8, border: '1px solid #E6E6E6' }}>2.81</span></div>,
            label: '미결정 · 대비', title: '글자는 4.5:1 이상',
            items: ['흰 바탕 글자 4.5:1, 24px 이상이나 18.67px 이상 굵은 글자는 3:1', '주황 위 흰 글자(DS-01)와 Text/Tertiary(DS-02)가 못 미쳐요'],
          },
          {
            visual: <span style={{ fontWeight: 700 }}>Icon/Tertiary <DraftTag /></span>,
            label: '검토 필요 · 초안', title: '12/19 초안 26개',
            items: ['Icon · Background · Border · Status · Hint의 빈 역할을 채운 초안이에요', '초안 표시가 붙은 변수는 디자인 검토 전이에요(DS-03)'],
          },
        ]} />
      ),
    },
    {
      id: 'history', title: '변경 기록',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>날짜</th><th>변경</th><th>어디에</th></tr></thead>
            <tbody>
              <tr><td className="nowrap">2026-12-05</td><td>Figma 파운데이션의 색을 코드 토큰으로 처음 옮김</td><td className="sub">코드</td></tr>
              <tr><td className="nowrap">2026-12-06</td><td>Figma 색 변수 41개를 모두 옮기고, outline 버튼 색 2개를 값대로 더함</td><td className="sub">코드</td></tr>
              <tr><td className="nowrap">2026-12-19</td><td>빈 역할을 채우는 색 변수 26개(원색 8 · 역할 18)를 초안으로 더함</td><td className="sub">Figma</td></tr>
              <tr><td className="nowrap">2026-12-19</td><td>색마다 흰 바탕 대비를 계산해 적음</td><td className="sub">위키 · 이 사이트</td></tr>
            </tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'status', title: '진행 상태 · 2026-12-20',
      body: () => (
        <div className="panel panel-grid">
          <div>
            <h3>반영 상태</h3>
            <ul className="marks">
              <li className="done">Figma: 역할 변수 39 · 원색 29, 쓰임 범위(scope) 지정</li>
              <li className="done">코드: 12/19 전 변수는 client/src/index.css 토큰으로 반영</li>
              <li className="done">초안 26개는 Figma에만 있어요</li>
            </ul>
          </div>
          <div>
            <h3>남은 결정</h3>
            <ul className="marks">
              {TDS.openItems.filter((o) => ['DS-01', 'DS-02', 'DS-03', 'DS-04'].includes(o.id)).map((o) => <li key={o.id} className="open">[{o.id}] {o.title}: {o.decide}</li>)}
            </ul>
          </div>
        </div>
      ),
    },
  ],
});
