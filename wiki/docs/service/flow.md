---
title: "전체 흐름·화면 목록"
description: "사용자가 어떤 화면을 어떤 순서로 지나는지와, 화면 목록을 정리해요."
---

## 한눈에 보기 {#summary}

| 항목 | 정한 것 |
| --- | --- |
| 범위 | 2사이클 웹, 1920×1080과 1470×760 |
| 사용자 길 | 처음 온 사람 · 자료를 넣는 사람 · 필사하는 사람 · 다시 온 사람 |
| 화면 | 2사이클에 쓰는 것 14개. 없앤 화면은 표 아래에 따로 적음 |

## 1. 사용자는 어떤 길로 가나요 {#s1}

처음 온 사람은 샘플로 필사를 해 보고, 자료를 넣으면 회차를 거쳐 필사로 가요.

### 네 가지 길 {#s1-1}

::: figure 굵은 칸이 그 사람의 핵심 화면이에요. 화면 번호는 Figma "2사이클 UI - 최종본" 페이지의 화면 번호예요.

<div class="flows"><div class="flows-row"><span class="flows-who">처음 온 사람</span><div class="flow"><span class="flow-step">0.1 시작</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">0.2 샘플 체험</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step">0.3 로그인</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step">1.1 내 자료</span></div></div><div class="flows-row"><span class="flows-who">자료를 넣는 사람</span><div class="flow"><span class="flow-step">1.1 내 자료</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step">2 자료 넣기</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step">3.1 나누는 중</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">3.2 나눈 본문</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step">4.0 회차 목록</span></div></div><div class="flows-row"><span class="flows-who">필사하는 사람</span><div class="flow"><span class="flow-step">4.0 회차 목록</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">4.1 따라 쓰기</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">4.2 빈칸</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step">4.0 회차 목록</span></div></div><div class="flows-row"><span class="flows-who">다시 온 사람</span><div class="flow"><span class="flow-step">1.1 내 자료</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step">4.0 회차 목록</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">하던 단계</span></div></div></div>

:::

- 로그인을 요구하는 때: 샘플 체험(필사)을 마쳤을 때와 자료 넣기를 누를 때예요(ACC-06, 4차 회의).
- 내 자료와 샘플 체험 모두 따라 쓰기와 빈칸을 해요(TRN-02). 백지와 퀴즈 화면은 없앴어요.

## 2. 어떤 화면이 있나요 {#s2}

화면마다 정책서의 해당 부분으로 바로 갈 수 있어요.

### 화면 목록 {#s2-1}

번호는 Figma "2사이클 UI - 최종본" 페이지의 화면 번호예요. 화면 ID를 누르면 [화면 설계서](/screens/entry)의 그 화면으로 가요.

| 번호 | 화면 | 화면 ID | 정책서 |
| --- | --- | --- | --- |
| 0.1 | 시작 화면 | SCR-ENT-01 | [보기](/policy/account#s1) |
| 0.2 | 샘플 체험 | SCR-ENT-02 | [보기](/policy/account#acc-06) |
| 0.3 | 로그인 | SCR-ACC-01 | [보기](/policy/account#s2) |
| 0.5 | 설정·계정 탈퇴 | SCR-ACC-02 | [보기](/policy/account#acc-05) |
| 1.1 | 내 자료(홈) | SCR-HOM-01 | [보기](/policy/home) |
| 2.1 | 자료 넣기(파일·텍스트) | SCR-UPL-01·02 | [보기](/policy/upload#s2) |
| 2.2 | 파일 선택됨·오류 | SCR-UPL-03 | [보기](/policy/files#s4) |
| 3.1 | 회차 나누는 중 | SCR-SEC-01 | [보기](/policy/session#s1) |
| 3.2 | 나눈 본문 고치기 | SCR-SEC-05 | [보기](/policy/session-review) |
| 3.3 | 나누기 실패 | SCR-SEC-04 | [보기](/policy/session-split#log-508) |
| 4.0 | 회차 목록 | SCR-TRN-01 | [보기](/policy/progress#log-914) |
| 4.0-10 | 요약본 | — | [보기](/policy/transcription#trn-30) |
| 4.1 | 따라 쓰기, 단계 완료, 건너뛴 문장 안내 | SCR-TRN-02·06·07 | [보기](/policy/typing) |
| 4.2 | 빈칸, 단계 완료, 건너뛴 문장 안내 | SCR-TRN-03·06·07 | [보기](/policy/blanks) |

::: dont 2사이클에 없는 화면 | 4가지

- 회원가입(0.4): 닉네임과 약관 동의 화면이 없음
- 회차 확인·조정(SCR-SEC-02·03): 나눈 본문을 바로 보여 줌
- 백지(SCR-TRN-04)와 백지 비교(SCR-TRN-05): 단계를 없앰
- 퀴즈(SCR-QIZ-01·02): 빈칸 단계가 곧 퀴즈

:::

## 3. 흐름에서 정할 것 {#s3}

| 항목 | 내용 |
| --- | --- |
| 샘플 세트 내용 | 어떤 자료로 몇 회차를 체험하게 할지 |
| 1280보다 좁은 화면 | 다룰지 |

## 4. 참고 {#s4}

### 관련 문서 {#s4-1}

::: refs

- 화면 설계서: [화면 설계 기준](/guide/wireframe-standard) 1920 기준, 화면 틀, 화면 번호
- 정책서: [계정·설정](/policy/account) 로그인 전 샘플 체험
- 서비스: [서비스 개요](/service/overview) 2사이클 기능

:::

### 상태와 기록 {#s4-2}

| | |
| --- | --- |
| 2027-01-02 | 화면 번호의 기준을 "2사이클 UI - 최종본" 페이지로 적음 |
| 2026-12-28 | 2사이클 기준으로 고침: 화면 번호를 Figma 최종 번호에 맞추고, 없앤 화면을 따로 적음 |
| 2026-12-08 | 1사이클 범위 표시: 내 자료는 따라 쓰기까지, 4.3–5.2는 샘플 체험만. 0.4·0.5 링크를 "2사이클 이후"로 |
| 2026-11-29 | 로그인 요구 시점 확정(ACC-06) 반영, 화면마다 정책서 링크 |
| 2026-11-23 | 작성: 전체 흐름도, 화면 목록, 흐름에서 정할 것 |
