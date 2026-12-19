---
title: "간격·라운드·선"
description: "여백(Spacing)·모서리(Radius)·선 굵기(Stroke)는 Figma Spacing & Radius 변수가 기준이에요."
---

## 한눈에 보기 {#summary}

| 묶음 | 정한 값 | 상태 |
| --- | --- | --- |
| 1 간격 | 2–176px, 25단계. 쓰임 범위는 간격(GAP) | 검토 필요 |
| 2 라운드 | 2–40px 16단계 + Full(999). 홀수 3·5·15 | 검토 필요 (DS-07) |
| 3 선 굵기 | Thin 1 · Regular 1.5 · Bold 2 | 검토 필요 |
| 4 정리할 것 | 이름 없는 변수 `15`, `Misc/0`, `Size/*` 3개 | 검토 필요 (DS-05) |

## 1. 간격은 어떤 값을 쓰나요 {#s1}

auto layout의 간격과 안쪽 여백에 이 변수를 걸어요. 4의 배수가 기본이고, 2·6·10·14·18·22·30은 작은 조정용이에요.

| 변수 | 값(px) | 견본 |
| --- | ---: | --- |
| `Spacing/2` | 2 | <span style="display:inline-block;height:10px;width:2px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/4` | 4 | <span style="display:inline-block;height:10px;width:4px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/6` | 6 | <span style="display:inline-block;height:10px;width:6px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/8` | 8 | <span style="display:inline-block;height:10px;width:8px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/10` | 10 | <span style="display:inline-block;height:10px;width:10px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/12` | 12 | <span style="display:inline-block;height:10px;width:12px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/14` | 14 | <span style="display:inline-block;height:10px;width:14px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/16` | 16 | <span style="display:inline-block;height:10px;width:16px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/18` | 18 | <span style="display:inline-block;height:10px;width:18px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/20` | 20 | <span style="display:inline-block;height:10px;width:20px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/22` | 22 | <span style="display:inline-block;height:10px;width:22px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/24` | 24 | <span style="display:inline-block;height:10px;width:24px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/28` | 28 | <span style="display:inline-block;height:10px;width:28px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/30` | 30 | <span style="display:inline-block;height:10px;width:30px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/32` | 32 | <span style="display:inline-block;height:10px;width:32px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/36` | 36 | <span style="display:inline-block;height:10px;width:36px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/40` | 40 | <span style="display:inline-block;height:10px;width:40px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/48` | 48 | <span style="display:inline-block;height:10px;width:48px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/60` | 60 | <span style="display:inline-block;height:10px;width:60px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/64` | 64 | <span style="display:inline-block;height:10px;width:64px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/72` | 72 | <span style="display:inline-block;height:10px;width:72px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/80` | 80 | <span style="display:inline-block;height:10px;width:80px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/88` | 88 | <span style="display:inline-block;height:10px;width:88px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/96` | 96 | <span style="display:inline-block;height:10px;width:96px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Spacing/176` | 176 | <span style="display:inline-block;height:10px;width:176px;background:var(--fg);border-radius:2px;vertical-align:middle"></span> |

## 2. 라운드는 어떤 값을 쓰나요 {#s2}

모서리에 이 변수를 걸어요. 홀수 3·5·15는 쓰는 곳을 확인한 뒤 짝수 단계로 합칠지 정해요(DS-07).

| 변수 | 값(px) | 견본 |
| --- | ---: | --- |
| `Radius/2` | 2 | <span style="display:inline-block;width:40px;height:40px;border:1.5px solid var(--fg);border-radius:2px;vertical-align:middle"></span> |
| `Radius/3` (DS-07) | 3 | <span style="display:inline-block;width:40px;height:40px;border:1.5px solid var(--fg);border-radius:3px;vertical-align:middle"></span> |
| `Radius/4` | 4 | <span style="display:inline-block;width:40px;height:40px;border:1.5px solid var(--fg);border-radius:4px;vertical-align:middle"></span> |
| `Radius/5` (DS-07) | 5 | <span style="display:inline-block;width:40px;height:40px;border:1.5px solid var(--fg);border-radius:5px;vertical-align:middle"></span> |
| `Radius/6` | 6 | <span style="display:inline-block;width:40px;height:40px;border:1.5px solid var(--fg);border-radius:6px;vertical-align:middle"></span> |
| `Radius/8` | 8 | <span style="display:inline-block;width:40px;height:40px;border:1.5px solid var(--fg);border-radius:8px;vertical-align:middle"></span> |
| `Radius/10` | 10 | <span style="display:inline-block;width:40px;height:40px;border:1.5px solid var(--fg);border-radius:10px;vertical-align:middle"></span> |
| `Radius/12` | 12 | <span style="display:inline-block;width:40px;height:40px;border:1.5px solid var(--fg);border-radius:12px;vertical-align:middle"></span> |
| `Radius/14` | 14 | <span style="display:inline-block;width:40px;height:40px;border:1.5px solid var(--fg);border-radius:14px;vertical-align:middle"></span> |
| `Radius/15` (DS-07) | 15 | <span style="display:inline-block;width:40px;height:40px;border:1.5px solid var(--fg);border-radius:15px;vertical-align:middle"></span> |
| `Radius/16` | 16 | <span style="display:inline-block;width:40px;height:40px;border:1.5px solid var(--fg);border-radius:16px;vertical-align:middle"></span> |
| `Radius/20` | 20 | <span style="display:inline-block;width:40px;height:40px;border:1.5px solid var(--fg);border-radius:20px;vertical-align:middle"></span> |
| `Radius/24` | 24 | <span style="display:inline-block;width:40px;height:40px;border:1.5px solid var(--fg);border-radius:24px;vertical-align:middle"></span> |
| `Radius/28` | 28 | <span style="display:inline-block;width:40px;height:40px;border:1.5px solid var(--fg);border-radius:28px;vertical-align:middle"></span> |
| `Radius/32` | 32 | <span style="display:inline-block;width:40px;height:40px;border:1.5px solid var(--fg);border-radius:32px;vertical-align:middle"></span> |
| `Radius/40` | 40 | <span style="display:inline-block;width:40px;height:40px;border:1.5px solid var(--fg);border-radius:40px;vertical-align:middle"></span> |
| `Radius/Full` | 999 | <span style="display:inline-block;width:40px;height:40px;border:1.5px solid var(--fg);border-radius:20px;vertical-align:middle"></span> |

## 3. 선 굵기는 어떤 값을 쓰나요 {#s3}

| 변수 | 값(px) | 견본 |
| --- | ---: | --- |
| `Stroke/Thin` | 1 | <span style="display:inline-block;width:80px;border-top:1px solid var(--fg);vertical-align:middle"></span> |
| `Stroke/Regular` | 1.5 | <span style="display:inline-block;width:80px;border-top:1.5px solid var(--fg);vertical-align:middle"></span> |
| `Stroke/Bold` | 2 | <span style="display:inline-block;width:80px;border-top:2px solid var(--fg);vertical-align:middle"></span> |

## 4. 정리할 변수는 무엇인가요 {#s4}

이름이 역할을 말하지 않거나 쓰임 범위가 열린 변수예요(DS-05).

| 변수 | 값 | 지금 | 정할 것 |
| --- | ---: | --- | --- |
| `15` | 15 | 묶음 없음, 모든 속성에 뜸 | 지울지, `Radius/15`·`Spacing`으로 옮길지 |
| `Misc/0` | 0 | 모든 속성에 뜸 | 지울지 |
| `Size/1920` | 1920 | 화면 폭 | `Layout/` 묶음으로 옮길지 |
| `Size/80` | 80 | 쓰는 곳 확인 못 함 | 쓰는 곳을 적을지 |
| `Size/100%` | 100 | 쓰는 곳 확인 못 함 | 쓰는 곳을 적을지 |
| `Misc/Status Number`, `Misc/1`, `Misc/2` | 0·1·2 | Color 컬렉션 안의 숫자 변수 | 지울지, 다른 컬렉션으로 옮길지 |

## 참고 {#ref}

### 관련 문서 {#related}

::: refs

- 현황: [디자인 시스템 현황](/design/#s2) 정할 항목 DS-05·07

:::

### 상태와 기록 {#status}

|  |  |
| --- | --- |
| 기준 | Figma Spacing & Radius 컬렉션 50개 |
| 2026-12-19 | Figma 값을 옮겨 적음 |
