/* Shared Component · RuleCards — 규칙 카드 (그림 + 상태 라벨 + 제목 + 점 목록 + 접힌 근거)
 * rules: [{ visual, label, title, items: [], why? }] */
function RuleCards({ rules }) {
  return (
    <div className="rule-cards">
      {rules.map((r, i) => (
        <article key={i} className="rule-card">
          <div className="rule-card__visual">{r.visual}</div>
          <div className="rule-card__body">
            <p className="rule-card__label">{r.label}</p>
            <h3 className="rule-card__title">{r.title}</h3>
            <ul className="rule-card__list">{r.items.map((t, j) => <li key={j}>{t}</li>)}</ul>
            {r.why && (
              <details>
                <summary>근거</summary>
                <p>{r.why}</p>
              </details>
            )}
          </div>
        </article>
      ))}
    </div>
  );
}
