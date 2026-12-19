# Client 디자인: 레이아웃

화면 크기, 간격, 라운드, 버튼 크기다. 기준과 토큰을 바꾸는 법은 [client-design-system](client-design-system.md).

## 화면

- 화면 기준 1920×1080, 헤더 높이 80, 좌우 마진 220.
- 1280보다 좁은 화면은 위키에서 미결정이라 토큰으로 만들지 않았다.

## 간격

여백(`p-`, `m-`, `gap-`)에는 Figma `Spacing/*` 변수 값만 쓴다. Tailwind 간격 클래스의 숫자는 px ÷ 4라 토큰을 따로 두지 않았다. 너비·높이(헤더 80, 마진 220, 버튼 44 등)는 Figma 화면의 값을 그대로 쓴다.

| Figma 값(px) | 2     | 4   | 6     | 8   | 10    | 12  | 14    | 16  | 18    | 20  | 22    | 24  |
| ------------ | ----- | --- | ----- | --- | ----- | --- | ----- | --- | ----- | --- | ----- | --- |
| 클래스 숫자  | `0.5` | `1` | `1.5` | `2` | `2.5` | `3` | `3.5` | `4` | `4.5` | `5` | `5.5` | `6` |

| Figma 값(px) | 28  | 30    | 32  | 36  | 40   | 48   | 60   | 64   | 72   | 80   | 88   | 96   | 176  |
| ------------ | --- | ----- | --- | --- | ---- | ---- | ---- | ---- | ---- | ---- | ---- | ---- | ---- |
| 클래스 숫자  | `7` | `7.5` | `8` | `9` | `10` | `12` | `15` | `16` | `18` | `20` | `22` | `24` | `44` |

예: `p-6`은 24px, `gap-2.5`는 10px. 표에 없는 값(`p-0.75`, `gap-13`)은 쓰지 않는다.

## 라운드

Figma `Radius/*` 변수를 그대로 옮겼다. 화면마다 Figma에 적힌 값을 쓴다(`Radius/16` → `rounded-16`). Tailwind 기본 라운드(`rounded-lg` 등)는 꺼져 있다. `rounded-none`은 쓸 수 있다.

| 토큰            | 클래스         | 값    | Figma         | 쓰임                        |
| --------------- | -------------- | ----- | ------------- | --------------------------- |
| `--radius-2`    | `rounded-2`    | 2px   | `Radius/2`    |                             |
| `--radius-3`    | `rounded-3`    | 3px   | `Radius/3`    |                             |
| `--radius-4`    | `rounded-4`    | 4px   | `Radius/4`    |                             |
| `--radius-5`    | `rounded-5`    | 5px   | `Radius/5`    |                             |
| `--radius-6`    | `rounded-6`    | 6px   | `Radius/6`    |                             |
| `--radius-8`    | `rounded-8`    | 8px   | `Radius/8`    |                             |
| `--radius-10`   | `rounded-10`   | 10px  | `Radius/10`   |                             |
| `--radius-12`   | `rounded-12`   | 12px  | `Radius/12`   |                             |
| `--radius-14`   | `rounded-14`   | 14px  | `Radius/14`   |                             |
| `--radius-15`   | `rounded-15`   | 15px  | `Radius/15`   | 파운데이션의 버튼 예시      |
| `--radius-16`   | `rounded-16`   | 16px  | `Radius/16`   | 공통 버튼 (컴포넌트 페이지) |
| `--radius-20`   | `rounded-20`   | 20px  | `Radius/20`   | 목록                        |
| `--radius-24`   | `rounded-24`   | 24px  | `Radius/24`   |                             |
| `--radius-28`   | `rounded-28`   | 28px  | `Radius/28`   |                             |
| `--radius-32`   | `rounded-32`   | 32px  | `Radius/32`   |                             |
| `--radius-40`   | `rounded-40`   | 40px  | `Radius/40`   | 큰 박스                     |
| `--radius-full` | `rounded-full` | 999px | `Radius/Full` | outline 버튼                |

## 그림자

Figma 효과 스타일과 부품에 들어간 그림자를 옮겼다. Tailwind 기본 그림자(`shadow-sm`, `inset-shadow-sm` 등)는 꺼져 있다.

| 토큰                  | 클래스              | 값                          | Figma                        | 쓰임                           |
| --------------------- | ------------------- | --------------------------- | ---------------------------- | ------------------------------ |
| `--shadow-dialog`     | `shadow-dialog`     | `0 12px 40px #000` 12%      | 확인 모달 (변수 아님)        | Dialog                         |
| `--shadow-menu`       | `shadow-menu`       | `0 8px 24px #000` 8%        | 더보기·정렬 메뉴 (변수 아님) | DropdownMenu                   |
| `--shadow-toast`      | `shadow-toast`      | `0 8px 24px #000` 18%       | 토스트 (변수 아님)           | Toast                          |
| `--shadow-drag`       | `shadow-drag`       | `0 16px 40px #000` 14%      | Shadow/Medium                | 끄는 회차 카드, 처음 안내 카드 |
| `--shadow-glow-error` | `shadow-glow-error` | `0 0 48px 12px #E5484D` 22% | Glow/Red                     | 따라 쓰기 카드 오류            |
| `--shadow-glow-brand` | `shadow-glow-brand` | `0 0 48px 12px #FF8D23` 22% | Glow/Orange                  | 따라 쓰기 카드 100% 완료       |

focus 테두리(Figma `Focus/Purple`, 보라 3px)는 그림자 토큰 대신 `ring-3 ring-accent`로 그린다. 모달 뒤 배경은 Figma "모달 뒤 흐림"대로 검정 60%와 흐림 10px(`backdrop:bg-pure-black/60 backdrop:backdrop-blur-[10px]`)이다.

## 애니메이션

| 토큰                       | 클래스                   | 값                                                       | Figma                           | 쓰임                                                                   |
| -------------------------- | ------------------------ | -------------------------------------------------------- | ------------------------------- | ---------------------------------------------------------------------- |
| `--animate-keypress`       | `animate-keypress`       | `keypress 0.667s ease-in-out infinite`                   | 로딩 인디케이터 모션 (731:2744) | 키캡 칸이 차례로 눌리는 모양                                           |
| `--animate-split-progress` | `animate-split-progress` | `split-progress 3.6s ease-in-out infinite`               | 3.1 진행 채움 (1198:46786)      | 회차 나누는 중 진행 막대                                               |
| `--animate-skeleton`       | `animate-skeleton`       | `skeleton 1.2s ease-in-out infinite`                     | 3.1 자리 카드 (1198:46812)      | 나누는 중·내 자료 로딩의 자리 카드 깜빡임                              |
| `--animate-pop-shake`      | `animate-pop-shake`      | `pop-shake 2s infinite both`                             | 3.3 X 그림 (1198:46708)         | 나누기 실패 그림이 2초마다 튀어 오르며 흔들림                          |
| `--animate-rise`           | `animate-rise`           | `rise 0.32s cubic-bezier(0.22, 1, 0.36, 1) both`         | 3.3 본문 (1198:46690)           | 실패 화면 글·버튼이 차례로 올라옴(한 번, delay로 차례)                 |
| `--animate-keycap-drop`    | `animate-keycap-drop`    | `keycap-drop 0.7s both`                                  | 0.2.2.3.11 키캡 (1198:55450)    | 백지 완료 키캡이 143px 위에서 그림자 위로 떨어져 살짝 튐(한 번)        |
| `--animate-keycap-shadow`  | `animate-keycap-shadow`  | `keycap-shadow 0.45s ease-in both`                       | 0.2.2.3.11 키캡 그림자          | 제자리의 그림자가 키캡이 다가올수록 진해짐                             |
| `--animate-glow-spread`    | `animate-glow-spread`    | `glow-spread 0.9s cubic-bezier(0.22, 1, 0.36, 1) both`   | 0.2.2.3.11 배경                 | 가운데부터 주황 그라데이션이 번짐                                      |
| `--animate-tutorial-rise`  | `animate-tutorial-rise`  | `tutorial-rise 0.5s cubic-bezier(0.22, 1, 0.36, 1) both` | 4.1.1 처음 안내                 | 안내 카드·시작 버튼이 24px 아래에서 차례로 떠오름(한 번, delay로 차례) |

`prefers-reduced-motion`이면 `motion-reduce:animate-none`으로 멈춘다.

## 버튼 크기

Figma 컴포넌트 페이지의 공통 버튼이다. 너비는 글자 길이에 맞춘다. 글자는 `text-caption-16 font-semibold`.

| 크기 | 높이 | 좌우 여백 | 쓰는 곳              |
| ---- | ---- | --------- | -------------------- |
| 소   | 40   | 18        | 헤더 로그인·로그아웃 |
| 중   | 44   | 24        | 기본                 |
| 대   | 50   | 24        | 결과·안내·빈 화면    |

text 종류는 좌우 여백이 12다. 라운드는 `rounded-16`, outline 종류만 `rounded-full`이다. secondary·outline 테두리 두께는 1.5px이다.

pressed는 색이 진해지고 버튼이 2px 아래로 내려간다(`translate-y-0.5`, Figma 버튼 컴포넌트 설명). 이너쉐도우는 12/8 디자인 수정에서 모든 컴포넌트에서 빠졌다. 구현은 `src/shared/ui/Button.tsx`.
