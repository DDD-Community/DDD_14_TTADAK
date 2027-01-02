---
title: "필사 화면"
description: "회차 목록에서 단계를 골라 따라 쓰고 빈칸을 채우는 화면이에요. 요약본, 건너뛴 문장 안내, 단계 완료도 여기 있어요."
aliases:
  "todo": "open"
  "s4-3": "s4-2"
  "s4-3-a": "s4-2"
  "s4-3-b": "s4-2"
  "s4-3-c": "s4-2"
  "s4-3-cmp": "s4-2"
  "s4-4": "removed"
  "s4-4-a": "removed"
  "s4-4-b": "removed"
  "s4-4-cmp": "removed"
  "s4-5": "removed"
  "s4-6": "s4-1-12"
  "s4-7": "s4-1-8"
---

## 한눈에 보기 {#summary}

| 화면 | 이름 | 하는 일 | 화면 ID |
| --- | --- | --- | --- |
| 4.0 | 회차 목록 | 회차마다 따라 쓰기와 빈칸의 진행을 보고 이어서 함 | SCR-TRN-01 |
| 4.0-10 | 요약본 | 자료 전체 글을 읽고 PDF로 저장 | — |
| 4.1 | 따라 쓰기 | 원문 위에 그대로 따라 침 | SCR-TRN-02 |
| 4.1-8 | 건너뛴 문장 안내 | 안 쓴 문장이 남았을 때 마저 쓸지 완료할지 고름 | SCR-TRN-07 |
| 4.1-12 | 단계 완료 | 다음 단계나 다음 회차로 | SCR-TRN-06 |
| 4.2 | 빈칸 | 빈칸에 들어갈 낱말만 침 | SCR-TRN-03 |

::: tip 화면 번호가 1사이클과 달라요

회차 목록은 4.1에서 4.0으로, 따라 쓰기는 4.2에서 4.1로, 빈칸은 4.3에서 4.2로 바뀌었어요. 화면 ID는 그대로예요.

:::

## 사용자 흐름 {#flow}

회차 목록에서 단계를 고르고, 따라 쓰기를 마치면 빈칸으로, 빈칸을 마치면 다음 회차로 가요.

1. 4.0 회차 목록에서 파란 버튼을 누르면 지금 할 단계가 열려요. 순서는 권할 뿐 잠그지 않아서 빈칸부터 해도 돼요(TRN-11).
2. 4.1 따라 쓰기를 마치면 완료 화면에서 빈칸으로 이어져요.
3. 4.2 빈칸을 마치면 다음 회차로 이어져요. 마지막 회차면 회차 목록으로 돌아가요.

::: tip 그림과 규칙의 기준

그림은 2027-01-02에 [Figma "2사이클 UI - 최종본"](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3065-13400)에서 가져왔어요. 화면 모양과 문구는 Figma, 동작은 [정책서](/policy/how-to-read)가 기준이에요. 둘이 다르면 `[디자인 확인]`으로 표시했어요. 그림의 번호는 아래 설명의 번호와 같고, 그림을 누르면 크게 열려요.

:::

## 4.0 회차 목록 · SCR-TRN-01 {#s4-0}

회차마다 따라쓰기와 빈칸 버튼이 따로 있어요. 진행은 원으로 보여 주고 % 숫자는 쓰지 않아요(LOG-914).

::: figure 4.0-1 처음 시작 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3065-69450))

<div class="shot"><a href="/screens/c2-4-0-1.webp" target="_blank" rel="noopener"><img src="/screens/c2-4-0-1.webp" alt="4.0-1 처음 시작" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **자료 이름** `Title`
2. **안내 문구** `Text` 처음에는 "아직 학습을 시작하지 않았어요. 1회차부터 시작해볼까요?"예요. 진행에 따라 [세 가지](/policy/progress#s3-4)로 바뀌어요.
3. **자료 정보** `Text` 전체 회차, 총 분량, 예상 학습 시간이에요. 시작한 뒤에는 "남은 학습 시간"으로 바뀌어요.
4. **요약본** `Link` "{파일 이름} 요약본"
   - → 누르면 4.0-10 요약본으로 가요.
5. **회차 줄** `List Item` 번호, 제목, 예상 시간이에요. 지금 할 회차만 하늘색 바탕이에요.
6. **따라쓰기** `Button` 진행 원, 단계 이름, 상태(시작 / 이어서 / 다시하기)를 함께 보여 줘요. 파란 버튼은 화면에 하나예요.
   - → 누르면 4.1 따라 쓰기로 가요. "다시하기"면 4.0-6 확인 창이 먼저 떠요.
7. **빈칸** `Button` 따라쓰기 버튼과 같은 모양이에요. 따라 쓰기 전에도 누를 수 있어요.
   - → 누르면 4.2 빈칸으로 가요.

:::

::: figure 4.0-2 돌아왔을 때 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3143-126603))

<div class="shot"><a href="/screens/c2-4-0-2.webp" target="_blank" rel="noopener"><img src="/screens/c2-4-0-2.webp" alt="4.0-2 돌아왔을 때" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **안내 문구** `Text` "고려시대가 아직 끝나지 않았어요. 이어서 학습해볼까요?"
2. **남은 학습 시간** `Text` 세는 법은 LOG-1107에서 정해요.
3. **완료 배지** `Badge` 그림은 두 단계를 모두 마친 회차에 보여요. 회차 완료 기준은 아직 정하지 않았어요(LOG-905).
4. **마친 단계** `Button` 진행 원이 ✓, 상태가 "다시하기"예요.
5. **지금 할 회차** `List Item` 앞 회차부터 봐서 100%가 아닌 첫 단계가 파란 버튼이에요.

:::

### 다시 하기 {#s4-0-6}

::: figure 4.0-6 따라 쓰기 다시 하기 확인 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3426-92092))

<div class="shot"><a href="/screens/c2-4-0-6.webp" target="_blank" rel="noopener"><img src="/screens/c2-4-0-6.webp" alt="4.0-6 따라 쓰기 다시 하기 확인" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **확인** `Dialog` "따라쓰기를 처음부터 다시 할까요? / 지금까지 쓴 내용은 지워지고 0%부터 시작해요." 빈칸은 "빈칸을 처음부터 다시 할까요?"예요([4.0-7](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3426-92344)).
2. **취소** `Button`
3. **다시 하기** `Button`
   - → 누르면 그 단계를 새 차례로 시작해요(LOG-909).

:::

### 이 묶음의 화면 {#s4-0-list}

| Figma | 언제 | 다른 점 |
| --- | --- | --- |
| [4.0-3](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3143-127682) | 문장을 건너뛰고 나왔을 때 | 따라쓰기가 파란 버튼 "이어서". 어느 문장을 열지는 LOG-906 |
| [4.0-8](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3143-129656) | 빈칸만 끝냈을 때 | 다음 회차의 따라쓰기가 파란 버튼 |
| [4.0-9](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3143-130809) | 빈칸을 끝내고 따라 쓰기를 하던 중 | 그 회차의 따라쓰기가 파란 버튼 |
| [4.0-12](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3143-128120) | 모두 끝냈을 때 | "한국사_핵심정리를 모두 마쳤어요. 다시 학습해볼까요?" 파란 버튼 없음 |

관련 정책: LOG-905·906·909·914, TRN-11·21

## 4.0-10 요약본 {#s4-0-10}

필사하지 않을 때도 자료 전체 글을 읽어요(TRN-30).

::: figure 4.0-10 요약본 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3158-133314))

<div class="shot"><a href="/screens/c2-4-0-10.webp" target="_blank" rel="noopener"><img src="/screens/c2-4-0-10.webp" alt="4.0-10 요약본" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **나가기** `Icon Button`
   - → 누르면 회차 목록으로 가요.
2. **제목** `Title` "요약본"과 파일 이름이에요.
3. **PDF로 저장** `Button`
   - → 누르면 "자료 이름_요약본.pdf"로 바로 저장하고 "PDF로 저장했어요."를 3초 동안 보여 줘요([4.0-11](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3158-134434)).
4. **본문** `Text` 회차 제목으로 나눠 이어서 보여 줘요. 문장 앞 번호와 부호도 남겨요.

:::

PDF는 A4예요. 관련 정책: TRN-30, SEC-35

## 4.1 따라 쓰기 · SCR-TRN-02 {#s4-1}

원문 위에 그대로 따라 쳐요. 똑같이 치면 저절로 다음 문장으로 가요(TRN-10).

::: figure 4.1-2 입력 중 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-37336))

<div class="shot"><a href="/screens/c2-4-1-2.webp" target="_blank" rel="noopener"><img src="/screens/c2-4-1-2.webp" alt="4.1-2 입력 중" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **나가기** `Icon Button` 마지막으로 연 문장 위치를 저장하고, 치다 만 글은 저장하지 않아요(TRN-12).
   - → 누르면 회차 목록으로 가요. 먼저 뜨는 확인 창은 [아직 정할 것](#open)을 봐 주세요.
2. **회차** `Badge` 회차 번호와 제목이에요.
3. **단계** `Chip` 따라쓰기 / 빈칸. 지금 단계는 테두리, 마친 단계는 ✓로 보여 줘요.
   - 상태: default, selected, done
4. **문단 진행** `Progress` 문단마다 한 칸이고, 쓴 만큼 차요.
5. **남은 문단** `Text` 남은 문단 수예요.
6. **안내** `Caption` "원문을 보며 그대로 따라 쳐 보세요."
7. **원문과 입력** `Typing Area` 문단을 보여 주고, 지금 문장에 커서가 있어요. 친 글자는 검은색, 아직 안 친 글자는 회색이에요.
8. **이전 문장** `Text Button` Shift+Enter. 앞 문장에 쓴 글을 지우고 처음부터 다시 쳐요(LOG-709).
9. **건너뛰기** `Text Button` Cmd+Enter(Windows는 Ctrl+Enter).
   - → 누르면 4.1-5처럼 "건너뜀"을 남기고 다음 문장으로 가요.

:::

문장을 다 치면 ✓가 보이고 저절로 다음 문장으로 가요([4.1-3](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-37865) → [4.1-4](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-38119)). 규칙은 바로 넘어가는 것인데(LOG-707), Figma에는 0.5초 뒤로 적혀 있어요. [디자인 확인]

### 건너뜀과 경고 {#s4-1-5}

::: figure 4.1-5 건너뜀 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-38276))

<div class="shot"><a href="/screens/c2-4-1-5.webp" target="_blank" rel="noopener"><img src="/screens/c2-4-1-5.webp" alt="4.1-5 건너뜀" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **건너뜀** `Badge` 건너뛴 문장 끝에 보여요. 문단 진행은 쓴 만큼만 차요.
2. **다음 문장** `Typing Area` 커서가 다음 문장 맨 앞으로 가요.
3. **안내** `Snackbar` "건너뛴 문장은 마지막에 다시 확인할 수 있어요." 3초 뒤 사라져요.

:::

::: figure 4.1-6 붙여넣기 막음 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-48274))

<div class="shot"><a href="/screens/c2-4-1-6.webp" target="_blank" rel="noopener"><img src="/screens/c2-4-1-6.webp" alt="4.1-6 붙여넣기 막음" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **경고** `Snackbar` "붙여넣기를 사용할 수 없어요. 직접 필사해주세요." 3초 뒤 사라져요.

:::

::: figure 4.1-7 한/영 키가 바뀌었을 때 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3365-18683))

<div class="shot"><a href="/screens/c2-4-1-7.webp" target="_blank" rel="noopener"><img src="/screens/c2-4-1-7.webp" alt="4.1-7 한/영 키가 바뀌었을 때" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **경고** `Snackbar` "한/영키를 확인해주세요" 잘못 친 칸을 지우면 사라져요(LOG-715).
2. **입력 영역** `Typing Area` 카드 테두리와 문단 진행이 빨간색으로 바뀌어요.

:::

틀린 글자가 있으면 빨간색으로 보여 주고 다음 문장으로 넘어가지 않아요(TRN-07, LOG-708).

### 이 묶음의 화면 {#s4-1-list}

| Figma | 언제 | 다른 점 |
| --- | --- | --- |
| [4.1-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-35385) | [한 번 더]를 누름 | 새 차례로 첫 문장부터 |
| [4.1-2-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-37499) · [4.1-4-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3715-20906) | [이전 문장]을 누름 | 그림은 쓴 글이 남지만, 규칙은 지우고 다시 침(LOG-709) |
| [4.1-13](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3287-89933)–[4.1-24](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3287-92730) | 빈칸을 먼저 끝낸 뒤 따라 쓰기 | 빈칸 칩만 완료 표시 |
| [4.1-2-2](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-37713) | 필사 안내 문구를 끔 | 3사이클로 미룸. 2사이클에는 만들지 않음 |

관련 정책: TRN-06·07·10·12·22, LOG-705–709·714·715

## 4.1-8 건너뛴 문장 안내 · SCR-TRN-07 {#s4-1-8}

마지막 문장까지 갔는데 안 쓴 문장이 남으면 창으로 알려요. 따라 쓰기와 빈칸이 같은 창을 써요(LOG-904).

::: figure 4.1-8 건너뛴 문장 안내 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3287-107938))

<div class="shot"><a href="/screens/c2-4-1-8.webp" target="_blank" rel="noopener"><img src="/screens/c2-4-1-8.webp" alt="4.1-8 건너뛴 문장 안내" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **제목과 설명** `Dialog` "2문장이 남았어요 / 건너뛴 문장을 마저 쓰면 이 단계를 마쳐요."
2. **동의** `Checkbox` "건너뛴 문장이 있어도 100% 완료로 처리돼요. 내용을 확인했고 동의해요."
3. **남은 문장 쓰기** `Button`
   - → 누르면 맨 앞의 안 쓴 문장을 열어요([4.1-10](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-52369), [4.1-11](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-52549)).
4. **지금 완료하기** `Button` 동의해야 누를 수 있어요([4.1-9](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3287-107786)).
   - 상태: disabled, default
   - → 누르면 단계 완료로 가요. 진행은 100%예요.

:::

빈칸에서는 [4.2-5-4](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3739-20506)·[4.2-5-5](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3739-20838)가 같은 창이에요. [남은 문장 쓰기]를 누르면 못 채운 빈칸만 다시 채워요([4.2-5-6](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3746-21014)). 이 창을 그대로 둘지는 아직 정하지 않았어요(TRN-37). 관련 정책: LOG-902–904

## 4.1-12 단계 완료 · SCR-TRN-06 {#s4-1-12}

단계를 마치면 다음에 할 일을 권해요. 글자 수, 정확도, 점수는 보여 주지 않아요(TRN-15).

::: figure 4.1-12 따라 쓰기 단계 완료 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-53443))

<div class="shot"><a href="/screens/c2-4-1-12.webp" target="_blank" rel="noopener"><img src="/screens/c2-4-1-12.webp" alt="4.1-12 따라 쓰기 단계 완료" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **완료 제목** `Title` "따라쓰기 단계를 마쳤어요"와 회차 이름이에요.
2. **회차 목록으로** `Button`
   - → 누르면 4.0으로 가요.
3. **한 번 더** `Button` 연한 파랑이에요.
   - → 누르면 확인 없이 그 단계를 새 차례로 시작해요(LOG-909).
4. **빈칸 필사 시작하기** `Button` 화면의 주 버튼이에요.
   - → 누르면 4.2 빈칸으로 가요.

:::

::: figure 4.2-10 빈칸 단계 완료 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-107093))

<div class="shot"><a href="/screens/c2-4-2-10.webp" target="_blank" rel="noopener"><img src="/screens/c2-4-2-10.webp" alt="4.2-10 빈칸 단계 완료" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **완료 제목** `Title` "빈칸 필사 단계를 마쳤어요"와 회차 이름이에요.
2. **회차 목록으로** `Button`
3. **한 번 더** `Button`
4. **다음 회차 진행하기** `Button` 마지막 회차면 없어요.
   - → 누르면 다음 회차의 따라 쓰기로 가요.

:::

| Figma | 언제 | 버튼 |
| --- | --- | --- |
| [4.1-12](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3255-53443) | 따라 쓰기를 마침 | [회차 목록으로] [한 번 더] [빈칸 필사 시작하기] |
| [4.1-25](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3287-92777) | 따라 쓰기를 마침(빈칸은 이미 끝냄) | [회차 목록으로] [한 번 더] [다음 회차 진행하기]. 마지막 회차면 [다음 회차 진행하기] 없음 |
| [4.2-10](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-107093) · [4.2-21](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-108183) | 빈칸을 마침 · 따라 쓰기가 남았을 때도 같음 | [회차 목록으로] [한 번 더] [다음 회차 진행하기] |
| [4.2-11](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-107149) · [4.2-22](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-108239) | 마지막 회차의 빈칸을 마침 | [회차 목록으로] [한 번 더] |

관련 정책: TRN-15·34, LOG-909

## 4.2 빈칸 · SCR-TRN-03 {#s4-2}

빈칸에 들어갈 낱말만 쳐요. 나머지 글은 저절로 채워져요(TRN-16).

::: figure 4.2-5 입력 중 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-106425))

<div class="shot"><a href="/screens/c2-4-2-5.webp" target="_blank" rel="noopener"><img src="/screens/c2-4-2-5.webp" alt="4.2-5 입력 중" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **안내** `Caption` "빈칸에 들어갈 낱말만 입력하세요."
2. **힌트** `Button` 단축키는 Tab이에요. 횟수 제한은 없어요.
   - → 누르면 지금 빈칸에 초성과 글자가 차례로 열려요.
3. **지금 빈칸** `Inline Text Field` 파란 점선 칸이에요. 낱말만 가리고 조사는 밖에 보여 줘요(LOG-808).
   - 상태: default, focus, error, done
4. **힌트 말풍선** `Tooltip` 커서가 빈칸에 들어가면 "힌트 Tab"이 떠요. 힌트를 보거나 치기 시작하면 사라져요.
5. **문단 진행** `Progress` 맞힌 빈칸만큼 차요.

:::

나가기, 회차, 단계, [이전 문장], [건너뛰기]는 4.1과 같아요.

### 힌트 {#s4-2-7}

::: figure 4.2-7 힌트를 한 번 봄 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-106779))

<div class="shot"><a href="/screens/c2-4-2-7.webp" target="_blank" rel="noopener"><img src="/screens/c2-4-2-7.webp" alt="4.2-7 힌트를 한 번 봄" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **힌트 글자** `Text` 빈칸 안에 회색으로 열려요. 글자마다 초성, 글자 순서예요. 예: ㄸ _ _ → 뗀 _ _ → 뗀 ㅅ _ → 뗀 석 _ → 뗀 석 ㄱ → 뗀 석 기(LOG-809).

:::

낱말이 다 보여도([4.2-3](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-108693), [4.2-8](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-107203)) 직접 쳐야 넘어가요.

### 틀림, 완료, 건너뜀 {#s4-2-9}

::: figure 4.2-9 빈칸 틀림 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-106935))

<div class="shot"><a href="/screens/c2-4-2-9.webp" target="_blank" rel="noopener"><img src="/screens/c2-4-2-9.webp" alt="4.2-9 빈칸 틀림" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **틀린 칸** `Inline Text Field` 틀린 칸만 빨간 테두리와 빨간 글자로 보여 주고 한 번 흔들어요(LOG-811).

:::

그림에는 카드 테두리와 문단 진행도 빨간색으로 남아 있어요. 규칙은 틀린 칸만이에요(TRN-07). [디자인 확인]

::: figure 4.2-6 문장 완료 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-106595))

<div class="shot"><a href="/screens/c2-4-2-6.webp" target="_blank" rel="noopener"><img src="/screens/c2-4-2-6.webp" alt="4.2-6 문장 완료" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **완료한 문장** `Text` 맞힌 낱말에 밑줄이 있고 문장 끝에 ✓가 보여요. 카드 테두리가 파란색이 돼요.

:::

::: figure 4.2-5-3 건너뜀 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-111541))

<div class="shot"><a href="/screens/c2-4-2-5-3.webp" target="_blank" rel="noopener"><img src="/screens/c2-4-2-5-3.webp" alt="4.2-5-3 건너뜀" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **건너뜀** `Badge` 맞힌 빈칸은 남기고, 못 채운 빈칸은 정답 없이 비워 둬요(LOG-812).
2. **안내** `Snackbar` 따라 쓰기와 같은 문구예요.

:::

### 이 묶음의 화면 {#s4-2-list}

| Figma | 언제 | 다른 점 |
| --- | --- | --- |
| [4.2-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-108293) | 시작 | 첫 빈칸에 커서 |
| [4.2-2](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-108561)–[4.2-2-4](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-110833) | 첫 빈칸에서 힌트를 봄 | 한 번 누를 때마다 한 장 |
| [4.2-4](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-109089) | 첫 빈칸 틀림 | 4.2-9와 같음 |
| [4.2-5-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-110201) | [이전 문장]을 누름 | 그림은 쓴 글이 남지만, 규칙은 지우고 다시 침(LOG-709) |
| [4.2-12](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-108427)–[4.2-20](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-108025) | 따라 쓰기 전에 빈칸부터 | 따라쓰기 칩에 ✓가 없음 |
| [4.2-5-2](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-110533) | 필사 안내 문구를 끔 | 3사이클로 미룸. 2사이클에는 만들지 않음 |

관련 정책: TRN-03·16·23, LOG-711·808·809·811–813

## 2사이클에 없는 화면 {#removed}

1사이클 설계서에 있던 아래 화면은 만들지 않아요.

| 옛 번호 | 이름 | 화면 ID | 까닭 |
| --- | --- | --- | --- |
| 4.4 | 백지 | SCR-TRN-04 | 단계를 없앰(TRN-02) |
| 4.5 | 백지 비교 | SCR-TRN-05 | 단계를 없앰(TRN-02) |
| 5.1 · 5.2 | 퀴즈 풀기 · 퀴즈 결과 | SCR-QIZ-01·02 | 빈칸 단계가 곧 퀴즈(TRN-16) |

## 아직 정할 것 {#open}

- 필사 중 X를 눌렀을 때의 확인 창. 정책에는 있는데(LOG-906) 최종 화면 4.1·4.2에는 없어요. [디자인 확인]
- [이전 문장]을 누른 그림 6장(4.1-2-1, 4.1-4-1, 4.1-14-1, 4.1-16-1, 4.2-5-1, 4.2-16-1)이 옛 규칙이에요(LOG-709). 버튼의 새 이름은 TRN-35에서 정해요. [디자인 확인]
- 따라 쓰기에서 틀린 글자·조합 중·넘침의 모양(LOG-713)과 문장을 마쳤을 때의 테두리(TRN-07). [디자인 확인]
- 문장을 마친 뒤 넘어가는 때. 규칙은 바로, Figma는 0.5초 뒤(LOG-707). [디자인 확인]
- 빈칸이 틀렸을 때 카드 테두리와 문단 진행의 빨간색(TRN-07). [디자인 확인]
- 회차 목록의 진행 원을 맞힌 빈칸으로 셀지, [이전 문장]으로 지운 만큼 문단 진행이 줄지([빈칸 2장](/policy/blanks#s3-2))
- 다시 들어왔을 때 여는 문장(LOG-906), 회차 완료 기준(LOG-905)
- 문장 부호와 번호를 칠지(TRN-33), 어떤 낱말을 빈칸으로 낼지(LOG-814)
- 스낵바 자리(TRN-36), 건너뛴 문장 안내 창을 둘지(TRN-37), 마지막 회차에서 따라 쓰기를 권할지(TRN-34)

## 참고 {#ref}

### 관련 문서 {#related}

::: refs

- 정책: [필사](/policy/transcription) 단계와 화면 규칙
- 정책: [따라 쓰기 입력](/policy/typing) 비교, 단축키, 스낵바
- 정책: [빈칸](/policy/blanks) 힌트와 정답
- 정책: [진행·이어서 하기](/policy/progress) 진행 원과 버튼, 안내 문구

:::

### 상태와 기록 {#status}

|  |  |
| --- | --- |
| 화면 ID | SCR-TRN-01–03·06·07. SCR-TRN-04·05는 없앰 |
| 상태 | 2사이클 최종 화면 기준. 남은 것은 [아직 정할 것](#open) |
| 2027-01-02 | 2사이클 최종 화면으로 다시 씀: 번호를 4.0–4.2로 바꾸고 요약본을 더함. 빈칸 시안, 백지, 백지 비교를 뺌 |
| 2026-12-13 | 4.1 회차 줄: 하던 회차의 "약 n분 남음"과 진행률 %를 뺌(Figma 4.0 회차 목록 그대로, 12/13 PM 결정). 단계 칩 상태의 "(문장 위치)"를 뺌 |
| 2026-12-12 | 4.7 건너뛴 문장 안내(SCR-TRN-07)를 더함. 안 쓴 문장이 남은 단계 끝 화면(LOG-904, 12/12 PM 결정) |
| 2026-12-12 | 4.2 ⑥ 정확도의 범위를 적음(#195, LOG-710) |
| 2026-11-29 | 새 틀로 옮김(한눈에 보기, 화면별 한 줄 답, 화면 요소 목록) |
| 2026-11-23 | 와이어프레임 작성(1920×1080 설계서 보드) |
