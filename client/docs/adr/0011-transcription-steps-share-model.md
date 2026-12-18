# 0011. 필사 단계(빈칸·백지)의 모델과 부품 나누기

- 상태: 제안됨 (Proposed)
- 날짜: 2026-12-19
- 관련: [transcription-trace-logic](../specs/transcription-trace-logic.md), [transcription-blank-ui](../specs/transcription-blank-ui.md), plan [sample-blank-recall](../plans/2026-12-19-sample-blank-recall-plan.md)

## 배경

따라 쓰기 logic spec은 "빈칸·백지가 붙으면 그 판의 이름을 따로 붙이고, 그때 공통부를 뽑으며 `Transcription*` 이름을 다시 정한다"고 적어 두었다. 샘플 체험에 빈칸 필사(위키 TRN-16 C안: 문장 전체를 다시 친다)와 백지 필사를 붙이면서 이 결정을 내려야 했다.

빈칸 C안은 칠 글·판정·정확도·이동·씀·완료가 따라 쓰기와 똑같고, 다른 것은 빈칸 자리를 가려 그리는 것뿐이다. 백지는 치는 동안 판정하지 않고 커서 이동·범위 고치기를 허용해(LOG-1001) 입력과 상태가 따라 쓰기와 다르다.

## 결정

1. **빈칸은 따라 쓰기 모델을 그대로 쓴다.** `TranscriptionSentence`에 화면만 보는 선택 필드 `blanks`(원문 자리)를 더하고, `Transcription*` 이름은 그대로 둔다. 판정·진행은 단계와 무관한 "필사" 공통이라 이름이 맞다. 빈칸 자리를 칸 자리로 바꾸는 순수 함수는 `model/blank/`에 둔다.
2. **백지는 따로 둔다.** 상태 reducer·비교는 `model/recall/`, 입력 칸은 `useTypingInput`을 쓰지 않는 백지 전용 부품으로 둔다.
3. **보드는 같은 부품을 조립한다.** `BlankPlayer`는 `SectionHeading`·`TraceProgressBar`·`TraceCard`·`useTranscription`을 그대로 쓰고, `TraceCard`·`CurrentSentence`가 `blanks`를 받아 가린다. `TracePlayer`와 공통부(빛·한/영 안내·이어 하기)를 훅으로 뽑는 일은 처음 안내 작업(tutorial-preview plan)이 끝난 뒤로 미룬다.

### 고려한 대안

- **빈칸 판 이름을 따로(`BlankState` 등) 두고 공통부를 뽑기**: spec이 적어 둔 방향이지만, 뽑을 공통부가 판 전체라 이름만 바뀌고 같은 코드가 두 벌이 되거나 껍데기 타입만 늘어난다.
- **`TracePlayer`에 `variant`를 두어 한 컴포넌트로**: 처음 안내·완료 등 단계마다 다른 분기가 컴포넌트 안에 쌓인다. 또 처음 안내 작업과 같은 파일을 동시에 고치게 된다.

## 결과

- 빈칸은 따라 쓰기 로직 테스트를 그대로 믿고, 가리기만 따로 테스트한다.
- `BlankPlayer`와 `TracePlayer`에 빛·한/영 안내·이어 하기 코드가 겹친다. 처음 안내 작업 뒤 훅으로 뽑는다.
- 서버 빈칸 판이 생기면 `BlankPlayer`를 감싸는 `BlankBoard`만 더한다(`TraceBoard`와 같은 방식).
