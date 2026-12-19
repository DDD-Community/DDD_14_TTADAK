/* Shared Component · 토큰 표에 쓰는 작은 부품 */
function Swatch({ hex, size }) {
  return <span className={'sw' + (size === 'sm' ? ' sw--sm' : '')} style={{ background: hex }} />;
}
function Tok({ children }) {
  return <code className="tok">{children}</code>;
}
function DraftTag() {
  return <span className="tag-draft" title="12/19에 더한 초안. 디자인 검토 전(DS-03)">초안</span>;
}
function Ratio({ value }) {
  if (value == null) return <span className="muted">–</span>;
  return <span>{value.toFixed(2)}:1</span>;
}
function Fold({ title, meta, children, open }) {
  return (
    <details className="fold" open={open}>
      <summary><span className="fold__title">{title}</span>{meta && <span className="fold__meta">{meta}</span>}</summary>
      <div className="fold__body">{children}</div>
    </details>
  );
}
/* DS 항목 표. ids 를 주면 그 항목만 */
function OpenItemsTable({ ids }) {
  const items = TDS.openItems.filter((o) => !ids || ids.includes(o.id));
  return (
    <div className="table-wrap">
      <table className="data-table">
        <thead><tr><th>번호</th><th>항목</th><th>지금</th><th>정할 것</th><th>상태</th><th>페이지</th></tr></thead>
        <tbody>
          {items.map((o) => {
            const p = TDS.sitemap.getPage(o.page);
            const g = TDS.sitemap.getTabGroup(o.page);
            return (
              <tr key={o.id}>
                <td className="nowrap"><b>{o.id}</b></td>
                <td>{o.title}</td>
                <td className="sub">{o.now}</td>
                <td className="sub">{o.decide}</td>
                <td><StatusBadge status={o.status} /></td>
                <td className="nowrap">{p ? <a className="link" href={'#' + o.page}>{g ? g.title + ' · ' + p.tabLabel : p.title}</a> : '–'}</td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}
