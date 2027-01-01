/* Foundations · Radius · Overview / Tokens / Usage + Stroke */
const radiusPx = (r) => (r === 'Full' ? 999 : r);
const radiusClass = (r) => 'rounded-' + (r === 'Full' ? 'full' : r);

TDS.register('radius.jsx', 'radius', {
  sections: [
    {
      id: 'rules', title: '규칙',
      body: () => (
        <RuleCards rules={[
          {
            visual: <div style={{ display: 'flex', gap: 12 }}>{[8, 10, 12].map((r, i) => <span key={r} className="radius-card__shape" style={{ width: 72, height: [40, 44, 50][i], borderRadius: r }} />)}</div>,
            label: '확정 · 버튼', title: '버튼 높이에 맞춰 8 · 10 · 12',
            items: ['높이 40은 8, 44는 10, 50은 12예요', '랜딩 · 구글 로그인 · 알약 버튼은 Full이에요'],
          },
          {
            visual: <span style={{ display: 'grid', placeItems: 'center', width: 120, height: 56, borderRadius: 12, background: '#EEEEEE' }}><span style={{ width: 112, height: 48, borderRadius: 8, background: '#fff' }} /></span>,
            label: '확정 · 겹친 모서리', title: '안쪽 = 바깥 − 여백',
            items: ['바깥 12에 안쪽 여백 4면 안쪽은 8이에요', '넣는 방법 토글이 이 규칙이에요'],
          },
          {
            visual: <div style={{ display: 'flex', gap: 12 }}>{[3, 5, 15].map((r) => <span key={r} className="radius-card__shape" style={{ width: 56, height: 44, borderRadius: r }} />)}</div>,
            label: '확정 · 홀수', title: '3 · 5 · 15는 그림 전용',
            items: ['그림(일러스트) 안에서만 쓰는 값이에요', 'UI에서는 쓰지 않아요'],
          },
        ]} />
      ),
    },
    progressSection([
      ['코드 반영', '공용 컴포넌트 라운드를 2사이클 값으로 바꾸기(Usage 탭의 비교 표)'],
      ['코드 반영', '2사이클에서 없어진 ' + TDS.radiusOnlyCode.map((r) => 'rounded-' + r).join(' · ') + ' 지우기'],
    ], ['단계 13개와 쓰는 곳', '버튼 높이별 라운드 8 · 10 · 12', '3 · 5 · 15는 그림 전용', '14 · 20 · 24 · 40 삭제']),
  ],
});

TDS.register('radius.jsx', 'radius-tokens', {
  sections: [
    {
      id: 'scale', title: 'Radius · ' + TDS.radius.length,
      description: '숫자는 파운데이션에 적힌 쓰인 횟수(2사이클 화면 320개)예요',
      body: () => (
        <>
          <div className="radius-grid">
            {TDS.radius.map(({ r, count, use }) => (
              <div key={r} className="radius-card">
                <div className="radius-card__stage"><span className="radius-card__shape" style={{ borderRadius: Math.min(radiusPx(r), 24) }} /></div>
                <p className="radius-card__name">Radius/{r}{count && <span className="muted cap"> · {count.toLocaleString()}번</span>}</p>
                <p className="radius-card__value">{radiusPx(r)}px · <code className="tok">{radiusClass(r)}</code></p>
                <p className="radius-card__value">{use}</p>
              </div>
            ))}
          </div>
          <p className="small">28 · 32는 견본이 작아 24까지만 둥글게 그렸어요. 코드에는 13개가 모두 있고, Figma에서 없어진 {TDS.radiusOnlyCode.join(' · ')}도 아직 남아 있어요.</p>
        </>
      ),
    },
  ],
});

/* Usage — Figma 요소별 라운드와 지금 코드(1사이클) 비교. 그림은 CSS로 그려요 */
const RADIUS_NOW = [
  { r: 16, name: '따라 쓰기 · 빈칸 카드', shape: 'trace', code: 'TraceCard.tsx 40' },
  { r: 16, name: '모달 · 설정 창', shape: 'dialog', code: 'Dialog.tsx 24' },
  { r: 28, name: '로그인 상자', shape: 'dialog', code: '상자 없이 로그인 페이지' },
  { r: 12, name: '사용자 메뉴', shape: 'menu', code: 'DropdownMenu.tsx 14 · 16' },
  { r: 12, name: '스낵바', shape: 'snack', code: 'Toast.tsx Full' },
  { r: 8, name: '기본 버튼(40) · 입력 칸', shape: 'button', code: 'Button.tsx 16 · Input.tsx 15 · 20' },
  { r: 6, name: '본문 속 빈칸', shape: 'blank', code: 'BlankText.tsx 밑줄, 라운드 없음' },
  { r: 'Full', name: '단계 칩', shape: 'pill', code: 'Chip.tsx Full' },
];
const RADIUS_TEXT = { snack: '안내 글', button: '버튼', pill: '빈칸' };

TDS.register('radius.jsx', 'radius-usage', {
  sections: [
    {
      id: 'example', title: '적용 예시',
      description: '값은 Figma 컴포넌트에서 왔어요. 아래 작은 글은 지금 코드(1사이클)의 값이에요',
      body: () => (
        <div className="radius-grid">
          {RADIUS_NOW.map((x) => (
            <div key={x.name} className="radius-card">
              <div className="radius-card__stage">
                <span className="radius-use" data-shape={x.shape} style={{ borderRadius: Math.min(radiusPx(x.r), 40) }}>{RADIUS_TEXT[x.shape] || ''}</span>
              </div>
              <p className="radius-card__name">{x.name}</p>
              <p className="radius-card__value">Radius/{x.r}</p>
              <p className="radius-card__value">코드 {x.code}</p>
            </div>
          ))}
        </div>
      ),
    },
    progressSection([
      ['코드 반영', '위 표에서 코드 값이 다른 컴포넌트 바꾸기'],
    ], ['요소별 라운드']),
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
              <thead><tr><th>변수</th><th className="num">값(px)</th><th>견본</th><th className="num">쓰인 횟수</th><th>쓰는 곳</th></tr></thead>
              <tbody>{TDS.stroke.map((s) => <tr key={s.name}><td className="nowrap"><b>{s.name}</b></td><td className="num">{s.value}</td><td><span style={{ display: 'inline-block', width: 96, borderTop: s.value + 'px solid #1a1c20', verticalAlign: 'middle' }} /></td><td className="num">{s.count.toLocaleString()}</td><td className="sub">{s.use}</td></tr>)}</tbody>
            </table>
          </div>
          <p className="small">쓰인 횟수는 파운데이션 페이지에 적힌 숫자(2사이클 화면 320개)예요. 코드에는 선 굵기 토큰이 없어요.</p>
        </>
      ),
    },
    progressSection([
      ['코드 반영', '선 굵기 4단계를 토큰으로 더할지, Tailwind 값(border · border-2 등)으로 쓸지'],
    ], ['1 · 1.5 · 2 · 3 네 단계', '포커스 3px']),
  ],
});
