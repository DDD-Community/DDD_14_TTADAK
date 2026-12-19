/* Components · Figma Sets + 공용 컴포넌트 페이지 (data/components.js에서 만들어요) */
/* '스크롤스파이(6종)'처럼 이름 하나에 세트 여러 개를 묶어 적은 줄은 그 수만큼 세요 */
const setCount = (sets) => sets.reduce((n, x) => { const m = /\((\d+)종\)$/.exec(x); return n + (m ? +m[1] : 1); }, 0);
const SET_TOTAL = TDS.figmaSets.reduce((n, g) => n + setCount(g.sets), 0);

TDS.register('components.jsx', 'figma-sets', {
  sections: [
    {
      id: 'sets', title: '컴포넌트 세트 · ' + SET_TOTAL,
      description: '괄호 숫자는 변형 수, "(6종)"은 세트 6개',
      body: () => (
        <>
          <div className="table-wrap">
            <table className="data-table">
              <thead><tr><th>묶음</th><th>세트</th></tr></thead>
              <tbody>{TDS.figmaSets.map((g) => <tr key={g.group}><td className="nowrap"><b>{g.group}</b> <span className="muted cap">{setCount(g.sets)}</span></td><td className="sub">{g.sets.join(' · ')}</td></tr>)}</tbody>
            </table>
          </div>
          <p className="small">컴포넌트마다 상태(기본 · 눌림 · 비활성 등)와 쓰는 변수를 정리하는 일은 2사이클 디자인 작업에서 해요.</p>
        </>
      ),
    },
  ],
});

/* 컴포넌트 페이지 — 원본의 컴포넌트 페이지 틀과 같은 순서
 *   개요 → 구조 → 변형과 상태 → 사용 토큰 → 코드 → 접근성 → 변경 기록 → 진행 상태
 * 아직 정하지 않은 칸은 비워 두고(EmptyState), 정할 것은 진행 상태의 남은 결정에 적어요. */
const COMP_CHANGES = [
  ['2026-12-08', '공용 UI 컴포넌트를 client/src/shared/ui 로 모으고 문서(client-ui-components.md)를 만듦', '코드'],
  ['2026-12-20', '디자인 시스템 사이트로 옮기고 원본 컴포넌트 틀(개요 · 구조 · 변형과 상태 · 사용 토큰 · 코드 · 접근성)로 나눔', '이 사이트'],
];
const COMP_OPEN_COMMON = [
  ['디자인 결정', '구조 — 부분별 이름(컨테이너 · 레이블 · 아이콘 등)'],
  ['디자인 결정', '사용 토큰 — 부분 × 상태별로 쓸 Semantic 색과 글자 스타일'],
];

function CompOverview({ c }) {
  return (
    <>
      <div className="table-wrap">
        <table className="data-table">
          <tbody>
            <tr><td className="nowrap muted">Figma</td><td>{c.figma}</td></tr>
            <tr><td className="nowrap muted">상태</td><td><StatusBadge kind="design" status="currentOnly" /> <span className="muted cap">Figma 화면 값을 코드로 옮겼고, 컴포넌트 규칙은 리뉴얼에서 정해요</span></td></tr>
          </tbody>
        </table>
      </div>
    </>
  );
}

function CompVariants({ c }) {
  if (!c.colors && !c.props) return <EmptyState title="변형 · 상태는 아직 정리하지 않았어요." />;
  return (
    <>
      {c.colors && (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>종류</th><th>기본</th><th>마우스 올림</th><th>눌림</th><th>비활성</th></tr></thead>
            <tbody>{c.colors.map((row) => <tr key={row[0]}>{row.map((v, i) => <td key={i} className={i === 0 ? 'nowrap' : 'sub'}>{i === 0 ? <b>{v}</b> : v === '–' ? '–' : <Tok>{v}</Tok>}</td>)}</tr>)}</tbody>
          </table>
        </div>
      )}
      {c.props && <ul className="dash" style={c.colors ? { marginTop: 'var(--s4)' } : undefined}>{c.props.filter((p) => /:|·/.test(p)).map((p) => <li key={p}><code>{p}</code></li>)}</ul>}
      {c.colors && <p className="small">눌림 색이 "–"인 종류도 2px 아래로 내려가요. 색 견본은 <a className="link" href="#states-tokens">State · Tokens</a>에 있어요.</p>}
    </>
  );
}

function CompCode({ c }) {
  const base = c.group === 'service' ? 'client/src/' : 'client/src/shared/ui/';
  return (
    <>
      <ul className="dash">{c.file.split(' · ').map((f) => <li key={f}><Tok>{(f.includes('/') ? 'client/src/' : base) + f}</Tok></li>)}</ul>
      {c.props && <><h3 className="h3">쓰는 법</h3><ul className="dash">{c.props.map((p) => <li key={p}><code>{p}</code></li>)}</ul></>}
      {c.rules && <><h3 className="h3">동작</h3><ul className="dash">{c.rules.map((r) => <li key={r}>{r}</li>)}</ul></>}
    </>
  );
}

TDS.codeComponents.concat(TDS.serviceComponents || []).forEach((c) => {
  TDS.register('components.jsx', c.id, {
    sections: [
      { id: 'overview', title: '개요', body: () => <CompOverview c={c} /> },
      { id: 'anatomy', title: '구조', body: () => <EmptyState title="부분별 이름은 아직 정하지 않았어요." /> },
      { id: 'variants', title: '변형과 상태', body: () => <CompVariants c={c} /> },
      { id: 'tokens', title: '사용 토큰', body: () => <EmptyState title="부분 × 상태별 토큰 표는 아직 없어요." /> },
      { id: 'code', title: '코드', body: () => <CompCode c={c} /> },
      { id: 'accessibility', title: '접근성', body: () => (c.a11y ? <ul className="dash">{c.a11y.map((t) => <li key={t}>{t}</li>)}</ul> : <EmptyState title="접근성은 아직 확인하지 않았어요." />) },
      {
        id: 'changes', title: '변경 기록',
        body: () => (
          <div className="table-wrap">
            <table className="data-table">
              <thead><tr><th>날짜</th><th>변경</th><th>어디에</th></tr></thead>
              <tbody>{COMP_CHANGES.map(([d, t, w]) => <tr key={d + t}><td className="nowrap">{d}</td><td>{t}</td><td className="sub">{w}</td></tr>)}</tbody>
            </table>
          </div>
        ),
      },
      progressSection(COMP_OPEN_COMMON.concat(c.open || [])),
    ],
  });
});
