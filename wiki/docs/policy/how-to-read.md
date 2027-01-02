---
title: "위키 읽는 법"
description: "따닥 위키가 어떻게 나뉘어 있고, 번호와 색을 어떻게 읽고, AI와 함께 어떻게 확인하는지 알려 드려요."
---

## 한눈에 보기 {#summary}

| 항목 | 정한 것 |
| --- | --- |
| 이 위키 | PM이 따닥의 정책과 기획 의도를 정리하는 곳. 개발과 디자인은 이 위키를 기준으로 진행 |
| 찾는 법 | 위쪽 탭으로 영역을 고르고, 왼쪽 메뉴는 사용자 흐름 순서(자료 넣기 → 회차 → 필사 → 홈·계정) |
| 한 페이지 | 한눈에 보기 → 번호 붙은 큰 묶음(질문) → 예시 → 참고 |
| 번호 | 정책 `TRN-14`, 규칙 `LOG-605`, 화면 `SCR-TRN-02`. 한 번 붙인 번호는 바꾸지 않음 |
| 색 | 검정은 하는 것, 빨강은 하지 않는 것·주의 |
| AI와 함께 | "Markdown 복사"로 넘기고, 답에 규칙 번호를 붙이게 해서 눌러 확인 |

## 1. 어떻게 나뉘어 있나요 {#s1}

위쪽 탭은 문서의 종류, 왼쪽 메뉴는 사용자가 거치는 순서예요.

### 위쪽 탭 {#s1-1}

| 탭 | 담는 것 | 먼저 읽는 사람 |
| --- | --- | --- |
| 서비스 | 서비스 개요, 문제 정의·페르소나, 세부 경험 결정 원칙, 전체 흐름 | 전원 |
| 정책서 | 지금 사이클(2사이클) 기능마다 무엇을, 어떤 규칙과 숫자로 하는지. 개발은 이 문서를 기준으로 | 전원(개발자는 기준으로) |
| 화면 설계서 | 화면마다 그림과 요소·동작·상태. 2사이클 최종 화면 기준 | — |
| 다음 사이클 | 2사이클에 만들지 않는 규칙과 후보 | 다음 사이클 기획 |
| 결정 기록 | 회의에서 정한 것과 이유 | 전원 |
| 갱신 기록 | 위키가 언제 무엇이 바뀌었는지 | 전원 |

::: tip 화면 모양은 Figma, 동작은 정책서를 따라요

화면 설계서의 그림은 Figma "2사이클 UI - 최종본"에서 가져왔어요. 화면 모양과 문구는 Figma, 기능과 동작은 정책서를 따라요. 둘이 다르면 `[디자인 확인]`으로 표시해요.

:::

### 정책서 안의 순서 {#s1-2}

::: figure 묶음마다 "○○ 이해하기"로 시작해 전체를 먼저 보고, 세부 페이지로 들어가요.

<div class="flow"><span class="flow-step">시작하기</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">1 자료 넣기</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">2 회차</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">3 필사</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">5 홈 · 계정</span></div>

:::

- "○○ 이해하기"에는 무엇·왜·흐름·아직 정할 것·쓰는 말을 둬요. 여기까지 읽으면 그 묶음을 설명할 수 있어요.
- 세부 페이지 하나가 정책·화면·구현 규칙을 한 주제로 묶어요.

### 한 페이지의 순서 {#s1-3}

1. 제목과 한 줄 설명
2. **한눈에 보기**: 정한 값과 규칙 번호를 표 하나에
3. **번호 붙은 큰 묶음**: 질문 꼴 제목("어디서 나누나요") 아래 한 줄 답, 그 아래 작은 제목
4. **예시**: 실제 자료로 따라가 본 결과
5. **참고**: 개발 메모, 정한 까닭, 관련 문서, 상태와 기록

::: tip 필요한 것만 읽으려면

한눈에 보기 표와 큰 묶음 아래 한 줄 답만 읽어도 그 페이지의 결정을 거의 다 알 수 있어요. 오른쪽 "이 페이지에서" 목차로 필요한 묶음에 바로 가세요.

:::

## 2. 번호는 어떻게 읽나요 {#s2}

회의·PR·이슈에서는 번호로 이야기해요. 번호는 한 번 붙이면 바꾸지 않아요.

### 번호의 종류 {#s2-1}

| 번호 | 뜻 | 예 |
| --- | --- | --- |
| 기능 정책 | 기능마다 세 글자 ID + 두 자리 번호 | `HOM-03` `UPL-10` `SEC-16` `TRN-14` `QIZ-05` `ACC-06` |
| 규칙 | `LOG-` + 장 번호 + 장 안의 두 자리 순서 | `LOG-605`(6장 5번째), `LOG-1001`(10장 1번째) |
| 화면 | `SCR-` + 기능 ID + 순서 | `SCR-TRN-02` |

- 기능 정책 번호(`TRN-14` 등)는 그 기능 페이지 아래쪽 **정책 번호 목록**에 상태별로 모여 있어요.
- 정책이 없어지면 번호를 지우지 않고 "폐기"로 표시해요.

### 정책 상태 {#s2-2}

| 상태 | 뜻 |
| --- | --- |
| 확정 | 회의에서 정한 내용. 바꾸려면 회의에서 다시 정함 |
| 검토 중 | PM 결정안이나 팀원 제안. 의견을 받는 중. "검토 요청"이 붙으면 꼭 확인해 주세요 |
| 미결정 | 아직 정하지 않음. 정할 회의나 방법을 함께 적음. 페이지마다 "아직 정할 것"에 모으고 `[미정]`, `[확인 필요]`, `[BE 확인]`, `[디자인 확인]`으로 표시 |
| 폐기 | 없앤 정책. 번호와 까닭만 남김 |
| `[제안]` | 정한 것이 없어 PM이나 AI가 제안한 값. 확정이 아님 |

## 3. 색과 표시는 어떻게 읽나요 {#s3}

색은 두 가지만 써요. 검정은 하는 것, 빨강은 하지 않는 것과 주의할 것이에요.

### 표시 모음 {#s3-1}

::: figure 펼침 상자는 ›를 눌러 열고 닫아요. 처음부터 열려 있는 상자는 꼭 읽을 내용이에요.

<div class="lg"><div class="lg-row"><div class="lg-demo"><span class="lg-sample"><div class="acc"><details><summary>하는 것</summary><div class="body"><ul><li>검정 상자는 하는 것·허용하는 것</li></ul></div></details></div></span></div><div class="lg-text"><b>검정 펼침 상자</b><span>하는 것, 허용하는 것, 보여 주는 것</span></div></div><div class="lg-row"><div class="lg-demo"><span class="lg-sample"><div class="acc acc-no"><details class="no"><summary>하지 않는 것</summary><div class="body"><ul><li>빨간 상자는 하지 않는 것</li></ul></div></details></div></span></div><div class="lg-text"><b>빨간 펼침 상자</b><span>하지 않는 것, 받지 않는 것, 할 수 없는 것</span></div></div><div class="lg-row"><div class="lg-demo"><span class="lg-sample"><div class="hint warn"><span class="ic" aria-hidden="true">!</span><div><b>주의</b><p>기록이 지워지는 일처럼 되돌릴 수 없는 것</p></div></div></span></div><div class="lg-text"><b>빨간 안내 상자</b><span>사용자에게 먼저 물어보는 일, 실패했을 때 문구</span></div></div><div class="lg-row"><div class="lg-demo"><span class="lg-sample"><div class="hint"><span class="ic" aria-hidden="true">i</span><div><b>까닭·예</b><p>왜 그렇게 정했는지, 짧은 예</p></div></div></span></div><div class="lg-text"><b>회색 안내 상자</b><span>정한 까닭, 알고 쓰는 한계, 짧은 예</span></div></div><div class="lg-row"><div class="lg-demo"><span class="lg-sample"><span class="label good">✓ 좋은 예</span> <span class="label bad">✕ 피할 예</span></span></div><div class="lg-text"><b>그림 라벨</b><span>화면 그림에서 좋은 예와 피할 예</span></div></div><div class="lg-row"><div class="lg-demo"><span class="lg-sample">줄 끝 <a class="rid" href="/policy/sentence-split#log-605">LOG-605</a> · 본문 속 <a class="rlink" href="/policy/sentence-split#log-605">LOG-605</a></span></div><div class="lg-text"><b>규칙 번호</b><span>누르면 그 규칙 줄로 가서 잠깐 표시. 다른 페이지 규칙이어도 감</span></div></div></div>

:::

## 4. AI와 함께 읽을 때는 {#s4}

AI로 필요한 부분을 찾되, 사람이 규칙 번호를 눌러 맞게 읽었는지 확인해요.

### AI에 넘기기 {#s4-1}

- 페이지 오른쪽 위 **Markdown 복사**를 누르면 지금 페이지가 마크다운으로 복사돼요. AI 대화에 붙여 넣으세요.
- 위키 전체를 넘길 때는 `llms.txt`(목차)와 `llms-full.txt`(정책서·서비스 전체 본문)를 써요. 왼쪽 메뉴 아래 "AI에게 줄 때"에 링크가 있어요.

::: tip 이렇게 물어보세요

"이 문서를 근거로 답하고, 근거가 된 규칙 번호(LOG-605, TRN-14 같은)를 문장마다 붙여 줘."

:::

### 사람이 확인하기 {#s4-2}

- AI 답에 붙은 규칙 번호를 이 위키 주소 뒤에 `#log-605`처럼 붙여 열면 그 줄로 바로 가요.
- 번호가 없거나 열어 본 규칙과 답이 다르면 AI가 잘못 읽은 거예요. 원문을 기준으로 해요.

## 5. 링크는 어떻게 거나요 {#s5}

정책 한 줄이나 제목으로 바로 보낼 수 있어요.

### 링크 거는 법 {#s5-1}

| 보낼 곳 | 주소 끝에 붙일 것 | 예 |
| --- | --- | --- |
| 정책·규칙 한 줄 | `#` + 번호(소문자) | `#trn-14`, `#log-605` |
| 제목 | 제목 옆 `#`을 눌러 나온 주소 | `#s1-2` |

- 정책 한 줄 주소로 열면 그 줄이 메인 컬러로 칠해져요.

## 6. 바뀐 것은 어디서 아나요 {#s6}

위키가 바뀌면 갱신 기록에 한 줄을 남기고, 그 줄이 디스코드 기획-위키 채널에 알림으로 가요.

### 알림과 기록 {#s6-1}

- 위쪽 **갱신 기록** 탭에서 날짜순으로 볼 수 있어요.
- 페이지마다 맨 아래 "상태와 기록"에 그 페이지의 변경 이력이 있어요.
- 회의 기록과 사전 의견은 팀 노션(WEB 1팀 > 회의 로그)에 있고, 위키에는 결정된 내용과 이유만 옮겨요.

## 7. 참고 {#s7}

### 관련 문서 {#s7-1}

::: refs

- 시작하기: [용어집](/policy/glossary) 위키에서 쓰는 말
- 서비스: [세부 경험 결정 원칙](/service/principles) 보편 패턴은 따르고 없으면 투표

:::
