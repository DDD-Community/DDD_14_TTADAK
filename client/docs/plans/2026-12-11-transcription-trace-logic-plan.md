# 따라 쓰기 로직 구현

- 상태: 진행 중
- 담당: HaYeong
- 관련: [이슈 #194](https://github.com/DDD-Community/DDD_14_TTADAK/issues/194), [transcription-trace-logic](../specs/transcription-trace-logic.md), 정확도 기획 확인 [#195](https://github.com/DDD-Community/DDD_14_TTADAK/issues/195)

> 에이전트 실행: superpowers:subagent-driven-development(권장) 또는 superpowers:executing-plans로 작업 단위마다 진행한다. 단계는 체크박스로 표시한다.

## 목표

따라 쓰기의 판정·진행·정확도 로직과 입력 어댑터 훅을 UI 없이 만들고 Vitest로 검증한다. 화면은 다음 이슈 작업에서 이 모듈을 붙이기만 한다.

- 구조: 순수 함수 판정 코어(`target`·`judge`·`accuracy`) 위에 리듀서 + 이펙트 step(`sentence`·`transcription`)을 두고, 훅 두 개가 step을 React와 숨긴 `<input>`에 잇는다.
- 기술: React 19, TypeScript 7, Vitest, React Testing Library, user-event. 새 의존성 없음.
- spec: [transcription-trace-logic](../specs/transcription-trace-logic.md). 각 작업은 spec의 해당 절을 함께 읽는다. 이 plan은 spec이 정하지 않은 파일·이름·테스트 값만 정한다.

## 범위 밖

- 화면(라우트·페이지·컴포넌트), API 연결, 결과 보내기 큐(LOG-910)
- 빈칸·백지 모드
- 실제 IME 브라우저 확인: 화면을 붙이는 작업에서 한다(spec [테스트](../specs/transcription-trace-logic.md#테스트))

## 공통 제약

- 폴더: `src/features/transcription/`. 밖에는 `index.ts`로만 공개한다. 다른 feature를 import하지 않는다. 상위 상대경로(`../`) 대신 `@/features/transcription/...`를 쓴다.
- `erasableSyntaxOnly`: `enum`·`namespace`를 쓰지 않는다. 상태 이름은 문자열 리터럴 유니언이다.
- 이름: 필드는 서버와 같게(`sentenceId`, `seq`, `paragraphSeq`, `text`, `lastOpenedSeq`, `durationSec`, `cellCount`, `firstCorrectCount`, `completedAt`), 모듈·타입은 `Transcription`.
- 숫자: 넘침 최대 10자(LOG-705), 한/영 안내 3칸(LOG-708), 쓴 시간에서 빼는 간격은 30,000ms 초과(LOG-911), 정확도는 정수 % 내림(LOG-710).
- 테스트: 대상 옆 `<name>.test.ts(x)`, 이름은 "무엇을 한다" 한국어, `describe`·`it`·`expect`는 `vitest`에서 import. 실패하는 테스트를 먼저 쓴다([testing](../rules/testing.md)).
- 주석: 이유만 쓴다([code-comments](../rules/code-comments.md)). 규칙 번호(LOG-7xx)는 이유가 필요한 곳에만 단다.
- 커밋: `feat: <한국어 요약>` (Conventional Commits, 명사로 끝맺기). 작업마다 하나.

## 리뷰 초점

spec이 암시하지만 작업 테스트가 놓치기 쉬운 입력이다. 각 줄의 테스트는 담당 작업에 넣었다.

1. 같은 틱에 `input` 이벤트가 두 번 와도 두 번째가 첫 번째 결과 위에서 계산된다 → 작업 6 `stateRef` 테스트
2. 조합 중 일치 직후 뒤늦게 온 `compositionend`가 다음 문장에 글자를 남기지 않는다 → 작업 6
3. 원문·친 글에 이모지·서로게이트 쌍이 있어도 칸이 쪼개지지 않는다 → 작업 1
4. 키 사이 간격이 정확히 30,000ms면 빼지 않고, 30,001ms면 그 간격 전체를 뺀다 → 작업 4
5. 칠 문장이 하나도 없는 판, `lastOpenedSeq`가 목록에 없는 판에서 터지지 않는다 → 작업 5

## 단계

- [x] 1. 칠 글 만들기 (`target.ts`)
- [x] 2. 칸 판정 (`judge.ts`)
- [x] 3. 정확도 합치기 (`accuracy.ts`)
- [x] 4. 문장 step (`sentence.ts`)
- [x] 5. 판 step (`transcription.ts`)
- [x] 6. 훅 (`useTranscription.ts`, `useTypingInput.ts`)
- [x] 7. 공개 경계, spec 정리, ADR, 검증

### 작업 1: 칠 글 만들기

파일: `src/features/transcription/model/trace/target.ts`, `target.test.ts`

만드는 것:

```ts
export function toTarget(text: string): string;
export function normalizeTyped(raw: string): string;
```

- [x] 실패하는 테스트를 쓴다. 위키 표 값을 그대로 쓴다.

```ts
it.each([
  ['① 엽록체(葉綠體)에서 CO₂와 H₂O로 포도당을 만든다.', '엽록체에서 CO2와 H2O로 포도당을 만든다.'],
  [
    '광계 Ⅰ / 반응 중심 P700 / 700nm 빛을 가장 잘 흡수',
    '광계 I 반응 중심 P700 700nm 빛을 가장 잘 흡수',
  ],
  ['명반응 → 암반응 순서로 일어난다.', '명반응 암반응 순서로 일어난다.'],
  ['빛·물·이산화 탄소가 쓰인다…', '빛물이산화 탄소가 쓰인다...'],
  ['光合成', ''],
])('원문을 칠 글로 바꾼다 %s', (text, target) => expect(toTarget(text)).toBe(target));
```

추가 테스트:

- `toTarget('“빛” 1–3주차 3～5 3×4 café ㎏')` → `'"빛" 1-3주차 3~5 3x4 cafe kg'`
- `toTarget('빛😀을')` → `'빛을'` (리뷰 초점 3)
- `normalizeTyped(' 광계  I /')` → `'광계 I /'` (맨 앞 공백 제거, 겹친 공백 하나, `/`는 남김, 끝 공백 유지 확인은 `normalizeTyped('빛 ')` → `'빛 '`)
- `normalizeTyped('“빛”…')` → `'"빛"...'` (모바일 자동 변환)
- `normalizeTyped('빛😀')` → `'빛'` (리뷰 초점 3, 친 글 쪽)
- [x] `pnpm test src/features/transcription/model/trace/target.test.ts` → FAIL (모듈 없음)
- [x] 구현한다. 참고 구현은 `wiki/docs/.vitepress/theme/TryTyping.vue`의 `MAP`·`toKey`·`typable`·`clean`이다. 글자 순회는 `for...of`(코드 포인트 단위)로 한다. 한자 괄호·칸 경계 제거는 `toTarget`에서만 한다.
- [x] 같은 명령 → PASS
- [x] 커밋: `feat: 따라 쓰기 칠 글 만들기 추가`

### 작업 2: 칸 판정

파일: `model/trace/judge.ts`, `judge.test.ts`

만드는 것:

```ts
export type CellStatus = 'ok' | 'bad' | 'comp' | 'yet' | 'over';
export type Cell = { index: number; char: string; status: CellStatus };
export function judge(target: string, typed: string, composing: boolean): Cell[];
export function isMatch(target: string, typed: string): boolean; // typed === target && target !== ''
```

- [x] 실패하는 테스트를 쓴다. 위키 6장 판정 순서를 쓴다(칠 글 `광계 I 반응 중심 P700 700nm 빛을 가장 잘 흡수`, 32칸).
  - `광계 1` → index 3이 `bad`, 0–2는 `ok`, 4–31은 `yet`이고 `char`는 칠 글 글자
  - `광계 I 반응 중심 p700` → index 11 `bad`
  - `광계 I 반응 중심 P700 /` → index 16 `bad`(칠 글 글자 `7`. 친 글의 `/`는 지우지 않는다)
  - `… 가장 잘 흡ㅅ`, `composing: true` → index 31 `comp`
  - `… 가장 잘 흡수`, `composing: true` → `isMatch`가 `true`
  - 칠 글 `빛`, 친 글 `빛을`, 조합 아님 → index 1이 `over`, `char`는 `'을'`
- [x] 실행 → FAIL
- [x] 구현한다. 칸 수는 `max(target.length, typed.length)`. 길이는 UTF-16 단위로 센다(작업 1이 칠 수 있는 글자만 남겨 서로게이트가 없다).
- [x] 실행 → PASS
- [x] 커밋: `feat: 따라 쓰기 칸 판정 추가`

### 작업 3: 정확도 합치기

파일: `model/trace/accuracy.ts`, `accuracy.test.ts`

만드는 것:

```ts
export type SentenceAccuracy = { judged: number; firstCorrect: number; currentCorrect: number };
export type AccuracyBasis = 'first' | 'current';
export function combineAccuracy(parts: SentenceAccuracy[], basis: AccuracyBasis): number | null;
```

- [x] 실패하는 테스트를 쓴다.
  - `[{ judged: 32, firstCorrect: 29, currentCorrect: 32 }]`, `'first'` → `90` (29÷32=90.6, 내림)
  - 같은 값, `'current'` → `100`
  - `[{32,32,32}, {10,9,10}]`, `'first'` → `97` (41÷42=97.6)
  - `[]` 또는 judged 합 0 → `null`
  - 한 칸이라도 틀리면 100이 아니다: `[{ judged: 200, firstCorrect: 199, currentCorrect: 200 }]`, `'first'` → `99`
- [x] 실행 → FAIL
- [x] 구현: `Math.floor(correct / judged * 100)`. 부동소수 오차를 피하려 `Math.floor((correct * 100) / judged)`로 계산한다.
- [x] 실행 → PASS
- [x] 커밋: `feat: 따라 쓰기 정확도 계산 추가`

`sentenceAccuracy(state)`는 `SentenceState`가 필요해 작업 4에서 `sentence.ts`에 둔다(순환 import 방지). 작업 7에서 spec 층 구조를 이에 맞춘다.

### 작업 4: 문장 step

파일: `model/trace/sentence.ts`, `sentence.test.ts`

가져오는 것: 작업 1–3의 `normalizeTyped`, `judge`, `isMatch`, `Cell`, `SentenceAccuracy`.

만드는 것 (타입 정의는 spec [문장 step](../specs/transcription-trace-logic.md#문장-step) 그대로):

```ts
// 타입: SentenceState, SentenceAction, SentenceEffect, SentenceRecordValues
export const OVERFLOW_MAX = 10;
export function initSentence(target: string): SentenceState;
export function sentenceStep(
  state: SentenceState,
  action: SentenceAction,
): { state: SentenceState; effects: SentenceEffect[] };
export function canInsert(state: SentenceState): boolean;
export function hanEngHint(state: SentenceState): boolean;
export function sentenceAccuracy(state: SentenceState): SentenceAccuracy;
```

- [x] 실패하는 테스트를 쓴다. 따로 적지 않으면 칠 글은 `빛을 흡수`(5칸)다. 테스트 안에 `type(state, raw, opts?)` 도우미를 두어 `{ type: 'input', raw, composing: false, inserted: true, at: 0, ...opts }`로 step을 부른다.
  - 처음 판정은 바뀌지 않는다: `빛을 흡사` → 지움 `빛을 흡` → `빛을 흡수` 뒤 `sentenceAccuracy` = `{ judged: 5, firstCorrect: 4, currentCorrect: 5 }`
  - 조합 중 일치하면 마지막 칸을 맞음으로 적는다: `빛을 흡ㅅ`(조합) → `빛을 흡수`(조합) → `status: 'matched'`, `firstCorrect: 5`, effects에 `{ type: 'matched', record: { cellCount: 5, firstCorrectCount: 5, ... } }`
  - 끝 칸에 닿았는데 틀린 칸이 있으면 흔든다: `빛을 흡사` → effects `[{ type: 'shake', reason: 'endWithError' }]`
  - 조합 중에는 흔들지 않는다: `빛을 흡ㅅ`가 아닌 `빛울 흡ㅅ`(조합) → effects `[]`, 이어서 조합 끝 `빛울 흡사`(`inserted: true`) → `endWithError`
  - 지울 때는 흔들지 않는다: `빛을 흡사x`(넘침) 뒤 `inserted: false`로 `빛을 흡사` → effects `[]`
  - 틀린 채 Enter: `빛울` → `enter` → `enterWithError`. 틀린 칸 없이 덜 친 채 Enter(`빛을`) → effects `[]`
  - 넘침: 칠 글 `빛`에 `빛` + 10자 → `canInsert` false. `insertRejected` → `overflowFull`. 조합으로 11자째가 들어오면 `typed` 길이가 `1 + 10`으로 잘리고 `overflowFull`
  - 한/영 안내: 칠 글 `가나다라`, 친 글 `rksk` → `hanEngHint` true(조합 아닌 칸 3개 이상 연속), `rk` → false
  - 쓴 시간(리뷰 초점 4): 칠 글 `가나다라`에 `가`(at 0) → `가나`(1,000) → `가나다`(31,000, 간격 30,000은 셈) → `가나다라`(61,001, 간격 30,001은 통째로 뺌)로 일치하면 `durationSec` = `31`. `durationSec`은 `Math.round(activeMs / 1000)`이다(설계자 판단): 1,499ms → 1, 1,500ms → 2
  - `completedAt`은 일치한 액션의 `at`
- [x] 실행 → FAIL
- [x] 구현한다. `firstJudged`는 칠 글 안의 칸 중 조합 중이 아닌 칸을 처음 볼 때만 적는다. `matched` 뒤 들어온 액션은 상태를 바꾸지 않고 effects `[]`.
- [x] 실행 → PASS
- [x] 커밋: `feat: 따라 쓰기 문장 step 추가`

### 작업 5: 판 step

파일: `model/trace/transcription.ts`, `transcription.test.ts`

가져오는 것: 작업 1의 `toTarget`, 작업 3의 `combineAccuracy`, 작업 4의 전부.

만드는 것 (타입은 spec [판 step](../specs/transcription-trace-logic.md#판-step) 그대로):

```ts
// 타입: TranscriptionSentence, TranscriptionState, TranscriptionAction, TranscriptionEffect
export function initTranscription(
  sentences: TranscriptionSentence[],
  lastOpenedSeq: number,
): TranscriptionState;
export function transcriptionStep(
  state: TranscriptionState,
  action: TranscriptionAction,
): { state: TranscriptionState; effects: TranscriptionEffect[] };
export function progressPercent(state: TranscriptionState): number;
export function transcriptionAccuracy(
  state: TranscriptionState,
  basis: AccuracyBasis,
): number | null;
```

`initTranscription`은 상태만 만들고 `opened` 이펙트를 내지 않는다(처음 위치 저장은 화면이 `lastOpenedSeq`를 이미 안다).

- [x] 실패하는 테스트를 쓴다. 문장 도우미 `s(seq, text, written = false)`로 `sentenceId: seq * 10`, `paragraphSeq: 1`을 채운다.
  - spec "어느 문장을 여나" 표의 여섯 줄을 한 테스트씩 쓴다. 예: `[s(1,'가'), s(2,'나', true), s(3,'다')]`, `lastOpenedSeq: 2` → `openedSeq: 3`
  - 일치하면 다음 문장을 열고 `matched`·`opened`를 낸다: 1번 `가` 일치 → effects에 `{ type: 'matched', sentenceId: 10, wasWritten: false }`, `{ type: 'opened', seq: 2 }`, `state.current.typed === ''`
  - 이미 씀인 문장을 다시 맞히면 `wasWritten: true`
  - 마지막 안 쓴 문장을 맞히면 `completed`를 한 번 낸다. 모두 씀인 판에서 다시 맞히면 내지 않는다
  - `[s(1,'가'), s(2,'나'), s(3,'다', true)]`, 3번에서 `next` → `{ type: 'reachedEnd', remaining: 2 }`, `openedSeq` 3 그대로
  - 같은 판, 3번을 다시 맞힘(마지막 문장 일치) → `matched`(`wasWritten: true`)와 `reachedEnd`(`remaining: 2`), `openedSeq` 3 그대로
  - `prev`: 2번에서 → `openedSeq` 1과 `opened`(seq 1). 1번에서 → 상태 그대로, effects `[]`
  - `goTo`: `goTo(3)` → `openedSeq` 3과 `opened`(seq 3). 칠 글이 빈 문장이나 없는 seq로 `goTo` → 상태 그대로, effects `[]`
  - 흔들기 이펙트에 `sentenceId`가 붙는다: 1번에서 `각` → `{ type: 'shake', reason: 'endWithError', sentenceId: 10 }`
  - 칠 글이 빈 문장 `s(2,'光合成')`는 `written: true`가 되고 `next`가 건너뛴다
  - 리뷰 초점 5: 모든 문장이 `'光合成'`이면 `openedSeq: 0`, `current: null`, 어떤 액션도 effects `[]`. `lastOpenedSeq: 99` → 첫 안 쓴 문장
  - 이동은 씀을 바꾸지 않는다: 1번에서 `next` → 1번 `written` 그대로 false
  - 정확도: `[s(1,'가'), s(2,'나'), s(3,'다라')]`에서 1번에 `각`을 쳐 틀린 뒤 지우고 `가`로 맞히고, 2번을 바로 맞히면(3번이 열림, 판정 칸 0) `transcriptionAccuracy(state, 'first')` = `50`
  - 정확도를 두 번 세지 않는다: 이어서 `goTo(1)`로 1번에 돌아가 `가`를 바로 맞히면 1번 조각이 덮어써져 `100`. 계산은 `accuracy`에서 지금 문장의 `sentenceId`를 빼고 `sentenceAccuracy(current)`로 바꿔 합친다(판정 칸이 0이면 지금 문장은 넣지 않음)
  - 끝내지 않고 `next`로 떠난 문장의 판정 칸도 `accuracy`에 남는다: 3번(`다라`)에 `다`만 치고 `prev` → `accuracy[30]`의 `judged` 1
  - `initTranscription`은 `TranscriptionSentence.accuracy`를 `accuracy`에 미리 넣는다: `s(1,'가')`에 `accuracy: { judged: 4, firstCorrect: 2, currentCorrect: 4 }` → 바로 `transcriptionAccuracy` = `50`
  - 진행률(LOG-902, 정수 % 내림, 하나라도 썼으면 1% 이상, 다 썼을 때만 100%): 칠 글 길이 2·3·5 중 2글자만 씀 → `20`. 칠 글 길이 2·303 중 2글자만 씀 → `1`(내림하면 0). 칠 글 길이 999·1 중 999글자만 씀 → `99`(내림하면 99, 다 쓰지 않았으니 100이 아님). 칠 문장이 없는 판 → `100`(판 완료로 다룸)
- [x] 실행 → FAIL
- [x] 구현한다. 문장을 떠날 때마다 `accuracy[sentenceId] = sentenceAccuracy(current)`(판정 칸이 0이면 적지 않음). `initTranscription`은 `TranscriptionSentence.accuracy`가 있으면 `accuracy`에 미리 넣는다.
- [x] 실행 → PASS
- [x] 커밋: `feat: 따라 쓰기 판 step 추가`

### 작업 6: 훅

파일: `hooks/useTranscription.ts`, `hooks/useTypingInput.ts`, `hooks/useTranscription.test.tsx`

가져오는 것: 작업 5의 `initTranscription`, `transcriptionStep`, 작업 4의 `canInsert`.

만드는 것:

```ts
export type TranscriptionHandlers = {
  onShake?: (reason: 'endWithError' | 'enterWithError' | 'overflowFull') => void;
  onMatched?: (sentenceId: number, record: SentenceRecordValues, wasWritten: boolean) => void;
  onOpened?: (seq: number) => void;
  onCompleted?: () => void;
  onReachedEnd?: (remaining: number) => void;
  onPasteBlocked?: () => void;
};
export function useTranscription(
  sentences: TranscriptionSentence[],
  options: { lastOpenedSeq: number; now?: () => number } & TranscriptionHandlers,
): {
  state: TranscriptionState;
  current: SentenceState | null;
  dispatch: (action: TranscriptionAction) => void;
  inputProps: TypingInputProps;
};

// useTypingInput.ts
export type TypingInputProps = Pick<
  React.ComponentProps<'input'>,
  | 'ref'
  | 'onInput'
  | 'onBeforeInput'
  | 'onCompositionStart'
  | 'onCompositionEnd'
  | 'onKeyDown'
  | 'onPaste'
  | 'onDrop'
  | 'onSelect'
  | 'onClick'
  | 'autoComplete'
  | 'autoCorrect'
  | 'autoCapitalize'
  | 'spellCheck'
>;
export function useTypingInput(params: {
  openedSeq: number;
  canInsert: () => boolean;
  dispatch: (action: SentenceAction) => void;
  now: () => number;
  onPasteBlocked?: () => void;
}): TypingInputProps;
```

- `now` 기본값은 `Date.now`. 테스트는 고정 시계를 넣는다.
- 핸들러는 ref에 담아 최신 것을 부른다(옵션 객체가 렌더마다 바뀌어도 `dispatch`는 같다).

- [x] 실패하는 테스트를 쓴다. 테스트용 컴포넌트가 `<input aria-label="따라 쓰기 입력" {...inputProps} />`와 `<p>{current?.target}</p>`를 그린다.
  - 맞게 치면 다음 문장으로 넘어간다: 문장 `가`, `나`에서 `user.type(input, '가')` → `onMatched(10, …, false)`, 화면에 `나`, 입력 칸 값 `''`
  - 붙여넣기를 막는다: `user.paste('가')` → 입력 칸 값 `''`, `onPasteBlocked` 한 번
  - Enter는 넘어가지 않고 틀리면 흔든다: 문장 `가나`에서 `'각{Enter}'` → `onShake`의 마지막 호출이 `'enterWithError'`(`toHaveBeenLastCalledWith`)
  - 리뷰 초점 1: `renderHook(() => useTranscription([s(1,'가'), s(2,'나')], …))`로 `dispatch`를 꺼내, 한 `act` 안에서 `input '가'`, 이어서 `input '나'`를 부르면 두 문장 모두 `matched`(`onMatched` 두 번)
  - 리뷰 초점 2: 문장 `흡수`, `다음`인 판에서 입력 칸에 `compositionstart` → 값 `흡수`로 `input`(조합)을 쏴 1번이 일치 → 2번이 열린 뒤 이전 조합의 `compositionend`(값 `흡수`)가 오면 무시되고, 2번의 `typed`는 `''`, 입력 칸 값도 `''`
  - 입력 칸 속성: `autoComplete="off"`, `autoCorrect="off"`, `autoCapitalize="off"`, `spellCheck={false}`
- [x] 실행 → FAIL
- [x] 구현한다.
  - `useTranscription`: `useState` + `useRef`로 상태를 함께 두고, `dispatch`가 ref의 최신 상태로 `transcriptionStep`을 돌린 뒤 `setState`하고 이펙트를 그 자리에서 핸들러로 넘긴다(spec [입력 어댑터 훅](../specs/transcription-trace-logic.md#입력-어댑터-훅)).
  - `useTypingInput`: `openedSeq`가 바뀌면 입력 칸 값을 비우고 blur 후 focus한다. 바뀐 뒤 들어온 이전 문장의 조합 이벤트는 `compositionstart` 때 기억한 `openedSeq`와 비교해 버린다. 방향키·Home·End·전체 선택은 `preventDefault`, 클릭·선택 시 커서를 끝으로 옮긴다. 조합이 끝난 뒤 입력 칸 값이 `typed`보다 길면(넘침 자름) 값을 맞춘다.
- [x] 실행 → PASS
- [x] 커밋: `feat: 따라 쓰기 입력 훅 추가`

### 작업 7: 공개 경계, spec 정리, ADR, 검증

파일: `src/features/transcription/index.ts` 생성, `src/features/.gitkeep` 삭제, `docs/specs/transcription-trace-logic.md` 수정, `docs/adr/0009-transcription-reducer-effects.md` 생성

- [x] `index.ts`에서 공개한다: `useTranscription`, `TranscriptionHandlers`, 타입 `TranscriptionSentence`·`TranscriptionState`·`SentenceState`·`Cell`·`CellStatus`·`SentenceRecordValues`·`AccuracyBasis`, 셀렉터 `transcriptionAccuracy`·`progressPercent`·`hanEngHint`.
- [x] spec을 코드와 맞춘다: 상태 줄을 "구현됨"으로, 층 구조에 `sentenceAccuracy`가 `sentence.ts`에 있음을 반영, 공개 목록을 위 `index.ts`와 같게, 정확도 절에 "지금 문장은 `accuracy`의 같은 id를 대신한다", 진행률 1%·99% 규칙, `durationSec` 반올림을 반영, 방식 비교표는 ADR 링크로 줄이고 변경 이력을 남긴다([documentation](../rules/documentation.md)).
- [x] client-write-adr 스킬로 ADR 0009를 쓴다: 따라 쓰기 상태를 리듀서 + 이펙트(A+)로 둔 결정과 A·B·C 대안.
- [x] `pnpm verify` → typecheck·lint·format·test·build 모두 통과
- [x] `pnpm docs:check` → 통과
- [x] client-review-changes 스킬로 서브에이전트 리뷰를 받고 `[필수]`를 고친다
- [x] 커밋: `docs: 따라 쓰기 로직 spec과 ADR 정리`
- [x] 이 plan의 체크리스트와 진행 로그를 갱신한다. plan은 이슈 #194의 UI 작업이 끝나는 PR에서 지운다.

## 검증 방법

- `pnpm test src/features/transcription` → 모든 테스트 통과
- `pnpm verify` → 통과
- 실제 한글 IME 확인(Chrome·Safari, 맥 한글 입력기)은 화면을 붙이는 작업의 client-verify-ui 단계에서 한다

## 진행 로그

- 2026-12-11: spec 확정, plan 작성. 정확도 범위·기준은 #195 답을 기다리며 `basis: 'first'`, 이번 방문 범위로 잠정 구현
- 2026-12-11: 작업 1–7 구현과 커밋. 계획과 다르게 정한 것: 지금 문장에 판정 칸이 없으면 앞 정확도 조각 유지, 네이티브 `beforeinput`을 ref로 붙임, `useTypingInput`이 `read()`로 최신 상태를 읽음, 문장을 열 때마다(같은 문장 포함) 입력 칸 비움
- 2026-12-11: 리뷰 남은 것(브라우저 확인 필요): blur로 조합이 끝나지 않는 브라우저에서 늦은 조합 `input`, 모바일에서 문장마다 blur·focus로 키보드가 깜빡이는지, 넘침 칸 조합을 지울 때 흔들림. UI 작업 때 실제 IME로 확인한다
