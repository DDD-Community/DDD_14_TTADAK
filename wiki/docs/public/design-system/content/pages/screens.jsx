/* Progress Board · Screens — 화면별 작업 현황
 * 화면 · 상태 · 메모 · 변경일 표를 화면 묶음마다 접어 두고, 진행 막대와 상태 필터를 붙였어요.
 * 화면 목록은 data/screens.js 의 TDS.screens(Figma 최종본), 상태 · 메모 · 날짜는 TDS.screenWork(화면 번호로 적어요).
 * 이 사이트는 GitHub Pages 정적 파일이라 화면에서 바로 고칠 수 없어요. data/screens.js 를 고쳐 PR로 올려요. */
const SCREEN_WORK_STATUSES = {
  todo: { label: '확인 전', tone: 'notDefined', meaning: '아직 확인하지 않은 화면' },
  doing: { label: '작업 중', tone: 'review', meaning: '확인했고 작업하고 있는 화면' },
  done: { label: '완료', tone: 'confirmed', meaning: '작업을 마친 화면' },
  na: { label: '해당 없음', tone: 'notApplicable', meaning: '작업 대상이 아닌 화면' },
};
const SCREEN_FILTER_ALL = 'all';

function screenWorkOf(row) {
  const w = TDS.screenWork[row[0]] || {};
  return { status: SCREEN_WORK_STATUSES[w.status] ? w.status : 'todo', memo: w.memo || '', date: w.date || '' };
}
const figmaNode = (id) => TDS.figma.screensUrl.replace(/node-id=.*$/, 'node-id=' + id.replace(':', '-'));
const shortDate = (d) => (d ? d.slice(5).replace('-', '.') : '');

function ScreenWorkBoard() {
  const [filter, setFilter] = React.useState(SCREEN_FILTER_ALL);
  const all = TDS.screens.reduce((a, g) => a.concat(g.rows), []);
  const counts = all.reduce((acc, r) => { const s = screenWorkOf(r).status; acc[s] = (acc[s] || 0) + 1; return acc; }, {});
  const target = all.length - (counts.na || 0);
  const done = counts.done || 0;
  const pct = target ? Math.round((done / target) * 100) : 0;
  const latest = all.map((r) => screenWorkOf(r).date).filter(Boolean).sort().pop();
  const visible = TDS.screens
    .map((g) => ({ g, rows: g.rows.filter((r) => filter === SCREEN_FILTER_ALL || screenWorkOf(r).status === filter) }))
    .filter((b) => b.rows.length);

  return (
    <>
      <div className="screen-summary">
        <div className="screen-summary__progress">
          <span className="screen-summary__figure"><strong>{done}</strong> / {target} 화면 완료<span className="screen-summary__pct">{pct}%</span></span>
          <span className="screen-summary__bar" role="progressbar" aria-label="완료한 화면 비율" aria-valuemin={0} aria-valuemax={100} aria-valuenow={pct}><span style={{ width: pct + '%' }} /></span>
        </div>
        <div className="screen-filter" role="group" aria-label="상태로 거르기">
          {[SCREEN_FILTER_ALL].concat(Object.keys(SCREEN_WORK_STATUSES)).map((k) => (
            <button key={k} type="button" className="screen-filter__btn" aria-pressed={filter === k} onClick={() => setFilter(k)}>
              {k === SCREEN_FILTER_ALL ? '전체' : SCREEN_WORK_STATUSES[k].label}
              <span className="screen-filter__count">{k === SCREEN_FILTER_ALL ? all.length : counts[k] || 0}</span>
            </button>
          ))}
        </div>
      </div>
      <p className="roadmap-legend__meta">
        {latest ? '마지막 변경 ' + latest.replace(/-/g, '.') : '기준일 ' + TDS.screenSource.baseDate}
        {' · 화면 목록 '}<a className="link" href={TDS.figma.screensUrl}>{TDS.screenSource.label}</a>
        {' · 상태 · 메모는 '}<code>data/screens.js</code>{'에서 고쳐요'}
      </p>
      {visible.map(({ g, rows }) => {
        const gDone = g.rows.filter((r) => screenWorkOf(r).status === 'done').length;
        const gTarget = g.rows.filter((r) => screenWorkOf(r).status !== 'na').length;
        return (
          <Fold key={g.id + filter} title={g.id + ' ' + g.title} meta={gDone + ' / ' + gTarget + ' 완료'} open={g.rows.length < 3 || filter !== SCREEN_FILTER_ALL}>
            <p className="small"><a className="link" href={figmaNode(g.node)}>Figma에서 묶음 보기</a></p>
            <div className="table-wrap">
              <table className="data-table screen-table">
                <thead><tr><th>화면</th><th>상태</th><th>메모</th><th className="screen-table__date">변경일</th></tr></thead>
                <tbody>
                  {rows.map((r) => {
                    const w = screenWorkOf(r);
                    const def = SCREEN_WORK_STATUSES[w.status];
                    return (
                      <tr key={r[0]} data-status={w.status}>
                        <td>
                          <span className="screen-name"><span className="screen-name__ko"><a className="link" href={figmaNode(r[3])}>{r[0]}</a> {r[1]}</span>{r[2] && <span className="muted cap">{r[2]}</span>}</span>
                        </td>
                        <td><span className="badge" data-status={def.tone} title={def.meaning}>{def.label}</span></td>
                        <td className="screen-table__memo">{w.memo || <span className="muted">—</span>}</td>
                        <td className="screen-table__date">{w.date ? <time dateTime={w.date}>{shortDate(w.date)}</time> : <span className="muted">—</span>}</td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          </Fold>
        );
      })}
      {visible.length === 0 && <p className="screen-table__empty">이 상태의 화면이 없어요.</p>}
    </>
  );
}

TDS.register('screens.jsx', 'screens', {
  sections: [{ id: 'screens', title: '화면별 작업 현황', body: () => <ScreenWorkBoard /> }],
});
