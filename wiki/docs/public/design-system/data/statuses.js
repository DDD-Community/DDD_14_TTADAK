/* =============================================================
 * 상태 이름과 디자인에서 정할 항목(DS-01–10)
 * - 페이지마다 디자인 상태 하나와 코드 반영 하나를 붙여요(data/pages.js).
 * - DS 번호는 회의록·노션에서 부를 때 써요. 다 정해도 지우지 않고 상태만 바꿔요.
 * ============================================================= */
window.TDS = window.TDS || {};

TDS.statuses = {
  design: {
    confirmed: { label: '확정', desc: '디자인에서 정했고 Figma 변수·스타일에 들어가 있어요' },
    review: { label: '검토 필요', desc: 'Figma에 만들었지만 디자인에서 확정하지 않았어요' },
    undecided: { label: '미결정', desc: '고를 안이 있고, 디자인에서 골라야 해요' },
    currentOnly: { label: '현행만', desc: 'Figma 화면에 쓰이고 있지만 규칙이 없어요' },
    notDefined: { label: '미정의', desc: '값도 규칙도 아직 없어요' },
  },
  code: {
    applied: { label: '반영', desc: 'client/src/index.css 토큰이나 shared/ui 컴포넌트에 들어가 있어요' },
    notApplied: { label: '미반영', desc: 'Figma에만 있고 코드에는 없어요' },
    notApplicable: { label: '해당 없음', desc: '코드로 옮길 대상이 아니에요' },
  },
};

/* page: 결과를 적을 페이지 id(data/pages.js) */
TDS.openItems = [
  { id: 'DS-01', title: '주황 버튼의 글자색', now: 'Brand/Primary #FF8D23에 흰 글자를 올리면 대비 2.31:1', decide: '글자색을 검정으로(8.23:1), 배경을 Primary Dark로(3.54:1), 지금대로 두고 예외로 기록 중 하나', status: 'undecided', page: 'color-usage' },
  { id: 'DS-02', title: '회색 보조 글자', now: 'Text/Tertiary #9A9A9A 대비 2.81:1', decide: '읽어야 하는 글자에 쓸지, 자리표시(placeholder)에만 쓸지', status: 'undecided', page: 'color-usage' },
  { id: 'DS-03', title: '12/19에 더한 색 변수 26개', now: 'Icon·Status·Hint 등 빈 역할을 채운 초안', decide: '이름·값을 그대로 쓸지', status: 'review', page: 'color-semantic' },
  { id: 'DS-04', title: '쓰임 범위가 열린 변수', now: 'Brand 6개, Base 2개 등이 모든 속성(ALL_SCOPES)에 뜸', decide: '글자·면·선 가운데 어디에 쓸지', status: 'review', page: 'color-usage' },
  { id: 'DS-05', title: '이름 없는 변수', now: 'Misc/* 4개, 15, Size/* 3개', decide: '지울지, 이름을 붙일지', status: 'review', page: 'spacing-tokens' },
  { id: 'DS-06', title: '겹치거나 이름과 다른 글자 스타일', now: 'Heading/36 Bold (중복), 18 Bold(실제 Medium), 16 Bold(묶음 없음)', decide: '지우거나 이름을 고칠지', status: 'review', page: 'typography' },
  { id: 'DS-07', title: '홀수 라운드 값', now: 'Radius/3·5·15', decide: '쓰는 곳이 있는지, 짝수 단계로 합칠지', status: 'review', page: 'radius' },
  { id: 'DS-08', title: '겹치는 효과', now: 'Blur/15와 background blur 15가 같은 값', decide: '하나로 합칠지', status: 'review', page: 'elevation-tokens' },
  { id: 'DS-09', title: '포커스 표시', now: 'Focus/Orange(4px, 18%)와 Focus/Purple(3px, 100%)', decide: '각각 어디에 쓰는지', status: 'currentOnly', page: 'elevation' },
  { id: 'DS-10', title: '아이콘 체계', now: '크기·선 굵기·색 규칙이 없음', decide: '크기 단계, 색을 Icon 변수로 칠할지', status: 'notDefined', page: 'icon' },
];
