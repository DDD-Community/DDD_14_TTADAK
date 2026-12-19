/* Foundations · Color · Usage — 고르는 순서 · 주황과 보라 · 대비 · Figma 쓰임 범위 */
TDS.register('color-usage.jsx', 'color-usage', {
  sections: [
    {
      id: 'pick', title: '고르는 순서',
      body: () => (
        <ul className="dash">
          <li>무엇에 칠하는지 봐요: 글자면 Text, 아이콘이면 Icon, 면이면 Background, 선이면 Border예요.</li>
          <li>그 역할 안에서 중요도(Primary → Secondary → Tertiary)나 상태(Disabled · Error 등)로 골라요.</li>
          <li>맞는 역할 변수가 없으면 원색을 칠하지 말고 디자인에 새 역할을 물어요.</li>
        </ul>
      ),
    },
    {
      id: 'brand', title: '주황과 보라',
      body: () => (
        <div className="dodont">
          <div className="dodont__item">
            <div className="dodont__visual">
              <BrandSample />
            </div>
            <div className="dodont__body">
              <p className="dodont__label">이렇게 써요</p>
              <p>주황은 중요한 누르는 것과 진행 막대 채움에, 보라는 상태 같은 부가 요소의 테두리에 써요. 보라 글자는 Brand/Secondary Dark(6.66:1)예요. 주황 버튼의 글자색은 아래 "정할 항목"에서 정해요.</p>
            </div>
          </div>
          <div className="dodont__item dodont__item--dont">
            <div className="dodont__visual">
              <span style={{ color: '#FF8D23', fontWeight: 600 }}>주황 글자 2.31:1</span>
              <span style={{ color: '#9361E5', fontWeight: 600 }}>보라 글자 4.13:1</span>
            </div>
            <div className="dodont__body">
              <p className="dodont__label">이렇게 쓰지 않아요</p>
              <p>브랜드 원색을 흰 바탕 글자에 바로 쓰지 않아요. 둘 다 4.5:1에 못 미쳐요.</p>
            </div>
          </div>
        </div>
      ),
    },
    {
      id: 'contrast', title: '대비 기준을 못 넘는 조합',
      body: () => (
        <>
          <div className="table-wrap">
            <table className="data-table">
              <thead><tr><th>조합</th><th>예시</th><th className="num">대비</th><th>정할 것</th></tr></thead>
              <tbody>
                {TDS.contrastIssues.map((c) => (
                  <tr key={c.pair}>
                    <td>{c.pair}</td>
                    <td><span className="sample" style={{ color: c.fg, background: c.bg, minWidth: 96 }}>가나다 Aa</span></td>
                    <td className="num">{c.ratio.toFixed(2)}:1</td>
                    <td className="sub">{c.decide}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <OpenItemsTable ids={['DS-01', 'DS-02']} />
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
              <thead><tr><th>역할</th><th>쓰임 범위</th></tr></thead>
              <tbody>
                <tr><td>Text · Status/Error Text · Hint/Text</td><td className="sub">글자 칠(TEXT_FILL)</td></tr>
                <tr><td>Icon</td><td className="sub">도형 칠 · 선(SHAPE_FILL, STROKE_COLOR)</td></tr>
                <tr><td>Background · Hint/Background · Status Light</td><td className="sub">틀 · 도형 칠(FRAME_FILL, SHAPE_FILL)</td></tr>
                <tr><td>Border</td><td className="sub">선(STROKE_COLOR)</td></tr>
                <tr><td>Status</td><td className="sub">모든 칠 · 선</td></tr>
                <tr><td>Palette</td><td className="sub">모든 칠 · 선 · 효과</td></tr>
                <tr><td>Brand 6개 · Base 2개</td><td className="sub">모든 속성(ALL_SCOPES) — 글자 · 면 · 선 중 어디에 쓸지 정하기 전</td></tr>
              </tbody>
            </table>
          </div>
          <OpenItemsTable ids={['DS-04']} />
        </>
      ),
    },
  ],
});
