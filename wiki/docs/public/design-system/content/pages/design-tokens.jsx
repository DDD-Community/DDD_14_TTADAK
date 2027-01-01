/* Foundations · Design Tokens — Figma 묶음, 이름 규칙, Figma → 코드 흐름 */
const TYPE_VAR_COUNT = 1 + TDS.typeVars.weights.length * 2 + TDS.typeVars.sizes.length + TDS.typeVars.sizes.filter((s) => s[1]).length + TDS.typeVars.letterSpacing.length;
const COMPONENT_COUNT = TDS.figmaComponents.reduce((n, g) => n + g.items.length, 0);
const TOKEN_GROUPS = [
  { name: 'Color 컬렉션', count: SEMANTIC_ALL.length + PALETTE_COUNT + TDS.shadowColors.length, body: '역할 ' + SEMANTIC_ALL.length + ' · 팔레트 ' + PALETTE_COUNT + ' · 그림자 색 ' + TDS.shadowColors.length, pages: [['color', 'Color']] },
  { name: 'Spacing & Radius 컬렉션', count: TDS.spacing.length + TDS.radius.length + TDS.stroke.length, body: 'Spacing ' + TDS.spacing.length + ' · Radius ' + TDS.radius.length + ' · Stroke ' + TDS.stroke.length, pages: [['spacing', 'Spacing'], ['radius', 'Radius'], ['stroke', 'Stroke']] },
  { name: '*Typography 컬렉션', count: TYPE_VAR_COUNT, body: '글꼴 1 · 굵기 이름 2 · 굵기 값 2 · 크기 12 · 줄 높이 10 · 자간 3', pages: [['typography', 'Typography']] },
  { name: '텍스트 스타일', count: TDS.typeStyles.length, body: '*Text 8 · Display 2 · Heading 5 · Body 5 · Title 2 · Caption 8 · 묶음 없음 9', pages: [['type-scale', 'Type Scale']] },
  { name: '효과 스타일', count: TDS.effectStyles.length + TDS.blurs.length, body: '정답 · 오답 빛 3 · Shadow 4 · Glow 2 · Focus 2 · 버튼 안쪽 그림자 2 · 흐림 4', pages: [['elevation-tokens', 'Elevation · Tokens']] },
  { name: '칠 스타일(그라데이션)', count: TDS.gradients.length, body: 'key_side · blue background · linear1 · linear2', pages: [['elevation-tokens', 'Elevation · Tokens']] },
];

TDS.register('design-tokens.jsx', 'design-tokens', {
  sections: [
    {
      id: 'groups', title: 'Figma 묶음',
      body: () => (
        <>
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
          <p className="small">"프로토타입 · 내 자료", "프로토타입/스크롤스파이" 컬렉션은 Figma 재생용이라 넣지 않았어요.</p>
        </>
      ),
    },
    {
      id: 'naming', title: '이름 규칙',
      body: () => (
        <RuleCards rules={[
          { visual: <span style={{ fontSize: 20, fontWeight: 700 }}>Text<span className="muted">/</span>Primary</span>, label: '확정 · 역할 변수', title: '역할/이름', items: ['무엇에 칠하는지(Text · Icon · Background · Border · Brand · Status · Overlay)가 앞에 와요', '화면에는 역할 변수만 칠해요'] },
          { visual: <span style={{ fontSize: 20, fontWeight: 700 }}>Palette<span className="muted">/</span>Gray<span className="muted">/</span>500</span>, label: '확정 · 팔레트', title: 'Palette/색/단계', items: ['역할 변수가 가리키는 원래 값이에요', '단계 숫자가 클수록 진해요'] },
          { visual: <span style={{ fontSize: 20, fontWeight: 700 }}>Spacing<span className="muted">/</span>16</span>, label: '확정 · 숫자', title: '묶음/값', items: ['Spacing · Radius · Font Size · Line Height는 값이 곧 이름이에요', 'Stroke만 Thin · Regular · Bold · Focus로 불러요'] },
          { visual: <span style={{ fontSize: 16, fontWeight: 600 }}>Brand/Primary Strong<br /><span className="muted">→</span> <code className="tok">{TDS.cssName('Brand/Primary Strong')}</code></span>, label: '확정 · 웹 이름', title: '슬래시 · 빈칸을 -로, 소문자로', items: ['Figma 변수마다 웹 이름(code syntax)이 적혀 있어요', '글꼴 · 라운드는 코드에도 같은 이름이 있어요. 색 · 글자 크기는 코드가 1사이클 이름을 써서 아직 없어요'] },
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
            <li>코드에는 토큰만 써요. 색 값을 직접 쓰면(<code>bg-[#1395ff]</code>) lint가 막아요.</li>
            <li><code>pnpm docs:check</code>는 토큰 이름이 맞는지만 봐요. 값은 사람이 맞춰요.</li>
            <li>이 사이트의 값은 <code>data/tokens.js</code>에 있어요. Figma를 바꾼 날 같이 고쳐요.</li>
          </ul>
          <p>2027-01-02 현재 코드에는 1사이클 색 · 줄 높이 · 그림자가 들어 있어요. 무엇이 다른지는 <a href="#code-tokens">Code Tokens</a>에 모았어요.</p>
        </>
      ),
    },
    progressSection([
      ['디자인 결정', '팔레트를 바로 쓴 약 5,000곳을 역할 변수로 바꿀지(DS-23)'],
      ['디자인 결정', '변수 설명 · 모드 이름에 남은 옛 말 고치기(DS-24)'],
      ['코드 반영', 'index.css를 Figma의 웹 이름과 값으로 바꾸기'],
    ], ['팔레트 → 역할 2단 구조', '글자 변수 30개 추가', '웹 이름(code syntax)을 변수마다 적음', '이름 없는 변수 정리']),
  ],
});
