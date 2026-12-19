/* Foundations · Color · Semantic — 역할 변수 39개 (data/tokens.js TDS.semantic) */
function SemanticTable({ group }) {
  return (
    <div className="table-wrap">
      <table className="data-table">
        <thead><tr><th>토큰</th><th>→ 가리키는 변수</th><th>예시</th><th>쓰는 곳</th><th className="num">흰 바탕 대비</th><th>코드</th></tr></thead>
        <tbody>
          {group.tokens.map((t) => {
            const isText = /Text|Icon|Status\/(Error Text|Success$|Warning$|Info$)|Secondary Dark/.test(t.name);
            const sampleStyle = group.id === 'text' || group.id === 'icon' || (group.id === 'hint' && t.name === 'Hint/Text')
              ? { color: t.hex, background: t.hex.toUpperCase() === '#FFFFFF' ? '#1A1A1A' : '#fff' }
              : group.id === 'border' ? { borderColor: t.hex, borderWidth: 2 } : { background: t.hex, color: '#1A1A1A' };
            return (
              <tr key={t.name}>
                <td><div className="tok-cell"><Swatch hex={t.hex} /><span className="tok-cell__name">{t.name}</span>{t.draft && <DraftTag />}</div></td>
                <td>{t.alias ? <div className="alias"><Swatch hex={t.hex} size="sm" /><span>{t.alias}<span className="alias__hex">{t.hex}</span></span></div> : <span className="alias__hex">{t.hex}</span>}</td>
                <td><span className="sample" style={sampleStyle}>가나다 Aa 1,234자</span></td>
                <td className="sub">{t.use}</td>
                <td className="num"><Ratio value={t.contrast} /></td>
                <td>{t.code ? <Tok>{t.code}</Tok> : <span className="muted cap">없음</span>}</td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}

const SEMANTIC_TOTAL = TDS.semantic.reduce((n, g) => n + g.tokens.length, 0);
TDS.register('color-semantic.jsx', 'color-semantic', {
  sections: [
    {
      id: 'summary', title: 'Semantic Color · ' + SEMANTIC_TOTAL,
      body: () => (
        <>
          <p>화면에 실제로 칠하는 변수예요. 역할마다 묶었고, "초안"은 12/19에 빈 역할을 채우려고 더한 변수로, 디자인 검토 전이에요.</p>
          <div className="chip-row">
            {TDS.semantic.map((g) => (
              <a key={g.id} className="chip-stat" href={'#color-semantic--' + g.id}>
                <span><b>{g.title}</b><small>{g.ko}</small></span><span>{g.tokens.length}</span>
              </a>
            ))}
          </div>
        </>
      ),
    },
  ].concat(TDS.semantic.map((g) => ({
    id: g.id,
    title: g.title + ' · ' + g.tokens.length,
    description: g.ko + ' · 쓰임 범위 ' + g.scope,
    body: () => (
      <>
        {g.note && <p className="small">{g.note}</p>}
        <SemanticTable group={g} />
        {g.id === 'hint' && (
          <div className="panel" style={{ display: 'flex', gap: 12, flexWrap: 'wrap', alignItems: 'center' }}>
            <span style={{ background: '#F1EBFC', color: '#6E3CC9', fontWeight: 600, padding: '6px 14px', borderRadius: 8, letterSpacing: '.06em' }}>ㅌㄹㅋㅇㄷ</span>
            <span style={{ background: '#F1EBFC', color: '#6E3CC9', fontWeight: 600, padding: '6px 14px', borderRadius: 8, letterSpacing: '.06em' }}>틸ㄹㅋㅇㄷ</span>
            <span style={{ background: '#fff', color: '#1A1A1A', fontWeight: 600, padding: '6px 14px', borderRadius: 8, border: '1px solid #E6E6E6' }}>틸라코이드</span>
            <span className="muted cap">힌트 세 단계 색 조합 예(빈칸 정책 LOG-809의 단어). 화면 모양은 디자인에서 정해요.</span>
          </div>
        )}
      </>
    ),
  }))),
});
