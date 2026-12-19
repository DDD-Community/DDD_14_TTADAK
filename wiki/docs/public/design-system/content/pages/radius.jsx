/* Foundations · Radius · Overview / Tokens + Stroke */
TDS.register('radius.jsx', 'radius', {
  sections: [
    {
      id: 'rules', title: '규칙',
      body: () => (
        <RuleCards rules={[
          {
            visual: <div style={{ display: 'flex', gap: 12 }}>{[16, 999].map((r) => <span key={r} className="radius-card__shape" style={{ width: 96, height: 44, borderRadius: Math.min(r, 22) }} />)}</div>,
            label: '검토 필요 · 버튼', title: '공통 버튼 16, outline만 Full',
            items: ['화면마다 Figma에 적힌 Radius 변수를 그대로 써요(Radius/16 → rounded-16)', 'Tailwind 기본 라운드(rounded-lg 등)는 꺼져 있어요'],
          },
          {
            visual: <div style={{ display: 'flex', gap: 12 }}>{[3, 5, 15].map((r) => <span key={r} className="radius-card__shape" style={{ width: 56, height: 44, borderRadius: r }} />)}</div>,
            label: '검토 필요 · 홀수', title: '3 · 5 · 15',
            items: ['짝수 단계 사이의 홀수 값이에요', '쓰는 곳을 확인한 뒤 짝수 단계로 합칠지 정해요(DS-07)'],
          },
        ]} />
      ),
    },
    { id: 'open', title: '정할 항목', body: () => <OpenItemsTable ids={['DS-07']} /> },
  ],
});

TDS.register('radius.jsx', 'radius-tokens', {
  sections: [
    {
      id: 'scale', title: 'Radius · ' + TDS.radius.length,
      body: () => (
        <div className="radius-grid">
          {TDS.radius.map((r) => {
            const px = r === 'Full' ? 999 : r;
            return (
              <div key={r} className="radius-card">
                <div className="radius-card__stage"><span className="radius-card__shape" style={{ borderRadius: Math.min(px, 24) }} /></div>
                <p className="radius-card__name">Radius/{r}{[3, 5, 15].includes(r) && <span className="muted cap"> · DS-07</span>}</p>
                <p className="radius-card__value">{px}px · <code className="tok">rounded-{r === 'Full' ? 'full' : r}</code></p>
                {TDS.radiusUse[r] && <p className="radius-card__value">{TDS.radiusUse[r]}</p>}
              </div>
            );
          })}
        </div>
      ),
    },
  ],
});

TDS.register('radius.jsx', 'stroke', {
  sections: [
    {
      id: 'tokens', title: 'Stroke · ' + TDS.stroke.length,
      body: () => (
        <>
          <div className="table-wrap">
            <table className="data-table">
              <thead><tr><th>변수</th><th className="num">값(px)</th><th>견본</th><th>쓰는 곳</th></tr></thead>
              <tbody>{TDS.stroke.map((s) => <tr key={s.name}><td><b>{s.name}</b></td><td className="num">{s.value}</td><td><span style={{ display: 'inline-block', width: 96, borderTop: s.value + 'px solid #1a1c20', verticalAlign: 'middle' }} /></td><td className="sub">{s.use || '확인 못 함'}</td></tr>)}</tbody>
            </table>
          </div>
          <p className="small">코드에는 선 굵기 토큰이 없어요. secondary · outline 버튼 테두리 1.5px는 코드 문서에 값으로 적혀 있어요.</p>
        </>
      ),
    },
  ],
});
