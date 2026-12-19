/* Foundations · Spacing · Overview / Tokens */
TDS.register('spacing.jsx', 'spacing', {
  sections: [
    {
      id: 'rules', title: '규칙',
      body: () => (
        <RuleCards rules={[
          {
            visual: <div style={{ display: 'flex', alignItems: 'flex-end', gap: 10 }}>{[4, 8, 12, 16, 24, 32].map((v) => <span key={v} className="bar" style={{ width: v, height: 28 }} />)}</div>,
            label: '검토 필요 · 단계', title: '4의 배수가 기본',
            items: ['2 · 6 · 10 · 14 · 18 · 22 · 30은 작은 조정용이에요', '176은 가장 큰 단계예요'],
          },
          {
            visual: <span style={{ fontSize: 18, fontWeight: 700 }}>p-6 = 24px</span>,
            label: '검토 필요 · 코드', title: '코드 숫자 = px ÷ 4',
            items: ['Tailwind 간격 숫자라 토큰을 따로 두지 않았어요', 'Figma 표에 없는 값(gap-13 등)은 쓰지 않아요'],
          },
        ]} />
      ),
    },
    {
      id: 'size', title: '너비 · 높이',
      body: () => <p>여백(padding · margin · gap)에만 Spacing 변수를 써요. 너비 · 높이(헤더 80, 마진 220, 버튼 44 등)는 Figma 화면 값을 그대로 써요. <a href="#layout">Layout</a>에 모았어요.</p>,
    },
  ],
});

TDS.register('spacing.jsx', 'spacing-tokens', {
  sections: [
    {
      id: 'scale', title: 'Spacing · ' + TDS.spacing.length,
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>변수</th><th className="num">값(px)</th><th>견본</th><th>코드 숫자</th></tr></thead>
            <tbody>
              {TDS.spacing.map((v) => (
                <tr key={v}>
                  <td><b>Spacing/{v}</b></td>
                  <td className="num">{v}</td>
                  <td><span className="bar" style={{ width: v }} /></td>
                  <td><Tok>{String(v / 4)}</Tok></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'loose', title: '정리할 변수',
      description: 'DS-05 · 이름이 역할을 말하지 않거나 쓰임 범위가 열린 변수',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>변수</th><th className="num">값</th><th>지금</th><th>정할 것</th></tr></thead>
            <tbody>{TDS.looseVars.map((v) => <tr key={v.name}><td><b>{v.name}</b></td><td className="num">{v.value}</td><td className="sub">{v.now}</td><td className="sub">{v.decide}</td></tr>)}</tbody>
          </table>
        </div>
      ),
    },
  ],
});
