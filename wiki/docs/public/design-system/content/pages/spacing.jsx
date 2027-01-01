/* Foundations · Spacing · Overview / Tokens / Usage */
TDS.register('spacing.jsx', 'spacing', {
  sections: [
    {
      id: 'rules', title: '규칙',
      body: () => (
        <RuleCards rules={[
          {
            visual: <div style={{ display: 'flex', alignItems: 'flex-end', gap: 10 }}>{[4, 8, 12, 16, 24, 32].map((v) => <span key={v} className="bar" style={{ width: v, height: 28 }} />)}</div>,
            label: '확정 · 단계', title: '8이 가장 많고, 4의 배수가 기본',
            items: ['간격을 고를 때 4의 배수부터 봐요', '2 · 3 · 5 · 9 · 10 · 14 · 18 · 22는 정해진 자리에만 써요(Tokens 탭)'],
          },
          {
            visual: <span style={{ fontSize: 18, fontWeight: 700 }}>360 · 135 · 143</span>,
            label: '확정 · 화면 여백', title: '큰 값은 화면 틀 전용',
            items: ['360은 1920 화면, 135는 1470 화면의 좌우 여백이에요', '143은 1920 학습 화면의 아래 여백이에요'],
          },
          {
            visual: <span style={{ fontSize: 18, fontWeight: 700 }}>p-6 = 24px</span>,
            label: '코드', title: '코드 숫자 = px ÷ 4',
            items: ['Tailwind 간격 숫자라 토큰을 따로 두지 않았어요', 'Figma 표에 없는 값은 쓰지 않아요'],
          },
        ]} />
      ),
    },
    {
      id: 'size', title: '너비 · 높이',
      body: () => <p>여백(padding · gap)에만 Spacing 변수를 써요. 너비 · 높이(헤더 56, 콘텐츠 폭 1200, 버튼 40 등)는 Figma 화면 값을 그대로 써요. <a href="#layout">Layout</a>에 모았어요.</p>,
    },
    progressSection([
      ['화면에서 확인', 'Spacing/64 · 80을 쓰는 곳 — 파운데이션 설명에 적혀 있지 않아요'],
      ['코드 반영', '공용 컴포넌트의 여백을 2사이클 값으로 바꾸기(Usage 탭의 비교 표)'],
    ], ['단계 ' + TDS.spacing.length + '개와 쓰는 곳', '이름 없는 변수 삭제', '30 · 60 · 88 · 96 · 176 삭제, 3 · 5 · 9 등 실제 쓰는 값 추가']),
  ],
});

TDS.register('spacing.jsx', 'spacing-tokens', {
  sections: [
    {
      id: 'scale', title: 'Spacing · ' + TDS.spacing.length,
      description: '쓰는 곳은 파운데이션 페이지에 적힌 말이에요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>변수</th><th className="num">값(px)</th><th>견본</th><th>쓰는 곳</th><th>코드 숫자</th></tr></thead>
            <tbody>
              {TDS.spacing.map(([v, use]) => (
                <tr key={v}>
                  <td className="nowrap"><b>Spacing/{v}</b></td>
                  <td className="num">{v}</td>
                  <td><span className="bar" style={{ width: Math.min(v, 160) }} />{v > 160 && <span className="muted cap"> 줄여 그림</span>}</td>
                  <td className="sub">{use}</td>
                  <td><Tok>{String(v / 4)}</Tok></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ),
    },
  ],
});

/* Usage — Figma 컴포넌트 여백과 지금 코드(1사이클) 비교 */
const SPACING_NOW = [
  ['모달', '안쪽 32 · 요소 사이 24', 'Dialog.tsx', '안쪽 32 · 요소 사이 24'],
  ['스낵바', '안쪽 16 · 아이콘과 글자 사이 12', 'Toast.tsx', '위아래 14'],
  ['입력 칸', '좌우 12', 'Input.tsx', '좌우 16 또는 24'],
  ['기본 버튼(40)', '좌우 16 · 아이콘과 글자 사이 6', 'button-class.ts', '좌우 18 · 사이 8'],
  ['큰 버튼(50)', '좌우 24 · 사이 8', 'button-class.ts', '좌우 24 · 사이 8'],
  ['단계 칩', '위아래 4 · 좌우 8 · 사이 4', 'Chip.tsx', '위아래 6 · 사이 4'],
  ['따라 쓰기 · 빈칸 카드', '위 40 · 나머지 48', 'TraceCard.tsx', '좌우 80 · 24'],
];

function SpacingDialogFigure() {
  return (
    <div className="space-fig" aria-hidden="true">
      <span className="space-fig__dialog">
        <span className="space-fig__pad" data-side="top">32</span>
        <span className="space-fig__pad" data-side="left">32</span>
        <b>한국사_핵심정리를 삭제할까요?</b>
        <span className="space-fig__text">이 자료와 필사 기록이 지워져요. 되돌릴 수 없어요.</span>
        <span className="space-fig__gap">24</span>
        <span className="scene-dialog__btns"><span>취소</span><span data-tone="danger">삭제하기</span></span>
      </span>
    </div>
  );
}

TDS.register('spacing.jsx', 'spacing-usage', {
  sections: [
    {
      id: 'example', title: '적용 예시',
      description: '값은 Figma 컴포넌트에서 왔어요. 그림 문구는 1.1-5 삭제 확인 화면이에요',
      body: () => (
        <>
          <p>모달은 안쪽 여백 32, 글과 버튼 사이 24를 써요.</p>
          <SpacingDialogFigure />
        </>
      ),
    },
    {
      id: 'compare', title: 'Figma와 지금 코드',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>컴포넌트</th><th>Figma(px)</th><th>지금 코드(1사이클)</th></tr></thead>
            <tbody>{SPACING_NOW.map(([n, v, f, c]) => <tr key={n}><td><b>{n}</b></td><td>{v}</td><td className="sub">{c}<br /><span className="muted cap">{f}</span></td></tr>)}</tbody>
          </table>
        </div>
      ),
    },
    progressSection([
      ['화면에서 확인', '최종본 화면에서 Spacing 변수 없이 값만 준 여백 찾기'],
      ['코드 반영', '위 표에서 다른 값 바꾸기'],
    ], ['컴포넌트별 안쪽 여백 · 간격']),
  ],
});
