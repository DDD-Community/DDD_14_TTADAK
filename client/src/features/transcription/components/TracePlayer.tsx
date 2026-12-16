import {
  type ReactNode,
  type Ref,
  useCallback,
  useEffect,
  useImperativeHandle,
  useRef,
  useState,
} from 'react';

import { SectionHeading } from '@/features/transcription/components/SectionHeading';
import { TraceCard, type TraceCardTone } from '@/features/transcription/components/TraceCard';
import { TraceProgressBar } from '@/features/transcription/components/TraceProgressBar';
import {
  type TranscriptionHandlers,
  useTranscription,
} from '@/features/transcription/hooks/useTranscription';
import { hanEngHint } from '@/features/transcription/model/trace/sentence';
import {
  progressPercent,
  remainingCount,
  transcriptionAccuracy,
  type TranscriptionSentence,
  type TranscriptionState,
} from '@/features/transcription/model/trace/transcription';
import { hasSeenTutorial, markTutorialSeen } from '@/shared/lib/tutorialSeen';
import { toast, TutorialOverlay } from '@/shared/ui';

/** 따라 쓰기 판. 서버에서 연 판(TraceStudy)이든 샘플이든 이 모양이면 된다 */
export type TracePlayerStudy = {
  sectionOrder: number;
  sectionTitle: string;
  /** 앞 방문에 연 문장. 없으면 0 */
  lastOpenedSeq: number;
  /** 열 때 이미 끝난 판인지. 이어 하기 알림을 띄우지 않는다 */
  completed: boolean;
  sentences: TranscriptionSentence[];
};

/** 밖에서 입력 칸으로 포커스를 돌릴 때 쓴다(예: 나가기 확인 창을 닫은 뒤) */
export type TracePlayerHandle = { focusInput: () => void };

export type TracePlayerProps = {
  ref?: Ref<TracePlayerHandle>;
  study: TracePlayerStudy;
  /** 처음 안내를 본 적이 있는지 남길 이름. 화면마다 따로 둔다 */
  tutorialId: string;
  /** ✕를 눌렀다. 지금 연 문장 seq를 넘긴다 */
  onExit: (openedSeq: number) => void;
  /** 문장을 열었다. 들어올 때 처음 연 문장도 한 번 부른다(이어 하기 위치 저장, LOG-906) */
  onOpened?: (seq: number) => void;
  /** 단계 완료 화면(Figma 4.1.11). 보드 자리에 그린다 */
  renderEnd: (state: TranscriptionState) => ReactNode;
} & Pick<TranscriptionHandlers, 'onMatched'>;

// 첫 칸 정답 일치 때 주황 빛을 잠깐 보인다(TRN-07)
const MATCH_GLOW_MS = 600;

const prefersReducedMotion = () =>
  typeof window.matchMedia === 'function' &&
  window.matchMedia('(prefers-reduced-motion: reduce)').matches;

// 흔들림(TRN-07). 좌우로 짧게 세 번. 동작 줄이기를 켜면 흔들지 않는다(테두리 색은 그대로 바뀐다)
function shake(element: HTMLElement | null) {
  if (!element || prefersReducedMotion() || typeof element.animate !== 'function') return;
  element.animate(
    [
      { transform: 'translateX(0)' },
      { transform: 'translateX(-8px)' },
      { transform: 'translateX(8px)' },
      { transform: 'translateX(-4px)' },
      { transform: 'translateX(0)' },
    ],
    { duration: 300, easing: 'ease-out' },
  );
}

/**
 * 따라 쓰기 본문(Figma 4.1.2): 회차 · 나가기, 진행 막대, 따라 쓰기 카드. 서버를 부르지 않는다.
 * 서버 판은 `TraceBoard`가, 샘플 체험은 샘플 화면이 감싸 저장·완료 화면을 정한다.
 * 입력은 카드 안의 숨긴 입력 칸이 받는다. 들어오면 바로 칠 수 있게 포커스를 준다.
 */
export const TracePlayer = ({
  ref,
  study,
  tutorialId,
  onExit,
  onOpened,
  renderEnd,
  onMatched,
}: TracePlayerProps) => {
  const cardRef = useRef<HTMLDivElement>(null);
  const inputRef = useRef<HTMLInputElement | null>(null);
  useImperativeHandle(ref, () => ({ focusInput: () => inputRef.current?.focus() }), []);
  const [glow, setGlow] = useState(false);
  // 단계 완료 화면(Figma 4.1.11). 보드 자리에 그린다
  const [ended, setEnded] = useState(false);
  const glowTimer = useRef<ReturnType<typeof setTimeout>>(undefined);

  const { state, current, dispatch, inputProps } = useTranscription(study.sentences, {
    lastOpenedSeq: study.lastOpenedSeq,
    onShake: () => shake(cardRef.current),
    onMatched: (sentenceId, record, wasWritten) => {
      if (record.firstCorrectCount === record.cellCount) {
        setGlow(true);
        clearTimeout(glowTimer.current);
        glowTimer.current = setTimeout(() => setGlow(false), MATCH_GLOW_MS);
      }
      onMatched?.(sentenceId, record, wasWritten);
    },
    onOpened,
    // 마지막 문장을 마치거나 넘겼는데 안 쓴 문장이 남아도 단계 완료 화면으로 간다(12/14 결정, 위키 LOG-904와 다름).
    // 다 쓰면 바로 넘기지 않고 완료하기 버튼만 바꾼다(Figma 4.1.10)
    onReachedEnd: () => setEnded(true),
    onPasteBlocked: () =>
      toast({ message: '붙여넣기를 사용할 수 없어요. 직접 필사해주세요.', warning: true }),
  });

  useEffect(() => () => clearTimeout(glowTimer.current), []);

  // 한/영 안내(TRN-08). 조건이 처음 맞을 때 한 번 띄운다
  const hint = current ? hanEngHint(current) : false;
  useEffect(() => {
    if (hint) toast({ message: '한/영키를 확인해주세요', warning: true });
  }, [hint]);

  // 처음 안내(Figma 4.1.1). 이 브라우저에서 닫은 적이 없으면 들어올 때 보인다
  const [tutorialOpen, setTutorialOpen] = useState(() => !hasSeenTutorial(tutorialId));

  // 이어 하기(Figma 4.1.5). 앞 방문에 연 문장이 있으면 들어올 때 연 문장을 한 번 알린다.
  // 처음 안내가 떠 있으면 시작 버튼과 겹쳐서 닫은 뒤에 알린다. 이미 다 쓴 판은 알리지 않는다
  const typable = state.sentences.filter((sentence) => sentence.target !== '');
  const [resumedAt] = useState(() =>
    study.lastOpenedSeq > 0 && !study.completed
      ? typable.findIndex((sentence) => sentence.seq === state.openedSeq)
      : -1,
  );
  const announced = useRef(false);
  useEffect(() => {
    if (announced.current || resumedAt < 0 || tutorialOpen) return;
    announced.current = true;
    toast({ message: `지난번 ${resumedAt + 1}번째 문장부터 이어서 할게요.` });
  }, [resumedAt, tutorialOpen]);

  const rootRef = useRef<HTMLDivElement>(null);
  const tutorialTarget = (name: string) => () =>
    rootRef.current?.querySelector(`[data-tutorial="${name}"]`) ?? null;
  const closeTutorial = () => {
    markTutorialSeen(tutorialId);
    setTutorialOpen(false);
    inputRef.current?.focus();
  };

  // 안내가 떠 있으면 입력 칸에 포커스를 주지 않는다. 한글 조합은 키를 막아도 입력 칸에 들어갈 수 있다.
  // 들어올 때 한 번만 본다. 안내를 닫을 때는 closeTutorial이 포커스를 준다
  const tutorialAtStart = useRef(tutorialOpen);
  useEffect(() => {
    if (!tutorialAtStart.current) inputRef.current?.focus();
  }, []);

  // 처음 연 문장을 한 번 알린다. 서버에 남은 위치와 같은지는 받는 쪽이 본다
  const initialSeq = useRef(state.openedSeq);
  const reportedInitial = useRef(false);
  useEffect(() => {
    if (reportedInitial.current) return;
    reportedInitial.current = true;
    onOpened?.(initialSeq.current);
  }, [onOpened]);

  const attachInput = inputProps.ref;
  const inputRefCallback = useCallback(
    (element: HTMLInputElement | null) => {
      inputRef.current = element;
      // 입력 어댑터가 돌려주는 정리 함수(beforeinput 떼기)를 그대로 넘긴다
      return attachInput(element);
    },
    [attachInput],
  );

  const percent = progressPercent(state);
  const completed = typable.length > 0 && typable.every((sentence) => sentence.written);
  // 틀린 칸이 있으면 빨간 테두리(Figma 4.1.6). 위키 TRN-07은 문장 끝에서만이지만 Figma를 따른다
  const hasError =
    current?.cells.some((cell) => cell.status === 'bad' || cell.status === 'over') ?? false;
  const tone: TraceCardTone = hasError ? 'error' : glow || percent === 100 ? 'done' : 'default';

  if (ended) return renderEnd(state);

  return (
    <div ref={rootRef} className="flex flex-col">
      <TutorialOverlay
        open={tutorialOpen}
        label="따라 쓰기 안내"
        actionLabel="따라쓰기 시작하기"
        actionTarget={tutorialTarget('footer')}
        onClose={closeTutorial}
        steps={[
          {
            target: tutorialTarget('lines'),
            title: '회색 글자 위에 그대로 따라 쳐요',
            description:
              '맞게 친 글자는 진하게 바뀌어요. 문장을 넘길 때는 Enter나 Space를 치면 넘어가요',
            placement: 'right',
          },
          {
            target: tutorialTarget('progress'),
            title: '진행 상황을 알 수 있어요',
            description: '지금까지 얼마나 썼는지 볼 수 있어요.',
            placement: 'bottom',
            align: 'end',
          },
          {
            target: tutorialTarget('moves'),
            title: '다시 쓰거나 건너뛸 수 있어요',
            description:
              '이전·다음 문장 버튼으로 오가요. 건너뛴 문장은 단계가 끝날 때 알려 드려요.',
            placement: 'top',
          },
          {
            target: tutorialTarget('stats'),
            title: '정확도와 남은 문장을 알려줘요',
            description: '정확도는 처음 친 글자로 세요.',
            placement: 'top',
          },
        ]}
      />
      <SectionHeading
        sectionOrder={study.sectionOrder}
        sectionTitle={study.sectionTitle}
        onExit={() => onExit(state.openedSeq)}
      />
      <div className="mt-7.5">
        <TraceProgressBar
          sentences={state.sentences}
          openedSeq={state.openedSeq}
          percent={percent}
          onSeek={(seq) => dispatch({ type: 'goTo', seq })}
        />
      </div>
      <div className="mt-9">
        <TraceCard
          ref={cardRef}
          state={state}
          current={current}
          tone={tone}
          accuracy={transcriptionAccuracy(state)}
          remaining={remainingCount(state)}
          completed={completed}
          // 버튼을 눌러도 바로 이어서 칠 수 있게 입력 칸으로 포커스를 돌린다
          onPrev={() => {
            dispatch({ type: 'prev' });
            inputRef.current?.focus();
          }}
          onNext={() => {
            dispatch({ type: 'next' });
            inputRef.current?.focus();
          }}
          onComplete={() => setEnded(true)}
          onFocusRequest={() => inputRef.current?.focus()}
          input={
            <input
              {...inputProps}
              ref={inputRefCallback}
              aria-label="따라 쓸 글"
              className="pointer-events-none absolute top-10 left-6 size-px opacity-0"
            />
          }
        />
      </div>
    </div>
  );
};
