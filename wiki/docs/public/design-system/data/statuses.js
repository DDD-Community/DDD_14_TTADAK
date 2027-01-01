/* =============================================================
 * 상태 이름과 디자인에서 정할 항목(DS-01–25)
 * - 페이지마다 디자인 상태 하나와 코드 반영 하나를 붙여요(data/pages.js).
 * - DS 번호는 회의록·노션에서 부를 때 써요. 다 정해도 지우지 않고 상태만 바꿔요.
 * ============================================================= */
window.TDS = window.TDS || {};

TDS.statuses = {
  design: {
    confirmed: { label: '확정', desc: '디자인에서 정했고 Figma 변수·스타일에 들어가 있어요' },
    review: { label: '검토 필요', desc: 'Figma에 만들었지만 디자인에서 확정하지 않았어요' },
    undecided: { label: '미결정', desc: '고를 안이 있고, 디자인에서 골라야 해요' },
    currentOnly: { label: '현행만', desc: '지금 화면이나 코드에 쓰이지만, 2사이클 Figma에 규칙이 없어요' },
    notDefined: { label: '미정의', desc: '값도 규칙도 아직 없어요' },
  },
  code: {
    applied: { label: '반영', desc: '지금 Figma 값이 client/src/index.css 나 shared/ui 에 들어가 있어요' },
    notApplied: { label: '미반영', desc: '코드에 없거나, 코드에는 아직 1사이클 값이 들어 있어요' },
    notApplicable: { label: '해당 없음', desc: '코드로 옮길 대상이 아니에요' },
  },
};

/* page: 결과를 적을 페이지 id(data/pages.js)
 * 정한 항목은 status 를 confirmed 로 바꾸고 decide 에 "정함 · 내용"을 적어요 */
TDS.openItems = [
  { id: 'DS-01', title: '주황 버튼의 글자색', now: '브랜드 색이 주황에서 파랑(Brand/Primary #1395FF)으로 바뀌어 주황 버튼이 없어짐', decide: '정함 · 2사이클 색 체계로 바꿈. 파란 버튼의 글자 대비는 DS-11에서 이어 봄', status: 'confirmed', page: 'color-usage' },
  { id: 'DS-02', title: '회색 보조 글자', now: 'Text/Tertiary가 #9A9A9A(2.81:1)에서 #767676(4.54:1)으로 진해짐', decide: '정함 · 흰 바탕의 작은 글자에 써도 됨. 연한 바탕 위는 DS-14에서 이어 봄', status: 'confirmed', page: 'color-usage' },
  { id: 'DS-03', title: '12/19에 더한 색 변수 26개', now: 'Hint · Success · Warning · Info와 Green · Yellow · Blue는 지웠고, Icon · Background · Border · Status는 남음', decide: '정함 · 남긴 변수는 쓰는 곳까지 파운데이션 페이지에 적힘', status: 'confirmed', page: 'color-semantic' },
  { id: 'DS-04', title: '쓰임 범위가 열린 변수', now: 'Brand 4개, Palette/Primary 11개, Gray 10개, Base/White, Red/100 · 600이 모든 속성(ALL_SCOPES)에 뜸', decide: '글자 · 면 · 선 가운데 어디에 쓸지', status: 'review', page: 'color-usage' },
  { id: 'DS-05', title: '이름 없는 변수', now: 'Misc/*, 15, Size/* 변수가 Figma에서 사라짐', decide: '정함 · 모두 지움', status: 'confirmed', page: 'spacing-tokens' },
  { id: 'DS-06', title: '겹치거나 이름과 다른 글자 스타일', now: '"18 Bold"는 실제 굵기에 맞게 "18 Medium"으로 고침. Heading/36 Bold (중복)과 16 Bold 2개는 남음', decide: '남은 중복 2쌍을 지울지', status: 'review', page: 'typography' },
  { id: 'DS-07', title: '홀수 라운드 값', now: 'Radius/3 · 5 · 15는 그림(일러스트) 안에서만 쓰임', decide: '정함 · 그림 전용으로 남기고 UI에서는 쓰지 않음', status: 'confirmed', page: 'radius' },
  { id: 'DS-08', title: '겹치는 효과', now: 'Blur/15와 background blur 15가 같은 값. 최종본 화면에서는 둘 다 쓰지 않음', decide: '하나로 합칠지, 지울지', status: 'review', page: 'elevation-tokens' },
  { id: 'DS-09', title: '포커스 표시', now: '포커스 상태가 있는 버튼은 모두 Palette/Primary/300 3px(Stroke/Focus) 테두리를 씀. 정렬 · 닫기 · 아이콘 버튼 등에는 포커스 상태가 없음', decide: '정함 · 파란 3px 하나로 씀. 옛 Focus/Orange · Focus/Purple은 DS-15에서 이어 봄', status: 'confirmed', page: 'states' },
  { id: 'DS-10', title: '아이콘 체계', now: '16 기본 · 20 · 14와 색(Icon/* 변수) 규칙이 생김. 24개 모두 선 1.5로 그렸지만 규칙으로 적혀 있지는 않음', decide: '선 1.5를 규칙으로 둘지, 크기 · 이름이 다른 닫기(27.5) · icon-check · icon-lightbulb · icon-plus(24)를 정리할지', status: 'review', page: 'icon' },

  /* 2027-01-02에 2사이클 Figma를 읽으며 더한 항목 */
  { id: 'DS-11', title: '파란 버튼의 흰 글자', now: 'Brand/Primary #1395FF 위 흰 글자 3.10:1. 파운데이션은 Bold 19px 이상만 올리라고 적었는데 버튼은 14 · 16 · 18 Medium, 단계 버튼 · 나누기 버튼은 10 · 12', decide: '바탕을 Brand/Primary Strong(4.63:1)으로, 글자를 키우고 굵게, 지금대로 두고 예외로 기록 중 하나', status: 'undecided', page: 'color-usage' },
  { id: 'DS-12', title: '파란 작은 글자', now: 'Brand/Primary 글자가 Brand/Primary Subtle 위 2.77:1(완료표기 10px), 흰 바탕 위 3.10:1(처리 중 14px). tertiary 버튼은 4.14:1', decide: 'Primary/600이나 700으로 진하게 할지', status: 'undecided', page: 'color-usage' },
  { id: 'DS-13', title: '빨간 글자와 빨강 위 흰 글자', now: 'Status/Error #E5484D와 흰색은 어느 쪽이 글자든 3.91:1. Status/Error Text(5.61:1)가 있지만 컴포넌트에서는 쓰지 않음', decide: '글자는 Status/Error Text로, 버튼 · 스낵바 바탕은 Red/600(4.68:1) 이상으로 바꿀지', status: 'undecided', page: 'color-usage' },
  { id: 'DS-14', title: '연한 바탕 위 회색 글자', now: 'Text/Tertiary #767676이 Background/Subtle 위 4.23:1, Primary/25 위 4.33:1', decide: '연한 바탕에서는 Text/Secondary를 쓸지', status: 'undecided', page: 'color-usage' },
  { id: 'DS-15', title: '안 쓰는 옛 효과 5개', now: 'Glow/Orange · Focus/Orange · Focus/Purple · Button/Inner Shadow Orange · Black이 남아 있고, 최종본과 컴포넌트에서 쓰는 곳이 0', decide: '지울지', status: 'undecided', page: 'elevation-tokens' },
  { id: 'DS-16', title: '겹치는 오답 빛', now: '"red drow shadow"(최종본 12곳)와 "오답 백그라운드 블러"(4곳)가 같은 값이고 앞 이름에는 오타가 있음. 정답 빛은 스타일을 걸지 않고 씀(4곳)', decide: '한 이름으로 합치고 정답에도 스타일을 걸지', status: 'undecided', page: 'elevation-tokens' },
  { id: 'DS-17', title: '이름만 다른 글자 스타일', now: '*Text/14 · 12 Medium과 Caption/14 · 12 Medium, *Text/24와 Body/24, *Text/18 Medium과 18 Medium, 16 Medium과 Caption/16 Medium이 같은 값', decide: '어느 묶음을 남길지', status: 'undecided', page: 'type-scale' },
  { id: 'DS-18', title: '규칙 밖 굵기 · 글꼴', now: '굵기는 Medium · Bold만 쓰기로 했는데 SemiBold 6개, Regular 1개 스타일이 남음. Display/44 Bold는 글꼴이 Pretendard(Variable 아님)', decide: '지울지, Medium · Bold와 Pretendard Variable로 바꿀지', status: 'undecided', page: 'type-matrix' },
  { id: 'DS-19', title: '*Text 스타일의 저장된 굵기', now: '*Text 8개는 굵기 변수가 Medium · Bold인데 스타일에 저장된 굵기 이름은 Regular', decide: '굵기를 다시 저장할지', status: 'undecided', page: 'type-scale' },
  { id: 'DS-20', title: '스타일 없이 쓴 글자', now: '최종본 페이지 글자 10,701개 가운데 7,810개(73%)에 텍스트 스타일이 없음', decide: '스타일을 걸지, 변수(크기 · 줄 높이)만 걸지', status: 'undecided', page: 'typography' },
  { id: 'DS-21', title: '줄 높이가 없는 크기', now: 'Font Size/20 · 32에는 짝이 되는 Line Height 변수가 없음', decide: '줄 높이를 더할지, 크기를 지울지', status: 'undecided', page: 'type-scale' },
  { id: 'DS-22', title: '스타일로 등록하지 않은 그림자', now: '설정 창 · 사용자 메뉴 · 로그인 상자 · 떠 있는 사이드바는 색만 변수이고 효과 스타일이 없음', decide: '그림자 전체를 효과 스타일로 등록할지', status: 'undecided', page: 'elevation' },
  { id: 'DS-23', title: '팔레트를 바로 쓴 곳', now: '개발자 가이드에 약 5,000곳으로 적혀 있음. 버튼 컴포넌트도 Palette/*에 바로 이어져 있음', decide: '역할 변수로 바꿀지, 상태 색(올림 · 눌림)용 역할 변수를 더할지', status: 'undecided', page: 'color-usage' },
  { id: 'DS-24', title: '옛 말이 남은 변수 설명', now: 'Text/White 설명에 "주황 버튼", Background/Inverse 설명에 "토스트"가 남음. 스낵바 바탕은 Brand/Secondary. Color 모드 이름은 "Blue & Purple"', decide: '설명과 모드 이름을 지금 쓰임으로 고칠지', status: 'undecided', page: 'color-semantic' },
  { id: 'DS-25', title: '컴포넌트 이름 방식', now: '상태 이름이 한글 · 영어로 섞이고, "버튼/round 10" · "버튼/size-12"처럼 크기가 이름이거나 blue · darkgray처럼 색이 변형 이름인 것이 있음', decide: '상태 · 크기 · 종류 이름을 한 방식으로 맞출지', status: 'undecided', page: 'figma-sets' },
];
