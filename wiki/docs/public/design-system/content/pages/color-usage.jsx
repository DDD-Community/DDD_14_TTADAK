/* Foundations · Color · Usage — 고르는 순서 · 파랑과 슬레이트 · 대비 · Figma 쓰임 범위 */
TDS.register('color-usage.jsx', 'color-usage', {
  sections: [
    {
      id: 'pick', title: '고르는 순서',
      body: () => (
        <ul className="dash">
          <li>무엇에 칠하는지 봐요: 글자면 Text, 아이콘이면 Icon, 면이면 Background, 선이면 Border예요.</li>
          <li>그 역할 안에서 중요도(Primary → Secondary → Tertiary)나 상태(Disabled · Error 등)로 골라요.</li>
          <li>맞는 역할 변수가 없으면 팔레트를 칠하지 말고 디자인에 새 역할을 물어요.</li>
        </ul>
      ),
    },
    {
      id: 'brand', title: '파랑과 슬레이트',
      body: () => (
        <div className="dodont">
          <div className="dodont__item">
            <div className="dodont__visual">
              <BrandSample />
              <span style={{ background: '#0F77CC', color: '#fff', fontWeight: 500, fontSize: 14, padding: '8px 16px', borderRadius: 8 }}>작은 흰 글자 4.63:1</span>
            </div>
            <div className="dodont__body">
              <p className="dodont__label">이렇게 써요</p>
              <p>파랑은 메인 버튼 · 진행 막대 · 현재 위치에, 슬레이트는 선택된 탭 · 칩에 써요. 작은 흰 글자는 Brand/Primary Strong이나 Brand/Secondary(6.41:1) 위에 올려요.</p>
            </div>
          </div>
          <div className="dodont__item dodont__item--dont">
            <div className="dodont__visual">
              <span style={{ background: '#1395FF', color: '#fff', fontWeight: 500, fontSize: 14, padding: '8px 16px', borderRadius: 8 }}>작은 흰 글자 3.10:1</span>
              <span style={{ color: '#1395FF', fontWeight: 500, fontSize: 14 }}>파란 작은 글자 3.10:1</span>
            </div>
            <div className="dodont__body">
              <p className="dodont__label">이렇게 쓰지 않아요</p>
              <p>Brand/Primary 위에 작은 흰 글자를 올리거나, 작은 글자를 Brand/Primary로 칠하지 않아요. 지금 컴포넌트에는 이런 곳이 남아 있어 아래에 모았어요.</p>
            </div>
          </div>
        </div>
      ),
    },
    {
      id: 'contrast', title: '대비 기준을 못 넘는 조합 · ' + TDS.contrastIssues.length,
      description: 'Figma 컴포넌트에서 실제로 쓰는 조합이에요. 기준은 작은 글자 4.5:1이에요',
      body: () => (
        <>
          <div className="table-wrap">
            <table className="data-table">
              <thead><tr><th>조합</th><th>예시</th><th className="num">대비</th><th>쓰는 곳</th><th>항목</th></tr></thead>
              <tbody>
                {TDS.contrastIssues.map((c) => (
                  <tr key={c.pair}>
                    <td>{c.pair}</td>
                    <td><span className="sample" style={{ color: c.fg, background: c.bg, minWidth: 96 }}>가나다 Aa</span></td>
                    <td className="num nowrap">{c.ratio.toFixed(2)}:1</td>
                    <td className="sub">{c.where}</td>
                    <td className="nowrap sub">{c.item}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <p className="small">비활성 글자는 WCAG 대비 기준 밖이라 넣지 않았어요.</p>
          <OpenItemsTable ids={['DS-01', 'DS-02', 'DS-11', 'DS-12', 'DS-13', 'DS-14']} />
        </>
      ),
    },
    {
      id: 'scope', title: 'Figma 쓰임 범위',
      description: '쓰임 범위를 정해 두면 그 속성을 칠할 때만 변수 목록에 떠요',
      body: () => (
        <>
          <div className="table-wrap">
            <table className="data-table">
              <thead><tr><th>변수</th><th>쓰임 범위</th></tr></thead>
              <tbody>
                <tr><td>Text · Status/Error Text</td><td className="sub">글자 칠(TEXT_FILL)</td></tr>
                <tr><td>Icon</td><td className="sub">도형 칠 · 선(SHAPE_FILL, STROKE_COLOR)</td></tr>
                <tr><td>Background · Status/Error Light</td><td className="sub">틀 · 도형 칠(FRAME_FILL, SHAPE_FILL)</td></tr>
                <tr><td>Border</td><td className="sub">선(STROKE_COLOR)</td></tr>
                <tr><td>Status/Error</td><td className="sub">모든 칠 · 선</td></tr>
                <tr><td>Overlay/Backdrop</td><td className="sub">모든 칠 · 선 · 효과</td></tr>
                <tr><td>Shadow Color</td><td className="sub">효과(EFFECT_COLOR)</td></tr>
                <tr><td>Palette/Sub · Red(100 · 600 빼고)</td><td className="sub">모든 칠 · 선 · 효과</td></tr>
                <tr><td>Brand 4개 · Palette/Primary 11개 · Gray 10개 · Base/White · Red/100 · 600</td><td className="sub">모든 속성(ALL_SCOPES) — 글자 · 면 · 선 중 어디에 쓸지 정하기 전</td></tr>
              </tbody>
            </table>
          </div>
          <OpenItemsTable ids={['DS-04', 'DS-23']} />
        </>
      ),
    },
  ],
});
