# 따라 쓰기 로직

필사 따라 쓰기(SCR-TRN-02)의 판정·진행·정확도 로직과, 화면이 이 로직에 붙는 경계다. 화면 구현은 [따라 쓰기 화면](transcription-trace-ui.md)이 정한다.

- 정책 원문: 위키 [따라 쓰기](../../../wiki/docs/policy/typing.md)(LOG-701–713), [진행·이어서 하기](../../../wiki/docs/policy/progress.md)(LOG-901–913). 정책 값이 다르면 위키가 맞다.
- 용어: 서버 도메인 [학습](../../../server/docs/domain/study.md)·[회차](../../../server/docs/domain/section.md)과 맞춘다. 규칙은 아래 [용어](#용어).

> 상태: 구현됨 (이슈 #194). 코드는 `src/features/transcription/`에 있다.

## 목적

- 규칙(LOG-702–711)을 UI 없이 순수 함수로 구현하고 Vitest로 검증한다. 화면은 상태를 읽고 입력 이벤트를 넘기기만 한다.
- 화면은 입력 칸 없이 원문 위에 바로 치는 타자 연습 형태다(몽키타입 방식). 로직은 이 화면이 그릴 상태(칸 상태, 흔들기, 한/영 안내, 정확도)를 그대로 낸다.
- 판정과 표시를 나눠, 같은 판정 코어를 나중에 빈칸(CLOZE, 샘플 체험)에 다시 쓴다.

## 하지 않는 것

- 화면(라우트·페이지·컴포넌트)과 API 연결. 이 문서는 로직과 입력 어댑터 훅까지다.
- 빈칸·백지 모드 자체. 판정 코어만 재사용할 수 있게 경계를 둔다.
- 서버 저장·재시도(LOG-910), 이어 하기 위치 저장(LOG-906의 저장 부분), 단계 완료 화면.
- 칸 상태의 색·모양(LOG-713, 결정 대기 Q20). 로직은 상태 이름만 낸다.

## 용어

- 필드 이름은 서버와 같게 쓴다.
- 모듈·타입 이름은 필사(`transcription`)로 쓴다. 서버 도메인 이름 `study`는 따라 쓰기·빈칸·백지를 모두 가리키는 이름이라 모듈 이름으로 쓰지 않는다.
- 서버에 없는 개념만 이 문서에서 이름을 붙인다.

| 한국어         | 코드 이름                                                                                      | 출처                                 |
| -------------- | ---------------------------------------------------------------------------------------------- | ------------------------------------ |
| 단계           | `Activity` (`'TRACE'`가 따라 쓰기)                                                             | 서버 학습                            |
| 판             | `TranscriptionState` (서버 `StudyRecord` 한 판을 치는 동안의 클라이언트 상태)                  | 서버 학습. 한 회차를 한 단계로 한 번 |
| 이어 하기 위치 | `lastOpenedSeq` (연 문장이 없으면 0)                                                           | 서버 학습                            |
| 문장           | `Sentence`: `id`(클라이언트에서는 `sentenceId`로 부름), `seq`, `paragraphSeq`, `text`          | 서버 회차                            |
| 문장 기록      | `SentenceRecord`: `sentenceId`, `durationSec`, `cellCount`, `firstCorrectCount`, `completedAt` | 서버 학습                            |
| 칠 글          | `target`                                                                                       | 위키 (서버에 없음)                   |
| 칸             | `Cell`                                                                                         | 위키 (서버에 없음)                   |

## 방식 결정

상태는 리듀서 + 이펙트(`(state, action) → { state, effects }`)로 둔다. 규칙은 순수 함수에 두고, 흔들기·일치처럼 한 번 일어나는 일은 이름 있는 이펙트로 낸다. 대안(값만 내는 리듀서, 엔진 클래스, zustand 스토어)과 고른 이유는 [ADR 0010](../adr/0010-transcription-reducer-effects.md)에 있다.

`useReducer`로는 이펙트를 받을 수 없어 전용 훅을 만든다(아래 [입력 어댑터 훅](#입력-어댑터-훅)).

## 층 구조

```text
features/transcription/
  model/trace/
    target.ts             원문 → 칠 글, 친 글 정리               (LOG-702–704)
    judge.ts              칠 글 + 친 글 + 조합 여부 → 칸 상태     (LOG-705·706)  ← 빈칸과 공유
    accuracy.ts           정확도 조각 타입, 여러 문장 합치기      (LOG-710)
    sentence.ts           문장 하나의 step, 문장 정확도 조각      (LOG-707–711)
    transcription.ts      판의 step: 문장 목록·이동·씀·판 완료   (LOG-901–908)
    preview.ts            처음 안내 뒤에 보일 고정 예시 판        (실제 step으로 커서 앞까지 친다, 빈칸 자리 포함)
  model/blank/
    blankCells.ts         원문 빈칸 자리 → 칠 글 칸 자리          (빈칸 C안, LOG-808)
  model/recall/
    recall.ts             백지 판: 문장별 친 글·이동·원문 보기    (LOG-1001·1002·1004)
    compare.ts            백지 비교: 어절 편집 거리·오답 노트     (LOG-1006–1008)
    preview.ts            백지 처음 안내 뒤에 보일 고정 예시 판   (문장별 친 글·지금 연 문장)
  hooks/
    useTranscription.ts   transcription step을 돌리고 이펙트를 핸들러로 나눔
    useTypingInput.ts     숨긴 input의 DOM 이벤트 → 액션
    useScreenTutorial.ts  처음 안내 열고 닫기·쪽 넘기기, data-tutorial 이름 → 강조할 요소
```

- feature 이름은 `transcription`(필사)이다. 따라 쓰기는 서버 `Activity`의 `TRACE`라서 하위 폴더 이름을 `trace`로 둔다.
- `model/trace/` 안의 `Transcription*` 이름(`TranscriptionState`, `useTranscription` 등)은 따라 쓰기와 빈칸 필사가 함께 쓴다. 빈칸 C안은 판정·진행이 따라 쓰기와 같아 이름을 그대로 두고, 화면만 보는 `blanks`를 더했다([ADR 0011](../adr/0011-transcription-steps-share-model.md)).
- `model/`에는 스토어가 아니라 순수 로직을 둔다. 상태는 한 화면에서만 쓰는 지역 상태라 zustand를 쓰지 않고 훅(`useTranscription`)이 든다([client-architecture](client-architecture.md)의 "클라이언트 상태는 zustand"는 여러 곳에서 함께 쓰는 상태에 해당한다).
- 밖(pages)에는 `features/transcription/index.ts`로 `useTranscription`과 `TranscriptionHandlers`, 타입(`TranscriptionSentence`·`TranscriptionState`·`SentenceState`·`Cell`·`CellStatus`·`SentenceRecordValues`·`ShakeReason`), 셀렉터(`transcriptionAccuracy`, `progressPercent`, `remainingCount`, `hanEngHint`), 화면 컴포넌트 `TraceBoard`(`TraceBoardProps`)·`TracePlayer`·`BlankPlayer`·`TraceEnd`(`TraceEndStep`), 백지 화면 `RecallPlayer`(`RecallPlayerProps`·`RecallStudy`)·`RecallEnd`(`RecallEndProps`)·`RecallResult`(`RecallResultProps`)와 백지 타입(`RecallSentence`·`RecallState`)과 API 훅 `useTraceStudyQuery`(`TraceStudy`)만 공개한다. 셀렉터가 상태 타입을 받으므로 상태 타입도 공개한다. 판정 코어(`toTarget`·`judge`·`accuracy`)는 빈칸이 쓰게 되면 그때 공개한다.
- `target`·`judge`·`accuracy`는 단계를 모른다. 빈칸은 이 셋을 쓰고, 무엇을 가릴지(마스킹)와 힌트 단계는 빈칸 쪽 표시 층에서 더한다.
- `sentence`·`transcription`은 따라 쓰기와 빈칸이 함께 쓴다. 빈칸은 `blanks`를 보지 않고 똑같이 판정한다.
- 모든 step은 순수 함수다. 시각은 액션에 `at`(ms)으로 받는다.

## 판정 코어

```ts
type CellStatus = 'ok' | 'bad' | 'comp' | 'yet' | 'over';
type Cell = { index: number; char: string; status: CellStatus };

// 바꿈 표 → 칠 수 없는 글자·한자 괄호·칸 경계 제거 → 공백 정리·trim
declare function toTarget(text: string): string;
// 원문을 조각으로 나눠 조각마다 칠 글의 어느 글자가 되는지 낸다. 조각의 target을 이으면 toTarget(text)
// 화면이 원문을 그대로 보이며 칸을 칠하는 데 쓴다(LOG-702). 어긋나는 드문 원문은 문장 전체를 한 조각으로 낸다
declare function toTargetSegments(text: string): { text: string; target: string }[];
// 바꿈 표 → 칠 수 없는 글자 제거 → 겹친 공백 하나로, 맨 앞 공백 제거 (끝 공백은 남김)
// 칸 경계 ` / `와 한자만 든 괄호는 칠 글에서만 지운다. 친 글의 `/`는 그대로 비교해 틀림이 된다(위키 6장 3단계)
declare function normalizeTyped(raw: string): string;
declare function judge(target: string, typed: string, composing: boolean): Cell[];
```

- `judge`는 `max(target, typed)` 길이만큼 칸을 낸다. 친 글이 짧으면 나머지는 `yet`(글자는 칠 글), 길면 `over`(글자는 친 글).
- `composing`이면 친 글의 마지막 칸은 `comp`. 단, 친 글 전체가 칠 글과 같으면 판정 결과와 무관하게 일치로 본다(LOG-707).
- 바꿈 표·칠 수 있는 글자 판정은 위키의 움직여 보기(`wiki/docs/.vitepress/theme/TryTyping.vue`)를 참고 구현으로 삼되, 테스트는 위키 표의 예시를 그대로 쓴다.

## 문장 step

```ts
type SentenceState = {
  target: string;
  typed: string; // normalizeTyped 결과
  composing: boolean;
  cells: Cell[];
  firstJudged: ReadonlyMap<number, boolean>; // 칸별 처음 판정. 한 번 들어가면 바뀌지 않음
  firstKeyAt: number | null; // 첫 키 시각. 서버 StudyRecord.startedAt(판 시작 시각)과 다르다
  lastKeyAt: number | null;
  activeMs: number; // 30초 넘는 간격을 뺀 쓴 시간 (LOG-911)
  status: 'typing' | 'matched';
};

type SentenceAction =
  | { type: 'input'; raw: string; composing: boolean; inserted: boolean; at: number }
  | { type: 'enter'; at: number }
  | { type: 'insertRejected'; at: number }; // 넘침 10자에서 글자 키 (어댑터가 막고 알림)

type SentenceEffect =
  | { type: 'shake'; reason: 'endWithError' | 'enterWithError' | 'overflowFull' }
  | { type: 'matched'; record: SentenceRecordValues };

// 서버 문장 기록(SentenceRecord)의 값. sentenceId는 transcription step이 붙인다
type SentenceRecordValues = {
  durationSec: number; // activeMs를 초로 반올림 (LOG-911, 반올림은 설계자 판단)
  cellCount: number; // 칠 글 칸 수 (LOG-712)
  firstCorrectCount: number; // 처음 판정이 맞음인 칸 수 (LOG-710)
  completedAt: number; // 일치한 시각(ms). 보낼 때 서버 형식으로 바꾼다
};
```

- `input`은 입력 칸의 **현재 값 전체**를 받는다. 한글 조합, Backspace, Ctrl/Option+Backspace는 브라우저가 처리한 결과만 본다.
- 판정이 끝난 칸(조합 중이 아닌 칸)은 처음 한 번만 `firstJudged`에 적는다(LOG-710). 칠 글 안의 칸(index < 칠 글 길이)만 적고, 넘침·아직 칸은 적지 않는다.
- 조합 중에 일치하면(LOG-707) 조합 중인 마지막 칸을 그 순간 맞음으로 적는다. 그래야 한 번도 틀리지 않은 문장이 100%가 된다.
- 흔들기(LOG-708)는 세 때에 낸다. 지울 때는 흔들지 않는다.
  - `endWithError`: `inserted`이고 조합 중이 아니며, 친 글 길이 ≥ 칠 글 길이이고 `bad`·`over` 칸이 있을 때. 넘침 글자는 칠 글과 같아질 수 없어 틀린 칸으로 센다. 그래서 끝을 넘어 칠 때마다 흔든다(참고 구현과 같음).
  - 조합 중에는 흔들지 않는다. 자모마다 흔들리지 않게 하고, 조합이 끝나면(`compositionend` → `inserted: true`인 `input`) 그때 판정해 흔든다.
  - `enterWithError`: 틀린 칸이 있는 채로 `enter`. `overflowFull`: `insertRejected`.
- 한/영 안내는 이펙트가 아니라 셀렉터 `hanEngHint(state): boolean`이다. 계속 보이는 상태라서, 문장이 바뀌면 새 상태에서 자연히 `false`가 된다. 한글 칸에 영문(또는 반대)이 조합 중이 아닌 칸으로 3칸 연달아 들어가면 `true`.
- `matched`가 되면 그 문장은 더 입력을 받지 않는다. 다음 문장으로 가는 건 transcription step이 한다.
- `canInsert(state)`: 넘침이 10자 미만인지. 어댑터가 `beforeinput`에서 막을지 정할 때 쓴다.
- 한글 조합 입력은 `beforeinput`에서 막을 수 없어 넘침이 10자를 넘을 수 있다. step은 친 글을 칠 글 길이 + 10자로 잘라 판정하고 `overflowFull`로 흔든다. 어댑터는 조합이 끝난 뒤 입력 칸 값을 잘린 길이에 맞춘다.
- 쓴 시간(LOG-911): 첫 키부터 일치까지, 키 사이가 30초를 넘으면 그 간격을 뺀다.

## 판 step

```ts
// 서버 문장(Sentence)에 이 판에서의 씀 여부를 더한 입력
type TranscriptionSentence = {
  sentenceId: number;
  seq: number; // 회차 안 차례, 1부터
  paragraphSeq: number; // 화면이 문단 단위로 묶을 때 쓴다. 로직은 해석하지 않는다
  text: string;
  written: boolean; // 이 판에 문장 기록이 있으면 true
  accuracy?: SentenceAccuracy; // 앞 방문의 문장 기록으로 만든 정확도 조각(씀인 문장만). 지금은 API가 없어 비워 둔다
  blanks?: { start: number; end: number }[]; // 빈칸 필사에서 가릴 원문 자리. 로직은 보지 않고 화면만 쓴다
};

type TranscriptionState = {
  sentences: (TranscriptionSentence & { target: string })[];
  openedSeq: number; // 지금 연 문장의 seq. 칠 문장이 없으면 0 (서버 lastOpenedSeq와 같은 규칙)
  current: SentenceState | null; // 칠 문장이 없으면 null
  accuracy: Record<number, SentenceAccuracy>; // 씀이 된 문장의 sentenceId별 정확도 조각. 처음 결과를 남김
};

type TranscriptionAction =
  | SentenceAction
  | { type: 'goTo'; seq: number } // 진행 막대
  | { type: 'prev' }
  | { type: 'next' };

type TranscriptionEffect =
  | (Exclude<SentenceEffect, { type: 'matched' }> & { sentenceId: number })
  | { type: 'matched'; sentenceId: number; record: SentenceRecordValues; wasWritten: boolean } // wasWritten: 일치 전에 이미 씀이었는지
  | { type: 'opened'; seq: number } // lastOpenedSeq 저장용 (LOG-906)
  | { type: 'completed' } // 칠 문장이 모두 씀. 서버 StudyRecord.completedAt (LOG-903·904)
  | { type: 'reachedEnd'; remaining: number }; // 끝을 넘겼는데 안 쓴 문장이 남음 (LOG-904)

// 시작 위치는 LOG-906. lastOpenedSeq가 0이면 연 문장이 없던 판이다
declare function initTranscription(
  sentences: TranscriptionSentence[],
  lastOpenedSeq: number,
): TranscriptionState;
```

- 칠 글이 빈 문장(한자만 있는 제목 등)은 `written: true`로 두고 이동에서 건너뛴다. 진행률과 판 완료 계산에서도 뺀다.
- 문장을 열 때마다 `current`는 빈 상태로 새로 만든다(LOG-709). 이동으로 문장 상태(씀·안 씀)는 바뀌지 않는다(LOG-908).
- 지금 문장이 `matched`가 되면 `written: true`로 하고, 같은 처리 안에서 다음 문장을 연다. 넘어가는 모션 중에 친 키는 이미 다음 문장의 입력이 된다(LOG-707).
- 이미 씀인 문장을 다시 쳐서 일치해도 `matched`를 낸다. 이펙트에 `wasWritten: true`를 붙여, 보내는 쪽이 넣을지 고를 수 있게 한다(아래 [참고: 결과 보내기](#참고-결과-보내기-이-모듈-밖)).
- 셀렉터: `remainingCount(state)`(LOG-904의 남은 문장 수. 안 쓴 칠 문장 수), `progressPercent(state)`(LOG-902, 글자 수는 칠 글 길이로 센다. 정수 % 내림이되 하나라도 썼으면 1% 이상, 다 썼을 때만 100%. 칠 문장이 없는 판은 100), 정확도(아래 [정확도](#정확도)).

### 어느 문장을 여나 (설계자 판단)

| 때                                                                           | 여는 문장                                                                                                  |
| ---------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------- |
| 일치                                                                         | 바로 다음 칠 문장(씀이어도 연다, LOG-707). 마지막 문장이면 그대로 두고, 안 쓴 문장이 남았으면 `reachedEnd` |
| `next`                                                                       | 바로 다음 칠 문장(씀이어도 연다). 마지막 문장이면 그대로 두고, 안 쓴 문장이 남았으면 `reachedEnd`          |
| `prev`                                                                       | 바로 앞 칠 문장. 첫 문장이면 아무 일 없음                                                                  |
| `initTranscription`, `lastOpenedSeq`의 문장이 안 씀                          | 그 문장                                                                                                    |
| `initTranscription`, `lastOpenedSeq`의 문장이 씀                             | 그 뒤 첫 "안 씀". 없으면 앞에서부터 첫 "안 씀"                                                             |
| `initTranscription`, `lastOpenedSeq`가 0이거나 목록에 없거나 칠 글이 빈 문장 | 첫 "안 씀". 모두 씀이면 첫 칠 문장 (다시 하기의 새 판은 LOG-909, 이 모듈 밖)                               |

- `completed`는 이번 일치로 안 쓴 칠 문장이 0이 될 때 한 번만 낸다. 이미 모두 씀인 판에서 다시 일치해도 내지 않는다(LOG-904).
- `reachedEnd.remaining`은 그 순간 안 쓴 칠 문장 수다(지금 문장이 안 씀이면 포함).
- 칠 문장이 하나도 없는 판은 `openedSeq: 0`, `current: null`로 만들고, 화면은 완료로 다룬다.
- `initTranscription`은 `opened`를 내지 않는다. 처음 연 문장(`state.openedSeq`)이 `lastOpenedSeq`와 다르면 화면이 처음 그릴 때 직접 저장한다(LOG-906).
- `reachedEnd` 뒤에 어디로 갈지("n문장이 남았어요" 안내와 버튼)는 화면이 `goTo`로 정한다.

## 정확도

LOG-710(#195, 12/12 결정)대로 센다. 계산(`combineAccuracy`)과 범위(`transcriptionAccuracy`)를 나눠, 범위가 바뀌면 셀렉터만 고친다.

```ts
// 문장 하나의 정확도 조각
type SentenceAccuracy = {
  judged: number; // 판정이 난 칸 수: 칠 글 안의 칸 중 조합 중이 아닌 칸 (firstJudged의 크기)
  firstCorrect: number; // 처음 판정이 맞음인 칸 수
};

declare function sentenceAccuracy(state: SentenceState): SentenceAccuracy; // sentence.ts (accuracy.ts가 SentenceState를 가져오면 순환한다)
// 여러 문장을 합쳐 정수 %로 내림. judged 합이 0이면 null (화면은 `–`)
declare function combineAccuracy(parts: SentenceAccuracy[]): number | null;
// 범위를 정하는 셀렉터
declare function transcriptionAccuracy(state: TranscriptionState): number | null;
```

- 기준은 처음 판정이다. 칸마다 문장을 연 뒤 처음 정해진 맞음·틀림으로 세고, 고쳐도 숫자가 오르지 않는다.
- 범위는 이 판에서 씀이 된 문장 + 아직 씀이 아닌 지금 문장이다. 마치지 않고 떠난 문장은 넣지 않는다.
- transcription step은 문장이 **처음 씀이 될 때**만 그 문장의 `sentenceAccuracy`를 `TranscriptionState.accuracy[sentenceId]`에 적는다. 이미 씀인 문장을 다시 쳐서 일치해도 덮어쓰지 않는다(처음 결과 유지, 서버도 LOG-913대로 처음 결과를 남긴다).
- `transcriptionAccuracy`는 `accuracy`에 적힌 조각을 모두 더하고, 지금 문장이 아직 씀이 아니면 지금 문장의 조각을 더한다. 이미 씀인 문장을 다시 치는 동안에는 지금 입력을 세지 않아 값이 바뀌지 않는다.
- 마친 문장의 조각은 `judged`·`firstCorrect`가 문장 기록의 `cellCount`·`firstCorrectCount`와 같다. 그래서 앞 방문의 문장 기록으로 조각을 만들 수 있다.
- 앞 방문에 쓴 문장도 합쳐야 하지만(LOG-710 "나갔다 다시 들어와도"), 앞 방문의 문장 기록을 받을 API가 없어 지금은 이번 방문만 센다. 받게 되면 `TranscriptionSentence.accuracy`로 넣어 `initTranscription`이 `accuracy`에 미리 채운다.

## 입력 어댑터 훅

화면이 이 로직을 쓰는 입구다. 화면 배치와 컴포넌트는 UI spec이 정한다.

```tsx
const transcription = useTranscription(sentences, {
  lastOpenedSeq,
  onShake: () => lineRef.current?.animate(shakeKeyframes, 300),
  onMatched: (sentenceId, record, wasWritten) => enqueue(sentenceId, record, wasWritten),
  onOpened: (seq) => saveLastOpenedSeq(seq),
  onCompleted: () => navigate(...),
  onPasteBlocked: () => toast({ message: '붙여 넣을 수 없어요 / 필사는 직접 쳐 주세요.' }),
})

{transcription.current && <TypingLine ref={lineRef} cells={transcription.current.cells} />}
<input {...transcription.inputProps} className="sr-only" />
```

- `useTranscription`은 상태를 `useState`와 ref에 함께 둔다. `dispatch`는 ref의 최신 상태로 step을 돌리고, 상태를 갱신한 뒤 이펙트를 그 자리(이벤트 핸들러 안)에서 핸들러로 넘긴다. 렌더 중에는 이펙트를 실행하지 않아 StrictMode에서도 두 번 실행되지 않는다.
- `useTypingInput`은 숨긴 `<input>`에 붙일 props를 만든다.
  - `input`, `compositionstart`/`compositionend` → `input` 액션
  - `beforeinput`(React `onBeforeInput`은 네이티브 이벤트가 아니라 ref로 직접 붙인다): 넘침이 가득하면 막고 `insertRejected`. 붙여넣기·끌어 놓기는 막고 `onPasteBlocked`(안내 문구 "붙여 넣을 수 없어요 / 필사는 직접 쳐 주세요.")
  - `keydown`: Enter는 기본 동작을 막고 `enter`. 방향키·Home·End·전체 선택은 막는다. 클릭·선택 시 커서를 끝으로 되돌린다
  - `autocomplete`·`autocorrect`·`autocapitalize`·`spellcheck`를 끈다(LOG-709)
  - 문장을 열 때마다(같은 문장을 `goTo`로 다시 열 때도) 입력 칸 값을 비운다. 조합 중에 일치하면 브라우저가 뒤늦게 보내는 `compositionend`·`input`이 조합하던 글자를 다음 문장에 넣을 수 있다. 연 문장(`openedSeq`)이 바뀐 뒤 들어온 이전 문장의 조합 이벤트는 버리고, 입력 칸은 blur 후 다시 focus해 조합을 끝낸다. 일치로 문장이 바뀌면 렌더를 기다리지 않고 그 이벤트 처리 안에서 비운다(어댑터는 `read()`로 최신 상태를 읽는다)

## 참고: 결과 보내기 (이 모듈 밖)

LOG-910의 보내기와 다시 보내기는 이 모듈 범위가 아니다. 따라 쓰기 모듈이 이것과 만나는 곳만 적어 둔다.

- 보내기 큐는 따로 둔다. 화면이 `onMatched`에서 문장 기록 값을 판 id(`studyRecordId`)와 함께 큐에 넣는다. 위키의 차례(LOG-909)가 서버의 판(`StudyRecord`)에 해당한다. 다시 하기에서 앞 판의 기록을 지울지는 위키(지움)와 서버(남김)가 달라 TRN-27(Q17)에서 정한다.
- LOG-910은 문장이 "씀"이 될 때 보낸다. 그래서 Q24가 정해지기 전에는 `wasWritten: true`인 결과(이미 씀인 문장을 다시 일치시킨 결과)는 큐에 넣지 않는다. 서버가 중복(409)으로 거절한 결과는 실패로 세지 않고 큐에서 뺀다.
- 큐는 브라우저 저장소(localStorage)에 쌓고, 2·10·30초 뒤, 그 뒤로 30초마다 다시 보낸다. 지금 판과 다른 판의 결과는 버린다. 3번 연달아 실패하면 화면이 안내를 띄울 수 있게 상태를 낸다.
- 브라우저에 저장하는 것은 보내지 못한 문장 기록뿐이다. 치던 글은 저장하지 않는다(LOG-906).
- 탭을 닫았다 열면 큐는 남은 결과를 먼저 보낸다(LOG-910). 먼저 보내기가 실패하면 서버는 보내지 못한 문장을 "안 씀"으로 안다. 그래서 `initTranscription`에 넣는 `written`은 서버의 문장 기록과 큐에 남은 결과(같은 판)를 합친 값이다. 합치는 일은 화면(또는 큐 쪽)이 하고, 이 모듈은 받은 `written`을 그대로 쓴다.
- 같은 문장 기록을 두 번 보낼 때의 처리는 LOG-913(Q24)이 정한다. 서버는 한 판에 같은 문장의 문장 기록을 하나만 둔다(R-STUDY-2).

## 테스트

- `target`·`judge`·`accuracy`: 위키 표의 예시(칠 글 만들기 5개, 6장 판정 순서 5단계, 32칸 90%)를 그대로 테스트로 쓴다.
- `sentence`·`transcription`: 액션 배열을 넣고 마지막 상태와 이펙트 배열을 비교한다.
- 훅: RTL + user-event로 핵심 흐름만(치면 다음 문장, 붙여넣기 막힘). 한글 조합은 jsdom이 흉내 내지 못해 `composition` 이벤트를 직접 쏴서 확인하고, 실제 IME는 브라우저에서 확인한다. 브라우저 확인 항목: 한글로 끝나는 문장을 조합 중에 일치시켰을 때 다음 문장 첫 칸에 글자가 남지 않는지(Chrome·Safari, 맥 한글 입력기).

## 미결

| 항목                   | 지금 처리                                                                        | 결정처        |
| ---------------------- | -------------------------------------------------------------------------------- | ------------- |
| 앞 방문 정확도 합치기  | 이번 방문만 셈. API가 문장별 기록을 주면 `TranscriptionSentence.accuracy`로 채움 | 서버 API      |
| 다 맞은 상태에서 Enter | 일치하면 바로 넘어가므로 생기지 않음. 틀린 칸 없이 덜 친 채 Enter는 아무 일 없음 | 설계자 판단   |
| 칸 상태 색·모양        | 로직은 상태 이름만 냄                                                            | LOG-713 (Q20) |
| 같은 문장 기록 두 번   | 다시 일치하면 결과를 또 냄 (`wasWritten`)                                        | LOG-913 (Q24) |

## 변경 이력

- 2026-12-11: 최초 작성과 구현. 상태를 리듀서 + 이펙트로 둠 ([ADR 0010](../adr/0010-transcription-reducer-effects.md)). 구현하며 정한 것: `sentenceAccuracy`를 `sentence.ts`에 둠, 정확도 중복 세기 방지, 진행률 1%·100% 규칙, `durationSec` 반올림, 공개 목록 확장.
- 2026-12-14: 정확도를 #195 결정(LOG-710, 12/12)대로 바꿈. 마치지 않고 떠난 문장은 빼고, 이미 씀인 문장은 처음 결과를 유지. 기준을 처음 판정으로 정해 `AccuracyBasis`와 `currentCorrect`를 없앰.
- 2026-12-14: 화면을 붙이며 `remainingCount`, `TraceBoard`·`useTraceStudyQuery`를 공개하고, 원문을 그대로 보이며 칸을 칠하기 위한 `toTargetSegments`(원문 조각 ↔ 칠 글)를 `target.ts`에 더함.
- 2026-12-19: 빈칸 필사가 같은 모델을 쓰도록 `blanks`와 `model/blank/` 추가, 이름 유지 결정([ADR 0011](../adr/0011-transcription-steps-share-model.md)).
- 2026-12-19: 백지 모델 `model/recall/`(판 reducer, 어절 비교) 추가. 백지는 따라 쓰기 판·입력을 쓰지 않는다([ADR 0011](../adr/0011-transcription-steps-share-model.md)).
- 2026-12-19: `preview.ts`(`previewTranscription`)와 `useScreenTutorial` 추가(#308). 예시 판은 커서 앞 문장을 칠 글 그대로, 커서 문장은 `toTarget(원문 앞부분)`을 실제 step에 넣어 만든다.
- 2026-12-19: 예시 판 문장에 `blanks`(빈칸 안내), `useScreenTutorial`에 여러 쪽(`morePages`, `page`), 백지 예시 판 `model/recall/preview.ts`(`previewRecall`) 추가.
