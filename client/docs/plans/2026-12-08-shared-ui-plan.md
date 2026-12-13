# 공통 UI 컴포넌트 (shared/ui)

- 상태: 진행 중
- 담당: Jerry
- 관련: [이슈 #62](https://github.com/DDD-Community/DDD_14_TTADAK/issues/62), [client-ui-components](../specs/client-ui-components.md), [client-design-system](../specs/client-design-system.md)

## 목표

여러 화면이 함께 쓰는 컴포넌트를 `src/shared/ui/`에 Figma 값대로 만든다. 구현된 결과와 규칙은 [client-ui-components](../specs/client-ui-components.md)에 있다. 이 plan에는 남은 확인 사항만 둔다.

## 범위 밖

- Google 버튼, 체크박스, 카드류, 탭, 칩: 각 페이지 이슈에서 만든다.
- 라우터 연결: Header의 `renderLink`와 미리보기 페이지 진입은 #61(PR #91)이 머지된 뒤 바꾼다.
- 모바일 웹앱 전용 모양(바텀 시트 메뉴·Dialog 등): 1사이클은 웹만이고 웹앱은 최종 사이클이라 그때 한다.

## 단계

- [x] 1. 토큰: 그림자·애니메이션·`brand-pale` 추가
- [x] 2. Button, Input (Figma 컴포넌트 세트 값)
- [x] 3. Dialog, Toast
- [x] 4. DropdownMenu, MoreButton, LoadingIndicator, ProgressBar
- [x] 5. Header (로그인 전·후)
- [x] 6. 테스트, 미리보기 페이지, `pnpm verify`, 브라우저 확인(데스크톱·390px), 서브에이전트 리뷰
- [ ] 7. 디자이너 확인 사항 반영 후 이 plan 삭제

## 디자이너 확인 사항

Figma에 없거나 Figma 안에서 값이 달라서 코드가 고른 것이다.

- destructive 버튼: 탈퇴 화면은 1사이클에서 빠졌지만 "3.2.8 이 회차 빼기" 확인 창에 빨간 버튼이 있어 남긴다. hover·pressed 색은 디자이너가 필요할 때 정해 주기로 했다(12/9). 이너쉐도우는 모든 버튼에서 뺐다.
- outline pressed 테두리 `#D9690A`가 변수가 아니다. `brand-dark`(`#D9680A`)를 썼다.
- 입력 칸: 컴포넌트는 48·`rounded-15`, 닉네임 변경 모달 안의 입력 칸은 52·`rounded-12`다. 컴포넌트 값을 썼다.
- 설정 모달의 "버튼 · secondary S"는 높이 36인데 컴포넌트 sm은 40이다. 컴포넌트 값을 썼다.
- 입력 칸 위 라벨은 화면을 따른다: md는 자료 넣기 "자료 이름"(Caption/16 SemiBold), lg는 시작하기 "닉네임"(Title/20 Bold), 입력 칸과 12px 간격. 오류 상태에서 포커스하면 오류 테두리를 유지하고, 비활성 입력 칸(1차 화면에는 없음)은 Background/Subtle 배경으로 둔다. 디자이너 확인 없이 코드에서 정했다(2026-12-08).
- Toast: 12/8 수정으로 검정 토스트가 빠지고 경고(빨강)·안내(주황)·안내 · 되돌리기(1473:6768)가 됐다. 위치는 화면 아래 가운데 60px(디자이너 답변 12/9). 두 줄이 되면 모서리가 너무 둥글 수 있다.
- 로딩 인디케이터: Figma의 4단계 색 변형(단계=1~4)을 0.667초마다 차례로 바꾸고, 키캡 눌림 모션을 함께 반복한다. 4단계 순환은 Jerry가 의도한 동작으로 확인했다(2026-12-08). 동작 줄이기 설정에서는 둘 다 멈춘다.
- 진행 막대: 컴포넌트에는 트랙이 없고, 파운데이션 예시에는 회색(`#EEEEEE`) 트랙이 있다. 트랙을 넣었다.
- Header: 12/8 수정으로 심볼+워드마크 로고, 로그인 후 오른쪽은 프로필 대신 로그아웃 버튼이 됐다. 좌우 여백은 165(디자이너 답변 12/9). 학습 단계 탭(따라쓰기·빈칸·백지)은 `trailing` 자리에 화면에서 넣는다.
- 아이콘: 12/9 디자이너 정리본(tadak_assets_1209)의 SVG로 바꿨다. 한 색 아이콘은 `Icon`(마스크 + currentColor)으로 그려 색을 클래스로 준다. PNG 일러스트는 쓰는 화면 이슈에서 넣는다.
- DropdownMenu 항목 높이가 42px로 터치 기준 44px보다 조금 작다(웹앱 사이클에서 확인).

## 검증 방법

- `client/`에서 `pnpm verify`
- 로컬에서 `/?preview=ui`를 열어 상태별·키보드 조작 확인

## 진행 로그

- 2026-12-08: plan 작성. 1사이클은 웹만, 웹앱은 최종 사이클(Jerry 확인).
- 2026-12-08: Jerry가 컴포넌트 페이지 링크를 주어 컴포넌트 세트(143:678 등)를 읽음. Button·Input을 Figma 값으로 다시 맞추고, 스피너·로고·아이콘을 Figma에서 SVG로 내보냄. 전체 컴포넌트 구현, `pnpm verify` 통과(테스트 38개). 리뷰 지적(로딩 칸 투명도, 터치에서 토스트가 안 닫힘, Dialog 위 토스트를 누를 수 없음 등) 반영.
- 2026-12-09: 12/8 회의 디자인 수정과 디자이너 답변 반영. 버튼 이너쉐도우 제거, 토스트(경고·안내·되돌리기, 아래 60px), 헤더(새 로고, 로그아웃 버튼, 여백 165), 아이콘 정리본 교체, `Icon` 추가.
- 2026-12-09: PR #94 리뷰(hayoiii) 반영. 전역 `dialog()`·`DialogHost`, Header `tabs` 배열과 `aria-current` 밑줄, DropdownMenu `type`·`menuClassName`, loading 버튼 Enter 재제출 테스트. 메뉴 잘림은 알려진 한계로 문서화.
