# Client 디자인: 색

색 토큰과 쓰는 법이다. 기준과 토큰을 바꾸는 법은 [client-design-system](client-design-system.md).

Figma 색 변수 41개를 모두 토큰으로 옮겼고, Figma 부품에 변수 없이 들어간 색 4개를 더했다. 토큰 이름은 짧게 줄였고, 아래 표의 "Figma" 열이 원래 변수 이름이다.

## 어디에나 쓰는 색

`bg-`, `text-`, `border-` 어디에나 쓴다.

| 토큰                          | 클래스 예                | 값        | Figma                   | 쓰임                                  |
| ----------------------------- | ------------------------ | --------- | ----------------------- | ------------------------------------- |
| `--color-brand`               | `bg-brand`               | `#FF8D23` | `Brand/Primary`         | 메인, 주요 버튼, 진행 막대            |
| `--color-brand-light`         | `bg-brand-light`         | `#FFF1E3` | `Brand/Primary Light`   | 맞게 친 입력 칸, hover 배경           |
| `--color-brand-soft`          | `bg-brand-soft`          | `#FFB067` | `Brand/Primary Soft`    | 옅은 주황                             |
| `--color-brand-dark`          | `bg-brand-dark`          | `#D9680A` | `Brand/Primary Dark`    | 주요 버튼 pressed, 퀴즈 진한 글씨     |
| `--color-accent`              | `border-accent`          | `#9361E5` | `Brand/Secondary`       | 서브 강조. 상태 같은 부가 요소 테두리 |
| `--color-accent-light`        | `bg-accent-light`        | `#F1EBFC` | `Brand/Secondary Light` | 서브 배경                             |
| `--color-accent-dark`         | `text-accent-dark`       | `#6E3CC9` | `Brand/Secondary Dark`  | 진한 보라                             |
| `--color-error`               | `text-error`             | `#E5484D` | `Status/Error`          | 틀린 글자, 오류 문구                  |
| `--color-error-light`         | `bg-error-light`         | `#FFEBEB` | `Status/Error Light`    | 오타 입력 칸 배경                     |
| `--color-black`               | `text-black`             | `#101010` | `Base/Black`            | 아이콘 선                             |
| `--color-pure-black`          | `bg-pure-black`          | `#000000` | `Base/Pure Black`       | 순수 검정                             |
| `--color-backdrop`            | `bg-backdrop`            | `#797979` | `Overlay/Backdrop`      | 모달 뒤 배경                          |
| `--color-white`               | `text-white`             | `#FFFFFF` | (변수 아님)             | 주황 버튼 위 글자                     |
| `--color-brand-outline`       | `border-brand-outline`   | `#FF8C24` | (변수 아님)             | outline 버튼 테두리                   |
| `--color-brand-outline-light` | `bg-brand-outline-light` | `#FFF2E3` | (변수 아님)             | outline 버튼 hover 배경               |
| `--color-brand-pale`          | `bg-brand-pale`          | `#FFDFBF` | (변수 아님)             | 로딩 인디케이터의 옅은 칸             |

"(변수 아님)" 네 색은 Figma 변수가 아니다.

- `white`: Figma는 주황 버튼 글자에 `Background/Default`(`#FFFFFF`)를 쓰는데, 그 토큰은 배경색 자리라 `text-`로 쓸 수 없어서 따로 두었다.
- `brand-outline`, `brand-outline-light`: Figma outline 버튼에 변수 없이 들어간 값을 그대로 옮겼다. `brand`·`brand-light`와 비슷하지만 다른 값이다.
- `brand-pale`: Figma "로딩 인디케이터"의 칸 하나에 변수 없이 들어간 값이다.

## 글자색

`text-`로만 쓴다.

| 토큰                     | 클래스           | 값        | Figma            | 쓰임                 |
| ------------------------ | ---------------- | --------- | ---------------- | -------------------- |
| `--text-color-primary`   | `text-primary`   | `#1A1A1A` | `Text/Primary`   | 제목, 본문 (기본값)  |
| `--text-color-secondary` | `text-secondary` | `#6B6B6B` | `Text/Secondary` | 보조 정보            |
| `--text-color-tertiary`  | `text-tertiary`  | `#9A9A9A` | `Text/Tertiary`  | 캡션                 |
| `--text-color-disabled`  | `text-disabled`  | `#C8C8C8` | `Text/Disabled`  | 흐린 앞 문장, 비활성 |

## 테두리색

`border-`로만 쓴다.

| 토큰                     | 클래스           | 값        | Figma            | 쓰임             |
| ------------------------ | ---------------- | --------- | ---------------- | ---------------- |
| `--border-color-default` | `border-default` | `#E6E6E6` | `Border/Default` | 카드, 구분선     |
| `--border-color-strong`  | `border-strong`  | `#D9D9D9` | `Border/Strong`  | 보조 버튼 테두리 |

## 배경색

`bg-`로만 쓴다.

| 토큰                         | 클래스       | 값        | Figma                | 쓰임                |
| ---------------------------- | ------------ | --------- | -------------------- | ------------------- |
| `--background-color-default` | `bg-default` | `#FFFFFF` | `Background/Default` | 기본 화면 (기본값)  |
| `--background-color-subtle`  | `bg-subtle`  | `#F6F6F6` | `Background/Subtle`  | 입력 칸, 시작 전 칩 |

## 단계 색

Figma `Palette/*` 변수다. 이름은 Tailwind 기본 색과 같아도 값은 Figma 값이다(`red-500`은 `#F04438`).

| 토큰                 | 클래스 예       | 값        | Figma                |
| -------------------- | --------------- | --------- | -------------------- |
| `--color-gray-50`    | `bg-gray-50`    | `#FAFAFA` | `Palette/Gray/50`    |
| `--color-gray-100`   | `bg-gray-100`   | `#F0F0F0` | `Palette/Gray/100`   |
| `--color-gray-150`   | `bg-gray-150`   | `#EEEEEE` | `Palette/Gray/150`   |
| `--color-gray-200`   | `bg-gray-200`   | `#EAEAEA` | `Palette/Gray/200`   |
| `--color-gray-250`   | `bg-gray-250`   | `#D6D6D6` | `Palette/Gray/250`   |
| `--color-gray-300`   | `bg-gray-300`   | `#CFCFCF` | `Palette/Gray/300`   |
| `--color-gray-350`   | `bg-gray-350`   | `#C6C6C6` | `Palette/Gray/350`   |
| `--color-gray-600`   | `text-gray-600` | `#666666` | `Palette/Gray/600`   |
| `--color-gray-750`   | `text-gray-750` | `#444444` | `Palette/Gray/750`   |
| `--color-gray-1000`  | `bg-gray-1000`  | `#000000` | `Palette/Gray/1000`  |
| `--color-orange-150` | `bg-orange-150` | `#FFD2A8` | `Palette/Orange/150` |
| `--color-orange-200` | `bg-orange-200` | `#FFCF9E` | `Palette/Orange/200` |
| `--color-orange-600` | `bg-orange-600` | `#FC800A` | `Palette/Orange/600` |
| `--color-orange-700` | `bg-orange-700` | `#EB7100` | `Palette/Orange/700` |
| `--color-orange-900` | `bg-orange-900` | `#723700` | `Palette/Orange/900` |
| `--color-purple-100` | `bg-purple-100` | `#E9E4F7` | `Palette/Purple/100` |
| `--color-purple-150` | `bg-purple-150` | `#E9E1FB` | `Palette/Purple/150` |
| `--color-purple-200` | `bg-purple-200` | `#D9C8F7` | `Palette/Purple/200` |
| `--color-purple-700` | `bg-purple-700` | `#7B4BE0` | `Palette/Purple/700` |
| `--color-red-50`     | `bg-red-50`     | `#FEECEB` | `Palette/Red/50`     |
| `--color-red-500`    | `bg-red-500`    | `#F04438` | `Palette/Red/500`    |

## 버튼 색

Figma 컴포넌트 페이지의 공통 버튼이 쓰는 변수다.

| 종류        | 기본                                           | hover                    | pressed         | disabled                       |
| ----------- | ---------------------------------------------- | ------------------------ | --------------- | ------------------------------ |
| primary     | `bg-brand text-white`                          | `bg-orange-700`          | `bg-brand-dark` | `bg-gray-250`                  |
| secondary   | `bg-default border-strong text-primary`        | `bg-subtle`              | -               | `border-default text-disabled` |
| outline     | `bg-default border-brand-outline text-primary` | `bg-brand-outline-light` | -               | `border-default text-disabled` |
| text        | `text-secondary`                               | `text-primary`           | -               | -                              |
| destructive | `bg-error text-white`                          | -                        | -               | `bg-gray-250`                  |

- destructive는 되돌리기 어려운 동작의 확인 버튼이다(Figma "3.2.8 이 회차 빼기"). hover·pressed 색은 아직 없어 눌림 이동만 둔다(디자이너 답변 12/9: 필요할 때 색을 정해 줌).
- loading은 색을 그대로 두고 글자 앞에 스피너를 보여 주며 클릭을 막는다(`aria-busy`).
- focus는 Figma 효과 `Focus/Purple`(보라 3px 바깥 테두리)이라 `ring-3 ring-accent`로 그린다. ⋯ 버튼·헤더 링크도 같다.
- outline pressed 테두리는 Figma에 변수 없이 `#D9690A`로 들어가 있어 가장 가까운 `brand-dark`(`#D9680A`)를 쓴다.
- loading 스피너는 Figma 에셋 그대로다. primary·destructive는 흰색(`spinner-white.svg`), 나머지는 `#9A9A9A`(`spinner-gray.svg`).
- 구현은 `src/shared/ui/Button.tsx`.

## 그 밖의 규칙

- 테두리: `border`만 쓰면 글자색(`#1A1A1A`)으로 진하게 그려진다. 항상 `border-default` 같은 색 토큰과 함께 쓴다.
- 진행 막대: 회색 트랙 위에 `bg-brand` 채움.
- 검정: 글자는 `text-primary`(기본값)를 쓴다. `black`은 Figma에서 아이콘 선처럼 `Base/Black`이 붙은 곳에만 쓴다. 토스트는 12/8 수정으로 경고 `bg-error`·안내 `bg-brand`가 됐다.
