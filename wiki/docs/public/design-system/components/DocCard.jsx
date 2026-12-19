/* Shared Component · DocCard / CardGrid — Overview 페이지 카드 (썸네일 16:9 + 제목) */
function CardThumb({ thumb }) {
  if (!thumb) return <Icon name="image" size={22} />;
  if (thumb.swatches) return <div className="thumb-sw">{thumb.swatches.map((c) => <span key={c} style={{ background: c }} />)}</div>;
  if (thumb.bars) return <div style={{ display: 'flex', alignItems: 'flex-end', gap: 8 }}>{thumb.bars.map((w) => <span key={w} className="bar" style={{ width: w, height: 24 }} />)}</div>;
  if (thumb.radius) return <div style={{ display: 'flex', gap: 10 }}>{[4, 12, 999].map((r) => <span key={r} style={{ width: 40, height: 40, border: '1.5px solid #8d8b99', background: '#fff', borderRadius: Math.min(r, 20) }} />)}</div>;
  if (thumb.shadow) return <span style={{ width: 80, height: 48, borderRadius: 10, background: '#fff', boxShadow: '0 16px 40px rgba(0,0,0,.14)' }} />;
  return <span className="thumb-text">{thumb.text}</span>;
}

function DocCard({ page }) {
  const inner = (
    <>
      <div className="doc-card__thumb"><CardThumb thumb={page.thumb} /></div>
      <h3 className="doc-card__title">{page.title}</h3>
      {page.cardDesc && <p className="doc-card__desc">{page.cardDesc}</p>}
    </>
  );
  if (page.disabled) return <div className="doc-card doc-card--disabled" aria-disabled="true">{inner}</div>;
  return <a className="doc-card" href={'#' + page.id}>{inner}</a>;
}

function CardGrid({ pages }) {
  return (
    <div className="card-grid">
      {pages.map((p) => <DocCard key={p.id} page={p} />)}
    </div>
  );
}
