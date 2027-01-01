/* Shared Component · 토큰 표에 쓰는 작은 부품 */
/* 여러 페이지가 함께 쓰는 개수. data/tokens.js 에서 세요 */
const SEMANTIC_ALL = TDS.semantic.reduce((a, g) => a.concat(g.tokens), []);
const PALETTE_COUNT = TDS.palette.reduce((n, f) => n + f.steps.length, 0);
const CODE_SAME = SEMANTIC_ALL.filter((t) => t.code && !t.was).length;
const CODE_OLD = SEMANTIC_ALL.filter((t) => t.was).length;
const CODE_NONE = SEMANTIC_ALL.filter((t) => !t.code).length;

function Swatch({ hex, size }) {
  return <span className={'sw' + (size === 'sm' ? ' sw--sm' : '')} style={{ background: hex }} />;
}
function Tok({ children }) {
  return <code className="tok">{children}</code>;
}
/* 코드 칸: 변수가 없으면 "없음", 값이 다르면 코드에 든 1사이클 값을 같이 보여요 */
function CodeCell({ code, was }) {
  if (!code) return <span className="muted cap">없음</span>;
  return (
    <>
      <Tok>{code}</Tok>
      {was && <span className="alias__hex">코드 값 <Swatch hex={was} size="sm" /> {was}</span>}
    </>
  );
}
/* 변수 이름 + 색 견본 */
function TokenChip({ name }) {
  const sh = (TDS.shadowColors || []).find((x) => x.name === name);
  const hex = TDS.hexOf(name) || (sh && sh.hex);
  return <span className="token-chip"><Swatch hex={hex} size="sm" />{name.replace('Palette/', '')}</span>;
}
function Ratio({ value }) {
  if (value == null) return <span className="muted">–</span>;
  return <span className="nowrap">{value.toFixed(2)}:1</span>;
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
        <thead><tr><th>번호</th><th>항목</th><th>지금</th><th>정할 것 · 정한 것</th><th>상태</th><th>페이지</th></tr></thead>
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
