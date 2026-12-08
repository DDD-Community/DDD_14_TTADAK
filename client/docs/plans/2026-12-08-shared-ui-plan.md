# 공통 UI 컴포넌트 (shared/ui)

- 상태: 진행 중
- 담당: Jerry
- 관련: [이슈 #62](https://github.com/DDD-Community/DDD_14_TTADAK/issues/62), [client-design-system](../specs/client-design-system.md), [ADR 0006](../adr/0006-design-tokens-and-font.md), Figma `컴포넌트 정리` 보드(node 1061:4083)

## 목표

여러 화면이 함께 쓰는 컴포넌트를 `src/shared/ui/`에 만든다. 색·글자 크기·라운드는 토큰만 쓰고, 상태는 Figma 컴포넌트 총정리를 따른다. 키보드로 모두 조작할 수 있어야 한다.

## 플랫폼 기준

지금은 데스크톱 웹이고, 나중에 같은 코드로 모바일 웹·PWA를 낸다(2026-12-08 Jerry 확인). 컴포넌트를 둘로 만들지 않고 하나를 반응형으로 만든다.

- 크기는 고정 px 대신 `w-full`·`max-w-*`. 터치 영역은 44px 이상(버튼 md·lg, 입력 칸 48·64).
- hover에만 기대는 동작을 두지 않는다. Tailwind v4 `hover:`는 hover 가능한 기기에서만 켜지므로 pressed·focus 상태를 꼭 만든다.
- Dialog는 네이티브 `<dialog>`(iOS Safari 15.4+). 모바일에서 바텀 시트로 바꿀 수 있게 위치를 className으로 연다.
- DropdownMenu는 항목(`items`) API를 표시 방식과 분리해 모바일에서 바텀 시트로 바꿀 수 있게 둔다.
- Toast는 모바일에서 아래 가운데, `env(safe-area-inset-bottom)` 여백.
- 1280보다 좁은 화면의 레이아웃 값은 위키에서 미결정이라 디자인이 나오면 맞춘다.

## 범위 밖

- Google 버튼, 체크박스, 카드류, 탭, 칩: 각 페이지 이슈에서 만든다(이슈 본문).
- 라우터 연결: Header의 링크는 #61(PR #91 TanStack Router)이 머지된 뒤 라우터 `Link`로 바꾼다. 그 전에는 링크 요소를 props로 받는다.
- 새 의존성: 기본안은 추가하지 않는다(아래 "정할 것" 1).

## 현재 상태

- 색·타이포·라운드 토큰은 이미 `src/index.css` `@theme`에 있다(ADR 0006). 이슈의 "토큰 반영" 항목 중 남은 것은 **그림자** 하나다. Figma 파운데이션에 그림자 변수가 있으면 옮기고, 없으면 Dialog·Toast·DropdownMenu에 쓰는 값을 디자이너에게 묻는다.
- `src/shared/ui/`는 비어 있다.

## 컴포넌트와 API 초안

| 컴포넌트         | 파일                    | API 초안                                                                                                                                                                              | Figma 근거                                                                                                                                                                                                                                                                 |
| ---------------- | ----------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Button           | `Button.tsx`            | `variant: primary·secondary·outline·text`, `size: sm·md·lg`(40·44·50), `destructive`, `loading`, 나머지는 `<button>` props                                                            | 01 버튼·액션. 색표는 client-design-color "버튼 색"                                                                                                                                                                                                                         |
| Input            | `Input.tsx`             | `label`, `error`(문구), `maxLength`+`showCount`(n/max), `<input>` props. 오류 문구는 `aria-describedby`로 연결                                                                        | 03 입력 칸/한 줄, 계정/닉네임 입력창                                                                                                                                                                                                                                       |
| Header           | `Header.tsx`            | `isLoggedIn`, `profile`, `onLogin`, `renderLink`(라우터 전 임시). 로고 · "내 자료" 탭 · 프로필/로그인 버튼                                                                            | 02 헤더/기본 (로그인 전·후)                                                                                                                                                                                                                                                |
| Dialog           | `Dialog.tsx`            | `open`, `onOpenChange`, `title`, `description`, `confirmLabel`, `cancelLabel`, `onConfirm`, `destructive`. 네이티브 `<dialog>` + `showModal()`로 포커스 가두기·ESC 닫기·뒤 배경 inert | 컴포넌트 보드에는 없고 화면 페이지 `1사이클 UI 최종`의 "확인 모달"(1165:14508, 탈퇴 1165:14587, 입력 포함 1165:14666): 440 너비, p-8, gap-6, `rounded-24`, 그림자 `0 12px 40px #000 12%`, 제목 `body-24 bold`, 본문 `caption-16 medium text-secondary`, 버튼 2개 같은 너비 |
| Toast            | `Toast.tsx`, `toast.ts` | zustand 스토어 + `toast({ message, action?: { label, onClick }, duration? })`, `<Toaster />`를 앱에 한 번. `role="status"`, 기본 3초 뒤 닫힘, 마우스·포커스가 있으면 멈춤             | 07 토스트(검정 배경, 경고 아이콘). 액션 버튼은 위키 "되돌리기"(session-review)                                                                                                                                                                                             |
| DropdownMenu     | `DropdownMenu.tsx`      | `trigger`, `items: { label, onSelect, destructive? }[]`. `aria-haspopup`·`role="menu"`, 화살표/Home/End/ESC/바깥 클릭                                                                 | 화면 페이지의 "더보기 메뉴"(1165:9918, 182×102, 항목 164×42)·"정렬 메뉴"(1165:14968). 쓰임: 홈 카드 더보기, 회차 ⋯ 메뉴                                                                                                                                                    |
| LoadingIndicator | `LoadingIndicator.tsx`  | `label`(스크린리더용). 4단계 아이콘 순환 애니메이션, `prefers-reduced-motion`이면 멈춤                                                                                                | 07 로딩 인디케이터(1·2·3·4단계)                                                                                                                                                                                                                                            |
| ProgressBar      | `ProgressBar.tsx`       | `value`, `max`, `label`. `role="progressbar"`, 회색 트랙 + `bg-brand` 채움                                                                                                            | 06 진행 막대 채움                                                                                                                                                                                                                                                          |

공통: `forwardRef` 대신 React 19 `ref` prop, `className`은 `cn()`으로 합친다. `src/shared/ui/index.ts`에서 내보낸다.

## 단계 (PR 단위)

`shared/` 변경은 작은 PR로 먼저 머지한다는 git-workflow 규칙에 맞춰 4개 PR로 나눈다. PR마다 테스트, 임시 확인 페이지 갱신, `pnpm verify`, client-verify-ui를 한다.

- [x] 1. Button, Input + 상태 확인용 임시 페이지(`pages/ui-preview/`, local에서 `/?preview=ui`). 그림자 토큰 `inset-shadow-button` 추가
- [ ] 2. Dialog, Toast (+ 그림자 토큰)
- [ ] 3. DropdownMenu, LoadingIndicator, ProgressBar
- [ ] 4. Header (PR #91 머지 후 라우터 `Link` 연결)
- [ ] 5. 마무리: spec(`client-design-system` 또는 새 `client-ui-components`)에 컴포넌트 목록·API를 옮기고 이 plan 삭제

## 테스트

- Button: loading이면 비활성·`aria-busy`, disabled면 클릭이 안 된다.
- Input: 오류 문구가 `aria-describedby`로 읽힌다, 글자 수가 n/max로 바뀐다.
- Dialog: 열리면 첫 버튼에 포커스, ESC·취소로 닫힘, 확인 시 `onConfirm`. jsdom에 `showModal`이 없으면 `src/test/setup.ts`에 최소 polyfill을 둔다.
- Toast: 지정 시간 뒤 사라짐(fake timer), 액션 버튼 클릭 시 콜백 후 닫힘.
- DropdownMenu: 키보드로 열기·이동·선택·ESC.
- 시각 상태(hover·pressed·focus 링)는 브라우저에서 확인한다.

## 정할 것

1. **헤드리스 라이브러리**: 기본안은 의존성 없이 직접 만든다(Dialog는 네이티브 `<dialog>`). 대안은 Radix UI 또는 Base UI를 들여 Dialog·DropdownMenu·Toast의 접근성을 맡기는 것(ADR 필요).
2. **디자인이 없는 부분**: Toast 액션 버튼. Dialog·DropdownMenu는 화면 페이지 값을 쓴다.
3. **Figma 안에서 값이 다른 부분** (디자이너 확인 필요):
   - 입력 칸: 컴포넌트 "입력 칸/한 줄"은 높이 48·`rounded-15`인데, 닉네임 변경 모달 안의 입력 칸은 높이 52·`rounded-12`. 코드는 컴포넌트 값(48·15)을 썼다.
   - 닉네임 입력창: placeholder는 `caption-18 bold`, 입력한 글자는 `title-20 medium`. 코드는 입력 글자 기준(title-20 medium)으로 그렸다.
   - 설정 모달의 "버튼 · secondary S"는 높이 36인데 spec의 sm은 40. 코드는 spec(40)을 따랐다.
   - destructive 버튼에도 주황 이너쉐도우가 그대로 붙어 있다. 코드는 Figma대로 두었다. hover·pressed 색은 Figma에 없어 색은 그대로 두고 눌림 이동만 넣었다.
   - 로딩 스피너는 컴포넌트 보드 이미지에서 아이콘을 뽑을 수 없어 CSS 원형 스피너로 대신했다.

## 검증 방법

- `client/`에서 `pnpm verify`
- client-verify-ui로 임시 페이지에서 상태별 확인, 키보드만으로 조작

## 진행 로그

- 2026-12-08: plan 작성. 토큰은 ADR 0006에서 대부분 끝났다. 컴포넌트 보드(1061:4083)는 하위 레이어를 MCP로 읽을 수 없어, 값은 화면 페이지 `1사이클 UI 최종`의 인스턴스에서 가져왔다.
- 2026-12-08: 모바일 웹·PWA 기준 추가. 1단계(Button·Input·임시 페이지) 구현, `pnpm verify` 통과.
