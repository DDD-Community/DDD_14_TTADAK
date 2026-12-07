# 0006. 디자인 토큰과 Pretendard 글꼴

## 상태 (Status)

제안됨 (Proposed) — 2026-12-05. PR 리뷰에서 확정한다.

## 배경 (Context)

디자이너가 Figma에 파운데이션(색 변수 41개, 글자 스타일, 간격·라운드 변수)을 만들었다. 화면 작업을 시작하기 전에 이 값을 코드에 한 번 옮겨 두고, 화면마다 색이나 크기를 따로 쓰지 않게 해야 했다. 에이전트가 값을 지어내거나 Figma 코드의 `bg-[#ff8d23]`를 그대로 붙여 넣는 일도 막아야 했다.

## 결정 (Decision)

- 토큰은 Tailwind v4 `@theme`(`src/index.css`)에 둔다. 표와 쓰임은 [client-design-system](../specs/client-design-system.md)에서 이어지는 색·타이포·레이아웃 문서에 있다.
- Figma 값이 기준이다. Figma 색 변수는 단계 색(`Palette/*`)까지 모두 토큰으로 옮긴다. Figma 버튼이 hover·비활성에 단계 색을 쓰기 때문이다.
- Tailwind 기본 색은 끈다(`--color-*: initial`). 토큰에 없는 색 클래스(`bg-blue-500`, `bg-gray-400`)는 만들어지지 않는다.
- 글자색·테두리색·배경색은 용도별 자리(`--text-color-*`, `--border-color-*`, `--background-color-*`)에 둔다. `text-primary`는 글자색으로만, `bg-subtle`은 배경색으로만 쓰인다. 그 밖의 색(브랜드·상태·검정·흰색·단계 색)은 `--color-*`에 두어 어디에나 쓴다.
- 글자 크기 토큰 이름은 Figma 글자 스타일 이름과 크기를 따른다(`Heading/48` → `text-heading-48`).
- lint 규칙 `ttadak/no-arbitrary-color`가 클래스와 `style`에 색 값을 직접 쓰는 것을 막는다.
- `cn()`(tailwind-merge)에 커스텀 글자 크기·라운드 이름을 알려 준다. 알려 주지 않으면 `cn('text-heading-48', 'text-primary')`에서 글자 크기가 지워진다.
- 글꼴은 **`pretendard` npm 패키지**(1.3.9, OFL-1.1)의 Variable dynamic-subset CSS를 쓴다. 페이지에 나온 글자가 든 조각만 내려받는다.

고려한 대안:

- **CDN `<link>`**: 의존성이 없지만 외부 서버에 기대고, 오프라인 개발과 버전 고정이 어렵다.
- **Variable woff2 한 파일(약 2.0MB)**: 파일이 하나지만 첫 화면에서 전부 받는다. dynamic-subset은 조각 92개(전체 3.1MB) 중 필요한 것만 받는다.
- **Figma 변수 이름을 클래스에 그대로**(`text-text-primary`, `border-border-default`): Figma와 대조는 쉽지만 반복이 많다. 대응표를 문서에 두는 것으로 대신했다.

## 결과 (Consequences)

- 화면 코드는 토큰 클래스만 쓴다. 필요한 색이 없으면 디자이너에게 묻고 토큰을 더한다.
- 토큰을 더하거나 바꾸면 `src/index.css`, `src/shared/lib/cn.ts`(글자 크기·라운드), spec 표를 함께 고친다. `pnpm docs:check`가 세 곳의 토큰 이름을 대조한다(값은 대조하지 않는다).
- `white`·`black`과 단계 색(`gray-250`, `red-500` 등)은 Tailwind 기본 색과 이름이 같지만 값은 Figma 값이다. Figma에 없는 단계(`gray-400` 등)는 만들어지지 않는다.
- 빌드 결과에 글꼴 조각 92개가 복사된다.
