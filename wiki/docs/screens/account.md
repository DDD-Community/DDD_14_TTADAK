---
title: "계정·설정 화면"
description: "Google 로그인과 설정, 계정 탈퇴 화면이에요. 회원가입 화면은 따로 없어요."
aliases:
  "todo": "open"
  "s0-4": "s0-3"
---

## 한눈에 보기 {#summary}

| 화면 | 이름 | 하는 일 | 화면 ID |
| --- | --- | --- | --- |
| 0.3 | 로그인 | [Google로 계속하기] 하나로 로그인과 가입을 함께 | SCR-ACC-01 |
| 0.5 | 설정 · 계정 탈퇴 | 이메일과 약관을 보고, 확인 창 두 번을 거쳐 탈퇴 | SCR-ACC-02 |

회원가입 화면(0.4)은 2사이클에도 없어요. 닉네임과 약관 동의를 받지 않아요(ACC-11·12).

## 사용자 흐름 {#flow}

Google로 로그인하고, 홈의 사이드바에서 설정을 열어요.

1. 0.3 로그인에서 Google 계정으로 로그인해요. 처음이면 바로 계정을 만들고 [내 자료 빈 화면](/screens/home#s1-1-2)으로 가요(ACC-03).
2. 사이드바 아래의 사용자를 누르고 톱니를 누르면 0.5 설정 창이 열려요.
3. 설정 창 아래의 [계정 탈퇴]를 누르면 확인 창 두 개를 거쳐 탈퇴해요.

::: tip 그림과 규칙의 기준

그림은 2027-01-02에 [Figma "2사이클 UI - 최종본"](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3065-13400)에서 가져왔어요. 화면 모양과 문구는 Figma, 동작은 [정책서](/policy/how-to-read)가 기준이에요. 둘이 다르면 `[디자인 확인]`으로 표시했어요. 그림의 번호는 아래 설명의 번호와 같고, 그림을 누르면 크게 열려요.

:::

## 0.3 로그인 · SCR-ACC-01 {#s0-3}

Google 계정 하나로 로그인하고, 처음이면 그대로 가입으로 이어져요.

::: figure 0.3-2 로그인 · 체험에서 옴 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-63543))

<div class="shot"><a href="/screens/c2-0-3-2.webp" target="_blank" rel="noopener"><img src="/screens/c2-0-3-2.webp" alt="0.3-2 로그인 · 체험에서 옴" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **제목** `Title` "로그인 또는 회원가입"
2. **안내** `Text` 체험을 마치고 왔을 때만 "기록을 저장하려면 로그인하세요."를 보여 줘요. 다른 곳에서 오면 이 줄이 없어요([0.3-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-63540)).
3. **Google로 계속하기** `Button` 로그인 방법은 이것 하나예요. 아래에 가입 문구나 버튼을 두지 않아요(ACC-03·18).
   - → 처음이면 1.1-2 내 자료 빈 화면, 아니면 들어오기 전 화면이나 내 자료로 가요.

:::

위쪽 메뉴는 없어요. 배경은 0.1 시작 화면과 같아요. 관련 정책: ACC-02·03·11·12·18

## 0.5 설정 · 계정 탈퇴 · SCR-ACC-02 {#s0-5}

홈 화면 위에 창으로 열려요. 탭은 프로필과 일반 두 개예요(ACC-05).

### 프로필 {#s0-5-1}

::: figure 0.5-1 설정 창 · 프로필 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-73820))

<div class="shot"><a href="/screens/c2-0-5-1.webp" target="_blank" rel="noopener"><img src="/screens/c2-0-5-1.webp" alt="0.5-1 설정 창 · 프로필" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **탭** `Tab` 프로필 / 일반. 열면 프로필이 골라져 있어요.
   - 상태: default, selected
2. **계정 정보** `Card` 이메일과 "Google 계정으로 로그인해요. 이메일은 바꿀 수 없어요."
3. **계정 탈퇴** `Text Button` 맨 아래 작은 빨간 글자예요(ACC-14).
   - → 누르면 첫 번째 확인 창이 떠요.
4. **닫기** `Icon Button` 창 밖을 눌러도 닫혀요.

:::

### 일반 {#s0-5-2}

::: figure 0.5-2 설정 창 · 일반 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-74000))

<div class="shot"><a href="/screens/c2-0-5-2.webp" target="_blank" rel="noopener"><img src="/screens/c2-0-5-2.webp" alt="0.5-2 설정 창 · 일반" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **서비스 정보** `List` 이용약관과 개인정보 처리방침이에요.
   - → 누르면 새 창으로 열려요.

:::

### 계정 탈퇴 {#s0-5-4}

::: figure 0.5-4 첫 번째 확인 창 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-74181))

<div class="shot"><a href="/screens/c2-0-5-4.webp" target="_blank" rel="noopener"><img src="/screens/c2-0-5-4.webp" alt="0.5-4 첫 번째 확인 창" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **제목과 설명** `Dialog` "정말 탈퇴할까요? / 올린 자료와 회차, 학습 기록이 모두 지워지고 되돌릴 수 없어요."
2. **지워지는 것** `Text` 저장된 자료 n개, 학습 기록 n회. 자료가 없어도 0개, 0회로 보여 줘요.
3. **계속 이용하기** `Button`
   - → 누르면 설정 창으로 돌아가요.
4. **탈퇴 진행하기** `Button` 빨간 테두리 버튼이에요.
   - → 누르면 두 번째 확인 창이 떠요.

:::

::: figure 0.5-5 두 번째 확인 창 ([Figma에서 보기](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-74396))

<div class="shot"><a href="/screens/c2-0-5-5.webp" target="_blank" rel="noopener"><img src="/screens/c2-0-5-5.webp" alt="0.5-5 두 번째 확인 창" width="1440" height="810" loading="lazy"></a></div>

:::

::: parts

1. **탈퇴 이유** `Radio` "탈퇴하는 이유를 알려 주세요 / 고르지 않아도 탈퇴할 수 있어요." 이유는 3개가 보여요: "자주 쓰지 않아요", "원하는 기능이 없어요", "쓰는 방법이 어려워요"(ACC-15).
2. **동의** `Checkbox` "자료와 필사 기록이 모두 지워지는 것을 확인했어요."
3. **계속 이용하기** `Button` 첫 번째 창과 같은 자리예요.
4. **탈퇴하기** `Button` 동의해야 누를 수 있어요([0.5-6](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-74629)).
   - 상태: disabled, default
   - → 누르면 탈퇴하고 0.1 시작 화면으로 가요.

:::

### 이 묶음의 화면 {#s0-5-list}

| Figma | 언제 | 다른 점 |
| --- | --- | --- |
| [0.5-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-73820) · [0.5-1-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-75044) | 프로필 탭 · 자료가 0개일 때 | 뒤 화면만 다름 |
| [0.5-2](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-74000) · [0.5-2-2](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-75084) | 일반 탭 · 자료가 0개일 때 | 뒤 화면만 다름 |
| [0.5-4](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-74181) · [0.5-4-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-75126) | 첫 번째 확인 창 · 자료가 0개일 때 | 0개, 0회 |
| [0.5-5](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-74396) · [0.5-5-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-75200) | 두 번째 확인 창 · 자료가 0개일 때 | 뒤 화면만 다름 |
| [0.5-6](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-74629) · [0.5-6-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-75292) | 동의한 뒤 · 자료가 0개일 때 | [탈퇴하기]가 켜짐 |
| [0.5-2-1](https://www.figma.com/design/pmiZiKfOSWuyZtpog124EQ/?node-id=3178-74863) | 필사 안내 문구 끄기 | 3사이클로 미룸. 2사이클에는 만들지 않음 |

관련 정책: ACC-05·10·14·15

## 아직 정할 것 {#open}

- 탈퇴 이유가 3개인지 4개인지(ACC-15). 12/28에는 4개로 정했는데 최종 화면에는 3개예요. [디자인 확인]
- 탈퇴 이유를 어디에 저장할지(ACC-16), 탈퇴를 넣으면 고칠 법률 문서(ACC-17)
- 로그인 화면에 약관 안내 한 줄을 둘지(ACC-12). 최종 화면에는 없어요.

## 참고 {#ref}

### 관련 문서 {#related}

::: refs

- 정책: [로그인](/policy/account#s2) Google만, 닉네임 없음
- 정책: [회원 탈퇴](/policy/account#s5) 확인 창 두 번
- 정책: [닉네임·약관 동의 화면](/later/account) 2사이클에도 없는 화면
- 화면: [1.1 사이드바](/screens/home#s1-1-8) 설정을 여는 곳

:::

### 상태와 기록 {#status}

|  |  |
| --- | --- |
| 화면 ID | SCR-ACC-01–02 |
| 상태 | 2사이클 최종 화면 기준. 남은 것은 [아직 정할 것](#open) |
| 2027-01-02 | 2사이클 최종 화면으로 다시 씀: 설정 창과 계정 탈퇴를 더하고 회원가입(0.4) 그림을 뺌 |
| 2026-12-08 | 6차 회의: 회원가입·설정 화면을 1사이클에서 뺌, 로그인 버튼은 "구글로 시작하기" 하나 |
| 2026-11-29 | 새 틀로 옮김(한눈에 보기, 화면별 한 줄 답, 화면 요소 목록) |
| 2026-11-23 | 와이어프레임 작성(1920×1080 설계서 보드) |
