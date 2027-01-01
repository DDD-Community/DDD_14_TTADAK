/* Foundations · Color · Semantic — 역할 변수 26개 (data/tokens.js TDS.semantic) */
function semanticSampleStyle(group, t) {
  if (/^(Text|Icon)\//.test(t.name) || t.name === 'Status/Error Text') return { color: t.hex, background: t.hex === '#FFFFFF' ? '#1A1A1A' : '#fff' };
  if (group.id === 'border') return { borderColor: t.hex, borderWidth: 2 };
  if (t.alpha) return { background: 'rgba(26,26,26,' + t.alpha / 100 + ')', color: '#1A1A1A' };
  const dark = /Brand\/(Primary|Primary Strong|Secondary)$|Status\/Error$|Inverse$/.test(t.name);
  return { background: t.hex, color: dark ? '#fff' : '#1A1A1A' };
}
function SemanticTable({ group }) {
  return (
    <div className="table-wrap">
      <table className="data-table">
        <thead><tr><th>토큰</th><th>→ 가리키는 변수</th><th>예시</th><th>쓰는 곳</th><th className="num">흰 바탕 대비</th><th>지금 코드</th></tr></thead>
        <tbody>
          {group.tokens.map((t) => (
            <tr key={t.name}>
              <td><div className="tok-cell"><Swatch hex={t.hex} /><span className="tok-cell__name">{t.name}</span></div></td>
              <td>{t.alias ? <div className="alias"><Swatch hex={t.hex} size="sm" /><span>{t.alias.replace('Palette/', '')}<span className="alias__hex">{t.hex}</span></span></div> : <span className="alias__hex">{t.hex}{t.alpha ? ' · ' + t.alpha + '%' : ''}</span>}</td>
              <td><span className="sample" style={{ minWidth: 88, ...semanticSampleStyle(group, t) }}>가나다 Aa</span></td>
              <td className="sub">{t.use}</td>
              <td className="num"><Ratio value={t.contrast} /></td>
              <td><CodeCell code={t.code} was={t.was} /></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

TDS.register('color-semantic.jsx', 'color-semantic', {
  sections: [
    {
      id: 'summary', title: 'Semantic Color · ' + SEMANTIC_ALL.length,
      body: () => (
        <>
          <p>화면에 실제로 칠하는 변수예요. 가리키는 변수의 "Palette/"는 줄여 적었어요. "지금 코드"의 작은 값은 <code>client/src/index.css</code>에 아직 들어 있는 1사이클 값이에요. 값이 같은 것 {CODE_SAME}개, 옛 값인 것 {CODE_OLD}개, 변수가 없는 것 {CODE_NONE}개예요.</p>
          <div className="chip-row">
            {TDS.semantic.map((g) => (
              <a key={g.id} className="chip-stat" href={'#color-semantic--' + g.id}>
                <span><b>{g.title}</b><small>{g.ko}</small></span><span>{g.tokens.length}</span>
              </a>
            ))}
          </div>
          <OpenItemsTable ids={['DS-03', 'DS-24']} />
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
      </>
    ),
  }))),
});
