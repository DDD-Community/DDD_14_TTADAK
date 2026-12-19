---
title: "색"
description: "역할(글자·아이콘·바탕·선·브랜드·상태·힌트)로 색을 골라요. 값은 Figma Color 변수가 기준이에요."
---

## 한눈에 보기 {#summary}

| 묶음 | 정한 값 | 상태 |
| --- | --- | --- |
| 1 어떻게 고르나요 | 역할 변수(Text·Icon·Background·Border·Status·Hint)로 골라요. Palette는 직접 쓰지 않아요 | 검토 필요 |
| 2 역할별 변수 | 역할 변수 39개. 12/19에 빈 역할 18개를 초안으로 채움 | 검토 필요 (DS-03) |
| 3 원색 팔레트 | Gray 11 · Orange 5 · Purple 4 · Red 3 · Green·Yellow·Blue 각 2 | 검토 필요 |
| 4 대비 | 글자 4.5:1 이상. 주황 위 흰 글자 2.31:1은 미결정 | 미결정 (DS-01·02) |
| 5 Figma에서 쓰는 법 | 변수마다 쓰임 범위(scope)와 코드 이름 | 검토 필요 (DS-04) |

## 1. 색은 어떻게 고르나요 {#s1}

먼저 무엇에 칠하는지(글자·아이콘·바탕·선)를 보고, 그 역할 변수를 골라요. Palette 원색은 역할 변수가 가리키는 값이라 화면에 직접 칠하지 않아요.

::: do 주황과 보라를 나눠 써요

- 주황(Brand/Primary)은 중요한 누르는 것에 써요.
- 보라(Brand/Secondary)는 상태 같은 부가적인 요소의 테두리에 써요.
- 근거: Figma 파운데이션 페이지 Color 메모

:::

::: dont 글자에 브랜드 원색을 바로 쓰지 않아요

- 주황 `#FF8D23`(2.31:1)과 보라 `#9361E5`(4.13:1)는 흰 바탕 글자 기준에 못 미쳐요.
- 보라 글자는 Brand/Secondary Dark(`#6E3CC9`, 6.66:1)를 써요. 초성 힌트는 Hint/Text를 써요.

:::

## 2. 역할별 변수에는 무엇이 있나요 {#s2}

"12/19 초안"은 빈 역할을 채우려고 더한 변수예요. 디자인 검토 전이에요(DS-03).

### 글자 {#s2-1}

| 변수 | 값 | 가리키는 변수 | 쓰는 곳 | 흰 바탕 대비 |
| --- | --- | --- | --- | ---: |
| `Text/Primary` | <span class="sw" style="background:#1A1A1A"></span>`#1A1A1A` | – | 제목·본문 | 17.40:1 |
| `Text/Secondary` | <span class="sw" style="background:#6B6B6B"></span>`#6B6B6B` | – | 설명·보조 본문 | 5.33:1 |
| `Text/Tertiary` | <span class="sw" style="background:#9A9A9A"></span>`#9A9A9A` | – | 자리표시·비활성 안내 (DS-02) | 2.81:1 |
| `Text/Disabled` | <span class="sw" style="background:#C8C8C8"></span>`#C8C8C8` | – | 비활성 글자 | 1.67:1 |
| `Text/White` | <span class="sw" style="background:#FFFFFF"></span>`#FFFFFF` | – | 어두운 면 위 글자 | – |

### 아이콘 {#s2-2}

| 변수 | 값 | 가리키는 변수 | 쓰는 곳 | 흰 바탕 대비 |
| --- | --- | --- | --- | ---: |
| `Icon/Primary` (12/19 초안) | <span class="sw" style="background:#1A1A1A"></span>`#1A1A1A` | `Text/Primary` | 기본 아이콘 | 17.40:1 |
| `Icon/Secondary` (12/19 초안) | <span class="sw" style="background:#6B6B6B"></span>`#6B6B6B` | `Text/Secondary` | 보조 아이콘 | 5.33:1 |
| `Icon/Tertiary` (12/19 초안) | <span class="sw" style="background:#767676"></span>`#767676` | `Palette/Gray/500` | 흐린 아이콘(대비 4.5:1을 넘는 가장 밝은 회색) | 4.54:1 |
| `Icon/White` (12/19 초안) | <span class="sw" style="background:#FFFFFF"></span>`#FFFFFF` | `Text/White` | 어두운 면 위 아이콘 | – |
| `Icon/Disabled` (12/19 초안) | <span class="sw" style="background:#C8C8C8"></span>`#C8C8C8` | `Text/Disabled` | 비활성 아이콘 | 1.67:1 |

### 바탕 {#s2-3}

| 변수 | 값 | 가리키는 변수 | 쓰는 곳 | 흰 바탕 대비 |
| --- | --- | --- | --- | ---: |
| `Background/Default` | <span class="sw" style="background:#FFFFFF"></span>`#FFFFFF` | – | 화면 바탕 | – |
| `Background/Subtle` | <span class="sw" style="background:#F6F6F6"></span>`#F6F6F6` | – | 구역 바탕 | – |
| `Background/Muted` (12/19 초안) | <span class="sw" style="background:#F0F0F0"></span>`#F0F0F0` | `Palette/Gray/100` | 카드·입력 칸 바탕 | – |
| `Background/Disabled` (12/19 초안) | <span class="sw" style="background:#D6D6D6"></span>`#D6D6D6` | `Palette/Gray/250` | 비활성 버튼 바탕 | – |
| `Background/Inverse` (12/19 초안) | <span class="sw" style="background:#101010"></span>`#101010` | `Base/Black` | 어두운 면(토스트 등) | – |

### 선 {#s2-4}

| 변수 | 값 | 가리키는 변수 | 쓰는 곳 | 흰 바탕 대비 |
| --- | --- | --- | --- | ---: |
| `Border/Default` | <span class="sw" style="background:#E6E6E6"></span>`#E6E6E6` | – | 기본 선 | – |
| `Border/Strong` | <span class="sw" style="background:#D9D9D9"></span>`#D9D9D9` | – | 눈에 띄어야 하는 선 | – |
| `Border/Subtle` (12/19 초안) | <span class="sw" style="background:#EEEEEE"></span>`#EEEEEE` | `Palette/Gray/150` | 흐린 구분선 | – |

### 브랜드 {#s2-5}

| 변수 | 값 | 가리키는 변수 | 쓰는 곳 | 흰 바탕 대비 |
| --- | --- | --- | --- | ---: |
| `Brand/Primary` | <span class="sw" style="background:#FF8D23"></span>`#FF8D23` | – | 중요한 누르는 것(주황) | 2.31:1 |
| `Brand/Primary Dark` | <span class="sw" style="background:#D9680A"></span>`#D9680A` | – | 주황 눌림 | 3.54:1 |
| `Brand/Primary Soft` | <span class="sw" style="background:#FFB067"></span>`#FFB067` | – | 주황 흐린 면 | – |
| `Brand/Primary Light` | <span class="sw" style="background:#FFF1E3"></span>`#FFF1E3` | – | 주황 바탕 | – |
| `Brand/Secondary` | <span class="sw" style="background:#9361E5"></span>`#9361E5` | – | 부가 상태 테두리(보라) | 4.13:1 |
| `Brand/Secondary Dark` | <span class="sw" style="background:#6E3CC9"></span>`#6E3CC9` | – | 보라 글자 | 6.66:1 |
| `Brand/Secondary Light` | <span class="sw" style="background:#F1EBFC"></span>`#F1EBFC` | – | 보라 바탕 | – |

### 상태 {#s2-6}

글자에 쓸 때는 대비 4.5:1을 넘는 값을 써요. 오류 글자만 Status/Error 대신 Status/Error Text를 써요.

| 변수 | 값 | 가리키는 변수 | 쓰는 곳 | 흰 바탕 대비 |
| --- | --- | --- | --- | ---: |
| `Status/Error` | <span class="sw" style="background:#E5484D"></span>`#E5484D` | – | 오류 아이콘·테두리 | 3.91:1 |
| `Status/Error Text` (12/19 초안) | <span class="sw" style="background:#C8242B"></span>`#C8242B` | `Palette/Red/700` | 오류 글자 | 5.61:1 |
| `Status/Error Light` | <span class="sw" style="background:#FFEBEB"></span>`#FFEBEB` | – | 오류 바탕 | – |
| `Status/Success` (12/19 초안) | <span class="sw" style="background:#1A7F37"></span>`#1A7F37` | `Palette/Green/700` | 성공 아이콘·글자 | 5.08:1 |
| `Status/Success Light` (12/19 초안) | <span class="sw" style="background:#EAF6EE"></span>`#EAF6EE` | `Palette/Green/50` | 성공 바탕 | – |
| `Status/Warning` (12/19 초안) | <span class="sw" style="background:#946200"></span>`#946200` | `Palette/Yellow/700` | 주의 아이콘·글자 | 5.24:1 |
| `Status/Warning Light` (12/19 초안) | <span class="sw" style="background:#FFF6DB"></span>`#FFF6DB` | `Palette/Yellow/50` | 주의 바탕 | – |
| `Status/Info` (12/19 초안) | <span class="sw" style="background:#1D64D8"></span>`#1D64D8` | `Palette/Blue/700` | 안내 아이콘·글자 | 5.43:1 |
| `Status/Info Light` (12/19 초안) | <span class="sw" style="background:#EAF2FE"></span>`#EAF2FE` | `Palette/Blue/50` | 안내 바탕 | – |

### 힌트 {#s2-7}

빈칸의 초성 힌트(LOG-809)를 보여 줄 때 써요. Hint/Text를 Hint/Background 위에 올리면 대비 5.72:1이에요.

| 변수 | 값 | 가리키는 변수 | 쓰는 곳 | 흰 바탕 대비 |
| --- | --- | --- | --- | ---: |
| `Hint/Text` (12/19 초안) | <span class="sw" style="background:#6E3CC9"></span>`#6E3CC9` | `Brand/Secondary Dark` | 초성 힌트 글자 | 6.66:1 |
| `Hint/Background` (12/19 초안) | <span class="sw" style="background:#F1EBFC"></span>`#F1EBFC` | `Brand/Secondary Light` | 초성 힌트 바탕 | – |

::: figure 힌트 세 단계 예. 색 조합만 보여 주는 예이고, 화면 모양은 디자인에서 정해요. 단어는 빈칸 정책서의 예예요.
<div style="display:flex;gap:12px;flex-wrap:wrap;align-items:center"><span style="background:#F1EBFC;color:#6E3CC9;font-weight:600;padding:6px 14px;border-radius:8px;letter-spacing:.06em">ㅌㄹㅋㅇㄷ</span><span style="background:#F1EBFC;color:#6E3CC9;font-weight:600;padding:6px 14px;border-radius:8px;letter-spacing:.06em">틸ㄹㅋㅇㄷ</span><span style="background:#fff;color:#1A1A1A;font-weight:600;padding:6px 14px;border-radius:8px;border:1px solid #E6E6E6">틸라코이드</span></div>
:::

### 그 밖 {#s2-8}

| 변수 | 값 | 가리키는 변수 | 쓰는 곳 | 흰 바탕 대비 |
| --- | --- | --- | --- | ---: |
| `Base/Black` | <span class="sw" style="background:#101010"></span>`#101010` | – | 검정 | 19.03:1 |
| `Base/Pure Black` | <span class="sw" style="background:#000000"></span>`#000000` | – | 순수 검정 30%(투명) | – |
| `Overlay/Backdrop` | <span class="sw" style="background:#797979"></span>`#797979` | – | 모달 뒤 덮개 78%(투명) | – |

## 3. 원색 팔레트에는 무엇이 있나요 {#s3}

역할 변수가 가리키는 값이에요. "(초안)"은 12/19에 더한 값이에요.

| 묶음 | 단계와 값 |
| --- | --- |
| Gray | <span class="sw" style="background:#FAFAFA"></span>50 `#FAFAFA` · <span class="sw" style="background:#F0F0F0"></span>100 `#F0F0F0` · <span class="sw" style="background:#EEEEEE"></span>150 `#EEEEEE` · <span class="sw" style="background:#EAEAEA"></span>200 `#EAEAEA` · <span class="sw" style="background:#D6D6D6"></span>250 `#D6D6D6` · <span class="sw" style="background:#CFCFCF"></span>300 `#CFCFCF` · <span class="sw" style="background:#C6C6C6"></span>350 `#C6C6C6` · <span class="sw" style="background:#767676"></span>500 `#767676` (초안) · <span class="sw" style="background:#666666"></span>600 `#666666` · <span class="sw" style="background:#444444"></span>750 `#444444` · <span class="sw" style="background:#000000"></span>1000 `#000000` |
| Orange | <span class="sw" style="background:#FFD2A8"></span>150 `#FFD2A8` · <span class="sw" style="background:#FFCF9E"></span>200 `#FFCF9E` · <span class="sw" style="background:#FC800A"></span>600 `#FC800A` · <span class="sw" style="background:#EB7100"></span>700 `#EB7100` · <span class="sw" style="background:#723700"></span>900 `#723700` |
| Purple | <span class="sw" style="background:#E9E4F7"></span>100 `#E9E4F7` · <span class="sw" style="background:#E9E1FB"></span>150 `#E9E1FB` · <span class="sw" style="background:#D9C8F7"></span>200 `#D9C8F7` · <span class="sw" style="background:#7B4BE0"></span>700 `#7B4BE0` |
| Red | <span class="sw" style="background:#FEECEB"></span>50 `#FEECEB` · <span class="sw" style="background:#F04438"></span>500 `#F04438` · <span class="sw" style="background:#C8242B"></span>700 `#C8242B` (초안) |
| Green | <span class="sw" style="background:#EAF6EE"></span>50 `#EAF6EE` (초안) · <span class="sw" style="background:#1A7F37"></span>700 `#1A7F37` (초안) |
| Yellow | <span class="sw" style="background:#FFF6DB"></span>50 `#FFF6DB` (초안) · <span class="sw" style="background:#946200"></span>700 `#946200` (초안) |
| Blue | <span class="sw" style="background:#EAF2FE"></span>50 `#EAF2FE` (초안) · <span class="sw" style="background:#1D64D8"></span>700 `#1D64D8` (초안) |

## 4. 대비 기준을 넘지 못하는 색은 어떻게 하나요 {#s4}

흰 바탕 글자는 4.5:1 이상이어야 해요(24px 이상이거나 18.67px 이상 굵은 글자는 3:1). 지금 기준에 못 미치는 조합과 정할 것이에요.

| 조합 | 대비 | 정할 것 |
| --- | ---: | --- |
| 흰 글자 on Brand/Primary `#FF8D23` | 2.31:1 | DS-01. 검정 글자 `#101010`이면 8.23:1, 배경을 Primary Dark로 바꾸면 3.54:1(큰 글자만 통과) |
| Text/Tertiary `#9A9A9A` on 흰 바탕 | 2.81:1 | DS-02. 읽어야 하는 글자에 쓸지 |
| Status/Error `#E5484D` 글자 | 3.91:1 | 글자는 Status/Error Text(5.61:1)를 써요 |
| Brand/Secondary `#9361E5` 글자 | 4.13:1 | 글자는 Brand/Secondary Dark(6.66:1)를 써요 |

## 5. Figma에서는 어떻게 쓰나요 {#s5}

변수마다 쓰임 범위(scope)를 정해 두면, 그 속성을 칠할 때만 변수 목록에 떠요.

| 역할 | 쓰임 범위 | 코드 이름 예 |
| --- | --- | --- |
| Text·Status/Error Text·Hint/Text | 글자 칠(TEXT_FILL) | `var(--text-primary)` |
| Icon | 도형 칠·선(SHAPE_FILL, STROKE_COLOR) | `var(--icon-primary)` |
| Background·Hint/Background·Status Light | 틀·도형 칠(FRAME_FILL, SHAPE_FILL) | `var(--background-default)` |
| Border | 선(STROKE_COLOR) | `var(--border-default)` |
| Status | 모든 칠·선 | `var(--status-success)` |
| Palette | 모든 칠·선·효과 | `var(--gray-500)` |

- Brand 6개와 Base 2개는 아직 모든 속성(ALL_SCOPES)에 떠요(DS-04).
- 코드 이름은 Figma 변수의 WEB 코드 이름이에요. 프론트엔드 CSS 변수 이름과 맞추는 일은 개발과 함께 정해요.

## 참고 {#ref}

### 관련 문서 {#related}

::: refs

- 현황: [디자인 시스템 현황](/design/#s2) 정할 항목 DS-01–10
- 정책: [빈칸](/policy/blanks#log-809) 초성 힌트 3단계

:::

### 상태와 기록 {#status}

|  |  |
| --- | --- |
| 기준 | Figma Color 컬렉션 71개 중 색 변수 68개(숫자 변수 `Misc/*` 3개 제외) |
| 2026-12-19 | Figma 값을 옮겨 적고 대비를 계산함 |
