/* Foundations · Spacing · Overview / Tokens / Usage */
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
    progressSection([
      ['디자인 결정', '단계 줄이기 — 지금 25단계예요. 4의 배수만 남길지, 작은 조정용(2 · 6 · 10 · 14 · 18 · 22 · 30)을 어디까지 둘지'],
      ['디자인 결정', '이름 없는 변수 5개 — 15 · Misc/0 · Size/1920 · Size/80 · Size/100%를 지울지, Layout 같은 묶음으로 옮길지'],
      ['디자인 결정', '자리별 간격 — 카드 안쪽 · 카드 사이 · 구역 사이 · 화면 가장자리에 어느 단계를 쓸지(Usage 탭의 지금 값 참고)'],
      ['디자인 결정', '이름 방식 — Spacing/16처럼 숫자로 둘지, xs · sm · md 같은 단계 이름을 붙일지'],
      ['코드 반영', '코드는 Tailwind 숫자(p-6 = 24px)를 그대로 써요. 단계를 줄이면 쓰지 않는 숫자를 lint로 막기'],
    ]),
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
      description: '이름이 역할을 말하지 않거나 쓰임 범위가 열린 변수예요',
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

/* Usage — 지금 코드의 공용 컴포넌트가 쓰는 간격(현행). 규칙이 아니라 관찰이에요 */
const SPACING_NOW = [
  ['확인 다이얼로그', 'Dialog.tsx', '안쪽 여백 32 · 요소 사이 24', 'p-8 · gap-6'],
  ['더보기 메뉴', 'DropdownMenu.tsx', '안쪽 여백 8 · 항목 사이 2(아이콘 있는 메뉴)', 'p-2 · gap-0.5'],
  ['토스트', 'Toast.tsx', '위아래 14', 'py-3.5'],
  ['입력 칸', 'Input.tsx', '좌우 16 또는 24 · 요소 사이 8 · 12', 'px-4 · px-6 · gap-2 · gap-3'],
  ['진행 칩', 'Chip.tsx', '위아래 6 · 아이콘과 글자 사이 4', 'py-1.5 · gap-1'],
  ['필사 카드', 'TraceCard.tsx', '좌우 80 · 24, 요소 사이 8 ~ 40', 'px-20 · px-6 · gap-2 ~ gap-10'],
];

function SpacingDialogFigure() {
  return (
    <div className="space-fig" aria-hidden="true">
      <span className="space-fig__dialog">
        <span className="space-fig__pad" data-side="top">32</span>
        <span className="space-fig__pad" data-side="left">32</span>
        <b>자료를 삭제할까요?</b>
        <span className="space-fig__gap">24</span>
        <span className="space-fig__text">이 자료와 필사 기록이 모두 지워져요. 되돌릴 수 없어요.</span>
        <span className="space-fig__gap">24</span>
        <span className="scene-dialog__btns"><span>취소</span><span data-tone="danger">삭제</span></span>
      </span>
    </div>
  );
}

TDS.register('spacing.jsx', 'spacing-usage', {
  sections: [
    {
      id: 'example', title: '적용 예시',
      description: '지금 코드 값이에요. 자리별 규칙은 아직 정하지 않았어요',
      body: () => (
        <>
          <p>확인 다이얼로그는 안쪽 여백 32, 제목 · 설명 · 버튼 사이 24를 써요.</p>
          <SpacingDialogFigure />
          <div className="table-wrap" style={{ marginTop: 'var(--s5)' }}>
            <table className="data-table">
              <thead><tr><th>컴포넌트</th><th>지금 간격(px)</th><th>코드</th></tr></thead>
              <tbody>{SPACING_NOW.map(([n, f, v, c]) => <tr key={n}><td><b>{n}</b><br /><span className="muted cap">{f}</span></td><td className="sub">{v}</td><td><Tok>{c}</Tok></td></tr>)}</tbody>
            </table>
          </div>
        </>
      ),
    },
    progressSection([
      ['디자인 결정', '카드 · 다이얼로그 안쪽 여백을 한 단계로 맞출지(지금 24 · 32가 섞여요)'],
      ['디자인 결정', '필사 카드처럼 큰 화면 요소의 좌우 여백(80)을 Layout에서 정할지, Spacing 단계로 둘지'],
      ['화면에서 확인', '1사이클 화면에서 Spacing 표에 없는 값을 쓴 곳 찾기'],
    ]),
  ],
});
