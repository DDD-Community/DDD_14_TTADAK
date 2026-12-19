# 처음 안내: 고정 예시 화면과 떠오르는 애니메이션

- 상태: 진행 중
- 담당: HaYeong
- 관련: 이슈 [#308](https://github.com/DDD-Community/DDD_14_TTADAK/issues/308), spec [client-ui-components](../specs/client-ui-components.md)·[transcription-trace-ui](../specs/transcription-trace-ui.md)·[client-design-layout](../specs/client-design-layout.md)
- 기준: 최신 `main`(브랜치 `feat/308-tutorial-preview`). main에는 아직 `TracePlayer` 분리(브랜치 `feat/onboarding-sample-trace`)가 없어 `TraceBoard`에 붙인다. 그 브랜치와 합칠 때 `TraceBoard`의 안내·예시 부분은 `TracePlayer`로 옮긴다

## 목표

1. 처음 안내(`TutorialOverlay`)가 떠 있는 동안 뒤 화면은 실제 자료가 아니라 **고정된 예시 화면**을 보인다.
   - 1회차 · "선사 시대부터 남북국 시대까지"
   - 본문 3문장. 둘째 문장 "토기를" 뒤에 커서가 있고, 그 앞은 이미 친 상태, 그 뒤는 아직 치지 않은 상태다.
     ```
     구석기 시대 사람들은 뗀석기를 쓰며 이동 생활을 하였다.
     신석기 시대에는 빗살무늬 토기를|만들고 농경을 시작하였다.
     청동기 시대에 단군왕검이 고조선을 건국하였다.
     ```
2. 안내 카드가 1번부터 차례대로 아래에서 위로 부드럽게 떠오르고, 가운데 버튼이 맨 마지막에 떠오른다.
3. 예시 본문(빈칸 포함 가능), 버튼 글자, 안내 내용은 화면마다 다르게 줄 수 있다. **이 plan은 따라 쓰기만 구현**하고, 빈칸·백지가 같은 틀(아래 2절)에 자기 정의를 넣을 수 있게 만든다.
4. 화면 UI가 바뀌면(자리, 크기, 부품) 강조 칸·카드·버튼이 따로 고치지 않아도 같이 따라간다.

## 설계

### 핵심: 예시 화면은 실제 화면 부품으로 그린다

오버레이 안에 화면 복제본을 따로 그리지 않는다. 안내가 떠 있는 동안 보드(`TraceBoard`)가 **같은 부품**(`SectionHeading`·`TraceProgressBar`·`TraceCard`)에 실제 판 대신 예시 판을 넣어 그린다. 오버레이는 지금처럼 `data-tutorial` 요소의 자리를 재서 뚫는다.

- UI가 바뀌어도 예시 화면이 같은 부품이라 그대로 따라간다(목표 4). 복제본을 두면 두 벌을 맞춰야 한다.
- 실제 판 상태(`useTranscription`)는 그대로 두고, **그리는 데만** 예시 상태를 쓴다. 안내를 닫으면 실제 판이 보인다.
  - 예시 상태로 계산: 회차·제목, `percent`, `completed`, `hasError`·`tone`, `TraceCard`의 `state`·`current`·`accuracy`·`remaining`
  - 실제 상태 그대로: `typable`·`resumedAt`(이어 하기 알림), 한/영 안내 `hint`, `initialSeq`·`saveOpenedSeq`, 입력 칸(`inputProps`), ✕ 나가기의 `openedSeq`. 바꾸면 이어 하기 알림·한/영 안내가 예시 기준으로 틀린다
- 안내가 떠 있는 동안 예시 화면의 버튼·진행 막대 핸들러는 비운다(오버레이가 덮어 닿지도 않는다).

### 1. 예시 판 만들기 (`features/transcription/model/trace/preview.ts`)

따라 쓰기·빈칸이 함께 쓰는 판 상태(`TranscriptionState`)용이다. 백지는 판 상태가 달라(recall reducer) 백지 작업에서 자기 예시 타입과 만들기 함수를 둔다.

```ts
export type TranscriptionPreview = {
  sectionOrder: number;
  sectionTitle: string;
  /** 한 문단으로 보인다. 빈칸 예시는 빈칸 작업에서 필드를 더한다 */
  sentences: { text: string }[];
  /** 커서 자리. sentence번째 문장(0부터)의 원문 앞 offset글자까지 친 상태 */
  cursor: { sentence: number; offset: number };
};

export function previewTranscription(preview: TranscriptionPreview): TranscriptionState;
```

- 커서 앞 문장은 `written: true`(정확도 조각 100%), 커서 문장을 연 문장으로 둔다. 친 글은 `toTarget(text.slice(0, offset))`(원문이 아니라 칠 글로 바꾼 값)을 `sentenceStep`의 `input` 액션으로 넣는다. 원문에 한자 괄호·①·둥근 따옴표·`…`가 있어도 칸 수와 커서 자리가 맞는다. 실제 판정 로직을 거치므로 칸 모양이 실제와 같다.
- 정확도·남은 문장·진행률은 이 상태에서 계산한다. 위 예시는 정확도 100%, 남은 문장 2개, 진행률 35%(31/88칸)다. 시안의 52%와 다르다 → 계산한 값을 쓴다("정한 것" 1).
- 커서는 `offset`으로 적고, 예시 정의에서는 `'신석기 시대에는 빗살무늬 토기를'.length`처럼 써서 읽기 쉽게 한다(본문에 `|` 같은 표시 글자를 넣지 않는다. 원문 글자와 겹칠 수 있다).
- 빈칸: 쓰지 않는 필드를 미리 두지 않는다. 빈칸 작업에서 판 문장에 빈칸이 생길 때 예시에도 `blanks`를 더한다.
- 커서는 칠 글이 있는 문장 안, 문장 끝 앞에 두고 한자 괄호·`/` 한가운데나 공백 바로 뒤에 두지 않는다(JSDoc 계약).

### 2. 화면별 안내 정의와 공통 훅

```ts
// features/transcription/hooks/useScreenTutorial.ts (타입과 훅을 함께 둔다)
export type ScreenTutorial<Preview> = {
  label: string; // 스크린리더 이름
  actionLabel: string; // 가운데 버튼 글자
  actionTarget: string; // 버튼을 놓을 data-tutorial 이름
  steps: (Omit<TutorialStep, 'target'> & { target: string })[]; // target은 data-tutorial 이름
  preview: Preview; // 따라 쓰기·빈칸은 TranscriptionPreview, 백지는 자기 타입
};

// features/transcription/components/traceTutorial.ts
export const TRACE_TUTORIAL: ScreenTutorial<TranscriptionPreview> = { … };

export function useScreenTutorial(options: {
  tutorial: ScreenTutorial<unknown>;
  tutorialId: string; // tutorialSeen 이름. 지금처럼 쓰는 쪽이 준다(TraceBoard는 trace)
  rootRef: RefObject<HTMLElement | null>;
  onClosed: () => void; // 예: 입력 칸 포커스
}): { open: boolean; overlayProps: TutorialOverlayProps };
```

- 안내 이름은 정의에 두지 않는다(같은 정의를 서버 판·샘플이 다른 이름으로 함께 쓸 수 있다).
- `useScreenTutorial`이 열림 상태·본 적 저장·`data-tutorial` 이름을 `rootRef` 안 `querySelector`로 바꾸기·`TutorialOverlay` props 만들기를 맡는다. 예시 상태로 바꿔 그리기는 판 모양을 아는 보드가 한다(`open ? previewTranscription(tutorial.preview) : 실제`).
- 한 화면에 안내가 여럿이면(백지의 본 안내와 힌트 탭 안내) 훅을 정의마다 한 번씩 쓴다.
- `TraceBoard`에 `tutorial?: ScreenTutorial<TranscriptionPreview>` prop을 두고 기본값은 `TRACE_TUTORIAL`이다.
- **이후 작업과의 순서:** 이 plan을 먼저 머지한다. 샘플 체험 브랜치(`TracePlayer` 분리)와 합칠 때 안내·예시 부분을 `TracePlayer`로 옮기고, 빈칸·백지 Player는 공통 훅에 자기 정의(빈칸 1개, 백지 2개)를 넣는다.

### 3. 떠오르는 애니메이션 (`shared/ui/TutorialOverlay.tsx`)

- 새 키프레임 `tutorial-rise`(아래 24px에서 제자리로, 투명 → 불투명)와 토큰 `--animate-tutorial-rise`(가안: `tutorial-rise 0.5s cubic-bezier(0.22, 1, 0.36, 1) both`)를 `src/index.css`에 더한다. 지금 `rise` 키프레임은 14px로 고정이라 새로 둔다.
- 카드 `li`와 가운데 버튼에 `animate-tutorial-rise motion-reduce:animate-none`을 주고, 차례는 `animation-delay`로 준다.
  - 카드: **단계 번호 차례**(`index`, 카드에 붙는 번호와 같음)로 `BASE + index × GAP`. 강조할 요소가 없어 빠진 단계는 그 자리만 비고 번호·차례가 어긋나지 않는다. 자리를 다시 재서 그려지는 카드 수가 바뀌어도 이미 붙은 카드의 delay가 바뀌지 않는다.
  - 버튼: `BASE + steps.length × GAP`(모든 카드 다음)
  - 가안: `BASE` 150ms, `GAP` 150ms → 카드 4개면 버튼은 750ms에 시작해 약 1.25초에 끝난다.
- 어두운 막·강조 칸 테두리는 바로 보인다(애니메이션 없음). 카드는 `both`라 시작 전엔 투명하다.
- 버튼 자리는 Tailwind v4 `-translate-x-1/2 -translate-y-1/2`가 CSS `translate` 속성이라 키프레임의 `transform`과 겹치지 않는다. 브라우저에서 버튼이 제자리에 떠오르는지 확인한다.
- 자리 다시 재기(창 크기·스크롤)로는 카드가 새로 붙지 않아(key 그대로) 애니메이션이 다시 돌지 않는다.
- 애니메이션 중에도 아무 키·아무 곳 누르기로 바로 닫힌다(지금과 같음). 버튼 포커스는 열 때 바로 준다.
- 좁은 화면(768 미만, 위에 쌓기)도 같은 차례로 떠오른다.

## 범위 밖

- 빈칸·백지 화면의 안내 정의와 예시 본문, 백지 예시 타입(빈칸·백지 작업에서 이 틀로 더한다)
- 샘플 체험 화면(`/sample/trace`)은 main에 없어 여기서 다루지 않는다
- 헤더(로고·내 자료·단계 탭·로그아웃)는 페이지 것이라 예시로 바꾸지 않는다
- 안내 카드 문구 변경

## 정한 것 (2026-12-19 사용자 답)

1. 예시 화면의 진행률·정확도·남은 문장은 예시 본문에서 계산한 값을 쓴다(진행률 35%, 정확도 100%, 남은 문장 2개).
2. 애니메이션은 가안대로: 0.5s, 24px, 150ms 간격.
3. 제목은 시안대로 "남북국".

## 단계

- [x] 1. `previewTranscription` 테스트 → 구현(앞 문장 씀, 커서 문장 열림, 친 칸 ok·나머지 yet, 남은 문장·정확도·진행률, 원문에 ①·한자 괄호·`…`가 있어도 커서 자리와 칸이 맞음)
- [x] 2. `ScreenTutorial`·`TRACE_TUTORIAL`·`useScreenTutorial`로 `TraceBoard`의 박힌 안내를 옮기고, 안내가 떠 있으면 예시 상태로 그림. `TraceBoard` 테스트: 안내 중 예시 본문 글자가 보이고 닫으면 실제 본문 글자가 보임(테스트 판 제목이 예시와 같으면 제목으로는 구별하지 않는다), 이어 하기 알림은 실제 판 기준
- [x] 3. `TutorialOverlay` 애니메이션(키프레임·토큰 추가, 카드·버튼 delay). 테스트: 카드 delay가 단계 번호 순으로 늘고 버튼이 가장 늦음, 빠진 단계가 있어도 남은 카드 delay가 번호대로
- [x] 4. spec 갱신(client-ui-components의 TutorialOverlay 애니메이션, transcription-trace-ui의 처음 안내 예시 화면, client-design-layout 애니메이션 토큰 표), 브라우저 확인

## 검증 방법

- `pnpm verify`
- 브라우저 1920·390: 따라 쓰기 화면(MSW, tutorialSeen 지운 뒤)에서 예시 화면·커서 자리, 카드 1→4 차례로 떠오르고 버튼 마지막, 강조 칸이 예시 화면 요소에 맞음, 창 크기 바꿔도 따라감, 닫으면 실제 판·입력 칸 포커스, 이어 하기 알림은 실제 위치. 동작 줄이기 켜면 바로 보임

## 진행 로그

- 2026-12-19: 계획 작성(샘플 체험 브랜치 기준).
- 2026-12-19: 독립 리뷰(필수 3·권장 6) 모두 반영. 빈칸 plan과 구조를 맞춰 공통 훅 `useScreenTutorial`과 화면별 정의로 나누고 이 plan을 먼저 함, 백지 예시는 자기 타입으로 범위 밖, 커서 친 글은 `toTarget`으로 바꿔 넣음, 예시로 바꿀 값과 실제로 둘 값 구분, 진행률 35%로 고침, 정의의 `id` 뺌, 새 키프레임·layout spec 더함, delay는 단계 번호 기준.
- 2026-12-19: 사용자 요청으로 최신 main에서 다시 시작(이슈 #308, 워크트리 `feat/308-tutorial-preview`). main에 `TracePlayer`가 없어 `TraceBoard` 기준으로 고침.
- 2026-12-19: 단계 1–4 구현. feature 폴더 규칙(`components/`·`hooks/`·`model/`)에 맞춰 `tutorial/` 폴더 대신 `hooks/useScreenTutorial.ts`(타입+훅)·`components/traceTutorial.ts`에 둠. 안내 중 이전·다음·완료하기·진행 막대 핸들러를 막음.
- 2026-12-19: 독립 리뷰(필수 0·권장 5) 중 4개 반영: 커서 계약 JSDoc, 예시·실제 제목 바뀜 테스트, `useScreenTutorial` 테스트, 쓰지 않는 `blanks` 필드 제거. 안내 정의(`traceTutorial.ts`)는 화면 문구라 `components/`에 둠.
