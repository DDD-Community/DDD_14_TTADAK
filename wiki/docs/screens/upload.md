---
title: "자료 넣기 화면"
description: "파일을 끌어다 놓거나 글을 붙여 넣어 자료를 넣는 화면이에요. 고르자마자 형식과 용량을 검사해요."
aliases:
  "todo": "open"
  "s2-1-2": "s2-2-4"
---

## 한눈에 보기 {#summary}

| 화면 | 이름 | 하는 일 | 화면 ID |
| --- | --- | --- | --- |
| 2.1-1 | 빈 상태 | 파일을 끌어다 놓거나 고름 | SCR-UPL-01 |
| 2.2-4 | 텍스트 붙여넣음 | 글을 붙여 넣고 자료 이름을 정함 | SCR-UPL-02 |
| 2.2-1 | 파일 선택됨 | 검사를 통과한 파일 목록과 자료 이름 | SCR-UPL-03 |
| 2.2-2 | 올릴 수 없는 파일 | 스낵바로 까닭과 해결을 알림 | SCR-UPL-03 |
| 2.2-3 | 나가기 | 넣은 것이 있을 때만 물어봄 | SCR-UPL-03 |

## 사용자 흐름 {#flow}

파일이나 글을 넣고, 검사를 통과하면 회차 나누기로 넘어가요.

1. 파일 올리기 탭에서 파일을 끌어다 놓거나 골라요(UPL-09·10). 또는 텍스트 붙여넣기 탭에서 글을 붙여 넣어요.
2. 고른 파일은 바로 형식과 용량을 검사해요(UPL-05). 통과하면 파일 목록과 자료 이름이 보여요.
3. [회차 나누기]를 누르면 [3.1 회차 나누는 중](/screens/session-split#s3-1)으로 가요(UPL-07).

::: tip 그림과 규칙의 기준

그림은 2027-01-02에 [Figma "2사이클 UI - 최종본"](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3065-13400)에서 가져왔어요. 화면 모양과 문구는 Figma, 동작은 [정책서](/policy/how-to-read)가 기준이에요. 둘이 다르면 `[디자인 확인]`으로 표시했어요. 그림의 번호는 아래 설명의 번호와 같고, 그림을 누르면 크게 열려요.

:::

## 2.1-1 빈 상태 · SCR-UPL-01 {#s2-1-1}

처음 들어오면 파일 올리기 탭이 골라져 있어요. 사이드바 없이 왼쪽 위에 X만 있어요.

::: figure 2.1-1 빈 상태 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-52664))

<div class="shot"><a href="/screens/c2-2-1-1.webp" target="_blank" rel="noopener"><img src="/screens/c2-2-1-1.webp" alt="2.1-1 빈 상태" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **넣는 방법** `Segmented Tab` 파일 올리기 / 텍스트 붙여넣기(UPL-09).
   - 상태: default, selected
2. **끌어 놓는 영역** `Dropzone` "파일을 여기로 드래그하세요 / PDF · DOCX · TXT · MD 파일, 20MB까지"와 [파일 선택]이에요.
3. **AI 안내** `Caption` "올린 글은 AI 제공사로 보내지지만 학습에는 쓰이지 않아요. 다른 사람의 개인정보는 올리지 말아 주세요."
4. **회차 나누기** `Button` 넣은 것이 없으면 누를 수 없어요.
   - 상태: disabled, default

:::

아직 넣은 것이 없으면 X를 눌렀을 때 물어보지 않고 바로 나가요. 관련 정책: UPL-01–03·05·09·22

## 2.2-1 파일 선택됨 · SCR-UPL-03 {#s2-2-1}

검사를 통과한 파일을 목록으로 보여 줘요. 여러 개를 넣으면 한 자료로 묶어요(UPL-10).

::: figure 2.2-1 파일 선택됨 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-52711))

<div class="shot"><a href="/screens/c2-2-2-1.webp" target="_blank" rel="noopener"><img src="/screens/c2-2-2-1.webp" alt="2.2-1 파일 선택됨" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **넣은 파일 수** `Text` "넣은 파일 5개"와 "5 / 10"이에요. 최대 10개예요(LOG-103).
2. **파일 목록** `List` 이름, 형식, 크기와 빼기(×). 높이가 정해져 있어서 많으면 상자 안에서 스크롤해요.
3. **파일 더 넣기** `Button`
4. **자료 이름** `Text Field` 처음 값은 파일 이름이에요. 여러 개면 "첫 파일 이름 외 n개"예요(LOG-107). 최대 30자이고 오른쪽에 글자 수를 보여 줘요.
5. **합치기 안내** `Text` 파일이 여러 개일 때만 "파일 5개를 하나의 자료로 합쳐서 회차를 나눠요."를 보여 줘요.
6. **회차 나누기** `Button` 화면의 주 버튼이에요.
   - → 누르면 3.1 회차 나누는 중으로 가요.

:::

관련 정책: UPL-05·10·11, LOG-102–104·107

## 2.2-4 텍스트 붙여넣음 · SCR-UPL-02 {#s2-2-4}

글을 붙여 넣으면 글자 수와 [모두 지우기]가 보여요. 붙여넣기는 한 번에 하나예요.

::: figure 2.2-4 텍스트 붙여넣음 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3566-19483))

<div class="shot"><a href="/screens/c2-2-2-4.webp" target="_blank" rel="noopener"><img src="/screens/c2-2-2-4.webp" alt="2.2-4 텍스트 붙여넣음" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **글자 수** `Text` "붙여넣은 글"과 "860자"예요.
2. **모두 지우기** `Text Button`
3. **붙여넣은 글** `Text Area` 서식은 가져오지 않아요(LOG-105). 길면 칸 안에서 스크롤해요.
4. **자료 이름** `Text Field` 처음 값은 첫 줄 앞 30자예요(LOG-107).

:::

AI 안내와 [회차 나누기]는 2.2-1과 같아요. 텍스트 탭의 빈 상태는 그려져 있지 않아요. [디자인 확인] 관련 정책: UPL-09·11, LOG-105

## 2.2-2 올릴 수 없는 파일 {#s2-2-2}

검사에 걸린 파일은 목록에 넣지 않고 스낵바로 까닭을 알려요(LOG-104).

::: figure 2.2-2 올릴 수 없는 파일 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3254-105482))

<div class="shot"><a href="/screens/c2-2-2-2.webp" target="_blank" rel="noopener"><img src="/screens/c2-2-2-2.webp" alt="2.2-2 올릴 수 없는 파일" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **경고** `Snackbar` 그림은 PPT를 올렸을 때예요: "PPT는 바로 올릴 수 없어요. PDF로 저장한 뒤 올려 주세요." 다른 경우의 문구는 [오류 문구 표](/policy/files#s4-1)를 따라요.
   - 새 파일을 넣으면 사라지고 2.2-1로 가요.

:::

스낵바 자리는 아직 정하지 않았어요(TRN-36). 관련 정책: UPL-06, LOG-101–103·411

## 2.2-3 나가기 {#s2-2-3}

넣은 것이 있을 때 X를 누르면 먼저 물어봐요.

::: figure 2.2-3 나가기 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3139-52912))

<div class="shot"><a href="/screens/c2-2-2-3.webp" target="_blank" rel="noopener"><img src="/screens/c2-2-2-3.webp" alt="2.2-3 나가기" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **나가기 확인** `Dialog` "자료 넣기를 그만둘까요? / 고른 파일은 저장되지 않아요."
2. **계속 넣기** `Button`
   - → 누르면 창을 닫고 넣던 화면으로 돌아가요.
3. **나가기** `Button` 빨간 버튼이에요.
   - → 누르면 자료 넣기를 닫아요. 어느 화면으로 갈지는 정하지 않았어요.

:::

## 아직 정할 것 {#open}

- AI 안내 문구에 더 적을 것(UPL-22). 최종 화면의 문구는 정책에 적은 내용보다 짧아요.
- 자료 전체가 실패할 때 실패한 파일 이름을 보여 줄지(UPL-21)
- 기본 이름이 30자를 넘을 때 어디를 자를지(LOG-108)
- 나가기를 누르면 가는 화면. Figma와 정책에 적혀 있지 않아요.
- 텍스트 붙여넣기 탭의 빈 상태. [디자인 확인]
- '잘 나오는 자료' 예시(UPL-18). 최종 화면에 없어요. [디자인 확인]

## 참고 {#ref}

### 관련 문서 {#related}

::: refs

- 정책: [자료 업로드](/policy/upload) 받는 것과 넣는 방법
- 정책: [파일·용량·이름](/policy/files) 검사 규칙과 오류 문구
- 화면: [3.1 회차 나누는 중](/screens/session-split#s3-1) 다음 화면

:::

### 상태와 기록 {#status}

|  |  |
| --- | --- |
| 화면 ID | SCR-UPL-01–03 |
| 상태 | 2사이클 최종 화면 기준. 남은 것은 [아직 정할 것](#open) |
| 2027-01-02 | 2사이클 최종 화면으로 다시 씀: 번호를 2.1-1·2.2-1–2.2-4로 바꾸고, 오류를 스낵바로, 나가기 창을 더함 |
| 2026-12-06 | 디자인에 화면 7장(2.1.1–2.2.2) PDF로 전달. 여러 파일 올리기를 정책(UPL-10)에 맞춤. "첫 파일만 받음" 토스트를 빼고, 파일 목록·빼기·더 넣기, 검사 중 문구를 정함. 자료 이름 30자로 맞춤 |
| 2026-11-29 | 파일 줄에서 PDF 쪽 수를 뺌 |
| 2026-11-29 | 새 틀로 옮김(한눈에 보기, 화면별 한 줄 답, 화면 요소 목록) |
| 2026-11-23 | 와이어프레임 작성(1920×1080 설계서 보드) |
