# Client 공통 UI 컴포넌트

`src/shared/ui/`의 공용 컴포넌트다. 여러 화면이 함께 쓰는 것만 둔다. 한 화면에서만 쓰는 부품(Google 버튼, 체크박스, 카드, 탭, 칩)은 그 페이지에서 만든다. 색·크기 기준은 [client-design-system](client-design-system.md)에서 이어지는 문서를 따른다.

## 기준

- 값의 출처는 Figma 파일의 `컴포넌트` 페이지(컴포넌트 세트)다. 컴포넌트 세트에 없는 Dialog·DropdownMenu는 `1사이클 UI 최종` 화면에 놓인 값을 따른다.
- 아이콘·로고는 디자이너가 정리한 SVG를 `src/shared/assets/`에 두고 쓴다. 한 색 아이콘은 `Icon`으로 그려 색을 클래스로 주고, 로고는 `<img>`로 쓴다. 직접 그리거나 바꾸지 않는다.
- 1사이클은 데스크톱 웹만 낸다. 모바일 웹앱(PWA)은 최종 사이클에 같은 코드로 낼 예정이라, 지금부터 크기를 고정 폭 대신 `max-w-*`로 잡고 hover에만 기대지 않는다(Tailwind v4 `hover:`는 hover 가능한 기기에서만 켜진다).
- 모든 컴포넌트는 키보드로 조작할 수 있고, focus는 Figma 효과 `Focus/Purple`(`ring-3 ring-accent`)로 보인다.

## 목록

| 컴포넌트                | 파일                                | Figma                                                                          | 쓰는 법                                                                                                                                                                                                                                                                  |
| ----------------------- | ----------------------------------- | ------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `Button`                | `Button.tsx`                        | 버튼 (143:678)                                                                 | `variant` primary·secondary·outline·text·destructive, `size` sm 40·md 44·lg 50, `loading`, `icon`, `disabled`                                                                                                                                                            |
| `Input`                 | `Input.tsx`                         | 입력 칸/한 줄 (730:2606), 계정/닉네임 입력창 (730:2615)                        | `size` md 48·lg 64, `label`, `error`, `helperText`, `maxLength`+`showCount`(n/max). 오류·도움말은 `aria-describedby`로 연결                                                                                                                                              |
| `Dialog`                | `Dialog.tsx`                        | 확인 모달 (1165:14508)                                                         | 선언형. `open`·`onOpenChange`, `title`, `description`, `icon`(제목 위 원형 아이콘 자리, 색은 쓰는 곳), `children`, `confirmLabel`, `onConfirm`, `onCancelClick`(취소 버튼만 ESC·배경 클릭과 다르게 처리), `destructive`, `confirmLoading`. 입력 칸이 들어가는 창에 쓴다  |
| `dialog`, `DialogHost`  | `dialog-store.ts`, `DialogHost.tsx` | 확인 모달                                                                      | `dialog({ title, description?, icon?, confirmLabel, destructive?, onConfirm?, onCancel? })` → `Promise<boolean>`. `onConfirm`이 Promise면 로딩, 실패하면 열어 둔다. 한 번에 하나. `<DialogHost />`는 `App`에 한 번 있다                                                  |
| `toast`, `Toaster`      | `toast-store.ts`, `Toast.tsx`       | 토스트 (1473:6768)                                                             | `toast({ message, warning?, action?, duration? })`. 경고 빨강·안내 주황, action이면 체크 아이콘·구분선. 아래에서 60px. 기본 3초, action이면 5초                                                                                                                          |
| `DropdownMenu`          | `DropdownMenu.tsx`                  | 더보기 메뉴 (1165:9918), 정렬 메뉴 (1165:14968), 회차 카드 ⋯ 메뉴 (1464:17242) | `items: { label, onSelect, destructive?, selected?, icon?, dividerBefore? }[]` (아이콘이 있으면 폭 220·높이 44·16px), `type` action(기본)·radio, `label`, `renderTrigger`, `align`, `menuClassName`. 기본 열기 버튼은 `MoreButton`                                       |
| `Chip`                  | `Chip.tsx`                          | 진행 (241:4527) 시작 전·진행 중·완료                                           | 학습 단계 칩(따라쓰기·빈칸·백지). `tone`: idle 회색, current 주황 테두리(inset ring), done 주황 바탕·체크. `statusLabel`을 스크린리더에 함께 읽힘. 누를 수 없음                                                                                                          |
| `MoreButton`            | `MoreButton.tsx`                    | 더보기 버튼 (143:717)                                                          | ⋯ 버튼. `aria-label` 필수. 열린 상태는 `aria-expanded`                                                                                                                                                                                                                   |
| `LoadingIndicator`      | `LoadingIndicator.tsx`              | 로딩 인디케이터 (731:2744)                                                     | `label`(스크린리더 문구). `role="status"`. 4단계 색이 0.667초마다 순환                                                                                                                                                                                                   |
| `Icon`                  | `Icon.tsx`                          | 아이콘/에셋 (386:8160)                                                         | `src`(`shared/assets/icon-*.svg`), `className`(크기 `size-*`, 색 `text-*`). 마스크로 currentColor를 칠한다. 장식용(`aria-hidden`)                                                                                                                                        |
| `ProgressBar`           | `ProgressBar.tsx`                   | 자료 올리기 / 진행 막대 채움 (681:381)                                         | `value`, `max`, `label`. `role="progressbar"`                                                                                                                                                                                                                            |
| `Header`                | `Header.tsx`                        | 헤더/기본 (753:1793)                                                           | `tabs: { key, label, href, icon?, active? }[]`(보일 탭은 밖에서 정함), `loggedIn`, `homeHref`(로고 링크, 기본 `/`. 로그인한 화면은 `/home`), `onLoginClick`, `onLogoutClick`, `trailing`(학습 단계 탭 자리), `renderLink`. 지금 탭 밑줄은 `aria-current="page"`로 그린다 |
| `InfiniteScrollTrigger` | `InfiniteScrollTrigger.tsx`         | -                                                                              | 목록 끝에 둔다. `useInfiniteQuery` 결과를 그대로 넘긴다(`hasNextPage`, `isFetchingNextPage`, `fetchNextPage`, `isFetchNextPageError`), `rootMargin`(기본 `200px`). 받는 동안 `LoadingIndicator`, 다음 페이지가 없으면 그리지 않는다                                      |
| `StateView`             | `StateView.tsx`                     | 내 자료 빈 화면·조회 실패                                                      | `icon`, `title`, `description?`, `action?`. 남은 높이의 가운데에 쌓는다(아이콘·글·버튼 사이 24px, 제목과 설명 사이 8px). 부모가 `flex flex-col`이어야 한다. 오류면 `role="alert"`를 넘긴다                                                                               |
| `FileIconCluster`       | `FileIconCluster.tsx`               | 파일 아이콘 (166×84)                                                           | props 없음. 파일 아이콘 세 개, 글자 색을 따른다. 끌어다 놓기 덮개와 조회 실패에서 쓴다                                                                                                                                                                                   |
| `TutorialOverlay`       | `TutorialOverlay.tsx`               | 4.1.1 따라쓰기_튜토리얼 (4.2.1 빈칸·0.2.2.1.1 체험 튜토리얼과 같은 구조)       | `open`, `steps: { target, title, description, placement, align? }[]`(번호는 차례대로 1부터), `actionLabel`(가운데 버튼), `actionTarget`(버튼을 가운데에 놓을 요소), `onClose`, `label`. 본 적이 있는지는 `shared/lib/tutorialSeen`으로 남긴다                            |

## 동작 규칙

- `buttonClassName({ variant, size })`(`button-class.ts`): 화면을 옮기는 링크(`Link`)를 버튼 모양으로 그릴 때 쓴다. 그래서 hover·pressed는 `:enabled` 대신 `:not(:disabled)`에 건다.

- Dialog: 열면 첫 버튼(취소)에 포커스가 가고, 포커스는 창 안에 갇힌다. ESC·취소·뒤 배경 클릭으로 닫힌다. `confirmLoading` 동안은 닫히지 않는다. 열려 있는 동안 뒤 화면은 스크롤되지 않는다(`index.css`).
- Toast: 마우스를 올리거나(터치 제외) 포커스가 있으면 시간이 멈춘다. action 버튼은 한 번 누르면 토스트를 닫는다. 모달 Dialog가 열려 있으면 그 안으로 옮겨 그린다(밖은 inert라 누를 수 없기 때문). 한꺼번에 3개까지 쌓인다.
- DropdownMenu: Enter·Space·↓로 열고, ↑↓·Home·End로 옮기고, Enter로 고른다. ESC는 닫고 열기 버튼으로 포커스를 돌려준다. Tab·밖 클릭은 닫는다. `type="radio"`면 `menuitemradio`다. 알려진 한계: portal 없이 absolute로 떠서 `overflow-hidden` 부모 안에서는 잘린다.
- Button `loading`: 색은 그대로 두고 Figma 스피너를 보여 주며 클릭을 막는다(`aria-busy`). form 안 submit 버튼이면 Enter로 다시 제출되지 않는다(테스트로 확인).
- InfiniteScrollTrigger: `shared/lib/use-intersection`(IntersectionObserver)으로 본다. 받는 동안 관찰을 멈췄다가 끝나면 다시 켜서, 한 페이지가 화면보다 짧아 계속 보이고 있으면 바로 다음 페이지를 받는다. 다음 페이지 받기가 실패하면(`isFetchNextPageError`) 관찰을 멈추고 "더 불러오지 못했어요" + 다시 시도 버튼을 보여 준다(실패한 요청을 되풀이하지 않게). 테스트에서는 `src/test/intersection-observer.ts`의 `intersect()`로 보이게 한다.
- TutorialOverlay: 화면을 검정 30%로 덮고 `target()` 요소 자리를 좌우 20·위아래 12 넓혀 뚫은 뒤 주황 2px 테두리를 두른다. 안내 카드는 강조 칸 옆 20에 두고 화면 밖으로 나가지 않게 당긴다. 768px보다 좁으면 카드를 화면 위에 차례로 쌓는다. 넓은 화면에서 카드가 앞 카드와 겹치면(강조 칸이 카드보다 낮게 붙어 있을 때) 앞 카드 아래 20으로 내리고, 밀려 쌓인 묶음이 시작 버튼이나 화면 아래에 닿으면 묶음을 통째로 올린다(`translate`, 떠오르기 `transform`과 따로). 누르고 있어 반복되는 키는 막기만 하고 닫지 않는다(Enter 반복이 시작 버튼을 눌러 여러 쪽 안내를 넘기지 않게). 카드 크기만 바뀌는 경우(늦은 웹폰트 등)는 다시 재지 않는다. 자리는 창 크기·스크롤·요소 크기가 바뀌면 다시 잰다. 아무 키를 뗄 때(누를 때 캡처 단계에서 막아 뒤로 넘기지 않음)나 아무 곳 클릭이 끝날 때 `onClose`. 누르는 중에 닫으면 한글 조합이나 클릭이 뒤 화면으로 가기 때문이다. 수식 키만 누르면 닫지 않고, Cmd·Ctrl·Alt 조합과 F 키는 막지 않고 바로 닫는다. 안내 카드는 번호 차례로(150ms부터 150ms 간격) 아래에서 떠오르고 시작 버튼은 모든 카드 다음에 떠오른다(`animate-tutorial-rise`). 강조할 요소가 없어 빠진 단계가 있어도 남은 카드는 번호 차례를 쓴다. 동작 줄이기를 켜면 바로 보인다. 안내 카드 목록은 대화 상자의 설명(`aria-describedby`)이다. 열면 가운데 버튼에 포커스를 두고, 닫은 뒤 포커스는 쓰는 쪽이 옮긴다.
- 다른 자리의 색 토큰을 써야 할 때(secondary pressed 배경이 Figma `Border/Default`인 경우 등)는 `bg-(--border-color-default)`처럼 CSS 변수로 가져온다. 값을 직접 쓰지 않는다.

## 확인용 페이지

로컬(`VITE_APP_ENV=local`)에서 `/?preview=ui`로 모든 상태를 볼 수 있다(`src/pages/ui-preview/`). prod 빌드에는 들어가지 않는다. 라우터가 들어오면 개발 전용 라우트로 옮긴다.

## 변경 이력

- 2026-12-08: 최초 작성 (#62).
- 2026-12-09: 12/8 디자인 수정(토스트·헤더·아이콘)과 PR #94 리뷰(`dialog()`, Header `tabs`, DropdownMenu `type`) 반영.
- 2026-12-11: `InfiniteScrollTrigger` 추가 (#65).
- 2026-12-11: `Chip` 추가(#106), Dialog `icon` 추가(#109, Figma 3.2.1 확인 창).
- 2026-12-11: DropdownMenu 항목에 `icon`·`dividerBefore` 추가(Figma 3.2.3 회차 카드 ⋯ 메뉴).
- 2026-12-14: `Chip`에 `tone`(진행 중·완료)과 `statusLabel` 추가(회차 목록).
- 2026-12-14: `TutorialOverlay` 추가(#201, Figma 4.1.1).
- 2026-12-16: Dialog `onCancelClick` 추가. 샘플 나가기 창(Figma 0.2.2.1.7)의 왼쪽 버튼은 나가기, ESC는 계속 쓰기라 둘을 나눴다(#284).
- 2026-12-19: `TutorialOverlay` 카드·버튼이 차례로 떠오르는 애니메이션 추가(#308).
- 2026-12-19: `TutorialOverlay` 겹치는 카드를 앞 카드 아래로 내림(백지 힌트 창 안내).
