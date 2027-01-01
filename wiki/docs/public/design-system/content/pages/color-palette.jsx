/* Foundations · Color · Palette — 팔레트와 그림자 색 (data/tokens.js TDS.palette · TDS.shadowColors) */
function PaletteRow({ family }) {
  return (
    <div className="palette">
      <span className="palette__name">{family.name}</span>
      <div className="palette__chips">
        {family.steps.map(([step, hex]) => (
          <div key={step} className="palette__chip" title={'Palette/' + family.name + '/' + step + ' ' + hex}>
            <span className="palette__step">{step}</span>
            <span className="palette__swatch" style={{ background: hex }} />
            <span className="palette__hex">{hex}</span>
          </div>
        ))}
      </div>
    </div>
  );
}
const PALETTE_IN_CODE = TDS.palette.reduce((a, f) => a.concat(f.steps.filter((s) => s[2]).map((s) => ({ name: f.name + '/' + s[0], hex: s[1], code: s[2], was: s[3] }))), []);

TDS.register('color-palette.jsx', 'color-palette', {
  sections: [
    {
      id: 'primitive', title: 'Primitive Color · ' + PALETTE_COUNT,
      body: () => <p>역할 변수가 가리키는 원래 값이에요. 화면에는 팔레트 대신 <a href="#color-semantic">Semantic</a> 이름표만 붙여요.</p>,
    },
  ].concat(TDS.palette.map((f) => ({
    id: f.id, title: f.name + ' · ' + f.steps.length, description: f.note || undefined,
    body: () => <PaletteRow family={f} />,
  }))).concat([
    {
      id: 'shadow-color', title: 'Shadow Color · ' + TDS.shadowColors.length,
      description: '그림자 · 빛에만 쓰는 색이에요. 투명도까지 변수에 들어 있어요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>변수</th><th>값</th><th className="num">투명도</th><th>쓰는 곳</th></tr></thead>
            <tbody>{TDS.shadowColors.map((s) => <tr key={s.name}><td><div className="tok-cell"><Swatch hex={s.hex} /><span className="tok-cell__name">{s.name}</span></div></td><td><span className="alias__hex">{s.hex}</span></td><td className="num">{s.alpha}%</td><td className="sub">{s.use}</td></tr>)}</tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'code', title: '코드에 있는 팔레트 · ' + PALETTE_IN_CODE.length,
      description: '이름이 같은 코드 변수예요. Primary · Sub 단계와 나머지는 코드에 아직 없어요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>팔레트</th><th>Figma 값</th><th>코드</th></tr></thead>
            <tbody>{PALETTE_IN_CODE.map((s) => <tr key={s.name}><td><div className="tok-cell"><Swatch hex={s.hex} /><span className="tok-cell__name">{s.name}</span></div></td><td><span className="alias__hex">{s.hex}</span></td><td><CodeCell code={s.code} was={s.was} /></td></tr>)}</tbody>
          </table>
        </div>
      ),
    },
  ]),
});
