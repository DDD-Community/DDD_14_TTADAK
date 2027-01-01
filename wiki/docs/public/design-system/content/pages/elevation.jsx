/* Foundations · Elevation · Overview / Tokens / Usage — 그림자 · 빛 · 흐림 · 그라데이션
 * 화면 그림은 components/Scenes.jsx (Figma 최종본을 CSS로 줄여 그림) */
const EFFECT_TOTAL = TDS.effectStyles.length + TDS.blurs.length;

TDS.register('elevation.jsx', 'elevation', {
  sections: [
    {
      id: 'rules', title: '규칙',
      body: () => (
        <RuleCards rules={[
          {
            visual: <div style={{ display: 'flex', gap: 24 }}>{['사용자 메뉴', '설정 창', '로그인 상자'].map((n) => <span key={n} className="fx" style={{ boxShadow: sceneShadow(n) }} />)}</div>,
            label: '검토 필요 · 그림자', title: '떠 있는 것에만 그림자',
            items: ['사용자 메뉴 · 설정 창 · 로그인 상자 · 떠 있는 사이드바에 써요', '색은 Shadow Color/* 변수에, 크기 · 위치는 값으로 들어 있어요(효과 스타일 없음)'],
          },
          {
            visual: <span className="scene-snack scene-snack--inline">경고 스낵바</span>,
            label: '검토 필요 · 그림자 없음', title: '모달 · 스낵바는 그림자 없이',
            items: ['모달은 뒤 막(Overlay/Backdrop)으로, 스낵바는 색 있는 면으로 구분돼요', '설정 창만 막과 그림자를 같이 써요. 기준은 정하기 전이에요'],
          },
          {
            visual: <div style={{ display: 'flex', gap: 32 }}><span className="fx" style={{ boxShadow: sceneShadow('빈칸 카드 · 정답') }} /><span className="fx" style={{ boxShadow: sceneShadow('빈칸 카드 · 오답') }} /></div>,
            label: '검토 필요 · 빛', title: '빈칸 정답은 파란 빛, 오답은 빨간 빛',
            items: ['0 0 15 7로 카드 둘레에 번져요', '색은 Shadow Color/Correct · Wrong이에요'],
          },
          {
            visual: <span style={{ display: 'inline-block', padding: '9px 16px', borderRadius: 8, background: '#1395FF', color: '#fff', fontSize: 14, fontWeight: 500, boxShadow: '0 0 0 3px #71BFFF' }}>버튼</span>,
            label: '확정 · 포커스', title: '파란 3px 테두리 하나',
            items: ['포커스 상태가 있는 버튼은 모두 Palette/Primary/300, Stroke/Focus(3px)를 써요', '효과 스타일이 아니라 테두리로 그려요. 자세한 것은 State에 있어요'],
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
              <tr><td className="nowrap">2027-01-02</td><td>2사이클에서 실제로 쓰는 그림자 6가지와 그림자 색 9개를 옮김. 효과 스타일은 {EFFECT_TOTAL}개, 칠 스타일은 {TDS.gradients.length}개로 바뀜</td><td className="sub">이 사이트 (Figma 기준)</td></tr>
            </tbody>
          </table>
        </div>
      ),
    },
    progressSection([
      ['디자인 결정', '그림자를 효과 스타일로 등록할지 — 설정 창 · 사용자 메뉴 · 로그인 상자 · 사이드바(DS-22)'],
      ['디자인 결정', '같은 값의 오답 빛 2개를 합치고 정답에도 스타일을 걸지(DS-16)'],
      ['디자인 결정', '안 쓰는 옛 효과 5개를 지울지(DS-15), 같은 값 흐림 2개를 합칠지(DS-08)'],
      ['디자인 결정', '층 순서 — 메뉴 · 창 · 스낵바가 겹칠 때 무엇이 위인지 Figma에 적혀 있지 않아요'],
      ['코드 반영', 'index.css --shadow-* 6개를 2사이클 값으로 바꾸기'],
    ], ['그림자 색 9개 변수', '뒤 막 Overlay/Backdrop #1A1A1A 40%', '포커스 파란 3px']),
  ],
});

TDS.register('elevation.jsx', 'elevation-tokens', {
  sections: [
    {
      id: 'layers', title: '겹침',
      description: '최종본 화면에서 겹쳐 보이는 것이에요. 층 순서는 Figma에 적혀 있지 않아, 아래 순서는 이 사이트가 보기 쉽게 놓은 것이에요',
      body: () => (
        <>
          <p>왼쪽 항목을 가리키거나 누르면 "내 자료" 화면에 그 겹침까지 쌓아 그려요.</p>
          <ElevLayerExplorer />
          <div className="table-wrap" style={{ marginTop: 'var(--s5)' }}>
            <table className="data-table" style={{ minWidth: 640 }}>
              <thead><tr><th>무엇</th><th>표현</th><th>변수</th><th>화면</th></tr></thead>
              <tbody>{ELEV_LAYERS.map((l) => <tr key={l.id}><td className="nowrap"><b>{l.name}</b></td><td className="sub">{l.how}</td><td className="sub"><TokenChip name={l.color} /></td><td className="sub nowrap">{l.screen}</td></tr>)}</tbody>
            </table>
          </div>
        </>
      ),
    },
    {
      id: 'in-use', title: '쓰는 그림자 · ' + TDS.shadowsInUse.length,
      description: '화면과 컴포넌트에 걸린 값이에요',
      body: () => (
        <>
          <div className="table-wrap">
            <table className="data-table">
              <thead><tr><th>쓰는 곳</th><th>견본</th><th>색 변수</th><th>x y 흐림 퍼짐</th><th>효과 스타일</th></tr></thead>
              <tbody>
                {TDS.shadowsInUse.map((s) => {
                  const c = TDS.shadowColors.find((x) => x.name === s.color);
                  return (
                    <tr key={s.name}>
                      <td><b>{s.name}</b>{s.note && <><br /><span className="muted cap">{s.note}</span></>}</td>
                      <td><span className="fx-stage"><span className="fx" style={{ boxShadow: s.css }} /></span></td>
                      <td className="sub"><TokenChip name={s.color} /> {c.alpha}%</td>
                      <td className="nowrap">{s.value}</td>
                      <td className="sub">{s.style || <span className="muted">없음</span>}</td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
          <p className="small">랜딩(기능 소개 카드 · 미리보기 노트)의 그림자는 화면 크기에 맞춰 줄어들어 값이 여러 가지예요. 색은 Shadow Color/Feature Card · Landing Note · Landing Blank예요. 모달과 스낵바에는 그림자가 없어요.</p>
        </>
      ),
    },
    {
      id: 'shadow', title: '효과 스타일 · ' + TDS.effectStyles.length,
      description: 'Figma에 등록된 스타일이에요. 오른쪽 숫자는 최종본 화면에서 쓴 곳 수예요',
      body: () => (
        <>
          <div className="table-wrap">
            <table className="data-table">
              <thead><tr><th>스타일</th><th>견본</th><th>종류</th><th>색</th><th className="num">투명도</th><th>x, y</th><th className="num">흐림</th><th className="num">퍼짐</th><th className="num">최종본</th></tr></thead>
              <tbody>
                {TDS.effectStyles.map((s) => (
                  <tr key={s.name}>
                    <td><b>{s.name}</b>{(s.old || s.memo) && <><br /><span className="muted cap">{s.old ? '옛 1사이클 스타일' : s.memo}</span></>}</td>
                    <td><span className="fx-stage"><span className="fx" style={{ boxShadow: s.css }} /></span></td>
                    <td className="sub nowrap">{s.kind}</td>
                    <td className="nowrap"><Swatch hex={s.color} size="sm" /> <span className="alias__hex" style={{ display: 'inline' }}>{s.color}</span></td>
                    <td className="num">{s.alpha}%</td>
                    <td className="nowrap">{s.xy}</td>
                    <td className="num">{s.blur}</td>
                    <td className="num">{s.spread}</td>
                    <td className="num">{s.screens || <span className="muted">0</span>}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <OpenItemsTable ids={['DS-15', 'DS-16']} />
        </>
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
          <p className="small">최종본 화면에서는 이 스타일을 쓰지 않아요. 로그인 상자의 배경 흐림 16과 랜딩의 흐림은 값으로 들어 있어요.</p>
        </>
      ),
    },
    {
      id: 'gradient', title: '그라데이션 · ' + TDS.gradients.length,
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>스타일</th><th>견본</th><th>종류</th><th>값</th></tr></thead>
            <tbody>{TDS.gradients.map((g) => <tr key={g.name}><td className="nowrap"><b>{g.name}</b></td><td>{g.css ? <span style={{ display: 'inline-block', width: 72, height: 36, borderRadius: 8, background: g.css, boxShadow: 'inset 0 0 0 1px rgba(26,28,32,.08)' }} /> : <span className="muted cap">Figma에서 봐요</span>}</td><td className="sub">{g.kind}</td><td className="sub">{g.value}</td></tr>)}</tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'code', title: '지금 코드의 그림자',
      description: 'client/src/index.css 에 있는 1사이클 값이에요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>코드</th><th>값</th><th>2사이클 Figma</th></tr></thead>
            <tbody>
              <tr><td><Tok>shadow-dialog</Tok></td><td className="sub">0 12 40 · 검정 12%</td><td className="sub">모달에는 그림자 없음, 설정 창은 0 16 48 · 16%</td></tr>
              <tr><td><Tok>shadow-menu</Tok></td><td className="sub">0 8 24 · 검정 8%</td><td className="sub">사용자 메뉴 0 5 20 · 10%</td></tr>
              <tr><td><Tok>shadow-toast</Tok></td><td className="sub">0 8 24 · 검정 18%</td><td className="sub">스낵바에는 그림자 없음</td></tr>
              <tr><td><Tok>shadow-drag</Tok></td><td className="sub">0 16 40 · 검정 14%</td><td className="sub">끄는 카드가 최종본에 없음</td></tr>
              <tr><td><Tok>shadow-glow-error</Tok></td><td className="sub">0 0 48 12 · #E5484D 22%</td><td className="sub">오답 0 0 15 7 · #E5484D 25%</td></tr>
              <tr><td><Tok>shadow-glow-brand</Tok></td><td className="sub">0 0 48 12 · #FF8D23 22%</td><td className="sub">정답 0 0 15 7 · #A1D5FF 50%</td></tr>
            </tbody>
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
      description: '최종본과 컴포넌트에서 보이는 쓰임이에요. 기준은 정하기 전이에요',
      body: () => (
        <div className="scene-samples">
          {[
            ['base', '자료 카드 — 그림자 없음', '1px 테두리로 구분해요. 이어서 할 자료는 파란 테두리와 Primary/25 바탕이에요'],
            ['modal', '모달 — 그림자 없음', '뒤 막으로 구분해요'],
            ['toast', '스낵바 — 그림자 없음', '색 있는 면으로 구분해요'],
            ['menu', '사용자 메뉴', '0 5 20 · 검정 10%'],
            ['setting', '설정 창', '0 16 48 · 검정 16%'],
            ['side', '떠 있는 사이드바', '0 8 24 · 검정 12%'],
            ['login', '로그인 상자', '0 20 48 -12 · #124D99 10%'],
            ['correct', '빈칸 정답 빛', '0 0 15 7 · #A1D5FF 50%'],
            ['wrong', '빈칸 오답 빛', '0 0 15 7 · #E5484D 25%'],
          ].map(([k, t, d]) => (
            <figure key={k} className="scene-sample">
              <span className="scene-sample__stage scene"><SceneShadowSample kind={k} /></span>
              <figcaption className="scene-sample__cap"><b>{t}</b>{d}</figcaption>
            </figure>
          ))}
        </div>
      ),
    },
    progressSection([
      ['디자인 결정', '그림자를 쓰는 기준 한 줄 — 모달은 없고 설정 창은 있는 차이를 규칙으로 적을지'],
      ['디자인 결정', '정답 · 오답 빛을 Elevation에 둘지, 필사 카드의 상태(State)로 옮길지'],
    ], ['쓰는 곳별 그림자 값']),
  ],
});
