/* Foundations · Layout / Motion (Icon은 icon.jsx) */
TDS.register('foundation-etc.jsx', 'layout', {
  sections: [
    {
      id: 'frame', title: '화면 틀',
      description: '화면마다 1920 × 1080과 1470 × 760 두 크기를 그려요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>항목</th><th>1920</th><th>1470</th><th>메모</th></tr></thead>
            <tbody>{TDS.layout.frame.map(([n, a, b, memo]) => <tr key={n}><td><b>{n}</b></td><td>{a}</td><td>{b}</td><td className="sub">{memo}</td></tr>)}</tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'buttons', title: '버튼 크기',
      description: '너비는 글자 길이에 맞춰요. 견본은 크기만 보여요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>크기</th><th>견본</th><th className="num">높이</th><th className="num">라운드</th><th>좌우 여백</th><th className="num">사이</th><th>쓰는 곳</th></tr></thead>
            <tbody>
              {TDS.layout.buttons.map((b) => (
                <tr key={b.size}>
                  <td className="nowrap"><b>{b.size}</b></td>
                  <td><span style={{ display: 'inline-flex', alignItems: 'center', height: b.h, padding: '0 ' + (parseInt(b.px.split(' · ').pop(), 10) || 16) + 'px', borderRadius: b.r === 'Full' ? 999 : b.r, border: '1px solid #C8C8C8', fontWeight: 500, fontSize: 14, boxSizing: 'border-box' }}>버튼</span></td>
                  <td className="num">{b.h}</td>
                  <td className="num">{b.r}</td>
                  <td>{b.px}</td>
                  <td className="num">{b.gap || '–'}</td>
                  <td className="sub">{b.where}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'others', title: '그 밖의 크기',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>컴포넌트</th><th>크기</th></tr></thead>
            <tbody>{TDS.layout.others.map(([n, v]) => <tr key={n}><td className="nowrap"><b>{n}</b></td><td className="sub">{v}</td></tr>)}</tbody>
          </table>
        </div>
      ),
    },
    progressSection([
      ['디자인 결정', '태블릿 · 모바일 화면 — 아직 없어요'],
      ['화면에서 확인', '44 · 50 버튼을 쓰는 곳 — 파운데이션에 적혀 있지 않아요'],
      ['코드 반영', '헤더 높이(80 → 56)와 좌우 여백을 2사이클 값으로 바꾸기'],
    ], ['1920 · 1470 두 크기의 여백', '버튼 · 창 크기']),
  ],
});

TDS.register('foundation-etc.jsx', 'motion', {
  sections: [
    {
      id: 'figma', title: '2사이클 모션 그림 · ' + TDS.motionFigma.length,
      description: 'Figma 아이콘/에셋 페이지에 있어요. 크기는 320 × 320이에요',
      body: () => <><ul className="dash">{TDS.motionFigma.map((m) => <li key={m}>{m}</li>)}</ul><p className="small">길이 · 곡선 값은 Figma에서 확인하지 못했어요.</p></>,
    },
    {
      id: 'tokens', title: '지금 코드의 애니메이션 · ' + TDS.motion.length,
      description: '1사이클 프로토타입을 옮긴 값이에요. Figma 칸의 번호도 1사이클 화면 번호예요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>코드</th><th>값</th><th>Figma(1사이클)</th><th>쓰는 곳</th></tr></thead>
            <tbody>{TDS.motion.map((m) => <tr key={m.code}><td className="nowrap"><Tok>{m.code}</Tok></td><td className="sub">{m.value}</td><td className="sub">{m.figma}</td><td className="sub">{m.use}</td></tr>)}</tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'reduce', title: '움직임 줄이기',
      body: () => <p>운영체제에서 움직임 줄이기를 켜면(prefers-reduced-motion) 모두 멈춰요(motion-reduce:animate-none). 한 번만 움직이는 애니메이션은 끝 모습이 원래 모습이라 멈춰도 내용이 보여요.</p>,
    },
    progressSection([
      ['디자인 결정', '길이 · 곡선 단계 — 아직 규칙이 없어요'],
      ['코드 반영', '2사이클 모션 그림 ' + TDS.motionFigma.length + '개와 안 쓰게 된 1사이클 애니메이션 정리'],
    ]),
  ],
});
