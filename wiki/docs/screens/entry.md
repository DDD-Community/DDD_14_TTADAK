---
title: "진입 화면"
description: "로그인하지 않은 사람이 처음 보는 시작 화면과 샘플 체험이에요. 체험은 따라 쓰기와 빈칸을 해 보고, 마치면 로그인으로 이어 줘요."
aliases:
  "todo": "open"
---

## 한눈에 보기 {#summary}

| 화면 | 이름 | 하는 일 | 화면 ID |
| --- | --- | --- | --- |
| 0.1 | 시작 화면 | 서비스를 한 문장으로 알리고 샘플 체험으로 보냄 | SCR-ENT-01 |
| 0.2 | 샘플 체험 | 샘플 자료로 따라 쓰기와 빈칸을 해 봄. 기록은 저장하지 않음 | SCR-ENT-02 |

## 사용자 흐름 {#flow}

로그인하지 않은 사람은 시작 화면에서 샘플 체험으로 가고, 빈칸까지 마치면 로그인으로 이어져요.

1. 로그인하지 않은 사람은 0.1 시작 화면을 봐요.
2. [샘플로 체험하기]를 누르면 0.2 체험 회차 목록으로 가요. 따라 쓰기와 빈칸을 해 봐요.
3. 빈칸을 마치면 [로그인](/screens/account#s0-3)으로 이어 줘요. 로그인한 사람이 체험을 마치면 [자료 넣기](/screens/upload#s2-1-1)로 이어 줘요.

::: tip 그림과 규칙의 기준

그림은 2027-01-02에 [Figma "2사이클 UI - 최종본"](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3065-13400)에서 가져왔어요. 화면 모양과 문구는 Figma, 동작은 [정책서](/policy/how-to-read)가 기준이에요. 둘이 다르면 `[디자인 확인]`으로 표시했어요. 그림의 번호는 아래 설명의 번호와 같고, 그림을 누르면 크게 열려요.

:::

## 0.1 시작 화면 · SCR-ENT-01 {#s0-1}

처음 온 사람에게 따닥이 하는 일을 보여 주고 샘플 체험을 권해요.

::: figure 0.1-1 시작 화면 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-62937))

<div class="shot"><a href="/screens/c2-0-1-1.webp" target="_blank" rel="noopener"><img src="/screens/c2-0-1-1.webp" alt="0.1-1 시작 화면" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **로그인** `Button` 위쪽 메뉴의 버튼은 이것 하나예요.
   - → 누르면 0.3 로그인으로 가요.
2. **핵심 문구** `Display Text` "내 자료로 노트 만들기 / PDF나 정리한 글만 올리면 끝! 쓰면서 외우고, 빈칸으로 확인해요."
3. **샘플로 체험하기** `Button` 화면의 주 버튼이에요. 로그인 없이 체험해요(ACC-01).
   - → 누르면 0.2-1 체험 회차 목록으로 가요.
4. **내 자료로 시작하기** `Button` 자료를 넣으려면 로그인해야 해요(UPL-14).
   - → 누르면 0.3 로그인으로 가요.
5. **미리 보기** `Image` 따라 쓰기와 빈칸 화면을 줄여 보여 줘요. 누를 수 없어요.
6. **하는 일 3가지** `Card` 자료 넣기, 따라쓰기, 빈칸을 한 줄씩 소개해요. 누를 수 없는 안내예요.

:::

배경의 키캡 8개가 4초씩 천천히 움직여요 `[제안]`. 움직임 줄이기 설정이면 멈춰요. 관련 정책: ACC-01, UPL-14

## 0.2 샘플 체험 · SCR-ENT-02 {#s0-2}

샘플 자료로 따라 쓰기와 빈칸을 해 봐요. 서버에 아무것도 보내지 않아요(ACC-06).

### 체험 회차 목록 {#s0-2-1}

::: figure 0.2-1 체험 회차 목록 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3322-50712))

<div class="shot"><a href="/screens/c2-0-2-1.webp" target="_blank" rel="noopener"><img src="/screens/c2-0-2-1.webp" alt="0.2-1 체험 회차 목록" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **로그인** `Button` 로그인하지 않은 사람에게만 보여요.
   - → 누르면 0.3 로그인으로 가요.
2. **샘플 자료 이름** `Title` "공부가 오래 남는 원리"와 안내 한 줄이에요.
3. **자료 정보** `Text` 전체 회차, 총 분량, 예상 학습 시간이에요.
4. **회차 줄** `List Item` [4.0 회차 목록](/screens/transcription#s4-0)과 같은 부품이에요. 지금 할 회차만 하늘색 바탕이에요.
5. **단계 버튼** `Button` 따라쓰기와 빈칸 버튼이 따로 있어요. 처음에는 1회차 따라쓰기만 파란 버튼이에요.
   - 1회차 따라 쓰기를 마치고 돌아오면 따라쓰기는 ✓와 "다시하기", 빈칸은 파란 버튼이에요([0.2-2](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3322-50736)). 그림은 "이어서"인데, 규칙은 아직 안 한 단계면 "시작"이에요(LOG-914). [디자인 확인]

:::

### 따라 쓰기와 빈칸 {#s0-2-3}

필사 화면은 [4.1 따라 쓰기](/screens/transcription#s4-1), [4.2 빈칸](/screens/transcription#s4-2)과 같아요. 기록이 저장되지 않는다는 띠는 두지 않아요. 체험에서만 다른 것은 아래 세 가지예요.

- X를 누르면 확인 창이 떠요(아래 그림).
- 건너뛴 문장이 남아도 안내 창 없이 다음 단계로 가요(ACC-06).
- 완료 화면에 [한 번 더]와 [회차 목록으로]가 없어요.

::: figure 0.2-4 나가기 확인 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3365-18316))

<div class="shot"><a href="/screens/c2-0-2-4.webp" target="_blank" rel="noopener"><img src="/screens/c2-0-2-4.webp" alt="0.2-4 나가기 확인" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **나가기 확인** `Dialog` "학습을 그만둘까요? / 기록이 저장되지 않아요." 따라 쓰기와 빈칸이 같아요.
2. **체험 목록으로** `Button`
   - → 누르면 체험 회차 목록으로 가요.
3. **계속 쓰기** `Button`
   - → 누르면 창을 닫고 쓰던 화면으로 돌아가요.

:::

### 체험을 마쳤을 때 {#s0-2-7}

::: figure 0.2-7 체험 빈칸 단계 완료 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-56879))

<div class="shot"><a href="/screens/c2-0-2-7.webp" target="_blank" rel="noopener"><img src="/screens/c2-0-2-7.webp" alt="0.2-7 체험 빈칸 단계 완료" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **완료 제목** `Title` "빈칸 필사 단계를 마쳤어요"와 회차 이름이에요.
2. **안내** `Text` "기록을 저장하려면 로그인하세요"
3. **로그인** `Button` 버튼은 하나예요.
   - → 누르면 0.3-2 로그인으로 가요.

:::

### 이 묶음의 화면 {#s0-2-list}

| Figma | 언제 | 다른 점 |
| --- | --- | --- |
| [0.2-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3322-50712) · [0.2-1-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3599-121392) | 처음 온 경우 · 로그인하고 처음 온 경우 | 로그인하면 위쪽 메뉴의 [로그인]이 없음 |
| [0.2-2](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3322-50736) · [0.2-2-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3599-121415) | 1회차 따라 쓰기를 마치고 온 경우 · 로그인한 경우 | 1회차 빈칸이 파란 버튼 |
| [0.2-3](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3365-17786) · [0.2-9](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3698-20734) | 따라 쓰기 입력 중 · 로그인한 경우 | 4.1과 같음 |
| [0.2-4](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3365-18316) · [0.2-9-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3698-20777) | 따라 쓰기에서 X를 누름 · 로그인한 경우 | 창과 문구가 같음 |
| [0.2-5](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3365-18157) · [0.2-10](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3698-20910) | 따라 쓰기를 마침 · 로그인한 경우 | 버튼은 [빈칸 필사 시작하기] 하나 |
| [0.2-6](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-56720) · [0.2-11](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3698-19808) | 빈칸 입력 중 · 로그인한 경우 | 4.2와 같음 |
| [0.2-6-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-56935) · [0.2-11-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3698-20061) | 힌트를 봄 · 로그인한 경우 | 4.2와 같음 |
| [0.2-6-2](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-57013) · [0.2-11-2](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3698-20128) | 한/영 키가 바뀐 것 같음 · 로그인한 경우 | 스낵바로 알림 |
| [0.2-6-3](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-57092) · [0.2-11-3](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3698-20206) | 빈칸에서 X를 누름 · 로그인한 경우 | 0.2-4와 같은 창 |
| [0.2-7](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-56879) | 빈칸을 마침 | [로그인]으로 이어 줌 |
| [0.2-8](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3644-124422) | 로그인한 사람이 빈칸을 마침 | "내 자료를 넣어 학습 해볼까요?"와 [자료 넣기] |

관련 정책: ACC-01·06, HOM-09

## 아직 정할 것 {#open}

- 따라 쓰기만 마치고 돌아왔을 때 빈칸 버튼의 상태. 그림은 "이어서", 규칙은 "시작"이에요(LOG-914). [디자인 확인]
- 샘플 세트 내용. 화면의 글은 Figma 예시예요([계정·설정 5장](/policy/account#s4)).
- 로그인한 사람의 체험 기록을 저장하지 않는 것으로 정할지(HOM-09). 그림은 로그인해도 "기록이 저장되지 않아요."예요.
- 체험에서 문장을 건너뛸 때 "건너뛴 문장은 마지막에 다시 확인할 수 있어요."를 보일지(LOG-715). 체험에는 남은 문장 안내가 없어요.
- 두 글자 빈칸에서 한/영 키 안내를 언제 보일지. 규칙은 틀린 칸 수로 판단하는데(LOG-708), 그림(0.2-6-2)은 두 글자 빈칸이에요.

## 참고 {#ref}

### 관련 문서 {#related}

::: refs

- 정책: [로그인 없이 할 수 있는 것](/policy/account#s1) 샘플 체험은 따라 쓰기와 빈칸
- 화면: [0.3 로그인](/screens/account#s0-3) 체험을 마치면 가는 곳
- 서비스: [전체 흐름·화면 목록](/service/flow) 처음 온 사람의 길

:::

### 상태와 기록 {#status}

|  |  |
| --- | --- |
| 화면 ID | SCR-ENT-01–02 |
| 상태 | 2사이클 최종 화면 기준. 남은 것은 [아직 정할 것](#open) |
| 2027-01-02 | 2사이클 최종 화면으로 다시 씀: 체험은 따라 쓰기와 빈칸, 안내 띠 없음, 로그인한 경우의 화면을 더함 |
| 2026-11-29 | 새 틀로 옮김(한눈에 보기, 화면별 한 줄 답, 화면 요소 목록) |
| 2026-11-23 | 와이어프레임 작성(1920×1080 설계서 보드) |
