/* Shared Component · StatusBadge / PageStatus
 * 상태 이름·뜻은 data/statuses.js, 색은 styles/tokens.css 의 --st-* 에서 와요. */
function StatusBadge({ kind = 'design', status }) {
  const s = (TDS.statuses[kind] || {})[status];
  if (!s) return null;
  return <span className="badge" data-status={status} title={s.desc}>{s.label}</span>;
}

/* 제목 오른쪽 위: 디자인 상태 · 코드 반영 */
function PageStatus({ page }) {
  if (!page.design && !page.code) return null;
  return (
    <dl className="page-status">
      {page.design && (
        <div className="page-status__item">
          <dt>디자인 상태</dt>
          <dd>
            <StatusBadge kind="design" status={page.design} />
            {page.designNote && <span className="page-status__note">{page.designNote}</span>}
          </dd>
        </div>
      )}
      {page.code && (
        <div className="page-status__item">
          <dt>코드 반영</dt>
          <dd>
            <StatusBadge kind="code" status={page.code} />
            {page.codeNote && <span className="page-status__note">{page.codeNote}</span>}
          </dd>
        </div>
      )}
    </dl>
  );
}
