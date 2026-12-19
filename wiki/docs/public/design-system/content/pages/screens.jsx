/* Progress Board · Screens — 위키 화면 설계서의 화면 목록 (data/screens.js) */
function ScreenTable() {
  const total = TDS.screens.reduce((n, g) => n + g.rows.length, 0);
  return (
    <>
      <p className="small">화면 {total}개 · 묶음 {TDS.screens.length}개. 화면 설계서가 바뀌면 data/screens.js도 같이 고쳐요.</p>
      <div className="table-wrap">
        <table className="data-table">
          <thead><tr><th>번호</th><th>화면</th><th>하는 일</th><th>화면 ID</th></tr></thead>
          <tbody>
            {TDS.screens.map((g) => (
              <React.Fragment key={g.id}>
                <tr className="group"><td colSpan={4}><a className="link" href={'../screens/' + g.id}>{g.title}</a><span className="count">{g.rows.length}</span></td></tr>
                {g.rows.map((r) => (
                  <tr key={g.id + r[0]}>
                    <td className="nowrap sub">{r[0]}</td>
                    <td>{r[1]}</td>
                    <td className="sub">{r[2]}</td>
                    <td className="nowrap"><Tok>{r[3]}</Tok></td>
                  </tr>
                ))}
              </React.Fragment>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}
TDS.register('screens.jsx', 'screens', {
  sections: [
    { id: 'list', title: '화면 목록', body: () => <ScreenTable /> },
  ],
});
