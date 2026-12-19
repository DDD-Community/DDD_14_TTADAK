---
title: "글자"
description: "글꼴은 Pretendard Variable 하나예요. 크기·굵기·행간은 Figma 텍스트 스타일 22개가 기준이에요."
---

## 한눈에 보기 {#summary}

| 묶음 | 정한 값 | 상태 |
| --- | --- | --- |
| 1 글꼴 | Pretendard Variable, 굵기 Medium·SemiBold·Bold | 검토 필요 |
| 2 스타일 | Heading 5 · Title 2 · Body 5 · Caption 8 · 묶음 없음 2(`16 Bold`, `18 Bold`) | 검토 필요 |
| 3 정리할 것 | 겹치거나 이름이 다른 스타일 3개(중복 1, 이름과 굵기가 다른 것 1, 묶음 없는 것 1), 행간이 다른 짝 1 | 검토 필요 (DS-06) |

## 1. 어떤 글꼴을 쓰나요 {#s1}

모든 글자에 Pretendard Variable을 써요. 위키도 같은 글꼴이에요.

- 굵기는 Medium(500)·SemiBold(600)·Bold(700) 세 가지를 써요. Regular는 스타일에 없어요.
- 행간은 160%예요. Caption/18 Bold와 `18 Bold`만 180%예요.
- 자간은 0이에요.

## 2. 어떤 스타일이 있나요 {#s2}

이름은 `역할/크기 굵기`예요. 스타일마다 어느 화면 요소에 쓰는지는 아직 정하지 않았어요. 견본은 크기·굵기만 맞춰 그렸어요. 겹치거나 이름이 다른 3개는 [3장](#s3)에 따로 적었어요.

| 스타일 | 크기 | 굵기 | 행간 | 견본 |
| --- | ---: | --- | ---: | --- |
| `Heading/48 Bold` | 48 | Bold | 160% | <span style="font-size:48px;font-weight:700;line-height:1.6">따닥</span> |
| `Heading/40 Bold` | 40 | Bold | 160% | <span style="font-size:40px;font-weight:700;line-height:1.6">따닥</span> |
| `Heading/36 Bold` | 36 | Bold | 160% | <span style="font-size:36px;font-weight:700;line-height:1.6">따닥</span> |
| `Heading/32 Bold` | 32 | Bold | 160% | <span style="font-size:32px;font-weight:700;line-height:1.6">따닥</span> |
| `Body/Transcription 28 Bold` | 28 | Bold | 160% | <span style="font-size:28px;font-weight:700;line-height:1.6">따라 쓰기</span> |
| `Body/Transcription 28 Medium` | 28 | Medium | 160% | <span style="font-size:28px;font-weight:500;line-height:1.6">따라 쓰기</span> |
| `Body/24 Bold` | 24 | Bold | 160% | <span style="font-size:24px;font-weight:700;line-height:1.6">본문</span> |
| `Body/24 Bold Underline` | 24 | Bold, 밑줄 | 160% | <span style="font-size:24px;font-weight:700;line-height:1.6;text-decoration:underline">본문</span> |
| `Body/24 Medium` | 24 | Medium | 160% | <span style="font-size:24px;font-weight:500;line-height:1.6">본문</span> |
| `Title/20 Bold` | 20 | Bold | 160% | <span style="font-size:20px;font-weight:700;line-height:1.6">카드 제목</span> |
| `Title/20 Medium` | 20 | Medium | 160% | <span style="font-size:20px;font-weight:500;line-height:1.6">카드 제목</span> |
| `Caption/18 Bold` | 18 | Bold | 180% | <span style="font-size:18px;font-weight:700;line-height:1.8">라벨</span> |
| `Caption/18 Bold Underline` | 18 | Bold, 밑줄 | 160% | <span style="font-size:18px;font-weight:700;line-height:1.6;text-decoration:underline">라벨</span> |
| `Caption/16 SemiBold` | 16 | SemiBold | 160% | <span style="font-size:16px;font-weight:600">라벨</span> |
| `Caption/16 Medium` | 16 | Medium | 160% | <span style="font-size:16px;font-weight:500">설명</span> |
| `Caption/14 SemiBold` | 14 | SemiBold | 160% | <span style="font-size:14px;font-weight:600">설명</span> |
| `Caption/14 Medium` | 14 | Medium | 160% | <span style="font-size:14px;font-weight:500">설명</span> |
| `Caption/12 SemiBold` | 12 | SemiBold | 160% | <span style="font-size:12px;font-weight:600">배지</span> |
| `Caption/12 Medium` | 12 | Medium | 160% | <span style="font-size:12px;font-weight:500">배지</span> |

## 3. 정리할 스타일은 무엇인가요 {#s3}

이름이 겹치거나 실제 값과 다른 스타일 3개와, 행간이 다른 짝 1개예요(DS-06).

| 스타일 | 지금 | 정할 것 |
| --- | --- | --- |
| `Heading/36 Bold (중복)` | `Heading/36 Bold`와 값이 같음 | 지울지 |
| `18 Bold` | 이름은 Bold인데 실제 굵기는 Medium, 행간 180%. 묶음 없는 것으로도 셈 | 이름을 고칠지, `Caption/18 Bold`로 합칠지 |
| `16 Bold` | 묶음 없음. `Caption/16`에 Bold가 없음 | `Caption/16 Bold`로 옮길지 |
| `Caption/18 Bold`와 `Caption/18 Bold Underline` | 행간이 180%와 160%로 다름 | 행간을 맞출지 |

## 참고 {#ref}

### 관련 문서 {#related}

::: refs

- 현황: [디자인 시스템 현황](/design/#s2) 정할 항목 DS-06
- 색: [글자 색](/design/color#s2-1) Text 변수

:::

### 상태와 기록 {#status}

|  |  |
| --- | --- |
| 기준 | Figma 텍스트 스타일 22개 |
| 2026-12-19 | Figma 값을 옮겨 적음 |
