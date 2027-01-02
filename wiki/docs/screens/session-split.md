---
title: "회차 나누기 화면"
description: "자료를 회차로 나누는 동안, 나눈 본문을 보고 고치는 화면, 나누지 못했을 때의 화면이에요. 회차 확인 화면은 없어요."
aliases:
  "todo": "open"
  "s3-2-6": "s3-2"
  "s3-2-adjust": "s3-2"
  "s3-2-a": "s3-2"
  "s3-2-b": "s3-2"
  "s3-2-c": "s3-2"
  "s3-2-cmp": "s3-2"
---

## 한눈에 보기 {#summary}

| 화면 | 이름 | 하는 일 | 화면 ID |
| --- | --- | --- | --- |
| 3.1 | 회차 나누는 중 | 기다리는 동안 진행을 보여 줌. 나가도 계속 나눔 | SCR-SEC-01 |
| 3.2 | 나눈 본문 고치기 | 회차 나누기, 제목, 문단, 삭제 | SCR-SEC-05 |
| 3.3 | 나누기 실패 | 다시 나누거나 자료를 삭제 | SCR-SEC-04 |

1사이클의 회차 확인(SCR-SEC-02)과 회차 조정(SCR-SEC-03)은 없앴어요. 나눈 본문을 바로 보여 줘요(SEC-19).

## 사용자 흐름 {#flow}

회차로 나누고, 나눈 본문을 바로 고친 뒤 확정하면 회차 목록으로 가요.

1. [회차 나누기]를 누르면 3.1에서 기다려요.
2. 끝나면 3.2 나눈 본문이 보여요. 처음 온 사람에게는 가이드 4장을 먼저 보여 줘요.
3. 본문을 보고 필요한 곳을 고친 뒤 [이대로 시작하기]를 누르면 [회차 목록](/screens/transcription#s4-0)으로 가요.
4. 나누지 못하면 3.3에서 다시 나누거나 자료를 삭제해요.

::: tip 그림과 규칙의 기준

그림은 2027-01-02에 [Figma "2사이클 UI - 최종본"](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3065-13400)에서 가져왔어요. 화면 모양과 문구는 Figma, 동작은 [정책서](/policy/how-to-read)가 기준이에요. 둘이 다르면 `[디자인 확인]`으로 표시했어요. 그림의 번호는 아래 설명의 번호와 같고, 그림을 누르면 크게 열려요.

:::

## 3.1 회차 나누는 중 · SCR-SEC-01 {#s3-1}

AI가 원문을 회차로 나누는 동안 기다리는 화면이에요. 최대 2분 기다려요(LOG-511).

::: figure 3.1-1 회차 나누는 중 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3203-32017))

<div class="shot"><a href="/screens/c2-3-1-1.webp" target="_blank" rel="noopener"><img src="/screens/c2-3-1-1.webp" alt="3.1-1 회차 나누는 중" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **제목** `Title` 위에 파일 이름, 아래에 "자료를 회차로 나누는 중이에요 / 쪽 번호·주석은 빼고 핵심만 남겨 회차로 나눠요."
2. **진행 막대** `Progress` 10초가 지나면 오른쪽에 "보통 1~2분 걸려요"를 보여 줘요.
3. **회차 자리** `Skeleton` 회색 자리 5줄이에요.
4. **나가기** `Icon Button`
   - → 누르면 3.1-2 확인 창이 떠요.

:::

2분이 넘으면 3.3 나누기 실패로 가요.

### 나가기 {#s3-1-2}

::: figure 3.1-2 나가기 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3203-32528))

<div class="shot"><a href="/screens/c2-3-1-2.webp" target="_blank" rel="noopener"><img src="/screens/c2-3-1-2.webp" alt="3.1-2 나가기" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **나가기 확인** `Dialog` "회차 나누기 화면을 나갈까요? / 화면을 나가도 회차 나누기는 계속돼요. 내 자료에서 확인할 수 있어요."
2. **취소** `Button`
3. **나가기** `Button`
   - → 누르면 내 자료로 가요. 카드에는 [나누는 중]이 보여요(HOM-06).

:::

관련 정책: LOG-508·511, HOM-06

## 3.2 나눈 본문 고치기 · SCR-SEC-05 {#s3-2}

왼쪽에서 회차별 글자 수를, 오른쪽에서 나눈 본문을 봐요. 본문에서 바로 고쳐요.

::: figure 3.2-5 나눈 본문 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-34708))

<div class="shot"><a href="/screens/c2-3-2-5.webp" target="_blank" rel="noopener"><img src="/screens/c2-3-2-5.webp" alt="3.2-5 나눈 본문" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **나가기** `Icon Button` 확인 창 없이 바로 나가요. 1,800자를 넘는 회차가 있을 때의 창(3.2-17)은 둘지 정해야 해요(SEC-39).
   - → 누르면 내 자료로 가요.
2. **제목과 설명** `Title` "요약한 내용을 확인해 주세요 / 문단 사이를 눌러 회차를 나누고, 문단이나 회차 제목을 눌러 바로 고칠 수 있어요."
3. **사용 방법** `Text Button`
   - → 누르면 가이드 4장을 다시 보여 줘요.
4. **전체 다시 나누기** `Button`
   - 상태: default, disabled(저장하지 못할 때)
   - → 누르면 3.2-18 확인 창이 떠요.
5. **이대로 시작하기** `Button` 화면의 주 버튼이에요. 저장 버튼은 따로 없어요.
   - 상태: default, disabled(저장하지 못할 때). 1,800자를 넘는 회차가 있어도 누를 수 있어요(SEC-20).
   - → 누르면 회차를 확정하고 4.0 회차 목록으로 가요(SEC-03).
6. **회차별 글자 수** `List` "912 / 1,800자"와 막대예요. 아래에 "한 회차에 1,800자까지 담아요."가 있어요. 넘어도 막지 않으므로 이 문구를 둘지 확인해야 해요. [디자인 확인]
7. **나눈 본문** `Text` 회차 번호와 제목, 문단을 이어서 보여 줘요. 상자 안에서 스크롤해요.

:::

관련 정책: SEC-03·19·20, LOG-509

### 가이드 {#s3-2-1}

처음 들어온 사람에게 한 번만 보여 줘요(LOG-514). 4장의 문구는 [처음 안내 4장](/policy/session-review#s1-2) 표에 있어요.

::: figure 3.2-1 가이드 1장 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3203-32664))

<div class="shot"><a href="/screens/c2-3-2-1.webp" target="_blank" rel="noopener"><img src="/screens/c2-3-2-1.webp" alt="3.2-1 가이드 1장" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **강조할 곳** `Highlight` 설명하는 자리만 밝게 보여 줘요.
2. **말풍선** `Popover` 몇 장째인지(1 / 4), 제목, 설명이에요.
3. **건너뛰기** `Text Button`
   - → 누르면 가이드를 닫고 본문을 보여 줘요.
4. **다음** `Button`
   - → 누르면 다음 장으로 가요.

:::

| Figma | 장 | 움직임 |
| --- | --- | --- |
| [3.2-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3203-32664) | 1 회차 나누기 | — |
| [3.2-2](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-32964) → [3.2-2-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-33275) | 2 제목 고치기 | 1.5초 뒤 제목을 누른 모습으로 |
| [3.2-3](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-33832) → [3.2-3-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-33906) | 3 본문 고치기 | 1.5초 뒤 문단을 누른 모습으로 |
| [3.2-4](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-34412) | 4 회차 삭제 | — |

### 회차 나누기 {#s3-2-7}

::: figure 3.2-6 문단 사이에 마우스를 올림 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3158-134030))

<div class="shot"><a href="/screens/c2-3-2-6.webp" target="_blank" rel="noopener"><img src="/screens/c2-3-2-6.webp" alt="3.2-6 문단 사이에 마우스를 올림" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **여기서 나누기** `Button` 문단 사이에 마우스를 올리면 점선과 함께 보여요. 문단 중간에서는 나눌 수 없어요(SEC-11).
   - → 누르면 그 자리에서 다음 회차가 시작돼요.

:::

::: figure 3.2-7 회차를 나눈 뒤 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3174-135187))

<div class="shot"><a href="/screens/c2-3-2-7.webp" target="_blank" rel="noopener"><img src="/screens/c2-3-2-7.webp" alt="3.2-7 회차를 나눈 뒤" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **새 회차** `Divider` 두 회차의 제목은 원래 제목 뒤에 (1), (2)를 붙여요(LOG-512). 뒤 회차 번호는 하나씩 밀려요.
2. **되돌리기** `Snackbar` "1회차를 2개로 나눴어요. [되돌리기]" 3초 동안 누를 수 있어요.
3. **회차별 글자 수** `List` 나누자마자 다시 세요.

:::

### 문단과 제목 고치기 {#s3-2-9}

문단이나 제목에 마우스를 올리면 바탕이 바뀌고([3.2-8](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3175-136346), [3.2-10](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3175-137896)), 누르면 그 자리에서 입력 칸이 열려요.

::: figure 3.2-9 문단 고치는 중 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3175-136463))

<div class="shot"><a href="/screens/c2-3-2-9.webp" target="_blank" rel="noopener"><img src="/screens/c2-3-2-9.webp" alt="3.2-9 문단 고치는 중" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **문단 입력 칸** `Text Area` 문장마다 한 줄씩 띄워 보여 줘요. 줄을 바꾸면 문단이 둘로 끊겨요(SEC-34). 치는 동안 왼쪽 글자 수가 바로 바뀌어요.
2. **취소** `Button` 처음 글로 돌아가요.
3. **적용** `Button` 고친 글로 바꿔요.

:::

::: figure 3.2-11 회차 제목 고치는 중 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3175-137622))

<div class="shot"><a href="/screens/c2-3-2-11.webp" target="_blank" rel="noopener"><img src="/screens/c2-3-2-11.webp" alt="3.2-11 회차 제목 고치는 중" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **제목 입력 칸** `Inline Text Field` 1–30자. Enter로 저장하고 Esc로 취소해요. 바깥을 눌러도 반영돼요.

:::

### 회차 삭제 {#s3-2-13}

::: figure 3.2-12 2회차 제목에 마우스를 올림 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3175-138217))

<div class="shot"><a href="/screens/c2-3-2-12.webp" target="_blank" rel="noopener"><img src="/screens/c2-3-2-12.webp" alt="3.2-12 2회차 제목에 마우스를 올림" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **휴지통** `Icon Button` 2회차부터 제목에 마우스를 올리면 보여요. 1회차는 삭제할 수 없어요(LOG-513).
   - 상태: default, hover([3.2-12-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3176-138464))
   - → 누르면 3.2-13 확인 창이 떠요.

:::

::: figure 3.2-13 회차 삭제 확인 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3365-17348))

<div class="shot"><a href="/screens/c2-3-2-13.webp" target="_blank" rel="noopener"><img src="/screens/c2-3-2-13.webp" alt="3.2-13 회차 삭제 확인" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **삭제 확인** `Dialog` "'2회차 | 고조선과 삼국시대'를 삭제할까요? / 삭제한 회차는 학습 목록에 나오지 않아요. 뒤 회차 번호는 하나씩 앞당겨져요."
2. **취소** `Button`
3. **삭제하기** `Button` 빨간 버튼이에요.
   - → 누르면 그 회차의 글이 빠지고 "2회차를 삭제했어요. [되돌리기]"를 3초 동안 보여 줘요([3.2-14](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3203-23315)).

:::

### 1,800자를 넘었을 때 {#s3-2-16}

경고만 하고 막지 않아요. 나누지 않아도 [이대로 시작하기]를 누를 수 있어요(SEC-20, 2027-01-02 PM 결정).

::: figure 3.2-16 글자 수 초과 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3203-23580))

<div class="shot"><a href="/screens/c2-3-2-16.webp" target="_blank" rel="noopener"><img src="/screens/c2-3-2-16.webp" alt="3.2-16 글자 수 초과" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **경고** `Snackbar` "1회차가 1,800자를 넘었어요. 문단 사이를 눌러 나눠 주세요." 저절로 사라지지 않아요.
2. **넘은 회차** `List Item` 글자 수와 막대가 빨간색이에요.
3. **나눌 자리** `Button` 1,800자가 되기 전 마지막 문단 사이에 "여기까지 1,800자 | 여기서 나누기"를 빨간 점선으로 보여 줘요.
4. **이대로 시작하기** `Button` 넘는 회차가 있어도 누를 수 있어요(SEC-20). 그림에는 누를 수 없는 회색으로 남아 있어요. [디자인 확인]
   - → 누르면 회차를 확정하고 4.0 회차 목록으로 가요.

:::

Figma에는 아래 창이 있어요. 1,800자를 넘어도 막지 않기로 해서, 창을 둘지와 문구를 다시 정해요(SEC-39). [디자인 확인]

::: figure 3.2-17 글자 수를 넘긴 채로 나가기 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3203-23834))

<div class="shot"><a href="/screens/c2-3-2-17.webp" target="_blank" rel="noopener"><img src="/screens/c2-3-2-17.webp" alt="3.2-17 글자 수를 넘긴 채로 나가기" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **나가기 확인** `Dialog` "회차가 저장되지 않았어요. / 마지막으로 수정한 부분까지만 저장되었어요. 문단 사이를 눌러 수정을 마무리해주세요."
2. **나가기** `Button`
   - → 누르면 내 자료로 가요.
3. **계속 수정하기** `Button`
   - → 누르면 창을 닫아요.

:::

### 전체 다시 나누기와 저장 실패 {#s3-2-18}

::: figure 3.2-18 전체 다시 나누기 확인 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3203-24578))

<div class="shot"><a href="/screens/c2-3-2-18.webp" target="_blank" rel="noopener"><img src="/screens/c2-3-2-18.webp" alt="3.2-18 전체 다시 나누기 확인" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **확인** `Dialog` "회차를 처음부터 다시 나눌까요? / 직접 고친 내용이 모두 사라져요."
2. **전체 다시 나누기** `Button`
   - → 누르면 3.1-1처럼 기다려요. 실패하면 앞의 회차 목록이 그대로 남아요(LOG-508).

:::

::: figure 3.2-19 저장하지 못할 때 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3365-20374))

<div class="shot"><a href="/screens/c2-3-2-19.webp" target="_blank" rel="noopener"><img src="/screens/c2-3-2-19.webp" alt="3.2-19 저장하지 못할 때" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **경고** `Snackbar` "기록을 저장하지 못하고 있어요. 연결되면 자동으로 저장돼요. 인터넷 연결을 확인해 주세요." 그동안 [전체 다시 나누기]와 [이대로 시작하기]를 누를 수 없어요.

:::

관련 정책: SEC-11·20·34, LOG-508·509·512·513

## 3.3 나누기 실패 · SCR-SEC-04 {#s3-3}

AI가 회차를 나누지 못했을 때예요. [나누지 않고 시작]은 없어요(LOG-502).

::: figure 3.3-1 나누기 실패 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3203-25186))

<div class="shot"><a href="/screens/c2-3-3-1.webp" target="_blank" rel="noopener"><img src="/screens/c2-3-3-1.webp" alt="3.3-1 나누기 실패" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **제목** `Title` "회차를 나누지 못했어요 / 원문은 그대로 있어요. 다시 나누거나 자료를 삭제할 수 있어요."
2. **삭제** `Button`
   - → 누르면 3.3-2 확인 창이 떠요.
3. **다시 나누기** `Button` 화면의 주 버튼이에요.
   - → 누르면 3.1-1로 가요.
4. **이럴 때 자주 생겨요** `Card` 스캔한 쪽이 흐릴 때, 제목 없이 글만 이어질 때, 표·그림이 많을 때를 알려요.
5. **내 자료로 돌아가기** `Text Button`
   - → 누르면 내 자료로 가요. 카드에서 [자세히 보기]를 누르면 이 화면으로 다시 와요.

:::

::: figure 3.3-2 삭제 확인 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-33665))

<div class="shot"><a href="/screens/c2-3-3-2.webp" target="_blank" rel="noopener"><img src="/screens/c2-3-3-2.webp" alt="3.3-2 삭제 확인" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **삭제 확인** `Dialog` [1.1-5](/screens/home#s1-1-4)와 같은 창이에요.
2. **취소** `Button`
3. **삭제하기** `Button`
   - → 누르면 자료를 지우고 내 자료로 가요.

:::

관련 정책: LOG-502·508, HOM-05

## 아직 정할 것 {#open}

- 실패 화면을 서버 문제와 자료 문제로 나눈 모양(SEC-38). 나누기로 정했지만 최종 화면은 한 가지예요.
- AI가 글을 요약하지 않기로 정하면 3.2의 "요약한 내용"과 3.1의 "핵심만 남겨"를 고쳐야 해요(SEC-35).
- 전체 다시 나누기가 실패한 뒤 돌아가는 길과 [삭제]를 둘지(SEC-28)
- 1,800자를 넘었을 때의 그림(3.2-16)은 [이대로 시작하기]가 회색이에요. 누를 수 있는 모양으로 고쳐야 해요(SEC-20). [디자인 확인]
- 1,800자를 넘긴 채로 나갈 때의 창(3.2-17)을 둘지(SEC-39). 막지 않기로 해서 "회차가 저장되지 않았어요"가 맞지 않아요.
- 고친 내용을 언제 저장할지(SEC-36)와 서버가 확정을 거절할 때의 문구(SEC-25)
- 확정하지 않고 나온 자료의 카드(HOM-17)
- 스낵바 자리(TRN-36)

## 참고 {#ref}

### 관련 문서 {#related}

::: refs

- 정책: [나눈 본문 고치기](/policy/session-review) 고칠 수 있는 것, 가이드 문구, 확정
- 정책: [회차 나누기](/policy/session-split) AI가 나누는 방법과 실패
- 화면: [4.0 회차 목록](/screens/transcription#s4-0) 확정하면 가는 곳

:::

### 상태와 기록 {#status}

|  |  |
| --- | --- |
| 화면 ID | SCR-SEC-01·04·05. SCR-SEC-02·03은 없앰 |
| 상태 | 2사이클 최종 화면 기준. 남은 것은 [아직 정할 것](#open) |
| 2027-01-02 | 1,800자를 넘어도 [이대로 시작하기]를 누를 수 있게 바꿈(SEC-20). 그림과 다른 곳은 [디자인 확인]으로 표시 |
| 2027-01-02 | 2사이클 최종 화면으로 다시 씀: 회차 확인·조정과 조정 시안 A·B·C를 빼고 나눈 본문 고치기를 넣음 |
| 2026-12-18 | 12/17 디자이너 수정본으로 3.2.6 직접 내용 수정하기(SCR-SEC-05)를 새로 적음: 스크롤스파이, 회차 구분선(끌기·제목 수정·삭제), 문단 사이 나누기, 글자 수 오류. 정책과 다른 곳은 SEC-33 [결정 대기] |
| 2026-12-11 | 3.1 나가기 안내: 카드는 회차를 나누기 시작하면 보이고, 글 뽑는 중에는 없음(HOM-12, 12/11 PM 결정) |
| 2026-12-08 | AI가 경계를 정하도록 바뀐 것을 반영(ADR-0011): 3.1 진행, 3.2 전체 다시 나누기·확정 분량, 3.3 실패 처리 |
| 2026-11-29 | 새 틀로 옮김(한눈에 보기, 화면별 한 줄 답, 화면 요소 목록) |
| 2026-11-23 | 와이어프레임 작성(1920×1080 설계서 보드) |
