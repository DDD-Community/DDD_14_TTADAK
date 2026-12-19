import {
  type Ref,
  useEffect,
  useImperativeHandle,
  useMemo,
  useReducer,
  useRef,
  useState,
} from 'react';

import { RecallHintPanel } from '@/features/transcription/components/RecallHintPanel';
import { RecallInput } from '@/features/transcription/components/RecallInput';
import { RECALL_TUTORIAL } from '@/features/transcription/components/recallTutorial';
import { SectionHeading } from '@/features/transcription/components/SectionHeading';
import type { TracePlayerHandle } from '@/features/transcription/components/TracePlayer';
import { TraceProgressBar } from '@/features/transcription/components/TraceProgressBar';
import {
  type ScreenTutorial,
  useScreenTutorial,
} from '@/features/transcription/hooks/useScreenTutorial';
import { previewRecall, type RecallPreview } from '@/features/transcription/model/recall/preview';
import {
  createRecallState,
  isRecallWritten,
  recallPercent,
  recallReducer,
  type RecallSentence,
  type RecallState,
} from '@/features/transcription/model/recall/recall';
import { toTarget } from '@/features/transcription/model/trace/target';
import { cn } from '@/shared/lib/cn';
import { Button, toast, TutorialOverlay } from '@/shared/ui';

export type RecallStudy = {
  sectionOrder: number;
  sectionTitle: string;
  /** 회차 핵심 키워드(SEC-22). 없으면 힌트 창에서 키워드 줄을 뺀다 */
  keywords: string[];
  sentences: RecallSentence[];
};

export type RecallPlayerProps = {
  ref?: Ref<TracePlayerHandle>;
  study: RecallStudy;
  /** 처음 안내를 본 적이 있는지 남길 이름. 화면마다 따로 둔다 */
  tutorialId: string;
  /** 처음 안내 내용과 예시 판. 기본은 백지 안내(두 쪽) */
  tutorial?: ScreenTutorial<RecallPreview>;
  /** ✕를 눌렀다 */
  onExit: () => void;
  /** [완료하기]. 안 쓴 문장이 있어도 끝낸다 */
  onComplete: (state: RecallState) => void;
};

// 조합 Enter 뒤 이 시간 안에 오는 조합 아닌 Enter는 같은 누름으로 본다
const COMPOSED_ENTER_GUARD_MS = 100;

/** 원문 3초 보기(LOG-1004) */
export const PEEK_MS = 3000;

/**
 * 백지 필사 본문(Figma 0.2.2.3.2~0.2.2.3.7, 위키 LOG-1001·1002·1004 A안). 원문 없이 문장 하나씩 떠올려 쓴다.
 * 쓰는 동안 비교하지 않는다. Enter로 다음 문장, 쓴 줄이나 진행 막대를 눌러 앞 문장을 쓴 글을 채운 채 연다.
 * [완료하기]는 처음부터 보이고 언제든 끝낸다. 서버를 부르지 않는다.
 * 처음 안내(Figma 0.2.2.3.1.1·0.2.2.3.1.2)는 두 쪽이고, 떠 있는 동안 뒤 화면은 예시 판이며 아무것도 눌리지 않는다.
 * 둘째 쪽은 힌트 창을 연 채 보인다.
 */
export const RecallPlayer = ({
  ref,
  study,
  tutorialId,
  tutorial = RECALL_TUTORIAL,
  onExit,
  onComplete,
}: RecallPlayerProps) => {
  const [realState, dispatch] = useReducer(recallReducer, study.sentences, createRecallState);
  const [realHintOpen, setHintOpen] = useState(false);
  const [peeking, setPeeking] = useState(false);
  const inputRef = useRef<HTMLTextAreaElement | null>(null);
  const peekTimer = useRef<ReturnType<typeof setTimeout>>(undefined);
  useImperativeHandle(ref, () => ({ focusInput: () => inputRef.current?.focus() }), []);

  useEffect(() => () => clearTimeout(peekTimer.current), []);

  const rootRef = useRef<HTMLDivElement>(null);
  const {
    open: tutorialOpen,
    page: tutorialPage,
    overlayProps,
  } = useScreenTutorial({
    tutorial,
    tutorialId,
    rootRef,
    onClosed: () => inputRef.current?.focus(),
  });
  // 안내가 떠 있는 동안은 실제 판 대신 예시 판을 같은 부품으로 그린다. 실제 판 상태는 그대로 둔다
  const preview = useMemo(() => previewRecall(tutorial.preview), [tutorial.preview]);
  const state = tutorialOpen ? preview : realState;
  const hintOpen = tutorialOpen ? tutorialPage > 0 : realHintOpen;
  const heading = tutorialOpen ? tutorial.preview : study;

  const openedIndex = state.sentences.findIndex((sentence) => sentence.seq === state.openedSeq);
  const opened = state.sentences[openedIndex];
  const nextSentence = state.sentences[openedIndex + 1];
  const percent = recallPercent(state);
  const text = (seq: number) => state.texts[seq] ?? '';

  const peek = () => {
    if (tutorialOpen || state.peeksLeft <= 0 || peeking) return;
    // 조합 중 글자를 확정하고 3초 동안 입력을 막는다
    inputRef.current?.blur();
    dispatch({ type: 'peek' });
    setPeeking(true);
    peekTimer.current = setTimeout(() => {
      setPeeking(false);
      // 그사이 다른 컨트롤(✕ 등)로 옮겼으면 포커스를 가져오지 않는다
      const active = document.activeElement;
      if (!active || active === document.body || active.closest('[data-recall-hint]')) {
        inputRef.current?.focus();
      }
    }, PEEK_MS);
  };

  // 원문 보기 동안은 다른 문장으로 가지 않는다(한 번의 보기로 여러 문장을 훑지 않게).
  // 진행 막대는 포커스를 빼지 않으므로 먼저 blur 해 조합 중 글자를 확정한다
  const goTo = (seq: number) => {
    if (tutorialOpen || peeking) return;
    inputRef.current?.blur();
    dispatch({ type: 'goTo', seq });
  };

  // 조합 Enter로 넘긴 시각. 맥 Chrome이 바로 뒤에 보내는 조합 아닌 Enter를 새 입력 칸에서 버린다
  const composedEnterAt = useRef(-Infinity);
  const handleEnter = (composed: boolean) => {
    if (tutorialOpen) return;
    const now = performance.now();
    if (composed) composedEnterAt.current = now;
    else if (now - composedEnterAt.current < COMPOSED_ENTER_GUARD_MS) return;
    dispatch({ type: 'next' });
  };

  // 힌트 창 버튼을 누르면 버튼이 바뀌어 포커스를 잃으므로 입력 칸으로 돌려놓는다
  const toggleHintByButton = () => {
    if (tutorialOpen) return;
    setHintOpen((value) => !value);
    requestAnimationFrame(() => inputRef.current?.focus());
  };

  const progressSentences = state.sentences.map((sentence) => ({
    ...sentence,
    written: isRecallWritten(state, sentence.seq),
    target: toTarget(sentence.text),
  }));

  // 지금 문장이 든 문단만 보인다(따라 쓰기 카드와 같음, TRN-06). 그 안에서 지금 문장까지와, 그 뒤라도
  // 이미 쓴 문장을 보인다. 원문 보기 동안은 같은 문단의 다음 문장 원문도 보인다
  const visible = state.sentences.filter(
    (sentence, index) =>
      sentence.paragraphSeq === opened?.paragraphSeq &&
      (index <= openedIndex ||
        isRecallWritten(state, sentence.seq) ||
        (peeking && sentence.seq === nextSentence?.seq)),
  );

  return (
    <div ref={rootRef} className="flex flex-col">
      {/* 쪽이 바뀌면 카드가 다시 떠오르도록 새로 그린다 */}
      <TutorialOverlay key={tutorialPage} {...overlayProps} />
      <SectionHeading
        sectionOrder={heading.sectionOrder}
        sectionTitle={heading.sectionTitle}
        onExit={onExit}
      />
      <div className="mt-7.5">
        <TraceProgressBar
          sentences={progressSentences}
          openedSeq={state.openedSeq}
          percent={percent}
          onSeek={goTo}
        />
      </div>
      {/* 넓은 화면은 힌트 창을 카드 오른쪽 바깥에, 좁은 화면은 카드 위에 둔다. DOM은 힌트 창이 먼저다 */}
      <div className="relative mt-9 flex flex-col gap-4 md:flex-row md:items-start min-[1840px]:block">
        <div
          data-recall-hint
          className="md:order-last min-[1840px]:absolute min-[1840px]:top-0 min-[1840px]:left-full min-[1840px]:ml-6"
        >
          <RecallHintPanel
            open={hintOpen}
            onToggle={toggleHintByButton}
            keywords={heading.keywords}
            sentenceText={opened?.text ?? ''}
            writtenText={opened ? text(opened.seq) : ''}
            peeksLeft={state.peeksLeft}
            peeking={peeking}
            onPeek={peek}
          />
        </div>
        <div
          className={cn(
            'relative flex h-[clamp(480px,calc(100dvh-291px),741px)] min-w-0 flex-1 flex-col gap-7 rounded-40 border-2 border-brand-soft px-6 pt-10 pb-10 transition-[background-color,box-shadow] duration-200 md:px-20 md:pt-16',
            peeking ? 'bg-brand-light' : 'bg-default',
            percent === 100 && 'shadow-glow-brand',
          )}
          onClick={(event) => {
            if (event.target instanceof Element && event.target.closest('button, textarea')) return;
            inputRef.current?.focus();
          }}
        >
          <p className="text-caption-16 font-semibold text-tertiary">
            오타가 있어도 넘어가요. 다 쓴 뒤 원문과 비교해드려요.
          </p>
          {/* 입력 칸의 Tab은 힌트 창을 열고 닫으므로, [완료하기]를 DOM에서 입력 칸 앞에 두어 Shift+Tab으로 닿게 한다. 보이는 자리는 맨 아래다 */}
          <div data-tutorial="footer" className="order-last flex justify-end md:-mr-12">
            <div data-tutorial="complete">
              <Button
                onClick={() => {
                  if (!tutorialOpen) onComplete(realState);
                }}
              >
                완료하기
              </Button>
            </div>
          </div>
          {/* 띄어쓰기 없이 긴 글도 카드 폭에서 줄을 넘긴다(break-keep만으로는 넘치지 않고 옆으로 삐져나간다) */}
          <div className="flex min-h-0 flex-1 flex-col overflow-y-auto text-body-24 font-bold wrap-anywhere">
            <div data-tutorial="lines" className="flex flex-col gap-2.5">
              {visible.map((sentence) => {
                const peekText =
                  peeking &&
                  (sentence.seq === state.openedSeq || sentence.seq === nextSentence?.seq);
                if (sentence.seq === state.openedSeq) {
                  return (
                    // 안내를 닫으면 예시 판 입력 칸을 버리고 새로 그린다(높이·커서를 실제 글로 다시 맞추고 포커스를 받는다)
                    <div key={`${tutorialOpen}-${sentence.seq}`} className="grid">
                      {peekText && (
                        <p
                          aria-hidden
                          className="pointer-events-none break-keep text-tertiary [grid-area:1/1]"
                        >
                          {sentence.text}
                        </p>
                      )}
                      <RecallInput
                        ref={inputRef}
                        value={text(sentence.seq)}
                        onChange={(value) => {
                          if (!tutorialOpen) dispatch({ type: 'input', value });
                        }}
                        onEnter={handleEnter}
                        onToggleHint={() => {
                          if (!tutorialOpen) setHintOpen((value) => !value);
                        }}
                        onPasteBlocked={() =>
                          toast({
                            message: '붙여넣기를 사용할 수 없어요. 직접 필사해주세요.',
                            warning: true,
                          })
                        }
                        readOnly={peeking || tutorialOpen}
                        autoFocus={!tutorialOpen}
                        className="[grid-area:1/1]"
                      />
                    </div>
                  );
                }
                const written = text(sentence.seq);
                if (peekText) {
                  return (
                    <p key={sentence.seq} className="break-keep text-tertiary">
                      {sentence.text}
                    </p>
                  );
                }
                return (
                  <button
                    key={sentence.seq}
                    type="button"
                    tabIndex={-1}
                    // 눌러도 포커스를 받지 않는다(원문 보기 중 눌러 포커스가 여기 남지 않게)
                    onMouseDown={(event) => event.preventDefault()}
                    onClick={() => goTo(sentence.seq)}
                    className={cn(
                      'text-left break-keep',
                      written.trim() ? 'text-primary' : 'text-caption-16 text-disabled',
                    )}
                  >
                    {written.trim() ? written : '쓰지 않은 문장'}
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
