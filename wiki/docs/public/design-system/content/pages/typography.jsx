/* Foundations · Typography · Overview / Type Scale */
TDS.register('typography.jsx', 'typography', {
  sections: [
    {
      id: 'rules', title: '규칙',
      body: () => (
        <RuleCards rules={[
          {
            visual: <span style={{ fontSize: 28, fontWeight: 700 }}>가 Aa 123</span>,
            label: '검토 필요 · 글꼴', title: 'Pretendard Variable 하나',
            items: ['모든 글자에 Pretendard Variable을 써요. 코드는 pretendard npm 패키지(dynamic subset)예요', '자간은 0이에요(Figma 값 ±0.01%는 화면에서 차이가 없어요)'],
          },
          {
            visual: <div style={{ display: 'flex', gap: 16, fontSize: 22 }}><span style={{ fontWeight: 500 }}>가</span><span style={{ fontWeight: 600 }}>가</span><span style={{ fontWeight: 700 }}>가</span></div>,
            label: '검토 필요 · 굵기', title: 'Medium · SemiBold · Bold',
            items: ['굵기는 500 · 600 · 700 세 가지예요. Regular는 스타일에 없어요', '코드는 크기 토큰과 굵기(font-*)를 따로 써요'],
          },
          {
            visual: <div style={{ fontSize: 15, lineHeight: 1.6, width: 220, borderTop: '1px dashed #d6d8dc', borderBottom: '1px dashed #d6d8dc' }}>행간 160%로 두 줄을 쓰면<br />이만큼 떨어져요</div>,
            label: '검토 필요 · 행간', title: '행간 160%',
            items: ['모든 스타일이 160%예요', 'Caption/18 Bold와 18 Bold만 180%예요. 맞출지는 정하기 전이에요'],
          },
          {
            visual: <span style={{ fontSize: 20, fontWeight: 700 }}>Caption<span className="muted">/</span>16 SemiBold</span>,
            label: '검토 필요 · 이름', title: '역할/크기 굵기',
            items: ['역할: Heading · Title · Body · Caption', '어느 화면 요소에 어떤 스타일을 쓰는지는 아직 정하지 않았어요'],
          },
        ]} />
      ),
    },
    {
      id: 'cleanup', title: '정리할 스타일',
      description: '겹치거나 이름과 값이 다른 스타일이에요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>스타일</th><th>지금</th><th>정할 것</th></tr></thead>
            <tbody>{TDS.typeIssues.map((t) => <tr key={t.name}><td><b>{t.name}</b></td><td className="sub">{t.now}</td><td className="sub">{t.decide}</td></tr>)}</tbody>
          </table>
        </div>
      ),
    },
    progressSection([
      ['디자인 결정', 'Heading/36 Bold가 두 개예요. 하나를 지울지'],
      ['디자인 결정', '18 Bold — 이름은 Bold인데 실제 굵기는 Medium이에요. 이름을 고칠지, Caption/18 Bold로 합칠지'],
      ['디자인 결정', '16 Bold — 어느 묶음에도 없어요. Caption/16 Bold로 옮길지'],
      ['디자인 결정', '행간 — Caption/18 Bold만 180%예요. 다른 스타일처럼 160%로 맞출지'],
      ['디자인 결정', '스타일별 쓰는 자리 — 화면 제목 · 본문 · 버튼 · 캡션에 어느 스타일을 쓸지(Type Matrix의 빈칸 포함)'],
      ['화면에서 확인', '1사이클 화면에서 스타일 없이 크기 · 굵기를 직접 준 글자 찾기'],
      ['코드 반영', '정리한 이름으로 text-* 토큰 바꾸기'],
    ]),
  ],
});

const TYPE_ROLES = ['Heading', 'Body', 'Title', 'Caption'];
TDS.register('typography.jsx', 'type-scale', {
  sections: [
    {
      id: 'scale', title: 'Type Scale · ' + TDS.typeStyles.length,
      description: '정리할 3개(중복 · 묶음 없음)는 Overview 탭에 따로 적었어요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>스타일</th><th>견본</th><th className="num">크기</th><th className="num">굵기</th><th className="num">행간</th><th>코드</th></tr></thead>
            <tbody>
              {TYPE_ROLES.map((role) => {
                const list = TDS.typeStyles.filter((t) => t.name.startsWith(role + '/'));
                return (
                  <React.Fragment key={role}>
                    <tr className="group"><td colSpan={6}>{role}<span className="count">{list.length}</span></td></tr>
                    {list.map((t) => (
                      <tr key={t.name}>
                        <td className="nowrap"><b>{t.name}</b></td>
                        <td><span style={{ fontSize: t.size, fontWeight: t.weight, lineHeight: t.lh / 100, textDecoration: t.underline ? 'underline' : 'none', whiteSpace: 'nowrap' }}>{t.sample}</span></td>
                        <td className="num">{t.size}</td>
                        <td className="num">{t.weight}</td>
                        <td className="num">{t.lh}%</td>
                        <td><Tok>{t.code}</Tok></td>
                      </tr>
                    ))}
                  </React.Fragment>
                );
              })}
            </tbody>
          </table>
        </div>
      ),
    },
  ],
});

/* Type Matrix — 크기 × 굵기. 빈칸은 Figma에 스타일이 없는 조합 */
function TypeMatrix() {
  const sizes = Array.from(new Set(TDS.typeStyles.map((t) => t.size))).sort((a, b) => b - a);
  const weights = [[500, 'Medium'], [600, 'SemiBold'], [700, 'Bold']];
  return (
    <div className="table-wrap">
      <table className="data-table type-matrix">
        <thead><tr><th className="num">크기</th>{weights.map(([w, n]) => <th key={w}>{n} {w}</th>)}</tr></thead>
        <tbody>
          {sizes.map((size) => (
            <tr key={size}>
              <td className="num"><b>{size}</b></td>
              {weights.map(([w]) => {
                const hit = TDS.typeStyles.filter((t) => t.size === size && t.weight === w);
                return (
                  <td key={w}>
                    {hit.length ? hit.map((t) => (
                      <span key={t.name} className="type-matrix__cell">
                        <span style={{ fontSize: Math.min(size, 32), fontWeight: w, lineHeight: 1.3 }}>가</span>
                        <span className="type-matrix__name">{t.name}{t.lh !== 160 && <span className="muted"> · 행간 {t.lh}%</span>}</span>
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
    { id: 'matrix', title: '크기 × 굵기', body: () => (<><p>Figma 텍스트 스타일 {TDS.typeStyles.length}개를 크기와 굵기로 놓았어요. 견본 글자는 32px까지만 키워 그려요.</p><TypeMatrix /></>) },
    progressSection([
      ['디자인 결정', '빈칸 가운데 필요한 조합 — 예: 16 Bold를 Caption/16 Bold로 둘지'],
      ['디자인 결정', '같은 칸에 두 개가 있는 조합을 하나로 줄일지'],
    ]),
  ],
});
