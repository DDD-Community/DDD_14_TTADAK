# Client 디자인 시스템

색·글꼴·글자 크기·라운드 토큰과 쓰는 법이다. 결정 배경은 [ADR 0006](../adr/0006-design-tokens-and-font.md).

## 기준

- 값의 출처는 [Figma 파운데이션](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=105-495)이다. 부품 모양은 같은 파일의 "컴포넌트" 페이지에 있다.
- 화면 흐름·문구·동작은 위키(`wiki/docs/`)를 따른다. Figma와 위키가 다르면 코드에서 고르지 않고 사람에게 묻는다.
- 코드에는 아래 토큰만 쓴다. Tailwind 기본 색(`bg-red-500`)은 꺼져 있고, 색 값을 직접 쓰면(`bg-[#ff8d23]`, `style={{ color: '#fff' }}`) lint(`ttadak/no-arbitrary-color`)가 막는다.
- Figma가 만든 코드(`bg-[#ff8d23] rounded-[15px] text-[16px]`)는 붙여 넣지 말고 토큰으로 바꾼다.

## 색

어디에나 쓰는 색 (`bg-`, `text-`, `border-`):

| 토큰                   | 클래스 예              | 값        | Figma                          | 쓰임                                    |
| ---------------------- | ---------------------- | --------- | ------------------------------ | --------------------------------------- |
| `--color-brand`        | `bg-brand`             | `#FF8D23` | `brand-primary`                | 메인, 주요 버튼, 진행 막대              |
| `--color-brand-hover`  | `hover:bg-brand-hover` | `#EB7100` | 버튼 Hover (변수 아님)         | 주요 버튼 hover                         |
| `--color-brand-dark`   | `text-brand-dark`      | `#D9680A` | `Point_Color_Dark` (변수 아님) | 퀴즈 진한 글씨                          |
| `--color-brand-light`  | `bg-brand-light`       | `#FFF1E3` | `brand-primary-light`          | 맞게 친 입력 칸, hover 배경             |
| `--color-accent`       | `border-accent`        | `#9361E5` | `brand-secondary`              | 서브 강조. 상태 같은 부가 요소의 테두리 |
| `--color-accent-light` | `bg-accent-light`      | `#F1EBFC` | `brand-secondary-light`        | 서브 배경                               |
| `--color-error`        | `text-error`           | `#E5484D` | `status-error`                 | 틀린 글자, 오류 문구                    |
| `--color-error-light`  | `bg-error-light`       | `#FFEBEB` | `status-error-light`           | 오타 입력 칸 배경                       |
| `--color-black`        | `text-black`           | `#101010` | `base-black`                   | 기본 검정                               |
| `--color-white`        | `text-white`           | `#FFFFFF` | (변수 아님)                    | 주황 버튼 위 글자                       |

글자색 (`text-`만):

| 토큰                     | 클래스           | 값        | Figma            | 쓰임                 |
| ------------------------ | ---------------- | --------- | ---------------- | -------------------- |
| `--text-color-primary`   | `text-primary`   | `#1A1A1A` | `text-primary`   | 제목, 본문 (기본값)  |
| `--text-color-secondary` | `text-secondary` | `#6B6B6B` | `text-secondary` | 보조 정보            |
| `--text-color-tertiary`  | `text-tertiary`  | `#9A9A9A` | `text-tertiary`  | 캡션                 |
| `--text-color-disabled`  | `text-disabled`  | `#C8C8C8` | `text-disabled`  | 흐린 앞 문장, 비활성 |

테두리색 (`border-`만):

| 토큰                     | 클래스           | 값        | Figma            | 쓰임             |
| ------------------------ | ---------------- | --------- | ---------------- | ---------------- |
| `--border-color-default` | `border-default` | `#E6E6E6` | `border-default` | 카드, 구분선     |
| `--border-color-strong`  | `border-strong`  | `#D9D9D9` | `border-strong`  | 보조 버튼 테두리 |

배경색 (`bg-`만):

| 토큰                          | 클래스        | 값        | Figma                     | 쓰임                |
| ----------------------------- | ------------- | --------- | ------------------------- | ------------------- |
| `--background-color-default`  | `bg-default`  | `#FFFFFF` | `background-default`      | 기본 화면 (기본값)  |
| `--background-color-subtle`   | `bg-subtle`   | `#F6F6F6` | `background-subtle`       | 입력 칸, 시작 전 칩 |
| `--background-color-disabled` | `bg-disabled` | `#D6D6D6` | 버튼 disabled (변수 아님) | 비활성 버튼         |

## 글꼴과 글자 크기

글꼴은 Pretendard Variable(`font-sans`, 기본값)이다. 굵기는 `font-bold`(700), `font-semibold`(600), `font-medium`(500)만 쓴다. 줄 높이는 모두 1.6이다.

| 토큰                      | 클래스                  | 크기 | Figma 글자 스타일     | 쓰임                    |
| ------------------------- | ----------------------- | ---- | --------------------- | ----------------------- |
| `--text-heading-48`       | `text-heading-48`       | 48   | Heading/48            | 페이지 제목             |
| `--text-heading-40`       | `text-heading-40`       | 40   | Heading/40            | 페이지 제목             |
| `--text-heading-36`       | `text-heading-36`       | 36   | Heading/36            | 페이지 제목             |
| `--text-heading-32`       | `text-heading-32`       | 32   | Heading/32            | 페이지 제목             |
| `--text-transcription-28` | `text-transcription-28` | 28   | Body/Transcription 28 | 필사 원문 (아래 미확정) |
| `--text-body-24`          | `text-body-24`          | 24   | Body/24               | 카드 본문               |
| `--text-title-20`         | `text-title-20`         | 20   | Title/20              | 소제목                  |
| `--text-caption-16`       | `text-caption-16`       | 16   | Caption/16            | 캡션, 버튼 글자         |
| `--text-caption-14`       | `text-caption-14`       | 14   | Caption/14            | 캡션                    |
| `--text-caption-12`       | `text-caption-12`       | 12   | Caption/12            | 캡션                    |

## 라운드

| 토큰              | 클래스           | 값   | 쓰임    |
| ----------------- | ---------------- | ---- | ------- |
| `--radius-button` | `rounded-button` | 15px | 버튼    |
| `--radius-list`   | `rounded-list`   | 20px | 목록    |
| `--radius-box`    | `rounded-box`    | 40px | 큰 박스 |

## 사용 규칙

- 버튼: 중요한 동작은 주황 채움(`bg-brand text-white`, hover `bg-brand-hover`, 비활성 `bg-disabled`). 상태 같은 부가 요소는 보라 테두리(`border-accent`). 버튼 글자는 `text-caption-16 font-semibold`.
- 진행 막대: 회색 트랙 위에 `bg-brand` 채움.
- 테두리: `border`만 쓰면 글자색(`#1A1A1A`)으로 진하게 그려진다. 항상 `border-default` 같은 색 토큰과 함께 쓴다.
- 레이아웃: 화면 기준 1920×1080, 헤더 높이 80, 좌우 마진 220. 1280보다 좁은 화면은 위키에서 미결정이라 토큰으로 만들지 않았다.
- 간격은 Tailwind 기본 클래스를 쓰되, 위키 화면 설계 기준대로 4의 배수(`p-1`=4px, `p-2`=8px …)만 쓴다. `p-0.5`·`p-1.5` 같은 2px 단위는 쓰지 않는다.

## 미확정

디자이너 확인 전까지 아래 값은 바꿀 수 있다.

| 항목                | 지금 값                                             | 확인할 것                                                    |
| ------------------- | --------------------------------------------------- | ------------------------------------------------------------ |
| 필사 글자 크기      | Figma `Body/Transcription 28`                       | 위키 TRN-06(12/01)은 "24px 안팎"                             |
| 버튼 크기           | Figma 파운데이션 120×44 하나                        | 컴포넌트 페이지는 3단계, 위키 화면 설계 기준은 높이 48·40·32 |
| 주황 버튼 글자 대비 | 흰 글자 / `#FF8D23` 약 2.3:1                        | 웹 접근성 기준(본문 4.5:1, 큰 글자 3:1)에 못 미침            |
| 캡션 색 대비        | `#9A9A9A` / 흰 배경 약 2.8:1                        | 작은 글자에 쓰기에 낮음                                      |
| 검정 두 개          | `black #101010`, `text-primary #1A1A1A`             | 언제 무엇을 쓰는지                                           |
| 자간                | 0                                                   | Figma 스타일 값(±0.01)이 사실상 0. ±1%를 의도했는지          |
| 변수 아닌 색        | `brand-hover`, `brand-dark`, `white`, `bg-disabled` | Figma 변수로 등록                                            |

## 토큰을 바꾸는 법

1. Figma 변수나 글자 스타일이 바뀌면 `src/index.css`의 `@theme`과 이 문서의 표를 같은 PR에서 고친다.
2. 글자 크기·라운드 토큰을 더하거나 이름을 바꾸면 `src/shared/lib/cn.ts`의 목록도 고친다.
3. `pnpm docs:check`가 세 곳(`index.css`, `cn.ts`, 이 문서의 표)의 토큰 이름이 맞는지 검사한다. 값은 검사하지 않으니 직접 맞춘다.

## 변경 이력

- 2026-12-05: Figma 파운데이션에서 색·글꼴·글자 크기·라운드 토큰을 처음 옮김 ([ADR 0006](../adr/0006-design-tokens-and-font.md)).
