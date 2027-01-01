/* Components · Figma Components + 공용 컴포넌트 페이지 (data/components.js에서 만들어요) */
const FIGMA_COMPONENT_LIST = TDS.figmaComponents.reduce((a, g) => a.concat(g.items), []);
const VARIANT_TOTAL = FIGMA_COMPONENT_LIST.reduce((n, x) => n + x.n, 0);

function FigmaComponentTable({ items, groups }) {
  const row = (x) => (
    <tr key={x.name}>
      <td><a className="link" href={figmaNode(x.node)} target="_blank" rel="noopener"><b>{x.name}</b></a></td>
      <td className="num">{x.n}</td>
      <td className="sub">{x.size}</td>
      <td className="sub">{x.r}</td>
      <td className="sub">{x.text}</td>
      <td className="sub">{x.use}</td>
    </tr>
  );
  return (
    <div className="table-wrap">
      <table className="data-table" style={{ minWidth: 860 }}>
        <thead><tr><th>컴포넌트</th><th className="num">변형</th><th>크기</th><th>라운드</th><th>글자</th><th>쓰임</th></tr></thead>
        <tbody>
          {groups ? groups.map((g) => (
            <React.Fragment key={g.group}>
              <tr className="group"><td colSpan={6}>{g.group}<span className="count">{g.items.length}</span></td></tr>
              {g.items.map(row)}
            </React.Fragment>
          )) : items.map(row)}
        </tbody>
      </table>
    </div>
  );
}

function FigmaColorTable({ items }) {
  return (
    <div className="table-wrap">
      <table className="data-table">
        <thead><tr><th>컴포넌트</th><th>부분</th><th>변수</th><th>값</th></tr></thead>
        <tbody>
          {items.filter((x) => x.colors.length).map((x) => x.colors.map(([part, name], i) => {
            const sh = TDS.shadowColors.find((c) => c.name === name);
            return (
              <tr key={x.name + part + name}>
                {i === 0 && <td rowSpan={x.colors.length}><b>{x.name}</b></td>}
                <td>{part}</td>
                <td><TokenChip name={name} /></td>
                <td><span className="alias__hex">{sh ? sh.hex + ' · ' + sh.alpha + '%' : TDS.hexOf(name)}</span></td>
              </tr>
            );
          }))}
        </tbody>
      </table>
    </div>
  );
}

TDS.register('components.jsx', 'figma-sets', {
  sections: [
    {
      id: 'sets', title: '컴포넌트 · ' + FIGMA_COMPONENT_LIST.length,
      description: '변형을 모두 더하면 ' + VARIANT_TOTAL + '개예요. 이름을 누르면 Figma에서 열려요',
      body: () => <FigmaComponentTable groups={TDS.figmaComponents} />,
    },
    {
      id: 'colors', title: '쓰는 색',
      description: 'Figma 컴포넌트에 이어진 변수예요. 버튼의 상태별 색은 State · Tokens에 있어요',
      body: () => <>{TDS.figmaComponents.filter((g) => g.items.some((x) => x.colors.length)).map((g) => <Fold key={g.group} title={g.group} meta={g.items.length + '개'}><FigmaColorTable items={g.items} /></Fold>)}</>,
    },
    progressSection([
      ['디자인 결정', '이름 방식 — 한글 · 영어 상태 이름, 크기나 색이 이름인 컴포넌트를 맞출지(DS-25)'],
      ['디자인 결정', '역할 변수 대신 팔레트에 바로 이어진 색을 바꿀지(DS-23)'],
    ], ['컴포넌트 ' + FIGMA_COMPONENT_LIST.length + '개의 크기 · 라운드 · 글자 · 색']),
  ],
});

/* 컴포넌트 페이지 — 개요 → 구조 → 변형과 상태 → 사용 토큰 → 코드 → 접근성 → 변경 기록 → 진행 상태
 * 앞 네 칸은 2사이클 Figma 기준, 코드 · 접근성은 지금 코드(1사이클) 기준이에요.
 * 아직 정하지 않은 칸은 비워 두고(EmptyState), 정할 것은 진행 상태의 남은 결정에 적어요. */
const COMP_CHANGES = [
  ['2026-12-08', '공용 UI 컴포넌트를 client/src/shared/ui 로 모으고 문서(client-ui-components.md)를 만듦', '코드'],
  ['2026-12-20', '디자인 시스템 사이트로 옮기고 컴포넌트 틀(개요 · 구조 · 변형과 상태 · 사용 토큰 · 코드 · 접근성)로 나눔', '이 사이트'],
  ['2027-01-02', '2사이클 Figma 컴포넌트의 크기 · 변형 · 색을 옮김. 코드는 아직 1사이클 모습', '이 사이트'],
];
const compSets = (c) => c.sets.map(TDS.figmaComponent);
const noFigma = (c) => c.figmaNote || '2사이클 Figma 컴포넌트 페이지에는 이 컴포넌트가 없어요.';

function CompOverview({ c }) {
  return (
    <div className="table-wrap">
      <table className="data-table">
        <tbody>
          <tr><td className="nowrap muted">Figma</td><td>{c.sets.length ? compSets(c).map((x, i) => <React.Fragment key={x.name}>{i > 0 && ' · '}<a className="link" href={figmaNode(x.node)} target="_blank" rel="noopener">{x.name}</a></React.Fragment>) : noFigma(c)}</td></tr>
          <tr><td className="nowrap muted">코드</td><td>1사이클 모습 그대로예요{c.sets.length ? '. 2사이클 디자인은 아직 옮기지 않았어요' : ''}</td></tr>
        </tbody>
      </table>
    </div>
  );
}

function CompVariants({ c }) {
  if (!c.sets.length) return <EmptyState title={noFigma(c)} />;
  const btn = c.sets.filter((s) => TDS.buttonStates.some((b) => b.set === s));
  return (
    <>
      <FigmaComponentTable items={compSets(c)} />
      {btn.length > 0 && <><h3 className="h3">종류 × 상태</h3><ButtonStateTable sets={btn} /></>}
    </>
  );
}

function CompCode({ c }) {
  const base = c.group === 'service' ? 'client/src/' : 'client/src/shared/ui/';
  return (
    <>
      <p className="small">아래는 지금 코드(1사이클)의 이름 · 색 · 크기예요.</p>
      <ul className="dash">{c.file.split(' · ').map((f) => <li key={f}><Tok>{(f.includes('/') ? 'client/src/' : base) + f}</Tok></li>)}</ul>
      {c.props && <><h3 className="h3">쓰는 법</h3><ul className="dash">{c.props.map((p) => <li key={p}><code>{p}</code></li>)}</ul></>}
      {c.colors && (
        <>
          <h3 className="h3">상태별 클래스</h3>
          <div className="table-wrap">
            <table className="data-table">
              <thead><tr><th>종류</th><th>기본</th><th>마우스 올림</th><th>눌림</th><th>비활성</th></tr></thead>
              <tbody>{c.colors.map((row) => <tr key={row[0]}>{row.map((v, i) => <td key={i} className={i === 0 ? 'nowrap' : 'sub'}>{i === 0 ? <b>{v}</b> : v === '–' ? '–' : <Tok>{v}</Tok>}</td>)}</tr>)}</tbody>
            </table>
          </div>
        </>
      )}
      {c.rules && <><h3 className="h3">동작</h3><ul className="dash">{c.rules.map((r) => <li key={r}>{r}</li>)}</ul></>}
    </>
  );
}

TDS.codeComponents.concat(TDS.serviceComponents || []).forEach((c) => {
  TDS.register('components.jsx', c.id, {
    sections: [
      { id: 'overview', title: '개요', body: () => <CompOverview c={c} /> },
      { id: 'anatomy', title: '구조', body: () => <EmptyState title="부분별 이름은 아직 정하지 않았어요." /> },
      { id: 'variants', title: '변형과 상태', body: () => <CompVariants c={c} /> },
      { id: 'tokens', title: '사용 토큰', body: () => (c.sets.length ? <FigmaColorTable items={compSets(c)} /> : <EmptyState title={noFigma(c)} />) },
      { id: 'code', title: '코드', body: () => <CompCode c={c} /> },
      { id: 'accessibility', title: '접근성', description: c.a11y ? '지금 코드 기준이에요' : undefined, body: () => (c.a11y ? <ul className="dash">{c.a11y.map((t) => <li key={t}>{t}</li>)}</ul> : <EmptyState title="접근성은 아직 확인하지 않았어요." />) },
      {
        id: 'changes', title: '변경 기록',
        body: () => (
          <div className="table-wrap">
            <table className="data-table">
              <thead><tr><th>날짜</th><th>변경</th><th>어디에</th></tr></thead>
              <tbody>{COMP_CHANGES.map(([d, t, w]) => <tr key={d + t}><td className="nowrap">{d}</td><td>{t}</td><td className="sub">{w}</td></tr>)}</tbody>
            </table>
          </div>
        ),
      },
      progressSection([['디자인 결정', '구조 — 부분별 이름(컨테이너 · 레이블 · 아이콘 등)']].concat(c.open || []),
        c.sets.length ? ['Figma 컴포넌트 ' + c.sets.length + '개의 크기 · 변형 · 색'] : []),
    ],
  });
});
