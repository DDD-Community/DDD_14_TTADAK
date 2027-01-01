/* Foundations · Color · Overview — 규칙 · 변경 기록 · 진행 상태 */
/* 파랑(진행 막대 채움)과 슬레이트(진행 중 칩 테두리) */
function BrandSample() {
  return (
    <div style={{ display: 'flex', gap: 14, alignItems: 'center' }}>
      <span style={{ display: 'block', width: 120, height: 6, borderRadius: 999, background: '#F7F7F7', boxShadow: 'inset 0 0 0 1px #E2E2E2', overflow: 'hidden' }}><span style={{ display: 'block', width: '64%', height: '100%', background: '#1395FF' }} /></span>
      <span style={{ border: '1px solid #4F616F', color: '#4F616F', fontWeight: 500, padding: '5px 14px', lineHeight: 1.3, whiteSpace: 'nowrap', borderRadius: 999, background: '#fff', fontSize: 12 }}>빈칸</span>
    </div>
  );
}

TDS.register('color.jsx', 'color', {
  sections: [
    {
      id: 'rules', title: '규칙',
      body: () => (
        <RuleCards rules={[
          {
            visual: <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}><span className="sw" style={{ background: '#767676', width: 36, height: 36 }} /><span className="muted">→</span><span style={{ fontWeight: 700 }}>Text/Tertiary</span></div>,
            label: '확정 · 구조', title: '역할 ' + SEMANTIC_ALL.length + ' · 팔레트 ' + PALETTE_COUNT + ' · 그림자 색 ' + TDS.shadowColors.length,
            items: ['무엇에 칠하는지(글자 · 아이콘 · 바탕 · 선)를 먼저 보고 그 역할 변수를 골라요', '팔레트는 역할 변수가 가리키는 값이라 화면에 직접 칠하지 않아요'],
          },
          {
            visual: <BrandSample />,
            label: '확정 · 브랜드', title: '파랑은 대표 색, 슬레이트는 보조 색',
            items: ['파랑(Brand/Primary)은 메인 버튼 · 진행 막대 · 현재 위치 · 로고 글자에 써요', '슬레이트(Brand/Secondary)는 선택된 탭 · 칩과 로고 심볼에 써요'],
            why: 'Figma 파운데이션 페이지의 Color Primitive 설명과 변수 설명에 적힌 쓰임이에요.',
          },
          {
            visual: <div style={{ display: 'flex', gap: 10 }}><span style={{ background: '#1395FF', color: '#fff', fontWeight: 700, fontSize: 19, padding: '6px 14px', borderRadius: 8 }}>3.10</span><span style={{ background: '#0F77CC', color: '#fff', fontWeight: 500, fontSize: 14, padding: '8px 14px', borderRadius: 8 }}>4.63</span></div>,
            label: '미결정 · 대비', title: '작은 흰 글자는 Primary/600 이상 위에',
            items: ['Primary/500 위 흰 글자는 Bold 19px 이상일 때만 올려요', '지금 버튼 글자(14 · 16 · 18 Medium)는 이 규칙과 맞지 않아요. Usage 탭에 모았어요'],
            why: 'WCAG 대비는 작은 글자 4.5:1, 24px 이상이나 18.67px 이상 굵은 글자 3:1이에요. Primary/500과 흰색은 3.10:1, Primary/600과 흰색은 4.63:1이에요.',
          },
          {
            visual: <div style={{ display: 'flex', gap: 10 }}><span style={{ color: '#C8242B', fontWeight: 600 }}>오류 안내 글자</span><span style={{ width: 24, height: 24, borderRadius: 6, border: '2px solid #E5484D' }} /></div>,
            label: '확정 · 오류', title: '표시는 Error, 글자는 Error Text',
            items: ['테두리 · 표시는 Status/Error(#E5484D), 안내 글자는 Status/Error Text(#C8242B, 5.61:1)예요', '성공 · 주의 · 안내 색 변수는 2사이클 Figma에 없어요'],
          },
        ]} />
      ),
    },
    {
      id: 'history', title: '변경 기록',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>날짜</th><th>변경</th><th>어디에</th></tr></thead>
            <tbody>
              <tr><td className="nowrap">2026-12-05</td><td>Figma 파운데이션의 색을 코드 토큰으로 처음 옮김</td><td className="sub">코드</td></tr>
              <tr><td className="nowrap">2026-12-06</td><td>Figma 색 변수 41개를 모두 옮기고, outline 버튼 색 2개를 값대로 더함</td><td className="sub">코드</td></tr>
              <tr><td className="nowrap">2026-12-19</td><td>빈 역할을 채우는 색 변수 26개를 초안으로 더하고, 흰 바탕 대비를 계산해 적음</td><td className="sub">Figma · 위키</td></tr>
              <tr><td className="nowrap">2027-01-02</td><td>2사이클 색을 옮김. 대표 색이 주황에서 파랑(#1395FF)으로, 보조 색이 보라에서 슬레이트(#4F616F)로 바뀌고, 회색 · 빨강 단계를 새로 짬. Hint · Success · Warning · Info는 없어지고 그림자 색 9개가 생김</td><td className="sub">이 사이트 (Figma 기준)</td></tr>
            </tbody>
          </table>
        </div>
      ),
    },
    progressSection([
      ['디자인 결정', '파란 버튼의 흰 글자 — 3.10:1. 바탕을 진하게, 글자를 크고 굵게, 예외로 기록 중 하나(DS-11)'],
      ['디자인 결정', '파란 작은 글자와 tertiary 버튼 글자 — 2.77 ~ 4.14:1(DS-12)'],
      ['디자인 결정', '빨강 위 흰 글자와 빨간 글자 — 3.91:1. Status/Error Text와 Red/600을 쓸지(DS-13)'],
      ['디자인 결정', '연한 바탕 위 Text/Tertiary — 4.23 · 4.33:1(DS-14)'],
      ['디자인 결정', '쓰임 범위가 모든 속성으로 열린 변수 — 글자 · 면 · 선 가운데 어디에 쓸지(DS-04)'],
      ['디자인 결정', '팔레트를 바로 쓴 약 5,000곳과 버튼 컴포넌트를 역할 변수로 바꿀지(DS-23)'],
      ['코드 반영', '역할 변수 ' + SEMANTIC_ALL.length + '개 가운데 ' + CODE_SAME + '개만 값이 같아요. ' + CODE_OLD + '개는 1사이클 값을 바꾸고, ' + CODE_NONE + '개는 새로 더하기'],
    ], ['대표 색 파랑 · 보조 색 슬레이트', '역할 26 → 팔레트 42, 2단 구조', '역할마다 쓰는 곳이 Figma 변수 설명에 적힘', '포커스 색 Primary/300']),
  ],
});
