/* =============================================================
 * 컴포넌트
 * - figmaComponents: Figma "컴포넌트" 페이지(3462:19777)의 컴포넌트 52개(컴포넌트 세트 46 + 낱개 6).
 *   2027-01-02에 Figma에서 읽은 값이에요. 색은 Figma가 이어 둔 변수 이름 그대로 적어요.
 * - buttonStates: 버튼 컴포넌트의 종류 × 상태 색.
 * - codeComponents: client/src/shared/ui 공용 컴포넌트(client/docs/specs/client-ui-components.md).
 *   코드는 아직 1사이클 모습이에요. sets 는 이어질 Figma 컴포넌트 이름이에요.
 * ============================================================= */
window.TDS = window.TDS || {};

/* n: 변형 수 · size: 너비 × 높이(글자 길이에 맞추면 높이만) · r: Radius · text: 크기 굵기 · colors: [부분, 변수]
 * use: Figma 설명이나 최종본 화면에서 확인한 쓰임 */
TDS.figmaComponents = [
  {
    group: '기초',
    items: [
      { name: 'graphic', node: '3287:81328', n: 1, size: '640 × 240', r: '–', text: '–', colors: [], use: '랜딩에 쓰는 그림' },
    ],
  },
  {
    group: '버튼',
    items: [
      { name: '버튼', node: '3107:11596', n: 75, size: '높이 40 · 44 · 50', r: '8 · 10 · 12', text: '14 · 16 · 18 Medium', colors: [['primary', 'Palette/Primary/500'], ['secondary 선', 'Palette/Gray/300'], ['tertiary', 'Palette/Primary/50'], ['brand', 'Brand/Secondary'], ['포커스 선', 'Palette/Primary/300']], use: '종류 5(primary · secondary · tertiary · text · brand) × 크기 3 × 상태 5' },
      { name: '버튼 · 위험', node: '3376:17597', n: 30, size: '높이 40 · 44 · 50', r: '8 · 10 · 12', text: '14 · 16 · 18 Medium', colors: [['danger', 'Status/Error'], ['올림', 'Palette/Red/600'], ['눌림', 'Palette/Red/700']], use: '삭제 · 탈퇴처럼 되돌릴 수 없는 동작. 종류 2(danger · danger-outline) × 크기 3 × 상태 5' },
      { name: '이동 버튼', node: '3310:16560', n: 10, size: '211 · 208 × 40', r: '10', text: '14 Medium, 키캡 12 Medium', colors: [['글자', 'Palette/Gray/600'], ['올림 바탕', 'Palette/Gray/50'], ['키캡 선', 'Border/Default'], ['키캡 글자', 'Text/Tertiary']], use: '이전 문장 · 건너뛰기(다음). 상태 5' },
      { name: '힌트 버튼', node: '3310:16589', n: 4, size: '118 · 116 × 40', r: '10', text: '14 Medium, Tab 12 Medium', colors: [['바탕', 'Palette/Base/White'], ['선', 'Palette/Gray/300'], ['글자', 'Text/Primary']], use: '빈칸 화면 오른쪽 위. 상태 4' },
      { name: '구글 로그인 버튼', node: '3360:17296', n: 4, size: '318 × 48', r: 'Full', text: '16 Medium', colors: [['바탕', 'Background/Default'], ['선', 'Border/Strong'], ['올림', 'Palette/Gray/50'], ['눌림', 'Palette/Gray/100']], use: '로그인 상자. 상태 4' },
      { name: '정렬 버튼', node: '3385:16772', n: 3, size: '116 × 40', r: '8', text: '14 Medium', colors: [['글자', 'Text/Primary'], ['올림', 'Palette/Gray/100'], ['눌림', 'Palette/Gray/200']], use: '내 자료 목록의 정렬. 상태 3' },
      { name: '닫기 버튼 · 20', node: '3361:17322', n: 3, size: '32 × 32', r: '8', text: '–', colors: [['아이콘', 'Text/Secondary'], ['올림', 'Background/Subtle'], ['눌림', 'Palette/Gray/200']], use: '설정 창 등의 닫기(X). 상태 3' },
      { name: '아이콘 버튼', node: '3065:58404', n: 2, size: '32 × 32', r: '8', text: '–', colors: [['올림', 'Background/Subtle']], use: '사이드바 여닫기. 상태 2' },
      { name: '버튼/size-12', node: '3065:93270', n: 6, size: '높이 32 (login은 36 × 36)', r: '8 (login은 Full)', text: '12 Bold', colors: [['blue', 'Brand/Primary'], ['darkgray', 'Brand/Secondary'], ['default 선', 'Border/Default'], ['login 선', 'Palette/Sub/400']], use: '작은 버튼. 종류 6(login · blue · darkgray · default · text-gray · text-black)' },
      { name: '버튼/round 12', node: '3065:93256', n: 5, size: '높이 28', r: 'Full', text: '12 Medium', colors: [['완료', 'Brand/Secondary'], ['진행 중 선', 'Brand/Secondary'], ['비활성 바탕', 'Background/Subtle'], ['비활성 글자', 'Text/Tertiary']], use: '헤더의 단계 칩(따라쓰기 · 빈칸). 종류 5(완료 · 진행 중 · 비활성 · 텍스트 · 텍스트 강조)' },
      { name: '버튼/round 10', node: '3143:125913', n: 4, size: '높이 24', r: 'Full', text: '10 Medium', colors: [['완료표기 바탕', 'Brand/Primary Subtle'], ['완료표기 글자', 'Brand/Primary'], ['파일명 바탕', 'Background/Subtle'], ['글자', 'Palette/Gray/600']], use: '종류 4(완료표기 · 요약본 · 사용 방법 · 파일명)' },
      { name: '계정 탈퇴 링크', node: '3374:17420', n: 3, size: '68 × 29', r: '8', text: '14 Medium', colors: [['글자', 'Status/Error'], ['올림 바탕', 'Palette/Red/50'], ['눌림 글자', 'Palette/Red/700']], use: '설정 창 프로필 아래. 상태 3' },
    ],
  },
  {
    group: '입력 · 선택',
    items: [
      { name: '입력 칸', node: '3385:17162', n: 1, size: '1200 × 40', r: '8', text: '14 Medium, 글자 수 12 Medium', colors: [['선', 'Border/Strong'], ['글자 수', 'Text/Tertiary']], use: '자료 이름' },
      { name: '라디오', node: '3375:17354', n: 2, size: '16 × 16', r: '원', text: '–', colors: [['끔', 'Border/Strong'], ['켬', 'Brand/Secondary']], use: '탈퇴 이유 고르기' },
      { name: '체크박스', node: '3065:58347', n: 2, size: '20 × 20', r: '4', text: '–', colors: [['끔 선', 'Border/Default'], ['켬', 'Brand/Primary']], use: '동의 · 건너뛴 문장 안내' },
      { name: '토글', node: '2224:13188', n: 2, size: '36 × 20', r: '10', text: '–', colors: [['끔', 'Border/Default'], ['켬', 'Background/Inverse'], ['손잡이', 'Text/White']], use: '설정의 안내 문구 켬 · 끔' },
      { name: '넣는 방법 토글', node: '3416:20356', n: 2, size: '229 × 37', r: '12 (선택 탭 8)', text: '14 Bold · Medium', colors: [['바탕', 'Background/Muted'], ['선택 탭', 'Background/Default'], ['다른 탭 글자', 'Text/Secondary']], use: '파일 올리기 · 텍스트 붙여넣기' },
      { name: '메뉴 항목', node: '3065:58370', n: 6, size: '224 × 32', r: '8', text: '14 Medium, 선택 14 SemiBold', colors: [['올림 · 선택 바탕', 'Background/Subtle'], ['하위 글자', 'Text/Secondary']], use: '사이드바 · 설정 창의 메뉴. 상위 · 하위 × 기본 · 올림 · 선택' },
    ],
  },
  {
    group: '표시 · 알림',
    items: [
      { name: '힌트 말풍선', node: '3043:10437', n: 1, size: '85 × 36', r: '8', text: '12 SemiBold · Medium', colors: [['바탕', 'Palette/Primary/500'], ['글자', 'Text/White']], use: '빈칸에 커서가 들어가고 아직 힌트를 보지 않았을 때 빈칸 아래에 떠요' },
      { name: '진행 막대', node: '3412:19046', n: 15, size: '336 × 6', r: 'Full', text: '–', colors: [['트랙', 'Background/Subtle'], ['채움', 'Brand/Primary']], use: '자료 카드의 진행. 채움 정도 15단계' },
      { name: '진행 원', node: '3154:12127', n: 22, size: '20 × 20', r: '원', text: '–', colors: [['트랙', 'Palette/Primary/100'], ['트랙', 'Border/Strong'], ['채움', 'Brand/Primary'], ['완료', 'Palette/Primary/300'], ['완료 체크', 'Icon/White'], ['반전 채움', 'Text/White'], ['반전 트랙', 'Brand/Primary Subtle']], use: '단계 버튼 안의 진행. 기본 · 반전 × 11단계' },
      { name: '스낵바', node: '2807:7118', n: 3, size: '331 · 392 × 53', r: '12', text: '14 Medium, 되돌리기 14 SemiBold', colors: [['경고', 'Status/Error'], ['안내 · 되돌리기', 'Brand/Secondary'], ['글자', 'Text/White']], use: '화면 오른쪽 위. 3초 뒤 사라져요. 종류 3(경고 · 안내 · 되돌리기)' },
      { name: '단축키 안내', node: '3142:120450', n: 2, size: '152 · 149 × 24', r: '키캡 4', text: '12 · 10 Medium', colors: [['키캡 선', 'Border/Default'], ['설명 글자', 'Text/Primary'], ['키 글자', 'Text/Tertiary']], use: '키 이름과 동작' },
    ],
  },
  {
    group: '겹쳐 뜨는 것',
    items: [
      { name: '모달', node: '3143:129227', n: 3, size: '400 × 185 · 277', r: '16', text: '18 Bold, 14 Medium', colors: [['바탕', 'Background/Default'], ['확인 버튼', 'Palette/Primary/500'], ['뒤 막', 'Overlay/Backdrop']], use: '확인 창. 종류 3(기본 · 동의 전 · 동의 후). 버튼은 높이 40' },
      { name: '자료 넣기 나가기 확인', node: '3416:20445', n: 1, size: '400 × 185', r: '16', text: '18 · 14 Medium', colors: [['바탕', 'Background/Default'], ['나가기 버튼', 'Status/Error']], use: '자료를 넣다가 나갈 때' },
      { name: '설정 창', node: '3434:67291', n: 2, size: '720 × 480', r: '16 (카드 12)', text: '24 · 18 · 14 Bold, 18 · 14 · 12 Medium', colors: [['오른쪽 바탕', 'Background/Subtle'], ['선택 메뉴', 'Palette/Sub/100'], ['프로필 그림', 'Brand/Primary Subtle'], ['그림자', 'Shadow Color/Dialog']], use: '프로필 · 일반' },
      { name: '로그인 상자', node: '3360:17375', n: 2, size: '400 × 298 · 322', r: '28', text: '24 Bold, 16 Medium · Regular', colors: [['설명 글자', 'Palette/Gray/600'], ['그림자', 'Shadow Color/Login']], use: '로그인 · 체험에서 옴' },
      { name: '탈퇴 안내', node: '3372:17084', n: 2, size: '480 × 295', r: '16', text: '18 Bold, 14 Medium · SemiBold', colors: [['바탕', 'Background/Default']], use: '계정 탈퇴 첫 단계' },
      { name: '탈퇴 이유와 동의', node: '3372:17137', n: 2, size: '480 × 466', r: '16 (줄 8)', text: '18 Bold, 14 Medium', colors: [['줄 선', 'Border/Default'], ['선택', 'Brand/Secondary']], use: '이유를 고르고 동의하는 단계' },
    ],
  },
  {
    group: '머리 · 사이드바',
    items: [
      { name: 'header', node: '3143:121753', n: 8, size: '1920 × 56', r: '–', text: '12 Bold, 12 · 10 Medium', colors: [['바탕', 'Background/Default'], ['회차 칩 선', 'Border/Subtle'], ['현재 단계 칩', 'Brand/Secondary']], use: '회차 목록 · 필사 중 · 단계별 완료 상태까지 8종. 아래 선은 없어요' },
      { name: '사이드바', node: '2226:13290', n: 4, size: '240 × 1080', r: '떠 있을 때 12', text: '16 · 14 · 12 Bold, 14 · 12 Medium', colors: [['선', 'Border/Default'], ['선택 바탕', 'Palette/Sub/100'], ['그림자', 'Shadow Color/Sidebar']], use: '고정 · 떠 있음 × 펼침 · 접힘' },
      { name: '사이드바 사용자', node: '3065:58409', n: 2, size: '224 × 40', r: '8', text: '14 Medium, 12 Bold · SemiBold', colors: [['올림', 'Background/Subtle']], use: '사이드바 맨 아래. 누르면 사용자 메뉴가 떠요' },
      { name: '사이드바 자료 넣기 카드', node: '3228:28293', n: 1, size: '223 × 88', r: '12', text: '14 SemiBold', colors: [['글자', 'Text/Primary']], use: '"자료를 넣고 따라 써 보세요"' },
    ],
  },
  {
    group: '내 자료 · 자료 넣기',
    items: [
      { name: '내 자료 제목 줄', node: '3411:18863', n: 2, size: '1200 × 48', r: '–', text: '24 Bold, 14 Medium', colors: [['글자', 'Text/Primary'], ['자료 넣기 버튼', 'Brand/Secondary']], use: '제목 · 정렬 · 자료 넣기 버튼' },
      { name: '자료 카드', node: '3412:19134', n: 6, size: '384 × 222', r: '16', text: '18 Bold, 14 Medium · Regular', colors: [['이어서 할 자료 바탕', 'Palette/Primary/25'], ['이어서 할 자료 선', 'Brand/Primary'], ['선', 'Border/Default'], ['처리 중', 'Brand/Primary'], ['처리 실패', 'Status/Error']], use: '진행 상태 6종. 삭제는 휴지통 아이콘이에요' },
      { name: '업로드 영역', node: '3385:17073', n: 1, size: '1200 × 316', r: '12', text: '18 · 14 · 12 Medium', colors: [['바탕', 'Background/Subtle'], ['선', 'Palette/Gray/300']], use: '파일을 끌어 놓거나 고르는 곳' },
      { name: '파일 더 넣기 줄', node: '3416:20492', n: 1, size: '1200 × 50', r: '12', text: '14 Medium', colors: [['바탕', 'Palette/Gray/50'], ['글자', 'Palette/Gray/700'], ['아이콘', 'Palette/Gray/600']], use: '파일을 고른 뒤 목록 아래' },
    ],
  },
  {
    group: '회차',
    items: [
      { name: '회차 카드', node: '3153:11360', n: 3, size: '1200 × 80', r: '16', text: '16 Bold, 12 · 10 Medium', colors: [['기본 선', 'Border/Subtle'], ['현재 바탕', 'Palette/Primary/25'], ['현재 선', 'Palette/Primary/200'], ['완료 바탕', 'Background/Subtle']], use: '종류 3(기본 · 현재 · 완료)' },
      { name: '따라쓰기 단계', node: '3153:11303', n: 5, size: '160 × 44', r: '10', text: '12 Medium, 동작 10 Medium', colors: [['파랑 바탕', 'Brand/Primary'], ['이어서 글자', 'Brand/Primary Strong'], ['완료 선', 'Border/Subtle']], use: '회차 카드의 따라 쓰기 버튼. 완료 · 이어서 2 · 시작 2' },
      { name: '빈칸 단계', node: '3143:125717', n: 5, size: '140 × 44', r: '10', text: '12 Medium, 동작 10 Medium', colors: [['파랑 바탕', 'Brand/Primary'], ['이어서 글자', 'Brand/Primary Strong'], ['완료 선', 'Border/Subtle']], use: '회차 카드의 빈칸 버튼. 완료 · 이어서 2 · 시작 2' },
      { name: '1회차 구분선', node: '3158:131897', n: 4, size: '906 × 48', r: '제목 칸 6', text: '14 Bold · Medium', colors: [['점선', 'Border/Strong'], ['올림 · 고치는 중 점선', 'Brand/Primary'], ['제목', 'Text/Secondary'], ['제목 올림 바탕', 'Brand/Primary Subtle']], use: '첫 회차의 경계. 지울 수 없어요' },
      { name: 'n회차 구분선', node: '3175:137090', n: 5, size: '906 × 48', r: '제목 칸 6', text: '14 Bold · Medium', colors: [['점선', 'Border/Strong'], ['올림 · 고치는 중 점선', 'Brand/Primary'], ['제목', 'Text/Secondary'], ['제목 올림 바탕', 'Brand/Primary Subtle'], ['삭제 버튼 올림', 'Background/Muted']], use: '둘째 회차부터의 경계. 휴지통으로 지워요' },
      { name: '여기서 나누기', node: '3203:23786', n: 2, size: '906 × 30', r: '버튼 Full', text: '10 Medium', colors: [['나누기', 'Brand/Primary'], ['1,800자 넘음', 'Status/Error'], ['글자', 'Text/White']], use: '문단 사이에 뜨는 버튼' },
      { name: '회차 수정', node: '3065:58622', n: 4, size: '184 · 208 · 272 × 32', r: '6', text: '14 Medium', colors: [['올림 바탕', 'Background/Subtle'], ['고치는 중 선', 'Brand/Primary']], use: '회차 제목 고치기. 상태 4' },
      { name: '문단 수정', node: '3175:135886', n: 3, size: '906 × 58 · 60 · 106', r: '8', text: '14 Medium, 12 Bold', colors: [['고치는 중 선', 'Brand/Primary']], use: '본문 문단 고치기. 상태 3' },
    ],
  },
  {
    group: '필사',
    items: [
      { name: '빈칸', node: '3420:20451', n: 5, size: '80 · 70 · 68 × 40', r: '6', text: '24 Medium', colors: [['비어 있음 바탕', 'Background/Subtle'], ['입력 중 선', 'Brand/Primary'], ['힌트 글자', 'Text/Tertiary'], ['틀림', 'Status/Error'], ['채움 글자', 'Text/Primary']], use: '상태 5(비어 있음 · 입력 중 · 힌트 봄 · 틀림 · 채움)' },
    ],
  },
  {
    group: '랜딩',
    items: [
      { name: '랜딩 버튼', node: '3332:30837', n: 8, size: '높이 50', r: 'Full', text: '18 Bold · Medium', colors: [['primary', 'Brand/Primary'], ['secondary 선', 'Border/Default'], ['포커스 선', 'Palette/Primary/300']], use: '종류 2(primary · secondary) × 상태 4' },
      { name: '랜딩 네비 버튼', node: '3337:16408', n: 4, size: '86 × 40', r: 'Full', text: '16 Bold', colors: [['바탕', 'Palette/Gray/900'], ['올림', 'Palette/Gray/700'], ['눌림', 'Palette/Gray/600']], use: '상태 4' },
      { name: '랜딩 네비게이션', node: '3343:16575', n: 2, size: '1400 · 1200 × 50', r: 'Full', text: '12 Bold', colors: [['그림 위 선', 'Border/Subtle'], ['흰 화면 선', 'Border/Strong']], use: '그림 위(유리 효과) · 흰 화면 위' },
      { name: '기능 소개 카드', node: '3332:30763', n: 6, size: '385 × 102 · 295 × 80', r: 'Full', text: '18 · 12 Bold, 16 · 12 Medium', colors: [['선', 'Palette/Primary/200'], ['그림자', 'Shadow Color/Feature Card']], use: '기능 3개 × 1920 · 1470' },
      { name: '랜딩 미리보기 (따라 쓰기 + 빈칸)', node: '3332:30966', n: 2, size: '604 × 406 · 462 × 335', r: '–', text: '화면을 줄여 그려 소수 크기', colors: [['노트 그림자', 'Shadow Color/Landing Note'], ['빈칸 그림자', 'Shadow Color/Landing Blank']], use: '1920 · 1470' },
    ],
  },
];
TDS.figmaComponent = (name) => TDS.figmaComponents.reduce((a, g) => a.concat(g.items), []).find((x) => x.name === name);

/* 버튼 상태 색. [바탕, 글자, 선]을 변수 이름으로. 포커스는 모든 종류가 기본 색 + Palette/Primary/300 3px */
TDS.buttonStates = [
  { v: 'primary', set: '버튼', default: ['Palette/Primary/500', 'Palette/Base/White'], hover: ['Palette/Primary/600', 'Palette/Base/White'], pressed: ['Palette/Primary/700', 'Palette/Base/White'], disabled: ['Palette/Gray/200', 'Palette/Gray/500'] },
  { v: 'secondary', set: '버튼', default: ['Palette/Base/White', 'Palette/Gray/900', 'Palette/Gray/300'], hover: ['Palette/Gray/50', 'Palette/Gray/900', 'Palette/Gray/300'], pressed: ['Palette/Gray/100', 'Palette/Gray/900', 'Palette/Gray/300'], disabled: ['Palette/Base/White', 'Palette/Gray/300', 'Palette/Gray/200'] },
  { v: 'tertiary', set: '버튼', default: ['Palette/Primary/50', 'Palette/Primary/600', 'Palette/Primary/100'], hover: ['Palette/Primary/100', 'Palette/Primary/600', 'Palette/Primary/100'], pressed: ['Palette/Primary/200', 'Palette/Primary/700', 'Palette/Primary/200'], disabled: ['Palette/Base/White', 'Palette/Gray/300', 'Palette/Gray/200'] },
  { v: 'text', set: '버튼', default: [null, 'Palette/Gray/600'], hover: ['Palette/Gray/50', 'Palette/Gray/900'], pressed: ['Palette/Gray/100', 'Palette/Gray/900'], disabled: [null, 'Palette/Gray/300'] },
  { v: 'brand', set: '버튼', default: ['Brand/Secondary', 'Palette/Base/White'], hover: ['Palette/Sub/600', 'Palette/Base/White'], pressed: ['Palette/Sub/700', 'Palette/Base/White'], disabled: ['Palette/Gray/200', 'Palette/Gray/500'] },
  { v: 'danger', set: '버튼 · 위험', default: ['Status/Error', 'Palette/Base/White'], hover: ['Palette/Red/600', 'Palette/Base/White'], pressed: ['Palette/Red/700', 'Palette/Base/White'], disabled: ['Palette/Gray/200', 'Palette/Gray/500'] },
  { v: 'danger-outline', set: '버튼 · 위험', default: ['Palette/Base/White', 'Status/Error', 'Status/Error'], hover: ['Palette/Red/50', 'Status/Error', 'Status/Error'], pressed: ['Palette/Red/100', 'Palette/Red/700', 'Palette/Red/700'], disabled: ['Palette/Base/White', 'Palette/Gray/300', 'Palette/Gray/200'] },
];

/* group: Components 사이드바 묶음 — 원본(빙글 디자인 시스템 문서)과 같은 이름 · 순서. 항목이 없는 묶음은 메뉴에 안 보여요 */
TDS.componentGroups = [
  { id: 'actions', title: 'Actions', ko: '액션' },
  { id: 'inputs', title: 'Inputs', ko: '입력' },
  { id: 'selection', title: 'Selection', ko: '선택' },
  { id: 'navigation', title: 'Navigation', ko: '내비게이션' },
  { id: 'feedback', title: 'Feedback', ko: '피드백' },
  { id: 'overlays', title: 'Overlays', ko: '오버레이' },
  { id: 'content', title: 'Content', ko: '콘텐츠' },
  { id: 'layout', title: 'Layout', ko: '레이아웃' },
  { id: 'service', title: 'Service Components', ko: '서비스 컴포넌트' },
];

TDS.codeComponents = [
  {
    id: 'button', name: 'Button', group: 'actions', file: 'Button.tsx', sets: ['버튼', '버튼 · 위험', '버튼/size-12', '랜딩 버튼', '구글 로그인 버튼', '정렬 버튼'],
    summary: '화면의 주요·보조 동작 버튼이에요.',
    props: ['variant: primary · secondary · outline · text · destructive', 'size: sm 40 · md 44 · lg 50', 'loading, icon, disabled'],
    rules: [
      '글자는 Caption/16 SemiBold. 라운드는 16, outline만 Full이에요.',
      'pressed는 색이 진해지고 2px 아래로 내려가요(Figma 버튼 설명).',
      'loading은 색을 그대로 두고 글자 앞에 스피너를 보여 주며 클릭을 막아요(aria-busy).',
      'focus는 Focus/Purple(보라 3px 고리)이에요.',
      '화면을 옮기는 링크를 버튼 모양으로 그릴 때는 buttonClassName({ variant, size })를 써요.',
    ],
    colors: [
      ['primary', 'bg-brand text-white', 'bg-orange-700', 'bg-brand-dark', 'bg-gray-250'],
      ['secondary', 'bg-default border-strong text-primary', 'bg-subtle', '--border-color-default 바탕', 'border-default text-disabled'],
      ['outline', 'bg-default border-brand-outline text-primary', 'bg-brand-outline-light', 'border-brand-dark bg-brand-outline-light', 'border-default text-disabled'],
      ['text', 'text-secondary', 'text-primary', 'text-primary', 'text-disabled'],
      ['destructive', 'bg-error text-white', '–', '–', 'bg-gray-250'],
    ],
    a11y: ['포커스는 보라 3px 고리(ring-3 ring-accent)예요', 'loading 동안 aria-busy를 주고 누르지 못하게 막아요', '아이콘만 있는 버튼은 없어요. 높이 40 · 44 · 50'],
    open: [['디자인 결정', 'primary · danger 바탕 위 흰 글자 대비(DS-11 · DS-13)'], ['디자인 결정', '색을 팔레트에 바로 이은 것을 역할 변수로 바꿀지(DS-23)'], ['디자인 결정', '불러오는 중(loading) 모습 — Figma 버튼에는 없고 코드에는 있어요'], ['코드 반영', '종류를 primary · secondary · tertiary · text · brand · danger · danger-outline으로, 라운드를 크기별 8 · 10 · 12로 바꾸기']],
  },
  {
    id: 'more-button', name: 'MoreButton', group: 'actions', file: 'MoreButton.tsx', sets: [],
    summary: '⋯ 버튼이에요. DropdownMenu의 기본 열기 버튼이에요.',
    props: ['aria-label 필수', '열린 상태는 aria-expanded'],
    a11y: ['aria-label이 꼭 있어야 해요(글자 없는 버튼)', 'DropdownMenu 열기 버튼으로 쓰면 열린 상태를 aria-expanded로 알려요', '포커스는 보라 3px 고리'],
    open: [['화면에서 확인', '2사이클 자료 카드는 더보기(⋯) 대신 휴지통 아이콘을 써요. 남은 쓰임이 있는지'], ['코드 반영', '쓰는 곳이 없어지면 지우기']],
  },
  {
    id: 'input', name: 'Input', group: 'inputs', file: 'Input.tsx', sets: ['입력 칸', '회차 수정'],
    summary: '한 줄 글자 입력 칸이에요.',
    props: ['size: md 48 · lg 64', 'label, error, helperText', 'maxLength + showCount(n/max)'],
    rules: ['오류·도움말은 aria-describedby로 입력 칸에 이어요.'],
    a11y: ['오류 · 도움말을 aria-describedby로 입력 칸에 이어요', '라벨(label)을 입력 칸과 묶어요'],
    open: [['디자인 결정', '포커스 · 오류 상태 — Figma 입력 칸은 변형이 하나예요'], ['코드 반영', '높이 40 · Radius/8 · 좌우 12로 바꾸기(지금 48 · 64)']],
  },
  {
    id: 'dropdown-menu', name: 'DropdownMenu', group: 'inputs', file: 'DropdownMenu.tsx', sets: ['메뉴 항목', '정렬 버튼'],
    summary: '⋯ 버튼이나 정렬 버튼을 누르면 뜨는 메뉴예요.',
    props: ['items: { label, onSelect, destructive?, selected?, icon?, dividerBefore? }[]', 'type: action(기본) · radio', 'label, renderTrigger, align, menuClassName'],
    rules: [
      'Enter·Space·↓로 열고, ↑↓·Home·End로 옮기고, Enter로 골라요.',
      'ESC는 닫고 열기 버튼으로 포커스를 돌려줘요. Tab·밖 클릭은 닫아요.',
      '아이콘이 있으면 폭 220·높이 44·아이콘 16px이에요.',
      '알려진 한계: portal 없이 떠서 overflow-hidden 부모 안에서는 잘려요.',
    ],
    a11y: ['Enter · Space · ↓로 열고 ↑↓ · Home · End로 옮겨요', 'ESC로 닫으면 열기 버튼으로 포커스가 돌아가요', '고르는 메뉴(radio)는 선택한 항목에 체크를 보여요'],
    open: [['디자인 결정', '펼친 정렬 메뉴 · 사용자 메뉴를 컴포넌트로 등록할지(지금은 메뉴 항목과 화면에만 있어요)'], ['코드 반영', 'portal로 띄워 overflow-hidden 부모 안에서 잘리는 문제 고치기']],
  },
  {
    id: 'chip', name: 'Chip', group: 'selection', file: 'Chip.tsx', sets: ['버튼/round 12', '버튼/round 10'],
    summary: '학습 단계를 보여 주는 칩이에요. 누를 수 없어요.',
    props: ['tone: idle 회색 · current 주황 테두리 · done 주황 바탕·체크', 'statusLabel: 스크린리더에 함께 읽힘'],
    a11y: ['statusLabel(시작 전 · 진행 중 · 완료)을 스크린 리더가 함께 읽어요', '누를 수 없는 표시라 버튼 역할이 없어요'],
    open: [['디자인 결정', '이름 — "버튼/round 12"는 누르는 버튼과 단계 칩 가운데 무엇인지 이름으로 알기 어려워요(DS-25)'], ['디자인 결정', '시작 전 칩의 글자 대비 4.23:1(DS-14)'], ['코드 반영', '완료 · 진행 중 색을 Brand/Secondary로 바꾸기']],
  },
  {
    id: 'dialog', name: 'Dialog', group: 'feedback', file: 'Dialog.tsx · dialog-store.ts · DialogHost.tsx', sets: ['모달', '자료 넣기 나가기 확인', '탈퇴 안내', '탈퇴 이유와 동의'],
    summary: '확인을 받는 창이에요. 선언형 Dialog와 함수형 dialog()가 있어요.',
    props: ['open · onOpenChange, title, description, icon', 'confirmLabel, onConfirm, onCancelClick, destructive, confirmLoading', "dialog({ title, … }) → Promise<boolean>. <DialogHost />는 App에 한 번"],
    rules: [
      '열면 첫 버튼(취소)에 포커스가 가고, 포커스는 창 안에 갇혀요.',
      'ESC·취소·뒤 배경 클릭으로 닫혀요. confirmLoading 동안은 닫히지 않아요.',
      '그림자는 0 12px 40px 12%, 뒤 배경은 검정 60%와 흐림 10px이에요.',
    ],
    a11y: ['열면 첫 버튼(취소)에 포커스가 가고 창 안에 갇혀요', 'ESC · 취소 · 뒤 배경 클릭으로 닫혀요. 확인 중에는 닫히지 않아요', '제목 · 설명을 창 이름 · 설명으로 이어요'],
    open: [['디자인 결정', '모달에는 그림자가 없고 설정 창에는 있어요. 기준을 정할지(DS-22)'], ['코드 반영', '라운드 16 · 여백 32 · 간격 24, 뒤 막 Overlay/Backdrop(#1A1A1A 40%)으로 바꾸기']],
  },
  {
    id: 'toast', name: 'Toast', group: 'feedback', file: 'toast-store.ts · Toast.tsx', sets: ['스낵바'],
    summary: '잠깐 떴다 사라지는 알림이에요. 2사이클 Figma 이름은 스낵바예요.',
    props: ['toast({ message, warning?, action?, duration? })', '기본 3초, action이 있으면 5초', '화면 아래에서 60px'],
    rules: [
      '마우스를 올리거나 포커스가 있으면 시간이 멈춰요.',
      'action 버튼은 한 번 누르면 토스트를 닫아요. 한꺼번에 3개까지 쌓여요.',
      '모달 Dialog가 열려 있으면 그 안으로 옮겨 그려요.',
    ],
    a11y: ['마우스를 올리거나 포커스가 있으면 사라지는 시간이 멈춰요', 'action 버튼은 보라 3px 포커스 고리', '알림 묶음에 role="status" · aria-live="polite"를 줘서 스크린 리더가 읽어요'],
    open: [['디자인 결정', '경고 스낵바의 흰 글자 대비 3.91:1(DS-13)'], ['디자인 결정', '되돌리기가 있을 때 보이는 시간 — Figma에는 3초만 적혀 있어요'], ['코드 반영', '위치를 오른쪽 위로, 안내 색을 Brand/Secondary로 바꾸고 그림자 빼기']],
  },
  {
    id: 'loading-indicator', name: 'LoadingIndicator', group: 'feedback', file: 'LoadingIndicator.tsx', sets: [],
    summary: '키캡 칸 4개가 차례로 눌리는 로딩 표시예요.',
    props: ['label: 스크린리더 문구', 'role="status"'],
    rules: ['4단계 색이 0.667초마다 돌아요(animate-keypress).'],
    a11y: ['role="status"와 label로 불러오는 중임을 알려요', '움직임 줄이기 설정이면 애니메이션을 멈춰요(motion-reduce)'],
    open: [['디자인 결정', '2사이클 Figma에는 키캡 로딩 컴포넌트가 없고 "아이콘/로딩"만 있어요. 무엇을 쓸지']],
  },
  {
    id: 'progress-bar', name: 'ProgressBar', group: 'feedback', file: 'ProgressBar.tsx', sets: ['진행 막대', '진행 원'],
    summary: '어디까지 했는지 채워서 보여 주는 막대예요.',
    props: ['value, max, label', 'role="progressbar"'],
    a11y: ['role="progressbar"와 value · max · label을 줘요'],
    open: [['디자인 결정', '학습 화면의 문단별 진행 칸을 컴포넌트로 등록할지'], ['코드 반영', '채움 색을 Brand/Primary로 바꾸기(높이 6은 이미 같아요)']],
  },
  {
    id: 'state-view', name: 'StateView', group: 'feedback', file: 'StateView.tsx', sets: [],
    summary: '빈 화면과 불러오기 실패 화면의 가운데 묶음이에요.',
    props: ['icon, title, description?, action?'],
    rules: ['아이콘·글·버튼 사이 24px, 제목과 설명 사이 8px이에요.', '오류면 role="alert"를 넘겨요.'],
    a11y: ['오류일 때 role="alert"를 넘겨요'],
    open: [['디자인 결정', '빈 화면 · 오류 화면 묶음을 컴포넌트로 등록할지 — 지금은 화면(1.1-2 · 1.1-7 · 3.3-1)에만 있어요']],
  },
  {
    id: 'header', name: 'Header', group: 'navigation', file: 'Header.tsx', sets: ['header', '랜딩 네비게이션'],
    summary: '화면 맨 위 머리예요.',
    props: ['tabs: { key, label, href, icon?, active? }[]', 'loggedIn, homeHref, onLoginClick, onLogoutClick', 'trailing: 학습 단계 탭 자리, renderLink'],
    rules: ['높이는 80이에요.', '지금 탭 밑줄은 aria-current="page"로 그려요.'],
    a11y: ['지금 탭은 aria-current="page"', '로그인 · 로그아웃 버튼 포커스는 보라 3px 고리'],
    open: [['디자인 결정', '상태 이름 8종 정리(DS-25)'], ['코드 반영', '높이를 80에서 56으로, 왼쪽 사이드바 구조로 바꾸기']],
  },
  {
    id: 'tutorial-overlay', name: 'TutorialOverlay', group: 'overlays', file: 'TutorialOverlay.tsx', sets: [],
    summary: '처음 들어온 사람에게 화면 요소를 차례로 짚어 주는 안내 덮개예요.',
    props: ['open, steps: { target, title, description, placement, align? }[]', 'actionLabel, actionTarget, onClose, label'],
    rules: [
      '화면을 검정 30%로 덮고 강조할 요소 자리에 주황 2px 테두리를 둘러요.',
      '안내 카드는 번호 차례로 아래에서 떠올라요(animate-tutorial-rise).',
      '아무 키를 떼거나 아무 곳 클릭이 끝날 때 닫혀요.',
    ],
    a11y: ['라벨(label)로 안내 덮개 이름을 줘요', '아무 키나 클릭으로 닫혀요', '열면 시작 버튼에 포커스가 가요(포커스 고리는 키보드로 열 때만 보여요)', 'role="dialog" · aria-modal과 설명(aria-describedby)을 줘요'],
    open: [['디자인 결정', '회차 나누기 가이드(3.2-1 ~ 3.2-4)를 컴포넌트로 등록할지'], ['코드 반영', '가이드 뒤 막을 Overlay/Backdrop으로 바꾸기']],
  },
  {
    id: 'icon-component', name: 'Icon', group: 'content', file: 'Icon.tsx', sets: [], figmaNote: '아이콘은 컴포넌트 페이지가 아니라 아이콘/에셋 페이지에 24개가 있어요. Foundations › Icon에서 봐요.',
    summary: '한 색 SVG 아이콘을 글자 색으로 칠해 그려요. 장식용(aria-hidden)이에요.',
    props: ['src: shared/assets/icon-*.svg', 'className: 크기 size-*, 색 text-*'],
    rules: ['크기는 size-* 클래스로 그때그때 줘요.'],
    a11y: ['장식용이라 aria-hidden이에요. 뜻이 있는 아이콘은 옆에 글자를 둬요'],
    open: [['디자인 결정', '크기 · 이름이 다른 아이콘 4개 정리(DS-10)'], ['코드 반영', '2사이클 아이콘 24개로 바꾸기. 지금 코드는 1사이클 아이콘 20개']],
  },
  {
    id: 'file-icon-cluster', name: 'FileIconCluster', group: 'content', file: 'FileIconCluster.tsx', sets: [],
    summary: '파일 아이콘 세 개 묶음이에요. 끌어다 놓기 덮개와 조회 실패에서 써요.',
    props: ['props 없음. 글자 색을 따라요'],
    a11y: ['장식용 그림이에요'],
    open: [['화면에서 확인', '2사이클 화면에서 이 그림을 쓰는지 확인 못 했어요']],
  },
  {
    id: 'infinite-scroll', name: 'InfiniteScrollTrigger', group: 'layout', file: 'InfiniteScrollTrigger.tsx', sets: [],
    summary: '목록 끝에 두면 다음 페이지를 받아 와요.',
    props: ['hasNextPage, isFetchingNextPage, fetchNextPage, isFetchNextPageError', 'rootMargin(기본 200px)'],
    rules: ['받는 동안 LoadingIndicator를 보여 줘요. 실패하면 "더 불러오지 못했어요"와 다시 시도 버튼이에요.'],
    a11y: ['받는 동안 LoadingIndicator(role="status")를 보여 줘요', '실패하면 다시 시도 버튼을 보여 줘요'],
    open: [['화면에서 확인', '2사이클 내 자료 화면의 목록 이어 받기 모습은 확인 못 했어요']],
  },
];

/* 서비스 컴포넌트 — 한 기능 화면에서만 쓰는 묶음(원본의 Service Components 자리). 코드는 features/ · pages/ 아래에 있어요 */
TDS.serviceComponents = [
  {
    id: 'svc-material-card', name: 'Material Card', ko: '자료 카드', group: 'service',
    file: 'pages/home/components/MaterialCard.tsx · MaterialCardItem.tsx · MaterialSortMenu.tsx', sets: ['자료 카드', '내 자료 제목 줄', '진행 막대'],
    summary: '"내 자료" 목록의 카드예요. 제목과 진행 상태를 보여요.',
    open: [['디자인 결정', '처리 중(3.10:1) · 처리 실패(3.91:1) 글자 대비(DS-12 · DS-13)'], ['코드 반영', '384 × 222 · Radius/16 카드와 휴지통 삭제로 바꾸기']],
  },
  {
    id: 'svc-upload', name: 'Upload', ko: '자료 넣기', group: 'service',
    file: 'features/upload/components/FileDropzone.tsx · FileList.tsx · PasteTextField.tsx · UploadBottomBar.tsx · FileDragOverlay.tsx · FileCheckAlert.tsx', sets: ['업로드 영역', '넣는 방법 토글', '입력 칸', '파일 더 넣기 줄', '자료 넣기 나가기 확인'],
    summary: '파일을 끌어 놓거나 고르고, 글을 붙여 넣어 자료를 만드는 묶음이에요.',
    open: [['디자인 결정', '끌어 놓는 중 · 오류 모습 — 업로드 영역은 변형이 하나예요'], ['코드 반영', '방법 토글 · 파일 더 넣기 줄 반영']],
  },
  {
    id: 'svc-section-split', name: 'Section Split', ko: '회차 나누기', group: 'service',
    file: 'features/section-split/components/SectionCard.tsx · DraftReview.tsx · ContentEditor.tsx · TitleEditor.tsx · SplitProgress.tsx', sets: ['1회차 구분선', 'n회차 구분선', '여기서 나누기', '회차 수정', '문단 수정'],
    summary: '자료를 회차로 나누고 제목 · 본문을 고치는 묶음이에요.',
    open: [['디자인 결정', '나누기 버튼 글자 10px의 대비(DS-11 · DS-13)'], ['코드 반영', '회차 카드 목록을 본문 위 구분선 방식으로 바꾸기']],
  },
  {
    id: 'svc-transcription', name: 'Transcription', ko: '필사', group: 'service',
    file: 'features/transcription/components/TraceCard.tsx · BlankText.tsx · RecallInput.tsx · StepIndicator.tsx · TraceProgressBar.tsx', sets: ['회차 카드', '따라쓰기 단계', '빈칸 단계', '빈칸', '힌트 버튼', '힌트 말풍선', '이동 버튼', '단축키 안내', '진행 원'],
    summary: '따라 쓰기 · 빈칸 화면의 필사 카드와 입력 칸이에요.',
    open: [['디자인 결정', '정답 · 오답 빛의 효과 스타일을 하나로 정리(DS-16)'], ['디자인 결정', '단계 버튼 · 힌트 말풍선의 흰 글자 대비(DS-11)'], ['코드 반영', '빈칸 상태 5종과 단계 버튼 반영']],
  },
];
