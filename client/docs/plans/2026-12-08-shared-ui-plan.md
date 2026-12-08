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

- destructive 버튼: 빨간 버튼에 주황 이너쉐도우가 붙어 있고, hover·pressed 색이 없다. 지금은 색을 그대로 두고 눌림 이동만 넣었다.
- outline pressed 테두리 `#D9690A`가 변수가 아니다. `brand-dark`(`#D9680A`)를 썼다.
- 입력 칸: 컴포넌트는 48·`rounded-15`, 닉네임 변경 모달 안의 입력 칸은 52·`rounded-12`다. 컴포넌트 값을 썼다.
- 설정 모달의 "버튼 · secondary S"는 높이 36인데 컴포넌트 sm은 40이다. 컴포넌트 값을 썼다.
- 입력 칸 위 라벨은 화면을 따른다: md는 자료 넣기 "자료 이름"(Caption/16 SemiBold), lg는 시작하기 "닉네임"(Title/20 Bold), 입력 칸과 12px 간격. 오류 상태에서 포커스하면 오류 테두리를 유지하고, 비활성 입력 칸(1차 화면에는 없음)은 Background/Subtle 배경으로 둔다. 디자이너 확인 없이 코드에서 정했다(2026-12-08).
- Toast: 액션 버튼("되돌리기") 모양과 화면 위치가 없다. 주황 글자 버튼, 화면 아래 가운데 40px로 두었다. 두 줄이 되면 모서리가 너무 둥글 수 있다.
- 로딩 인디케이터: Figma의 4단계 색 변형(단계=1~4)을 0.667초마다 차례로 바꾸고, 키캡 눌림 모션을 함께 반복한다. 4단계 순환은 Jerry가 의도한 동작으로 확인했다(2026-12-08). 동작 줄이기 설정에서는 둘 다 멈춘다.
- 진행 막대: 컴포넌트에는 트랙이 없고, 파운데이션 예시에는 회색(`#EEEEEE`) 트랙이 있다. 트랙을 넣었다.
- Header: 로고 위치(왼쪽 165)와 프로필 위치(오른쪽 약 213)가 좌우 대칭이 아니다. 가운데 1590 폭 안에 두었다.
- DropdownMenu 항목 높이가 42px로 터치 기준 44px보다 조금 작다(웹앱 사이클에서 확인).

## 검증 방법

- `client/`에서 `pnpm verify`
- 로컬에서 `/?preview=ui`를 열어 상태별·키보드 조작 확인

## 진행 로그

- 2026-12-08: plan 작성. 1사이클은 웹만, 웹앱은 최종 사이클(Jerry 확인).
- 2026-12-08: Jerry가 컴포넌트 페이지 링크를 주어 컴포넌트 세트(143:678 등)를 읽음. Button·Input을 Figma 값으로 다시 맞추고, 스피너·로고·아이콘을 Figma에서 SVG로 내보냄. 전체 컴포넌트 구현, `pnpm verify` 통과(테스트 38개). 리뷰 지적(로딩 칸 투명도, 터치에서 토스트가 안 닫힘, Dialog 위 토스트를 누를 수 없음 등) 반영.
