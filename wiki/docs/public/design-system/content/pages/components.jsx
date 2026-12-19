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

TDS.codeComponents.forEach((c) => {
  const sections = [
    {
      id: 'overview', title: '개요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <tbody>
              <tr><td className="nowrap muted">코드 파일</td><td><Tok>{'client/src/shared/ui/' + c.file}</Tok></td></tr>
              <tr><td className="nowrap muted">Figma</td><td>{c.figma}</td></tr>
              <tr><td className="nowrap muted">상태</td><td><StatusBadge kind="design" status="currentOnly" /> <span className="muted cap">Figma 화면 값을 옮겼고, 컴포넌트 규칙 문서는 아직 없어요</span></td></tr>
            </tbody>
          </table>
        </div>
      ),
    },
    { id: 'api', title: '쓰는 법', body: () => <ul className="dash">{c.props.map((p) => <li key={p}><code>{p}</code></li>)}</ul> },
  ];
  if (c.rules) sections.push({ id: 'rules', title: '동작 · 규칙', body: () => <ul className="dash">{c.rules.map((r) => <li key={r}>{r}</li>)}</ul> });
  if (c.colors) sections.push({
    id: 'colors', title: '상태별 색',
    body: () => (
      <div className="table-wrap">
        <table className="data-table">
          <thead><tr><th>종류</th><th>기본</th><th>hover</th><th>pressed</th><th>disabled</th></tr></thead>
          <tbody>{c.colors.map((row) => <tr key={row[0]}>{row.map((v, i) => <td key={i} className={i === 0 ? '' : 'sub'}>{i === 0 ? <b>{v}</b> : v === '–' ? '–' : <Tok>{v}</Tok>}</td>)}</tr>)}</tbody>
        </table>
      </div>
    ),
  });
  TDS.register('components.jsx', c.id, { sections });
});
