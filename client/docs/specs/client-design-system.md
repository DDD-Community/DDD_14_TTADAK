# Client 디자인 시스템

스타일 가이드의 입구다. 화면 작업 전에 이 문서와 아래 세 문서를 읽는다. 결정 배경은 [ADR 0006](../adr/0006-design-tokens-and-font.md).

| 문서                                                    | 내용                                    |
| ------------------------------------------------------- | --------------------------------------- |
| [client-design-color](client-design-color.md)           | 색 토큰, 버튼 상태별 색, 테두리 규칙    |
| [client-design-typography](client-design-typography.md) | 글꼴, 굵기, 글자 크기 토큰, 자간        |
| [client-design-layout](client-design-layout.md)         | 화면 크기, 간격, 라운드 토큰, 버튼 크기 |
| [client-ui-components](client-ui-components.md)         | 공통 UI 컴포넌트 목록과 동작 규칙       |

## 기준

- 값의 출처는 [Figma](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=105-495)다. 파운데이션(변수·글자 스타일), 컴포넌트 페이지(부품), 화면 취합 페이지(화면)를 본다.
- Figma와 위키(`wiki/docs/`)의 값이 다르면 Figma를 따른다. 화면 흐름·문구·동작은 위키를 따른다.
- Figma 안에서 값이 서로 다르면 코드에서 고르지 않고 사람에게 묻는다.
- 코드에는 토큰만 쓴다. Tailwind 기본 색(`bg-blue-500` 등)은 꺼져 있고, 색 값을 직접 쓰면(`bg-[#ff8d23]`, `style={{ color: '#fff' }}`) lint(`ttadak/no-arbitrary-color`)가 막는다.
- Figma가 만든 코드(`bg-[#ff8d23] rounded-[16px] text-[16px]`)는 붙여 넣지 말고 토큰으로 바꾼다.

## 토큰을 바꾸는 법

1. Figma 변수나 글자 스타일이 바뀌면 `src/index.css`의 `@theme`과 해당 문서의 표를 같은 PR에서 고친다.
2. 글자 크기·라운드 토큰을 더하거나 이름을 바꾸면 `src/shared/lib/cn.ts`의 목록도 고친다.
3. `pnpm docs:check`가 `index.css`, `cn.ts`, `client-design-*.md` 표의 토큰 이름이 맞는지 검사한다. 값은 검사하지 않으니 직접 맞춘다.

## 변경 이력

- 2026-12-05: Figma 파운데이션에서 색·글꼴·글자 크기·라운드 토큰을 처음 옮김 ([ADR 0006](../adr/0006-design-tokens-and-font.md)).
- 2026-12-08: 그림자(`shadow-dialog`·`menu`·`toast`, `inset-shadow-button`)·애니메이션(`animate-keypress`)·`brand-pale` 토큰을 더하고, 공통 UI 컴포넌트 문서를 만듦 (#62).
- 2026-12-06: 색·타이포·레이아웃 문서로 나눔. Figma 색 변수 41개를 모두 옮기고 `Caption/18`을 더함. `brand-hover`는 `orange-700`, `bg-disabled`는 `bg-gray-250`으로 바꿈. outline 버튼 색(`brand-outline`, `brand-outline-light`)을 Figma 값대로 더함. 라운드는 `button`·`list`·`box` 대신 Figma `Radius/*` 변수(`rounded-16` 등)로 바꿈.
