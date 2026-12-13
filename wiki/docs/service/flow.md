---
title: "전체 흐름·화면 목록"
description: "사용자가 어떤 화면을 어떤 순서로 지나는지와, 1사이클 화면 목록을 정리해요."
---

## 한눈에 보기 {#summary}

| 항목 | 정한 것 |
| --- | --- |
| 범위 | 1사이클 웹, 1920×1080 기준 |
| 사용자 길 | 처음 온 사람 · 자료를 넣는 사람 · 필사하는 사람 · 다시 온 사람 |
| 화면 | 19개(0.1–5.2). 화면 번호는 화면 설계 기준을 따름 |

## 1. 사용자는 어떤 길로 가나요 {#s1}

처음 온 사람은 샘플로 필사를 해 보고, 자료를 넣으면 회차를 거쳐 필사와 퀴즈로 가요.

### 네 가지 길 {#s1-1}

::: figure 굵은 칸이 그 사람의 핵심 화면이에요.

<div class="flows"><div class="flows-row"><span class="flows-who">처음 온 사람</span><div class="flow"><span class="flow-step">0.1 시작</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">0.2 샘플 체험</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step">0.3 로그인</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step">1.1 내 자료</span></div></div><div class="flows-row"><span class="flows-who">자료를 넣는 사람</span><div class="flow"><span class="flow-step">1.1 내 자료</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">2.1 자료 넣기</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step">3.1 나누는 중</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">3.2 확인·조정</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step">4.1 회차 목록</span></div></div><div class="flows-row"><span class="flows-who">필사하는 사람</span><div class="flow"><span class="flow-step">4.1</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">4.2 따라 쓰기</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">4.3 빈칸</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">4.4 백지</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step">4.5 비교</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step">5.1 퀴즈</span></div></div><div class="flows-row"><span class="flows-who">다시 온 사람</span><div class="flow"><span class="flow-step">0.3 로그인</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step">1.1 내 자료</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step">4.1 회차 목록</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">이어서 하기</span></div></div></div>

:::

- 로그인을 요구하는 때: 샘플 체험(필사)을 마쳤을 때와 자료 넣기를 누를 때예요(ACC-06).
- 1사이클 내 자료는 4.2 따라 쓰기까지예요. 4.3–5.2는 샘플 체험에서만 동작하고, 내 자료에서는 빈칸·백지 칩과 버튼이 보이되 반응하지 않아요(TRN-02).

## 2. 어떤 화면이 있나요 {#s2}

화면마다 정책서의 해당 부분으로 바로 갈 수 있어요.

### 화면 목록 {#s2-1}

| 번호 | 화면 | 화면 ID | 정책서 |
| --- | --- | --- | --- |
| 0.1 | 시작 화면 | SCR-ENT-01 | [보기](/policy/account#s1) |
| 0.2 | 샘플 체험 | SCR-ENT-02 | [보기](/policy/account#acc-06) |
| 0.3 | 로그인 | SCR-ACC-01 | [보기](/policy/account#s2) |
| 0.4 | 회원가입(1사이클 없음) | SCR-ACC-01 | [보기](/later/account#s1) |
| 0.5 | 설정(1사이클 없음) | SCR-ACC-02 | [보기](/later/account#s2) |
| 1.1 | 내 자료(홈) | SCR-HOM-01 | [보기](/policy/home) |
| 2.1 | 자료 넣기(파일·텍스트) | SCR-UPL-01·02 | [보기](/policy/upload#s2) |
| 2.2 | 파일 선택됨·오류 | SCR-UPL-03 | [보기](/policy/files#s4) |
| 3.1 | 회차 나누는 중 | SCR-SEC-01 | [보기](/policy/session#s1) |
| 3.2 | 회차 확인·조정 | SCR-SEC-02·03 | [보기](/policy/session-review) |
| 3.3 | 나누기 실패 | SCR-SEC-04 | [보기](/policy/session-split#log-508) |
| 4.1 | 회차 목록·진행 | SCR-TRN-01 | [보기](/policy/progress#s3) |
| 4.2 | 따라 쓰기 | SCR-TRN-02 | [보기](/policy/typing) |
| 4.3 | 빈칸(샘플 체험) | SCR-TRN-03 | [보기](/policy/blanks#s1) |
| 4.4 | 백지(샘플 체험, A·B 투표) | SCR-TRN-04 | [보기](/policy/recall#s1) |
| 4.5 | 백지 비교(샘플 체험) | SCR-TRN-05 | [보기](/policy/recall#s2) |
| 4.6 | 단계 완료 | SCR-TRN-06 | [보기](/policy/progress#log-904) |
| 4.7 | 건너뛴 문장 안내 | SCR-TRN-07 | [보기](/policy/progress#log-904) |
| 5.1 | 퀴즈 풀기(샘플 체험) | SCR-QIZ-01 | [보기](/policy/quiz) |
| 5.2 | 퀴즈 결과(샘플 체험) | SCR-QIZ-02 | [보기](/policy/quiz) |

## 3. 흐름에서 정할 것 {#s3}

| 항목 | 내용 |
| --- | --- |
| 0.1 시작 화면이 필요한지 | 샘플 체험으로 바로 보낼지, 서비스 소개를 한 장 둘지 |
| 샘플 세트 내용 | 어떤 자료로 몇 회차를 체험하게 할지 |
| 내비게이션 형태 | 상단 / 사이드바(시안·투표, 일정 미정) |
| 1280보다 좁은 화면 | 1사이클에서 다룰지 |

## 4. 참고 {#s4}

### 관련 문서 {#s4-1}

::: refs

- 화면 설계서: [화면 설계 기준](/guide/wireframe-standard) 1920 기준, 화면 틀, 화면 번호
- 정책서: [계정·설정](/policy/account) 로그인 전 샘플 체험
- 서비스: [서비스 개요](/service/overview) 1사이클 기능

:::

### 상태와 기록 {#s4-2}

| | |
| --- | --- |
| 2026-12-08 | 1사이클 범위 표시: 내 자료는 따라 쓰기까지, 4.3–5.2는 샘플 체험만. 0.4·0.5 링크를 "2사이클 이후"로 |
| 2026-11-29 | 로그인 요구 시점 확정(ACC-06) 반영, 화면마다 정책서 링크 |
| 2026-11-23 | 작성: 전체 흐름도, 화면 목록, 흐름에서 정할 것 |
