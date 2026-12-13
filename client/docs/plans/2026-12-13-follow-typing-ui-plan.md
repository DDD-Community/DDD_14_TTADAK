# 따라 쓰기 화면 구현

- 상태: 진행 중
- 담당: HaYeong
- 관련: 이슈 [#201](https://github.com/DDD-Community/DDD_14_TTADAK/issues/201) (상위 #194), 로직 spec [transcription-trace-logic](../specs/transcription-trace-logic.md), 위키 [따라 쓰기](../../../wiki/docs/policy/typing.md)·[진행](../../../wiki/docs/policy/progress.md)·[화면 4.2](../../../wiki/docs/screens/transcription.md#s4-2), 서버 계약 초안 PR #167 (API PR #221·#223)

## 목표

#194의 따라 쓰기 로직 모듈(`features/transcription`)에 화면(SCR-TRN-02, Figma 4.2)과 서버 API를 붙인다. 판정·진행·정확도는 모듈이 계산하고, 화면은 `useTranscription`의 상태를 그리기만 한다.

완료 조건(#201):

- 칠 글과 똑같이 치면 Enter 없이 다음 문장으로 넘어간다 (LOG-707)
- 조합 중인 한글은 틀림으로 깜빡이지 않는다 (LOG-706)
- 틀린 채 끝 칸·Enter·넘침 초과에서 입력 영역이 흔들린다 (LOG-708)
- 붙여넣기가 막히고 안내 문구가 나온다 (LOG-709)
- 정확도가 LOG-710대로 표시된다
- 화면 열기·칸 수 남기기·이어 하기 위치 저장이 계약대로 불린다 (LOG-906)
- 실제 한글 입력기(맥, Chrome·Safari) 확인 3가지 (#194 리뷰에서 남긴 것)

## 범위 밖

- 문장 기록 보내기와 재전송(LOG-910, #222), 3회 실패 안내
- 단계 완료 화면(4.6), 건너뛴 문장 안내 화면(4.7). `onCompleted`·`onReachedEnd`는 임시 처리만 한다
- 나가기 확인 창("학습을 그만둘까요?"), 단계 칩으로 다른 단계 가기, 처음 안내(튜토리얼)
- 빈칸·백지 모드

## 정한 것 (2026-12-14)

- **디자인 기준**: Figma를 따른다. Figma와 위키가 다르면 Figma(예: 위키 4.2는 상단 헤더를 숨기지만 Figma는 보인다 → 보임). 둘 다 정하지 않은 것은 진행 로그 아래 [정의되지 않은 것](#정의되지-않은-것)에 적고 작업은 이어 간다.
- **API**: 서버 PR이 머지 전이라 계약 초안(#167) 모양대로 `features/transcription/api/`에 손으로 쓴 호출(`@/shared/api/client`의 `api`)과 MSW 핸들러를 둔다. 서버 PR 머지 뒤 `pnpm api:generate`의 생성 코드로 바꾼다. 화면 열기 → 칸 수 남기기를 이번에 부른다.
- **진행 값**: 진행률·남은 문장·여는 문장은 클라이언트 로직이 센다(치는 동안 바로 바뀌어야 함). 서버 `progress`는 정확도에만 쓴다.
- **앞 방문 정확도(LOG-710)**: BE가 칸 수 합계를 주기 전까지 칸 수 남기기 응답의 `accuracyPercent`로 갈음한다. 앞 방문에 쓴 문장의 칠 글 칸 수 합(D)과 `accuracyPercent`(p)로 조각 `{ judged: D, firstCorrect: round(D × p / 100) }`을 만들어 미리 채운다. `p`가 내림 값이라 생기는 오차(1% 미만)는 받아들인다. BE가 합계를 주면 이 변환만 바꾼다.
- **이슈 #201 범위**: 화면 열기·칸 수 남기기·위치 저장을 넣도록 이슈 본문을 고쳤다(12/14).
- **나가기(✕)**: 위치 저장 → 홈(`/`)으로 이동. 회차 목록(4.1) 화면이 아직 없어서 홈으로 간다.
- **임시 완료 처리**: `onCompleted`·`onReachedEnd`는 토스트로 알리고 화면에 남는다(4.6·4.7이 생기면 바꾼다).
- **라우트**: `/sections/$sectionId/trace`

## 단계

- [ ] 1. API 층: 계약 타입, `openStudyRecord`·`recordCellCounts`·`updateLastOpenedSeq`, 화면 열기 쿼리(열기 → 칸 수 남기기), 앞 방문 정확도 변환, MSW 핸들러와 테스트 고정 데이터. 테스트: 열기 쿼리가 칸 수를 계약대로 보냄, 정확도 변환
- [ ] 2. 화면: Figma 4.2를 브라우저로 보며 라우트·페이지·컴포넌트(칸 5종, 문단 카드, 진행 막대, 정확도·남은 문장, 이전·다음, 흔들기, 문장 끝 테두리, 한/영 안내, 붙여넣기 안내) 구현. 테스트: 치면 다음 문장, 붙여넣기 안내, 정확도 `–`/숫자, 진행 막대 이동
- [ ] 3. 위치 저장·나가기·임시 완료 처리. 테스트: 문장을 열면 PATCH, 처음 연 문장이 `lastOpenedSeq`와 다르면 한 번 저장, `openedSeq: 0`은 저장 안 함, 409는 다시 안 보냄
- [ ] 4. UI spec(`client/docs/specs/transcription-trace-ui.md`) 작성, 로직 spec 공개 목록 갱신
- [ ] 5. `pnpm verify`, client-verify-ui(playwright-cli `route`로 API 응답을 흉내), 독립 리뷰
- [ ] 6. 실제 한글 입력기 확인 3가지(Chrome·Safari) — 사람 확인 필요

커밋은 단계 1·2·3·4–5 관심사별로 나눈다.

## 검증 방법

- `pnpm verify` 통과
- 브라우저(client-verify-ui): 진입 즉시 입력, 다음 문장 넘어감, 흔들기 3종, 한/영 안내, 진행률·정확도 값, 좁은 화면
- 실제 IME(맥, Chrome·Safari)
  - blur로 조합이 끝나지 않는 브라우저에서 일치 직후 늦게 온 조합 입력이 다음 문장에 들어가지 않는다
  - 모바일에서 문장을 맞힐 때마다 키보드가 깜빡이지 않는다
  - 넘친 칸의 조합을 지울 때 흔들리지 않는다

## 진행 로그

- 2026-12-13: `feat/194-follow-typing`(main 머지 포함)에서 `feat/201-follow-typing-ui` 브랜치를 땀. 위키·로직 spec·계약 초안을 읽고 plan 작성
- 2026-12-14: 정확도를 #195 결정대로 고쳐 #202에 넣고(`6e53ea6`), 브랜치를 그 위로 옮김. 정한 것을 반영해 plan을 다시 씀. 이슈 #201 범위 수정

## 정의되지 않은 것

Figma와 위키 둘 다 정하지 않아 구현하며 고른 것. 정해지면 고친다.

- (작업하며 채운다)
