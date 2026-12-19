/* Foundations · Design Tokens — Figma 묶음, 이름 규칙, Figma → 코드 흐름 */
const TOKEN_GROUPS = [
  { name: 'Color 컬렉션', count: 71, body: '색 68개(역할 39 · 원색 29) + 숫자 변수 Misc/* 3개', pages: [['color', 'Color']] },
  { name: 'Spacing & Radius 컬렉션', count: 50, body: 'Spacing 25 · Radius 17 · Stroke 3 · 이름 없는 변수 5', pages: [['spacing', 'Spacing'], ['radius', 'Radius'], ['stroke', 'Stroke']] },
  { name: '텍스트 스타일', count: 22, body: 'Heading 5 · Title 2 · Body 5 · Caption 8 · 묶음 없음 2', pages: [['typography', 'Typography']] },
  { name: '효과 스타일', count: 14, body: 'Shadow 4 · Glow 2 · Focus 2 · 버튼 안쪽 그림자 2 · Blur 4', pages: [['elevation', 'Elevation']] },
  { name: '칠 스타일(그라데이션)', count: 5, body: '바탕 주황 2 · 키캡 3', pages: [['elevation-tokens', 'Elevation · Tokens']] },
];

TDS.register('design-tokens.jsx', 'design-tokens', {
  sections: [
    {
      id: 'groups', title: 'Figma 묶음',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>묶음</th><th className="num">개수</th><th>들어 있는 것</th><th>페이지</th></tr></thead>
            <tbody>
              {TOKEN_GROUPS.map((g) => (
                <tr key={g.name}>
                  <td><b>{g.name}</b></td>
                  <td className="num">{g.count}</td>
                  <td className="sub">{g.body}</td>
                  <td>{g.pages.map(([id, label], i) => <React.Fragment key={id}>{i > 0 && ' · '}<a className="link" href={'#' + id}>{label}</a></React.Fragment>)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'naming', title: '이름 규칙',
      body: () => (
        <RuleCards rules={[
          { visual: <span style={{ fontSize: 20, fontWeight: 700 }}>Text<span className="muted">/</span>Primary</span>, label: '검토 필요 · 역할 변수', title: '역할/이름', items: ['무엇에 칠하는지(Text · Icon · Background · Border · Brand · Status · Hint)가 앞에 와요', '화면에는 역할 변수만 칠해요'] },
          { visual: <span style={{ fontSize: 20, fontWeight: 700 }}>Palette<span className="muted">/</span>Gray<span className="muted">/</span>500</span>, label: '검토 필요 · 원색', title: 'Palette/색/단계', items: ['역할 변수가 가리키는 원래 값이에요', '단계 숫자가 클수록 진해요'] },
          { visual: <span style={{ fontSize: 20, fontWeight: 700 }}>Heading<span className="muted">/</span>48 Bold</span>, label: '검토 필요 · 글자', title: '역할/크기 굵기', items: ['크기는 px, 굵기는 Medium · SemiBold · Bold', '코드는 text-heading-48 + font-bold로 나눠 써요'] },
          { visual: <span style={{ fontSize: 20, fontWeight: 700 }}>Spacing<span className="muted">/</span>16</span>, label: '검토 필요 · 숫자', title: '묶음/값', items: ['Spacing · Radius · Stroke는 값이 곧 이름이에요', '이름 없는 변수 5개는 정리할 대상이에요(Spacing · Tokens)'] },
        ]} />
      ),
    },
    {
      id: 'flow', title: 'Figma → 코드',
      body: () => (
        <>
          <p>값의 기준은 Figma예요. Figma와 위키·코드의 값이 다르면 Figma를 따르고, Figma 안에서 값이 서로 다르면 코드에서 고르지 않고 디자인에 물어요.</p>
          <ul className="dash">
            <li>Figma 변수나 글자 스타일이 바뀌면 <code>client/src/index.css</code>의 <code>@theme</code>과 코드 문서 표를 같은 PR에서 고쳐요.</li>
            <li>코드에는 토큰만 써요. 색 값을 직접 쓰면(<code>bg-[#ff8d23]</code>) lint가 막아요.</li>
            <li><code>pnpm docs:check</code>는 토큰 이름이 맞는지만 봐요. 값은 사람이 맞춰요.</li>
            <li>이 사이트의 값은 <code>data/tokens.js</code>에 있어요. Figma를 바꾼 날 같이 고쳐요.</li>
          </ul>
        </>
      ),
    },
  ],
});
