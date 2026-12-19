/* Foundations · Elevation · Overview / Tokens / Usage — 효과 스타일 14개 + 그라데이션 5개
 * 화면 그림은 components/Scenes.jsx (따닥 웹 화면을 CSS로 그림. 원본의 앱 화면 그림은 쓰지 않아요) */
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
            items: ['두 가지를 각각 어디에 쓰는지는 정하기 전이에요', '코드의 공용 컴포넌트는 Focus/Purple(ring-3 ring-accent)을 써요'],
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
      id: 'history', title: '변경 기록',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>날짜</th><th>변경</th><th>어디에</th></tr></thead>
            <tbody>
              <tr><td className="nowrap">2026-12-08</td><td>그림자 · 빛 · 포커스를 코드 토큰으로 옮기고, 버튼 안쪽 그림자를 모든 컴포넌트에서 뺌</td><td className="sub">코드</td></tr>
              <tr><td className="nowrap">2026-12-19</td><td>효과 스타일 14개 · 그라데이션 5개를 옮겨 적음</td><td className="sub">위키 · 이 사이트</td></tr>
              <tr><td className="nowrap">2026-12-20</td><td>코드에서 보이는 겹침 순서를 따닥 화면 그림으로 정리(Tokens · Usage 탭)</td><td className="sub">이 사이트</td></tr>
            </tbody>
          </table>
        </div>
      ),
    },
    progressSection([
      ['디자인 결정', '층 구조 — 바탕 · 떠 있는 메뉴 · 끄는 중 · 모달 · 토스트, 지금 코드에서 보이는 5겹을 층으로 둘지, 메뉴와 끄는 중을 한 층으로 합칠지'],
      ['디자인 결정', '그림자 단계 이름 — Figma 스타일(Default · Small · Medium · Large)과 코드 이름(menu · drag · dialog · toast)이 달라요. 어느 쪽 이름으로 맞출지'],
      ['디자인 결정', '코드 그림자 4개 중 toast는 Shadow/Default, drag는 Shadow/Medium과 값이 같고, menu · dialog는 Figma 스타일에 없는 값이에요. 두 값을 스타일로 더할지, 가까운 단계로 바꿀지'],
      ['디자인 결정', '포커스 두 가지 — Focus/Orange(4px, 18%)와 Focus/Purple(3px, 100%)를 각각 어디에 쓸지, 하나로 합칠지'],
      ['디자인 결정', '같은 값 흐림 2개 — Blur/15와 background blur 15를 하나로 합칠지'],
      ['디자인 결정', '빛(Glow) 색을 Color 변수(Brand/Primary · Status/Error)에 묶을지, 지금처럼 값으로 둘지'],
      ['화면에서 확인', '그림자를 더하지 않아도 되는 면 — 테두리나 바탕색으로 이미 구분되는 면을 화면마다 확인'],
      ['코드 반영', '정한 이름으로 index.css --shadow-* 를 바꾸기'],
    ]),
  ],
});

TDS.register('elevation.jsx', 'elevation-tokens', {
  sections: [
    {
      id: 'layers', title: '겹침 순서',
      description: '지금 코드에서 보이는 순서예요. 층 이름과 개수는 아직 정하지 않았어요',
      body: () => (
        <>
          <p>왼쪽 항목을 가리키거나 누르면 따닥 "내 자료" 화면에 그 겹침까지 쌓아 그려요. 그림의 문구와 그림자는 코드에 있는 그대로예요.</p>
          <ElevLayerExplorer />
          <div className="table-wrap" style={{ marginTop: 'var(--s5)' }}>
            <table className="data-table" style={{ minWidth: 640 }}>
              <thead><tr><th>순서</th><th>겹침</th><th>무엇</th><th>표현</th><th>코드</th></tr></thead>
              <tbody>{ELEV_LAYERS.map((l, i) => <tr key={l.id}><td className="num">{i + 1}</td><td className="nowrap"><b>{l.name}</b></td><td className="sub">{l.what}</td><td className="sub">{l.how}</td><td><Tok>{l.code}</Tok></td></tr>)}</tbody>
            </table>
          </div>
        </>
      ),
    },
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
              <tbody>{TDS.blurs.map((b) => <tr key={b.name}><td><b>{b.name}</b>{b.issue && <span className="muted cap"> · 같은 값이 하나 더 있어요</span>}</td><td className="sub">{b.kind}</td><td className="num">{b.value}</td></tr>)}</tbody>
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

TDS.register('elevation.jsx', 'elevation-usage', {
  sections: [
    {
      id: 'when', title: '그림자는 언제 쓰나',
      description: '지금 코드에서 보이는 쓰임이에요. 규칙으로 정하기 전이에요',
      body: () => (
        <>
          <p>지금 코드는 화면 위로 떠서 아래 내용을 가리는 면에만 그림자를 써요. 바탕에 놓인 카드는 테두리로만 구분해요.</p>
          <div className="scene-samples">
            {[
              ['base', '바탕 카드 — 그림자 없음', '자료 카드 · 회차 카드. 1px 테두리(border-default)로 구분'],
              ['menu', '떠 있는 메뉴 — shadow-menu', '더보기 메뉴. 흰 면 + 테두리 + 그림자'],
              ['toast', '토스트 — shadow-toast', '결과 알림. 주황 면이라 그림자 없이도 구분되지만 지금은 그림자를 씀'],
              ['glow', '빛 — glow-brand', '따라 쓰기 카드를 100% 마쳤을 때'],
              ['glowError', '빛 — glow-error', '필사 카드에서 틀렸을 때'],
            ].map(([k, t, d]) => (
              <figure key={k} className="scene-sample">
                <span className="scene-sample__stage scene"><SceneShadowSample kind={k} /></span>
                <figcaption className="scene-sample__cap"><b>{t}</b>{d}</figcaption>
              </figure>
            ))}
          </div>
        </>
      ),
    },
    progressSection([
      ['디자인 결정', '그림자를 쓰는 기준 한 줄 — 예: "배경색이나 테두리로 이미 구분되면 그림자를 더하지 않는다"를 따닥 규칙으로 둘지'],
      ['디자인 결정', '토스트처럼 색 있는 면에도 그림자를 둘지'],
      ['디자인 결정', '빛(Glow)을 그림자와 같은 Elevation에 둘지, 필사 카드의 상태 표현(State)으로 옮길지'],
      ['화면에서 확인', '1사이클 화면 25개에서 그림자 · 빛을 쓴 곳 세기'],
    ]),
  ],
});
