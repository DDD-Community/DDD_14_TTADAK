/* Foundations · Typography · Overview / Type Scale / Type Matrix */
TDS.register('typography.jsx', 'typography', {
  sections: [
    {
      id: 'rules', title: '규칙',
      body: () => (
        <RuleCards rules={[
          {
            visual: <span style={{ fontSize: 28, fontWeight: 700 }}>가 Aa 123</span>,
            label: '확정 · 글꼴', title: 'Pretendard Variable 하나',
            items: ['모든 글자에 Pretendard Variable을 써요. 코드는 pretendard npm 패키지(dynamic subset)예요', '자간은 0이고, 초성 힌트만 6 · 12를 써요'],
          },
          {
            visual: <div style={{ display: 'flex', gap: 16, fontSize: 22 }}><span style={{ fontWeight: 500 }}>가</span><span style={{ fontWeight: 700 }}>가</span></div>,
            label: '확정 · 굵기', title: 'Medium · Bold 두 가지',
            items: ['굵기는 500 · 700만 써요', 'SemiBold · Regular 스타일이 아직 남아 있어 정리할 대상이에요'],
          },
          {
            visual: <div style={{ fontSize: 14, lineHeight: '21px', width: 220, borderTop: '1px dashed #d6d8dc', borderBottom: '1px dashed #d6d8dc' }}>14px 글자를 두 줄 쓰면<br />줄마다 21px이에요</div>,
            label: '확정 · 줄 높이', title: '크기마다 px로 정해 둠',
            items: ['10→16, 12→18, 14→21, 16→24, 18→28, 24→36, 28→42예요', '1사이클의 160% · 180%는 옛 스타일에만 남아 있어요'],
          },
          {
            visual: <span style={{ fontSize: 20, fontWeight: 700 }}>*Text<span className="muted">/</span>14 Medium</span>,
            label: '검토 필요 · 이름', title: '묶음/크기 굵기',
            items: ['새 스타일은 *Text 묶음 8개예요. 크기 · 줄 높이 · 굵기가 변수에 이어져 있어요', 'Heading · Body · Title · Caption은 1사이클부터 있던 묶음이에요'],
          },
        ]} />
      ),
    },
    {
      id: 'sizes', title: '크기와 줄 높이 · ' + TDS.typeVars.sizes.length,
      description: 'Figma *Typography 변수예요. 쓰는 곳은 파운데이션 페이지에 적힌 말이에요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>크기</th><th>견본</th><th className="num">줄 높이</th><th>쓰는 곳</th></tr></thead>
            <tbody>
              {TDS.typeVars.sizes.map(([s, lh, use]) => (
                <tr key={s}>
                  <td className="nowrap"><b>Font Size/{s}</b></td>
                  <td><span style={{ fontSize: s, lineHeight: lh ? lh + 'px' : 1.3, fontWeight: 500, whiteSpace: 'nowrap' }}>따라 쓰기</span></td>
                  <td className="num">{lh || '없음'}</td>
                  <td className="sub">{use}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'usage', title: '최종본에서 쓴 스타일',
      description: 'Figma "(d) 2사이클 UI - 최종본" 페이지의 글자 ' + TDS.typeUsage.total.toLocaleString() + '개를 세었어요(1920 · 1470 합계)',
      body: () => {
        const rows = TDS.typeStyles.filter((t, i, a) => t.screens && a.findIndex((x) => x.name === t.name) === i).sort((a, b) => b.screens - a.screens);
        const max = TDS.typeUsage.noStyle;
        const bar = (n) => <span className="bar" style={{ width: Math.max(2, Math.round((n / max) * 220)) }} />;
        return (
          <>
            <div className="table-wrap">
              <table className="data-table">
                <thead><tr><th>스타일</th><th className="num">글자 수</th><th>비율</th></tr></thead>
                <tbody>
                  <tr><td><b>스타일 없음</b></td><td className="num">{max.toLocaleString()}</td><td>{bar(max)} <span className="muted cap">{Math.round(max / TDS.typeUsage.total * 100)}%</span></td></tr>
                  {rows.map((t) => <tr key={t.name}><td>{t.name}{t.same && <span className="muted cap"> · {t.same}</span>}</td><td className="num">{t.screens.toLocaleString()}</td><td>{bar(t.screens)}</td></tr>)}
                  <tr><td className="muted">한 글자 상자에 스타일이 섞임</td><td className="num">{TDS.typeUsage.mixed}</td><td>{bar(TDS.typeUsage.mixed)}</td></tr>
                </tbody>
              </table>
            </div>
          </>
        );
      },
    },
    {
      id: 'cleanup', title: '정리할 스타일',
      description: '겹치거나 규칙과 맞지 않는 스타일이에요',
      body: () => (
        <>
          <div className="table-wrap">
            <table className="data-table">
              <thead><tr><th>스타일</th><th>지금</th><th>정할 것</th><th>항목</th></tr></thead>
              <tbody>{TDS.typeIssues.map((t) => <tr key={t.name}><td><b>{t.name}</b></td><td className="sub">{t.now}</td><td className="sub">{t.decide}</td><td className="nowrap sub">{t.item}</td></tr>)}</tbody>
            </table>
          </div>
        </>
      ),
    },
    progressSection([
      ['디자인 결정', '같은 값이 이름만 다른 스타일 — *Text와 Caption · Body 가운데 어느 묶음을 남길지(DS-17)'],
      ['디자인 결정', 'SemiBold 6개 · Regular 1개 · Display/44의 글꼴 정리(DS-18)'],
      ['디자인 결정', '화면 글자의 73%가 스타일 없이 크기 · 굵기를 바로 씀. 스타일을 걸지, 변수만 걸지(DS-20)'],
      ['디자인 결정', '남은 중복 2쌍(DS-06), *Text의 저장된 굵기(DS-19), 줄 높이 없는 크기 20 · 32(DS-21)'],
      ['코드 반영', '줄 높이를 비율(1.6 · 1.8)에서 정한 px로 바꾸고, 빠진 크기 8 · 10 · 44 · 60 더하기'],
    ], ['글꼴 Pretendard Variable', '굵기 Medium · Bold', '크기 12개와 줄 높이 10개 변수', '"18 Bold" → "18 Medium" 이름 고침']),
  ],
});

/* 1사이클 코드에 있는 글자 크기 토큰: 크기 → 이름. 줄 높이는 비율이라 2사이클과 달라요 */
const TYPE_CODE = { 48: 'text-heading-48', 40: 'text-heading-40', 36: 'text-heading-36', 32: 'text-heading-32', 28: 'text-transcription-28', 24: 'text-body-24', 20: 'text-title-20', 18: 'text-caption-18', 16: 'text-caption-16', 14: 'text-caption-14', 12: 'text-caption-12' };
const TYPE_LH = (t) => (/px$/.test(t.lh) ? t.lh : t.lh === '자동' ? 'normal' : parseInt(t.lh, 10) / 100);
const TYPE_GROUPS = Array.from(new Set(TDS.typeStyles.map((t) => t.group)));

TDS.register('typography.jsx', 'type-scale', {
  sections: [
    {
      id: 'scale', title: 'Type Scale · ' + TDS.typeStyles.length,
      description: '코드 칸은 크기가 같은 1사이클 토큰이에요. 줄 높이는 아직 맞지 않아요',
      body: () => (
        <>
          <div className="table-wrap">
            <table className="data-table">
              <thead><tr><th>스타일</th><th>견본</th><th className="num">크기</th><th className="num">굵기</th><th className="num">줄 높이</th><th className="num">최종본</th><th>코드(크기만)</th></tr></thead>
              <tbody>
                {TYPE_GROUPS.map((group) => {
                  const list = TDS.typeStyles.filter((t) => t.group === group);
                  return (
                    <React.Fragment key={group}>
                      <tr className="group"><td colSpan={7}>{group}<span className="count">{list.length}</span></td></tr>
                      {list.map((t, i) => (
                        <tr key={t.name + i}>
                          <td className="nowrap"><b>{t.name}</b></td>
                          <td><span style={{ fontSize: t.size, fontWeight: t.weight, lineHeight: TYPE_LH(t), letterSpacing: t.ls ? '-0.02em' : undefined, textDecoration: t.underline ? 'underline' : 'none', whiteSpace: 'nowrap' }}>{t.size > 32 ? '따닥 필사' : '따라 쓰기'}</span></td>
                          <td className="num">{t.size}</td>
                          <td className="num">{t.weight}</td>
                          <td className="num">{t.lh}</td>
                          <td className="num">{t.screens ? t.screens.toLocaleString() : <span className="muted">0</span>}</td>
                          <td>{TYPE_CODE[t.size] ? <Tok>{TYPE_CODE[t.size]}</Tok> : <span className="muted cap">없음</span>}</td>
                        </tr>
                      ))}
                    </React.Fragment>
                  );
                })}
              </tbody>
            </table>
          </div>
          <p className="small">"최종본"은 2사이클 최종본 페이지에서 쓴 글자 수예요. 16 Bold 2개는 이름이 같아 합계(29)를 적었어요. 밑줄은 Underline 스타일에만 있고, Display 2개는 자간이 −2%예요.</p>
          <OpenItemsTable ids={['DS-06', 'DS-17', 'DS-19', 'DS-21']} />
        </>
      ),
    },
  ],
});

/* Type Matrix — 크기 × 굵기. 빈칸은 Figma에 스타일이 없는 조합 */
function TypeMatrix() {
  const sizes = Array.from(new Set(TDS.typeStyles.map((t) => t.size))).sort((a, b) => b - a);
  const weights = [[400, 'Regular'], [500, 'Medium'], [600, 'SemiBold'], [700, 'Bold']];
  return (
    <div className="table-wrap">
      <table className="data-table type-matrix">
        <thead><tr><th className="num">크기</th>{weights.map(([w, n]) => <th key={w}>{n} {w}{(w === 400 || w === 600) && <span className="muted"> · 규칙 밖</span>}</th>)}</tr></thead>
        <tbody>
          {sizes.map((size) => (
            <tr key={size}>
              <td className="num"><b>{size}</b></td>
              {weights.map(([w]) => {
                const hit = TDS.typeStyles.filter((t) => t.size === size && t.weight === w);
                return (
                  <td key={w}>
                    {hit.length ? hit.map((t, i) => (
                      <span key={t.name + i} className="type-matrix__cell">
                        <span style={{ fontSize: Math.min(size, 32), fontWeight: w, lineHeight: 1.3 }}>가</span>
                        <span className="type-matrix__name">{t.name}<span className="muted"> · {t.lh}</span></span>
                      </span>
                    )) : <span className="muted">—</span>}
                  </td>
                );
              })}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

TDS.register('typography.jsx', 'type-matrix', {
  sections: [
    { id: 'matrix', title: '크기 × 굵기', body: () => (<><p>Figma 텍스트 스타일 {TDS.typeStyles.length}개를 크기와 굵기로 놓았어요. 이름 옆은 줄 높이예요. 견본 글자는 32px까지만 키워 그려요.</p><TypeMatrix /></>) },
    progressSection([
      ['디자인 결정', '규칙 밖 굵기(Regular · SemiBold) 스타일을 지울지(DS-18)'],
      ['디자인 결정', '같은 칸에 두 개 이상 있는 조합을 하나로 줄일지(DS-06 · DS-17)'],
    ]),
  ],
});
