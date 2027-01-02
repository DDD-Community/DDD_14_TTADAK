---
title: "홈 화면"
description: "로그인하면 처음 보는 내 자료 화면이에요. 자료를 카드로 보여 주고, 사이드바에서 자료와 설정으로 가요."
aliases:
  "todo": "open"
  "s1-1-3": "s1-1-1"
---

## 한눈에 보기 {#summary}

| 화면 | 이름 | 하는 일 | 화면 ID |
| --- | --- | --- | --- |
| 1.1-1 | 내 자료 · 자료 있음 | 자료 카드를 최근 학습 순으로. 카드에서 회차 목록으로 | SCR-HOM-01 |
| 1.1-2 | 내 자료 · 빈 화면 | 자료 넣기와 샘플 체험 | SCR-HOM-01 |
| 1.1-4·1.1-5 | 이름 바꾸기 · 삭제 | 카드에서 바로 고치고 지움 | SCR-HOM-01 |
| 1.1-6·1.1-7 | 불러오는 중 · 실패 | 회색 자리, [다시 시도] | SCR-HOM-01 |
| 1.1-8·1.1-9 | 사이드바 · 사용자 메뉴 | 자료 목록, 설정, 로그아웃 | SCR-HOM-01 |

## 사용자 흐름 {#flow}

내 자료에서 자료를 골라 회차 목록으로 가고, 자료가 없으면 자료 넣기로 가요.

1. 로그인하면 내 자료를 봐요. 자료가 없으면 빈 화면(1.1-2)이에요.
2. 카드나 버튼을 누르면 [회차 목록](/screens/transcription#s4-0)으로 가요. 어느 회차와 단계를 할지는 거기서 골라요.
3. 나누기에 실패한 카드는 [나누기 실패](/screens/session-split#s3-3)로 가고, 나누는 중인 카드는 누를 수 없어요(HOM-06).

::: tip 그림과 규칙의 기준

그림은 2027-01-02에 [Figma "2사이클 UI - 최종본"](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3065-13400)에서 가져왔어요. 화면 모양과 문구는 Figma, 동작은 [정책서](/policy/how-to-read)가 기준이에요. 둘이 다르면 `[디자인 확인]`으로 표시했어요. 그림의 번호는 아래 설명의 번호와 같고, 그림을 누르면 크게 열려요.

:::

## 1.1-1 내 자료 · 자료 있음 · SCR-HOM-01 {#s1-1-1}

자료 카드마다 진행과 최근 학습을 보여 주고, 버튼 이름으로 시작 전인지 하던 자료인지 알려 줘요.

::: figure 1.1-1 자료 있음 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-53096))

<div class="shot"><a href="/screens/c2-1-1-1.webp" target="_blank" rel="noopener"><img src="/screens/c2-1-1-1.webp" alt="1.1-1 자료 있음" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **정렬** `Dropdown` 최근 학습 순(기본) / 최근 추가 순 / 이름 순(HOM-02, [1.1-3](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-53325)). 고른 항목에 체크와 회색 바탕이 보이고, 바깥을 누르면 닫혀요.
2. **자료 넣기** `Button`
   - → 누르면 2.1 자료 넣기로 가요.
3. **자료 카드** `Card` 이름, 회차 수와 글자 수, 진행 막대, 완료한 회차, 최근 학습 시각(HOM-03).
   - → 카드나 버튼을 누르면 4.0 회차 목록으로 가요.
4. **삭제** `Icon Button` 휴지통이에요. 더보기(⋯) 메뉴는 없어요.
   - → 누르면 1.1-5 삭제 확인 창이 떠요.
5. **카드 버튼** `Button` 시작하기 / 이어서 하기 / 다시 하기(LOG-907).
6. **나누는 중인 자료** `Card` 카드와 버튼을 누를 수 없어요. 버튼은 회색 [나누는 중]이고, 끝나면 일반 카드로 바뀌어요(HOM-06).
7. **나누기에 실패한 자료** `Card` 버튼은 [자세히 보기]예요.
   - → 누르면 3.3-1 나누기 실패로 가요.

:::

::: warning 카드 안의 글은 예시예요

최종 화면의 카드 6개는 모두 "4회차 · 12,400자", "1 / 4회차 완료 · 2시간 전"으로 같은 글이에요. 시작 전·나누는 중·실패 카드에 적을 글은 아직 정하지 않았어요(HOM-03). [디자인 확인]

:::

관련 정책: HOM-01–03·06, LOG-907

## 1.1-2 내 자료 · 빈 화면 · SCR-HOM-01 {#s1-1-2}

자료가 하나도 없을 때예요. 정렬과 오른쪽 위 [자료 넣기]는 보이지 않아요(HOM-01).

::: figure 1.1-2 빈 화면 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-53280))

<div class="shot"><a href="/screens/c2-1-1-2.webp" target="_blank" rel="noopener"><img src="/screens/c2-1-1-2.webp" alt="1.1-2 빈 화면" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **안내** `Empty State` "아직 넣은 자료가 없어요 / 자료를 넣으면 회차로 나눠 필사할 수 있어요"
2. **샘플로 먼저 체험하기** `Button`
   - → 누르면 로그인한 채로 0.2 샘플 체험으로 가요.
3. **자료 넣기** `Button` 화면의 주 버튼이에요.
   - → 누르면 2.1 자료 넣기로 가요.

:::

관련 정책: HOM-01·09, ACC-06

## 이름 바꾸기와 삭제 {#s1-1-4}

카드에서 바로 고치고 지워요.

::: figure 1.1-4 이름 바꾸기 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-53528))

<div class="shot"><a href="/screens/c2-1-1-4.webp" target="_blank" rel="noopener"><img src="/screens/c2-1-1-4.webp" alt="1.1-4 이름 바꾸기" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **자료 이름** `Inline Text Field` 이름에 마우스를 올리면 회색 바탕과 연필이 보이고, 누르면 그 자리에서 입력 칸이 열려요. 1–30자(HOM-04).
   - 상태: default, hover, editing
   - Enter로 저장하고 Esc로 취소해요.

:::

::: figure 1.1-5 삭제 확인 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-53715))

<div class="shot"><a href="/screens/c2-1-1-5.webp" target="_blank" rel="noopener"><img src="/screens/c2-1-1-5.webp" alt="1.1-5 삭제 확인" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **삭제 확인** `Dialog` "한국사_핵심정리를 삭제할까요? / 이 자료와 필사 기록이 지워져요. 되돌릴 수 없어요."
2. **취소** `Button`
3. **삭제하기** `Button` 빨간 버튼이에요.
   - → 누르면 지우고 "자료를 삭제했어요."를 알려 줘요(HOM-05).

:::

관련 정책: HOM-04·05

## 불러오는 중과 실패 {#s1-1-7}

불러오는 중에는 카드 자리에 같은 크기의 회색 자리 6개를 보여 줘요([1.1-6](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-53920)).

::: figure 1.1-7 불러오기 실패 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-54039))

<div class="shot"><a href="/screens/c2-1-1-7.webp" target="_blank" rel="noopener"><img src="/screens/c2-1-1-7.webp" alt="1.1-7 불러오기 실패" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **안내** `Empty State` "자료를 불러오지 못했어요 / 인터넷 연결을 확인하고 다시 시도해 주세요."
2. **다시 시도** `Button` 정렬은 보이지 않고 [자료 넣기]는 그대로 있어요.

:::

관련 정책: HOM-16

## 사이드바 {#s1-1-8}

로그인한 뒤에는 왼쪽 위 버튼으로 사이드바를 열고 닫아요. 열면 본문을 밀어내요(HOM-10).

::: figure 1.1-9 사용자 메뉴를 연 사이드바 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-54278))

<div class="shot"><a href="/screens/c2-1-1-9.webp" target="_blank" rel="noopener"><img src="/screens/c2-1-1-9.webp" alt="1.1-9 사용자 메뉴를 연 사이드바" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **사이드바 열고 닫기** `Icon Button` 마우스를 올려 띄우는 방식은 없어요.
2. **자료 넣기 카드** `Card` "자료를 넣고 따라 써 보세요"
   - → 누르면 2.1 자료 넣기로 가요.
3. **홈** `Nav Item`
   - → 누르면 내 자료로 가요.
4. **내 자료 목록** `Nav List` 최근 학습 순이에요. 제목 줄을 누르면 접고 펼쳐요. 접은 상태는 기억하지 않아요(HOM-15).
   - → 자료 이름을 누르면 4.0 회차 목록으로 가요. 나누기에 실패한 자료는 3.3-1로 가고, 나누는 중인 자료는 누를 수 없어요.
5. **이메일·톱니** `Menu Item` 맨 아래 사용자 줄을 누르면 메뉴가 위로 열려요.
   - → 톱니를 누르면 [0.5 설정 창](/screens/account#s0-5)이 열려요.
6. **로그아웃** `Menu Item`
   - → 누르면 0.1 시작 화면으로 가요.

:::

| Figma | 언제 | 다른 점 |
| --- | --- | --- |
| [1.1-8](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-54101) · [1.1-9](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-54278) | 사이드바를 염 · 사용자 메뉴를 염 | — |
| [1.1-8-2](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-54457) · [1.1-9-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-54494) | 자료가 0개일 때 | "내 자료" 줄만 보이고 접는 버튼이 없음 |

관련 정책: HOM-10·14·15, ACC-05·11

## 아직 정할 것 {#open}

- 나눈 본문을 확정하지 않고 나온 자료의 카드(HOM-17). 최종 화면에 없어요.
- 시작 전·나누는 중·실패 카드에 적을 글(HOM-03)
- 나누는 중인 카드의 휴지통을 누를 수 있는지(HOM-06). 그림에는 휴지통이 보여요. [디자인 확인]
- 완료한 회차를 세는 기준(LOG-905)
- 자료 개수 상한(HOM-07), 휴지통(HOM-08)

## 참고 {#ref}

### 관련 문서 {#related}

::: refs

- 정책: [내 자료(홈)](/policy/home) 보여 주는 것, 순서, 관리
- 화면: [4.0 회차 목록](/screens/transcription#s4-0) 카드를 누르면 가는 곳
- 화면: [2.1 자료 넣기](/screens/upload#s2-1-1) 빈 화면의 주 버튼

:::

### 상태와 기록 {#status}

|  |  |
| --- | --- |
| 화면 ID | SCR-HOM-01 |
| 상태 | 2사이클 최종 화면 기준. 남은 것은 [아직 정할 것](#open) |
| 2027-01-02 | 2사이클 최종 화면으로 다시 씀: 사이드바, 불러오기 실패, 카드에서 바로 이름 바꾸기·삭제를 더하고 더보기 메뉴를 뺌 |
| 2026-12-12 | 나누기 실패 카드의 버튼 [자세히 보기]를 적음(PR #180 승인 뒤(머지 전) BE 알림, Figma 1.1.1) |
| 2026-12-11 | 독립 리뷰 반영: 한눈에 보기·흐름·화면 설명을 "회차 목록에서 고름"으로 맞추고, 나누는 중이면 카드도 누를 수 없음(HOM-06) |
| 2026-12-11 | 자료 카드의 버튼도 4.1 회차 목록으로(12/11 PM 결정, PR #180) |
| 2026-12-08 | 정렬 바꾸기 추가(HOM-02) |
| 2026-11-29 | 새 틀로 옮김(한눈에 보기, 화면별 한 줄 답, 화면 요소 목록) |
| 2026-11-23 | 와이어프레임 작성(1920×1080 설계서 보드) |
