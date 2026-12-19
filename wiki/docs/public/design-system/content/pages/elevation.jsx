/* Foundations · Elevation · Overview / Tokens — 효과 스타일 14개 + 그라데이션 5개 */
TDS.register('elevation.jsx', 'elevation', {
  sections: [
    {
      id: 'rules', title: '규칙',
      body: () => (
        <RuleCards rules={[
          {
            visual: <div style={{ display: 'flex', gap: 20 }}>{['0 12px 32px rgba(0,0,0,.12)', '0 16px 40px rgba(0,0,0,.14)', '0 20px 60px rgba(0,0,0,.16)'].map((s) => <span key={s} className="fx" style={{ boxShadow: s }} />)}</div>,
            label: '현행만 · 그림자', title: 'Small → Medium → Large',
            items: ['이름 순서대로 커지고 진해져요', 'Default만 순서에서 벗어나요(가장 진하고 Small보다 작아요)', '어느 요소에 어떤 단계를 쓰는지는 규칙이 없어요'],
          },
          {
            visual: <div style={{ display: 'flex', gap: 24 }}><span className="fx" style={{ boxShadow: '0 0 0 4px rgba(255,141,35,.18)' }} /><span className="fx" style={{ boxShadow: '0 0 0 3px #9361E5' }} /></div>,
            label: '현행만 · 포커스', title: 'Focus/Orange · Focus/Purple',
            items: ['둘이 각각 어디에 쓰이는지 정할 것이에요(DS-09)', '코드의 공용 컴포넌트는 Focus/Purple(ring-3 ring-accent)을 써요'],
          },
          {
            visual: <span className="fx" style={{ boxShadow: '0 0 48px 12px rgba(255,141,35,.22)' }} />,
            label: '현행만 · 빛', title: 'Glow/Orange · Glow/Red',
            items: ['따라 쓰기 카드 100% 완료에 주황, 오류에 빨강 빛이에요(코드 문서)', '효과 색은 Color 변수에 묶이지 않고 값으로 들어가 있어요'],
          },
          {
            visual: <span style={{ display: 'inline-block', padding: '10px 20px', borderRadius: 16, background: '#F6F6F6', boxShadow: 'inset 0 -2px 1.5px #2D2D2D', fontWeight: 600 }}>버튼</span>,
            label: '현행만 · 안쪽 그림자', title: 'Button/Inner Shadow 2개',
            items: ['12/08 디자인 수정에서 모든 컴포넌트에서 빠졌어요(코드 문서)', '스타일은 Figma에 남아 있어요'],
          },
        ]} />
      ),
    },
    {
      id: 'status', title: '진행 상태 · 2026-12-20',
      body: () => (
        <div className="panel panel-grid">
          <div>
            <h3>반영 상태</h3>
            <ul className="marks">
              <li className="done">Figma: 효과 스타일 14개, 그라데이션 5개</li>
              <li className="done">코드: shadow-drag · glow-brand · glow-error, 포커스 ring-accent</li>
              <li className="done">코드의 Dialog · 메뉴 그림자는 Figma 화면 값(스타일 아님)이에요</li>
            </ul>
          </div>
          <div>
            <h3>남은 결정</h3>
            <ul className="marks">
              <li className="open">[DS-09] 포커스 두 가지를 각각 어디에 쓰는지</li>
              <li className="open">[DS-08] Blur/15와 background blur 15를 하나로 합칠지</li>
              <li className="open">그림자 단계를 쓰는 요소</li>
            </ul>
          </div>
        </div>
      ),
    },
  ],
});

TDS.register('elevation.jsx', 'elevation-tokens', {
  sections: [
    {
      id: 'shadow', title: '그림자 · 빛 · 포커스 · ' + TDS.shadows.length,
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>스타일</th><th>견본</th><th>종류</th><th>색</th><th className="num">투명도</th><th>x, y</th><th className="num">흐림</th><th className="num">퍼짐</th><th>코드</th></tr></thead>
            <tbody>
              {TDS.shadows.map((s) => (
                <tr key={s.name}>
                  <td className="nowrap"><b>{s.name}</b></td>
                  <td><span className="fx-stage"><span className="fx" style={{ boxShadow: s.css }} /></span></td>
                  <td className="sub nowrap">{s.kind}</td>
                  <td className="nowrap"><Swatch hex={s.color} size="sm" /> <span className="alias__hex" style={{ display: 'inline' }}>{s.color}</span></td>
                  <td className="num">{s.alpha}%</td>
                  <td className="nowrap">{s.x}, {s.y}</td>
                  <td className="num">{s.blur}</td>
                  <td className="num">{s.spread}</td>
                  <td>{s.code ? <Tok>{s.code}</Tok> : <span className="muted cap">없음</span>}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'blur', title: '흐림 · ' + TDS.blurs.length,
      body: () => (
        <>
          <div className="table-wrap">
            <table className="data-table">
              <thead><tr><th>스타일</th><th>종류</th><th className="num">흐림</th></tr></thead>
              <tbody>{TDS.blurs.map((b) => <tr key={b.name}><td><b>{b.name}</b>{b.issue && <span className="muted cap"> · DS-08</span>}</td><td className="sub">{b.kind}</td><td className="num">{b.value}</td></tr>)}</tbody>
            </table>
          </div>
          <p className="small">코드의 모달 뒤 배경은 Figma "모달 뒤 흐림"대로 검정 60%와 흐림 10px이에요.</p>
        </>
      ),
    },
    {
      id: 'gradient', title: '그라데이션 · ' + TDS.gradients.length,
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>스타일</th><th>종류</th></tr></thead>
            <tbody>{TDS.gradients.map((g) => <tr key={g.name}><td><b>{g.name}</b></td><td className="sub">{g.kind}</td></tr>)}</tbody>
          </table>
        </div>
      ),
    },
  ],
});
