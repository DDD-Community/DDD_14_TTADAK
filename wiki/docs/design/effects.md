---
title: "그림자·효과"
description: "그림자·빛·흐림·포커스와 그라데이션이에요. Figma 효과 스타일 14개와 그라데이션 5개가 기준이에요."
---

## 한눈에 보기 {#summary}

| 묶음 | 정한 값 | 상태 |
| --- | --- | --- |
| 1 그림자·빛·포커스 | Shadow 4 · Glow 2 · Focus 2 · 버튼 안쪽 그림자 2 | 현행만 (DS-09) |
| 2 흐림 | Blur 3 + 이름 다른 겹침 1 | 검토 필요 (DS-08) |
| 3 그라데이션 | 바탕 주황 2 · 키캡 3 | 현행만 |

## 1. 그림자와 포커스는 어떤 값이 있나요 {#s1}

값은 색·투명도·위치(x, y)·흐림·퍼짐이에요. 어느 요소에 어떤 단계를 쓰는지는 아직 규칙이 없어요.

| 스타일 | 종류 | 색 | 투명도 | x, y | 흐림 | 퍼짐 | 견본 |
| --- | --- | --- | ---: | --- | ---: | ---: | --- |
| `Shadow/Small` | 바깥 그림자 | `#000000` | 12% | 0, 12 | 32 | 0 | <span class="fx" style="box-shadow:0 12px 32px rgba(0,0,0,.12)"></span> |
| `Shadow/Default` | 바깥 그림자 | `#000000` | 18% | 0, 8 | 24 | 0 | <span class="fx" style="box-shadow:0 8px 24px rgba(0,0,0,.18)"></span> |
| `Shadow/Medium` | 바깥 그림자 | `#000000` | 14% | 0, 16 | 40 | 0 | <span class="fx" style="box-shadow:0 16px 40px rgba(0,0,0,.14)"></span> |
| `Shadow/Large` | 바깥 그림자 | `#000000` | 16% | 0, 20 | 60 | 0 | <span class="fx" style="box-shadow:0 20px 60px rgba(0,0,0,.16)"></span> |
| `Glow/Orange` | 바깥 빛 | `#FF8D23` | 22% | 0, 0 | 48 | 12 | <span class="fx" style="box-shadow:0 0 48px 12px rgba(255,141,35,.22)"></span> |
| `Glow/Red` | 바깥 빛 | `#E5484D` | 22% | 0, 0 | 48 | 12 | <span class="fx" style="box-shadow:0 0 48px 12px rgba(229,72,77,.22)"></span> |
| `Focus/Orange` | 테두리 고리 | `#FF8D23` | 18% | 0, 0 | 0 | 4 | <span class="fx" style="box-shadow:0 0 0 4px rgba(255,141,35,.18)"></span> |
| `Focus/Purple` | 테두리 고리 | `#9361E5` | 100% | 0, 0 | 0 | 3 | <span class="fx" style="box-shadow:0 0 0 3px #9361E5"></span> |
| `Button/Inner Shadow Orange` | 안쪽 그림자 | `#D9680A` | 75% | 0, −2 | 1.5 | 0 | – |
| `Button/Inner Shadow Black` | 안쪽 그림자 | `#2D2D2D` | 100% | 0, −2 | 1.5 | 0 | – |

- Small·Medium·Large는 이름 순서대로 커지고 진해져요. Default만 그 순서에서 벗어나요(가장 진하고, Small보다 작아요).
- 효과 색은 Color 변수에 묶여 있지 않고 값으로 들어가 있어요. 주황·빨강·보라는 Brand/Primary·Status/Error·Brand/Secondary와 같은 값이에요.

## 2. 흐림은 어떤 값이 있나요 {#s2}

| 스타일 | 종류 | 흐림 |
| --- | --- | ---: |
| `Blur/1` | 레이어 흐림 | 1 |
| `Blur/4` | 레이어 흐림 | 4 |
| `Blur/15` | 배경 흐림 | 15 |
| `background blur 15` | 배경 흐림 | 15 |

`Blur/15`와 `background blur 15`는 값이 같아요. 하나로 합칠지 정해요(DS-08).

## 3. 그라데이션은 어떤 것이 있나요 {#s3}

| 스타일 | 종류 |
| --- | --- |
| `Gradient/Background Orange` | 원형 |
| `Gradient/Background Orange 2` | 원형 |
| `Gradient/Keycap Top` | 직선 |
| `Gradient/Keycap Middle` | 직선 |
| `Gradient/Keycap Bottom` | 직선 |

## 참고 {#ref}

### 관련 문서 {#related}

::: refs

- 현황: [디자인 시스템 현황](/design/#s2) 정할 항목 DS-08·09
- 색: [브랜드 색](/design/color#s2-5) 주황·보라

:::

### 상태와 기록 {#status}

|  |  |
| --- | --- |
| 기준 | Figma 효과 스타일 14개, 칠 스타일(그라데이션) 5개 |
| 2026-12-19 | Figma 값을 옮겨 적음 |
