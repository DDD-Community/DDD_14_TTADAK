/* Foundations · Radius · Overview / Tokens / Usage + Stroke */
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
            items: ['짝수 단계 사이의 홀수 값이에요', '쓰는 곳을 확인한 뒤 짝수 단계로 합칠지 정해요'],
          },
        ]} />
      ),
    },
    progressSection([
      ['디자인 결정', '단계 줄이기 — 지금 17단계예요. 요소 크기에 맞춘 몇 단계(예: 작은 것 · 버튼 · 카드 · 큰 박스 · Full)로 줄일지'],
      ['디자인 결정', '홀수 값 3 · 5 · 15 — 입력 칸이 15를 써요. 16으로 합칠지, 남길지'],
      ['디자인 결정', '이름 방식 — Radius/16처럼 숫자로 둘지, 역할 이름(button · card · dialog)을 붙일지'],
      ['디자인 결정', '버튼 라운드 — 공통 버튼은 16, outline만 Full이에요. 둘을 맞출지'],
      ['코드 반영', '정한 단계 밖의 rounded-* 를 lint로 막기'],
    ]),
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
                <p className="radius-card__name">Radius/{r}{[3, 5, 15].includes(r) && <span className="muted cap"> · 홀수 값</span>}</p>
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

/* Usage — 지금 코드의 라운드(현행). 그림은 따닥 컴포넌트를 CSS로 그려요 */
const RADIUS_NOW = [
  { r: 40, name: '필사 카드', file: 'TraceCard.tsx', shape: 'trace' },
  { r: 24, name: '확인 다이얼로그', file: 'Dialog.tsx', shape: 'dialog' },
  { r: 20, name: '입력 칸(큰 것)', file: 'Input.tsx', shape: 'input' },
  { r: 16, name: '공통 버튼 · 메뉴(아이콘 있음)', file: 'Button.tsx · DropdownMenu.tsx', shape: 'button' },
  { r: 15, name: '입력 칸', file: 'Input.tsx', shape: 'input' },
  { r: 14, name: '메뉴(아이콘 없음)', file: 'DropdownMenu.tsx', shape: 'menu' },
  { r: 'Full', name: '토스트 · 진행 칩 · outline 버튼', file: 'Toast.tsx · Chip.tsx', shape: 'pill' },
];

TDS.register('radius.jsx', 'radius-usage', {
  sections: [
    {
      id: 'example', title: '적용 예시',
      description: '지금 코드 값이에요. 요소별 단계는 아직 정하지 않았어요',
      body: () => (
        <div className="radius-grid">
          {RADIUS_NOW.map((x) => {
            const px = x.r === 'Full' ? 999 : x.r;
            return (
              <div key={x.name} className="radius-card">
                <div className="radius-card__stage">
                  <span className="radius-use" data-shape={x.shape} style={{ borderRadius: Math.min(px, 40) }}>{x.shape === 'pill' ? '자료를 삭제했어요' : x.shape === 'button' ? '삭제' : ''}</span>
                </div>
                <p className="radius-card__name">{x.name}</p>
                <p className="radius-card__value">Radius/{x.r} · <code className="tok">rounded-{x.r === 'Full' ? 'full' : x.r}</code></p>
                <p className="radius-card__value">{x.file}</p>
              </div>
            );
          })}
        </div>
      ),
    },
    progressSection([
      ['디자인 결정', '큰 요소일수록 라운드를 키우는 규칙(필사 카드 40 > 다이얼로그 24 > 버튼 16)을 규칙으로 둘지'],
      ['디자인 결정', '입력 칸 15 · 20, 메뉴 14 · 16처럼 같은 컴포넌트 안에서 갈리는 값을 하나로 맞출지'],
      ['화면에서 확인', '1사이클 화면에서 Radius 표에 없는 값을 쓴 곳 찾기'],
    ]),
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
