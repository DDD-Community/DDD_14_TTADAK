---
title: "회차 확인·조정"
description: "나눈 회차를 확인하고, 필요하면 순서·제목·범위를 고친 뒤 확정해요."
---

## 한눈에 보기 {#summary}

| 항목 | 정한 값 | 규칙 |
| --- | --- | --- |
| 보여 주는 것 | 회차마다 제목·글자 수·예상 시간·첫 문장 | SEC-19 |
| 고칠 수 있는 것 | 순서, 제목, 합치기, 나누기, 빼기, 문단 글자 | LOG-509 |
| 다시 나누기 | 직접 바꾼 회차·제목은 사라지고 고친 글자는 남음 | LOG-509 |
| 확정 | "이 회차로 필사 시작"을 누를 때 | SEC-03 |
| 확정 뒤 | 기록 없는 회차만 바로, 기록 있으면 묻고 | LOG-601 |

## 1. 무엇을 보여 주나요 {#s1}

나눈 회차가 맞는지 한눈에 판단하도록 회차마다 제목·분량·첫 문장을 보여 줘요. 따로 요약 단계는 두지 않아요.

### 회차 확인 화면 {#s1-1}

::: figure 화면 배치는 참고용이에요. 회차 카드를 누르면 본문을 펼쳐 봐요.

<div class="rv"><div class="rv-head"><div><b>회차 6개로 나눴어요</b><span>강의 정리.pdf · 6,020자 · 약 4시간 20분</span></div><span class="rv-btn ghost">다시 나누기</span><span class="rv-btn">이 회차로 필사 시작</span></div><div class="rv-list"><div class="rv-card"><span class="rv-no">1</span><div class="rv-main"><b>3주차 광합성</b><span class="rv-first">광합성은 빛 에너지를 이용해 이산화 탄소와 물로 포도당을 만드는 과정이다.</span></div><span class="rv-meta">1,243자 · 약 53분</span><span class="rv-more" aria-hidden="true">⋯</span></div><div class="rv-card"><span class="rv-no">2</span><div class="rv-main"><b>2. 암반응 (1)</b><span class="rv-first">암반응은 스트로마에서 일어나며 빛이 직접 필요하지 않다.</span></div><span class="rv-meta">1,156자 · 약 49분</span><span class="rv-more" aria-hidden="true">⋯</span></div><div class="rv-card"><span class="rv-no">3</span><div class="rv-main"><b>2. 암반응 (2)</b><span class="rv-first">캘빈 회로에서 만든 G3P 일부는 포도당 합성에 쓰인다.</span></div><span class="rv-meta">1,150자 · 약 49분</span><span class="rv-more" aria-hidden="true">⋯</span></div><div class="rv-card"><span class="rv-no">4</span><div class="rv-main"><b>4주차 세포 호흡</b><span class="rv-first">세포 호흡은 포도당을 분해해 ATP를 만드는 과정이다.</span></div><span class="rv-meta">1,109자 · 약 47분</span><span class="rv-more" aria-hidden="true">⋯</span></div><div class="rv-card"><span class="rv-no">5</span><div class="rv-main"><b>5주차 효소</b><span class="rv-first">효소는 활성화 에너지를 낮춰 반응 속도를 높인다.</span></div><span class="rv-meta">356자 · 약 15분</span><span class="rv-more" aria-hidden="true">⋯</span></div><div class="rv-card"><span class="rv-no">6</span><div class="rv-main"><b>6주차 유전</b><span class="rv-first">멘델은 완두 교배 실험으로 유전 법칙을 밝혔다.</span></div><span class="rv-meta">1,006자 · 약 43분</span><span class="rv-more" aria-hidden="true">⋯</span></div></div></div>

:::

- 맨 위에 나눈 회차 수, 자료 이름, 전체 글자 수, 전체 예상 시간을 보여 줘요.
- 회차 카드마다 번호·제목·글자 수·예상 시간(LOG-1102)·첫 문장을 보여 줘요.
- 회차가 1개면 "자료가 짧아 1회차로 만들었어요. 필요하면 직접 나눌 수 있어요."

## 2. 무엇을 고칠 수 있나요 {#s2}

확정 전에는 순서·제목·범위를 자유롭게 고치고, 뽑을 때 생긴 오타도 직접 고쳐요.

### 회차 조정 {#s2-1}

**LOG-509** 조정해도 AI는 쓰지 않아요. 조정할 때마다 회차 글자 수를 다시 세요.

| 조정 | 결과 |
| --- | --- |
| 순서 바꾸기 | 문단 범위는 그대로, 순서만 바뀜 |
| 제목 바꾸기 | 제목 출처가 "사용자"가 됨 |
| 앞뒤 회차 합치기 | 앞 회차의 제목을 씀 |
| 한 회차를 둘로 나누기 | 고른 문단 경계에서 나눔. 뒤 회차 제목은 첫 문단이 제목이면 그 제목, 아니면 원래 제목 + ` (2)` |
| 필사에서 빼기 | 회차는 남고 필사·퀴즈에서 빠짐 |

::: dont open 할 수 없어요 | 2가지

- 문단 중간에서 나누기
- 모든 회차를 빼기("필사할 회차를 하나 이상 남겨 주세요.")

:::

### 글자 직접 고치기 {#s2-2}

- 뽑을 때 잘못 들어간 글자를 문단에서 직접 고칠 수 있어요. 고친 글자가 필사 원문이 돼요.
- 글을 고쳐도 회차 경계는 그대로이고 글자 수만 다시 세요.

### 처음부터 다시 나누기 {#s2-3}

- "다시 나누기"를 누르면 처음 나눈 결과로 돌아가요. 직접 바꾼 회차와 제목은 사라지고, 고친 글자는 남아요.

::: warning 먼저 물어봐요

"처음부터 다시 나눌까요? / 직접 바꾼 회차와 제목은 사라져요. 고친 글자는 남아요." [다시 나누기] [취소]

:::

## 3. 확정하면 {#s3}

"이 회차로 필사 시작"을 누르면 확정되고 1회차 필사로 가요.

### 확정과 그 뒤 {#s3-1}

- 확정할 때 회차마다 문장과 빈칸을 만들어요(LOG-601·LOG-801).
- 확정 뒤에도 필사 기록이 없는 회차는 바로 고칠 수 있어요.

::: warning 기록이 있는 회차를 고치면

"이 회차의 필사 기록이 지워져요. 계속할까요?" [계속] [취소]. 계속하면 그 회차만 문장을 다시 나누고 기록을 지워요.

:::

## 4. 아직 정할 것 {#s4}

회차를 조정하는 화면은 시안 4개 중 투표로 정해요. 어느 안이든 결과는 위 규칙과 같아요.

| 시안 | 방식 |
| --- | --- |
| A 목록에서 고치기 | 회차 카드의 ⋯ 메뉴로 합치기·나누기·이름 바꾸기 |
| B 원문에서 선 옮기기 | 원문 위 회차 경계선을 끌어 옮김 |
| C 회차 수로 다시 나누기 | 원하는 회차 수를 고르면 다시 나눔 |
| D 원문에서 나누고 목록에서 순서·제목 | B와 A를 합친 안(11/25 팀원 피드백) |

## 5. 참고 {#s5}

### 관련 문서 {#s5-1}

::: refs

- 정책: [SEC-14 조정할 수 있는 것](/policy/session-split#sec-14) 순서·제목·합치기·나누기·빼기
- 정책: [SEC-18 글자 고치기](/policy/session-split#sec-18) 고친 글자가 원문
- 화면: [3.2 회차 확인](/screens/session-split#s3-2) 회차 카드, 필사 시작
- 예상 시간: [회차 예상 시간](/policy/time) 카드의 "약 n분"

:::

### 상태와 기록 {#s5-2}

| | |
| --- | --- |
| 상태 | 검토 중 (SEC-04 조정 화면은 투표 전) |
| 2026-11-29 | PDF 쪽 수를 보여 주지 않기로 함(PM 결정) |
| 2026-11-27 | 조정 규칙(LOG-509)과 확정 뒤 수정(LOG-601)을 정함 |
| 2026-11-25 | 글자 고치기(SEC-18)와 회차 미리 보기(SEC-19) 추가 |
