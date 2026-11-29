---
title: "서비스 개요"
description: "따닥은 공부 자료를 올리면 회차로 나눠 주고, 따라 쓰기·빈칸·백지 필사와 퀴즈로 외우게 돕는 웹 서비스예요."
---

## 한눈에 보기 {#summary}

| 항목 | 정한 것 |
| --- | --- |
| 무엇 | 공부 자료를 올리면 회차로 나눠 주고, 필사와 퀴즈로 외우게 돕는 웹 서비스 |
| 누구 | 시험·발표·면접 직전에 몰아서 외우는 사람 |
| 핵심 경험 | 필사 + AI 보조 |
| 1사이클 | 2026-11-21(토)부터 3주, 웹 |
| 만드는 것 | React + Vite + TypeScript, PostgreSQL. 초기 FE 배포는 Vercel |

## 1. 따닥은 무엇을 하나요 {#s1}

자료를 올리면 회차로 나눠 주고, 원문을 점점 덜 보여 주는 세 단계 필사와 퀴즈로 외우게 해요.

### 사용 흐름 {#s1-1}

::: figure 굵은 칸이 핵심 경험인 필사예요.

<div class="flow"><span class="flow-step">자료 넣기</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step">회차 나누기</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">따라 쓰기</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">빈칸</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step on">백지</span><span class="flow-arrow" aria-hidden="true">→</span><span class="flow-step">퀴즈</span></div>

:::

### 1사이클 기능 {#s1-2}

| 기능 | 1사이클 결정 | 자세히 |
| --- | --- | --- |
| 자료 넣기 | 붙여넣은 글, txt·md·docx, 글자로 된 PDF. 20MB, 파일 10개까지 | [자료 넣기 이해하기](/policy/upload) |
| 회차 나누기 | 제목·분량 규칙으로 나누고 AI는 제목만. 사용자가 순서·범위를 조정 | [회차 이해하기](/policy/session) |
| 필사 | 따라 쓰기 → 빈칸 → 백지. 한 번에 문장 하나 | [필사 이해하기](/policy/transcription) |
| 퀴즈 | 1사이클에 제공. 범위는 12/1 회의에서 | [퀴즈](/policy/quiz) |
| 게이미피케이션 | 2단계 웹 고도화에서 | — |

## 2. 어디까지 만드나요 {#s2}

1단계는 웹 타자 필사에 집중하고, 사진 자료와 게이미피케이션은 2단계, 패드 앱은 3단계에서 다뤄요.

### 서비스 단계 {#s2-1}

| 단계 | 플랫폼 | 내용 |
| --- | --- | --- |
| 1단계 MVP | 웹 | 타자 필사(1순위) |
| 2단계 웹 고도화 | 웹 | 게이미피케이션, OCR 등 웹 서비스 품질 향상 |
| 3단계 | 패드 앱 | 웹 완성 후 패드 앱으로 확장 |

### 1사이클에서 하지 않는 것 {#s2-2}

::: dont open 1사이클에서 하지 않아요 | 3가지

- 사진·스캔 PDF(OCR), PPT 직접 업로드, URL 본문 추출 → 2단계 이후
- 경험치·레벨·연속 기록 같은 게이미피케이션 → 2단계
- 패드 앱 → 3단계

:::

## 3. 어떻게 만드나요 {#s3}

4차 회의에서 기술 스택과 저장소 구조를 정했어요.

### 기술 스택과 저장소 {#s3-1}

| 항목 | 결정 | 까닭 |
| --- | --- | --- |
| FE | React + Vite + TypeScript, 초기 배포는 Vercel | FE 파트 결정 |
| DB | PostgreSQL | 나중에 자료 안 검색·여러 자료 교차 질문을 같은 DB(pgvector)로 풀 수 있음 |
| AI 모델 | 후보(Hugging Face 무료 모델·Gemini·Claude·OpenAI)를 써 보고 품질·비용 비교 뒤 결정 | 바로 고르기보다 결과를 비교 |
| 저장소 | 한 레포에 server/·client/·wiki/. main 하나, PR로만 병합 | BE·FE·위키가 같은 규칙을 씀 |
| 서버 | AWS 프리티어로 운영 환경 1개, 1사이클이 끝나면 배포 | 크레딧으로 환경 2개는 부족 |

## 4. 아직 정할 것 {#s4}

| 항목 | 정할 곳 |
| --- | --- |
| 퀴즈 1사이클 범위 | 12/1(화) 회의 |
| FE 배포 위치(초기 Vercel과 AWS 운영 환경이 달라 확인 중) | 확인 중 |
| 이슈 제보 방식, 로컬 DB를 Docker로 띄울지 | 12/1(화) 회의 |
| 이벤트 로그 수집 시점 | 결과 확인 후 |

## 5. 참고 {#s5}

### 관련 문서 {#s5-1}

::: refs

- 서비스: [문제 정의·페르소나](/service/problem) 누구의 어떤 문제를 푸나
- 결정: [4차 회의](/decisions/#_4차-회의-2026-11-24-화) 기술 스택, 레이아웃은 참고용
- 결정: [3차 회의](/decisions/#_3차-회의-2026-11-21-토) 서비스 이름·단계·대상

:::

### 상태와 기록 {#s5-2}

| | |
| --- | --- |
| 2026-11-29 | 회차 구분을 규칙 + AI 제목으로 고침, 기술 스택(4차 결정) 반영 |
| 2026-11-21 | 작성(3차 회의) |
