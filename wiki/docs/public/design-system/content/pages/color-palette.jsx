/* Foundations · Color · Palette — 원색 29개 (data/tokens.js TDS.palette) */
function PaletteRow({ family }) {
  return (
    <div className="palette">
      <span className="palette__name">{family.name}</span>
      <div className="palette__chips">
        {family.steps.map(([step, hex, draft]) => (
          <div key={step} className="palette__chip" title={'Palette/' + family.name + '/' + step + ' ' + hex + (draft ? ' (초안)' : '')}>
            <span className="palette__step">{step}{draft ? '*' : ''}</span>
            <span className="palette__swatch" style={{ background: hex }} />
            <span className="palette__hex">{hex}</span>
          </div>
        ))}
      </div>
    </div>
  );
}
const PALETTE_TOTAL = TDS.palette.reduce((n, f) => n + f.steps.length, 0);
TDS.register('color-palette.jsx', 'color-palette', {
  sections: [
    {
      id: 'primitive', title: 'Primitive Color · ' + PALETTE_TOTAL,
      body: () => <p>역할 변수가 가리키는 원래 값이에요. 화면에 직접 칠하지 않아요. 단계 옆 *는 12/19 초안이에요.</p>,
    },
    { id: 'gray', title: 'Gray', body: () => <PaletteRow family={TDS.palette[0]} /> },
    { id: 'brand', title: 'Orange · Purple', body: () => <>{TDS.palette.slice(1, 3).map((f) => <PaletteRow key={f.name} family={f} />)}</> },
    { id: 'status', title: 'Red · Green · Yellow · Blue', description: 'Status 변수가 가리켜요', body: () => <>{TDS.palette.slice(3).map((f) => <PaletteRow key={f.name} family={f} />)}</> },
  ],
});
