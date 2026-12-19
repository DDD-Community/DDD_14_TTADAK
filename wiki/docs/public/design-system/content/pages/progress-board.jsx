/* Progress Board · Overview — 로드맵 · 결정 남은 항목 · 문서별 진행 상황
 * 로드맵 항목의 state: done 완료 · doing 진행 중 · todo 시작 전. 근거는 desc에 적어요. */
const ROADMAP_DATE = '2026-12-20';
const ROADMAP = [
  {
    no: '01', title: 'Foundation', desc: '토큰과 기본 규칙', items: [
      { title: '색 변수', desc: 'Figma Color 변수 → 코드 토큰', state: 'done' },
      { title: '글자 스타일 22개', desc: 'Pretendard Variable · 행간 160%', state: 'done' },
      { title: '간격 · 라운드 · 선', desc: 'Spacing 25 · Radius 17 · Stroke 3', state: 'done' },
      { title: '그림자 · 효과 14개', desc: '값만 있고 쓰는 규칙은 아직(DS-09)', state: 'done' },
      { title: '빈 역할 색 26개', desc: 'Icon · Status · Hint 초안 검토(DS-03)', state: 'doing' },
      { title: '이름 · 범위 정리', desc: 'DS-04 · 05 · 06 · 07 · 08', state: 'todo' },
    ],
  },
  {
    no: '02', title: 'Components', desc: '공통 부품', items: [
      { title: 'Figma 컴포넌트 세트 35개', desc: '화면을 그리며 만든 것(현행만)', state: 'done' },
      { title: '상태별 변수 정리', desc: '기본 · 눌림 · 비활성마다 쓰는 변수', state: 'todo' },
      { title: '아이콘 체계', desc: '크기 · 선 굵기 · 색 규칙(DS-10)', state: 'todo' },
    ],
  },
  {
    no: '03', title: '화면 적용 · 점검', desc: '화면에 쓰고 대비 확인', items: [
      { title: '1사이클 화면', desc: 'Figma "1사이클 UI 최종" 페이지', state: 'done' },
      { title: '대비 기준 결정', desc: '주황 버튼 글자 · 회색 보조 글자(DS-01 · 02)', state: 'todo' },
    ],
  },
  {
    no: '04', title: '코드 적용', desc: '앱에 반영', items: [
      { title: '토큰 → index.css', desc: '12/05 처음 옮김 · 12/08 그림자 · 애니메이션', state: 'done' },
      { title: '공용 컴포넌트 15개', desc: 'client/src/shared/ui', state: 'done' },
      { title: '초안 변수 반영', desc: 'DS-03을 정한 뒤', state: 'todo' },
    ],
  },
  {
    no: '05', title: '최종 점검', desc: '출시 전 확인', items: [
      { title: 'Figma ↔ 코드 값 맞추기', desc: 'pnpm docs:check는 이름만 검사해요', state: 'todo' },
      { title: '디자인 시스템 사이트', desc: '이 사이트 · 12/20 시작', state: 'doing' },
    ],
  },
];
const STATE_LABEL = { done: '완료', doing: '진행 중', todo: '시작 전' };

function StateDot({ state }) {
  return <span className="state-dot" data-state={state} aria-hidden="true">{state === 'done' && <Icon name="check" size={11} />}</span>;
}

function Roadmap() {
  const all = ROADMAP.reduce((a, c) => a.concat(c.items), []);
  const count = (s) => all.filter((i) => i.state === s).length;
  return (
    <>
      <div className="legend">
        {['done', 'doing', 'todo'].map((s) => <span key={s}><StateDot state={s} />{STATE_LABEL[s]} {count(s)}</span>)}
        <span className="muted cap">기준일 {ROADMAP_DATE}</span>
      </div>
      <div className="board">
        <div className="board__steps">
          <div className="step-bar"><b>STEP 1 디자인</b><span>Foundation → Components → 화면</span></div>
          <div className="step-bar"><b>STEP 2 코드</b><span>앱 적용</span></div>
          <div className="step-bar"><b>STEP 3 점검</b><span>출시 전</span></div>
        </div>
        <div className="board__cols">
          {ROADMAP.map((col, i) => (
            <React.Fragment key={col.no}>
            {i > 0 && <span className="board-arrow" aria-hidden="true">→</span>}
            <section className="board-col" aria-label={col.title}>
              <p className="board-col__no">{col.no}</p>
              <h3 className="board-col__title">{col.title}</h3>
              <p className="board-col__desc">{col.desc}</p>
              <ul>
                {col.items.map((it) => (
                  <li key={it.title} className="board-item" data-state={it.state}>
                    <StateDot state={it.state} />
                    <div>
                      <p className="board-item__title">{it.title}<span className="visually-hidden"> ({STATE_LABEL[it.state]})</span></p>
                      <p className="board-item__desc">{it.desc}</p>
                    </div>
                  </li>
                ))}
              </ul>
            </section>
            </React.Fragment>
          ))}
        </div>
      </div>
    </>
  );
}

function DocProgress() {
  const ids = TDS.sitemap.order.filter((id) => { const p = TDS.pages[id]; return p.kind !== 'overview' && (p.design || p.code); });
  const tally = (kind) => Object.keys(TDS.statuses[kind]).map((k) => [k, ids.filter((id) => TDS.pages[id][kind] === k).length]).filter(([, n]) => n > 0);
  const bySection = TDS.navigation.map((s) => ({ s, ids: ids.filter((id) => TDS.sitemap.getSectionId(id) === s.id) })).filter((x) => x.ids.length);
  return (
    <>
      <dl>
        <div className="count-row"><dt>디자인 상태</dt>{tally('design').map(([k, n]) => <dd key={k}><StatusBadge kind="design" status={k} /><b>{n}</b></dd>)}</div>
        <div className="count-row"><dt>코드 반영</dt>{tally('code').map(([k, n]) => <dd key={k}><StatusBadge kind="code" status={k} /><b>{n}</b></dd>)}</div>
      </dl>
      <div className="table-wrap">
        <table className="data-table">
          <thead><tr><th>문서</th><th>묶음</th><th>디자인 상태</th><th>코드 반영</th></tr></thead>
          <tbody>
            {bySection.map(({ s, ids: list }) => (
              <React.Fragment key={s.id}>
                <tr className="group"><td colSpan={4}>{s.title}<span className="count">{list.length}</span></td></tr>
                {list.map((id) => {
                  const p = TDS.pages[id];
                  const g = TDS.sitemap.getTabGroup(id);
                  const trail = TDS.sitemap.getTrail(id);
                  return (
                    <tr key={id}>
                      <td><a className="link" href={'#' + id}>{p.title}</a></td>
                      <td className="sub">{g ? g.title : trail.length ? trail[trail.length - 1].title : '—'}</td>
                      <td>{p.design ? <StatusBadge kind="design" status={p.design} /> : '—'} {p.designNote && <span className="muted cap">{p.designNote}</span>}</td>
                      <td>{p.code ? <StatusBadge kind="code" status={p.code} /> : '—'} {p.codeNote && <span className="muted cap">{p.codeNote}</span>}</td>
                    </tr>
                  );
                })}
              </React.Fragment>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}

TDS.register('progress-board.jsx', 'progress-board', {
  sections: [
    { id: 'roadmap', title: '따닥 디자인 시스템 로드맵', body: () => <Roadmap /> },
    {
      id: 'open-items', title: '결정 남은 항목', description: 'Figma 값에서 바로 보이는 항목이에요. 정하면 상태를 "확정"으로 바꾸고 그 페이지에 결과를 적어요.',
      body: () => (
        <>
          <OpenItemsTable />
          <p className="small">DS 번호는 회의록·노션에서 부를 때 써요. 다 정한 항목도 지우지 않고 상태만 바꿔요.</p>
        </>
      ),
    },
    { id: 'docs', title: '문서별 진행 상황', body: () => <DocProgress /> },
  ],
});
