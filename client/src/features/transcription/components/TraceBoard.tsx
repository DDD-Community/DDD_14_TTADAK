import { useCallback, useEffect, useRef, useState } from 'react';

import { useLastOpenedSeqSaver } from '@/features/transcription/api/useLastOpenedSeqSaver';
import { useWrittenCharCount } from '@/features/transcription/api/useWrittenCharCount';
import type { TraceStudy } from '@/features/transcription/api/useTraceStudyQuery';
import { SectionHeading } from '@/features/transcription/components/SectionHeading';
import { TraceCard, type TraceCardTone } from '@/features/transcription/components/TraceCard';
import { TraceEnd } from '@/features/transcription/components/TraceEnd';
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
} from '@/features/transcription/model/trace/transcription';
import { hasSeenTutorial, markTutorialSeen } from '@/shared/lib/tutorialSeen';
import { toast, TutorialOverlay } from '@/shared/ui';

export type TraceBoardProps = {
  study: TraceStudy;
  /** ✕를 눌렀다. 이어 하기 위치는 보드가 남긴다. 지금 연 문장 seq를 넘긴다 */
  onExit: (openedSeq: number) => void;
  /** 단계 완료 화면의 회차 목록으로 */
  onGoToList: () => void;
  /** 단계 완료 화면의 빈칸 필사 시작하기. 없으면 누를 수 없다 */
  onStartNext?: () => void;
} & Pick<TranscriptionHandlers, 'onMatched'>;

// 첫 칸 정답 일치 때 주황 빛을 잠깐 보인다(TRN-07)
const MATCH_GLOW_MS = 600;

/** 처음 안내를 본 적이 있는지 남길 때 쓰는 이름 */
const TUTORIAL_ID = 'trace';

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
 * 따라 쓰기 본문(Figma 4.1.2): 회차 · 나가기, 진행 막대, 따라 쓰기 카드.
 * 입력은 카드 안의 숨긴 입력 칸이 받는다. 들어오면 바로 칠 수 있게 포커스를 준다.
 */
export const TraceBoard = ({
  study,
  onExit,
  onGoToList,
  onStartNext,
  onMatched,
}: TraceBoardProps) => {
  const cardRef = useRef<HTMLDivElement>(null);
  const inputRef = useRef<HTMLInputElement | null>(null);
  const [glow, setGlow] = useState(false);
  // 단계 완료 화면(Figma 4.1.11). 보드 자리에 그린다
  const [ended, setEnded] = useState(false);
  const glowTimer = useRef<ReturnType<typeof setTimeout>>(undefined);

  const saveOpenedSeq = useLastOpenedSeqSaver(study.studyRecordId, study.lastOpenedSeq);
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
    onOpened: saveOpenedSeq,
    // 마지막 문장을 마치거나 넘겼는데 안 쓴 문장이 남아도 단계 완료 화면으로 간다(12/14 결정, 위키 LOG-904와 다름).
    // 다 쓰면 바로 넘기지 않고 완료하기 버튼만 바꾼다(Figma 4.1.10)
    onReachedEnd: () => setEnded(true),
    onPasteBlocked: () =>
      toast({ message: '붙여넣기를 사용할 수 없어요. 직접 필사해주세요.', warning: true }),
  });

  useEffect(() => () => clearTimeout(glowTimer.current), []);

  // 열 때 이미 끝난 판은 다시 부르면 409라 열 때 받은 값을 쓴다
  const writtenCharCount = useWrittenCharCount(
    study.studyRecordId,
    study.sentences,
    ended && !study.completed,
  );

  // 한/영 안내(TRN-08). 조건이 처음 맞을 때 한 번 띄운다
  const hint = current ? hanEngHint(current) : false;
  useEffect(() => {
    if (hint) toast({ message: '한/영키를 확인해주세요', warning: true });
  }, [hint]);

  // 처음 안내(Figma 4.1.1). 이 브라우저에서 닫은 적이 없으면 들어올 때 보인다
  const [tutorialOpen, setTutorialOpen] = useState(() => !hasSeenTutorial(TUTORIAL_ID));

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
    markTutorialSeen(TUTORIAL_ID);
    setTutorialOpen(false);
    inputRef.current?.focus();
  };

  // 안내가 떠 있으면 입력 칸에 포커스를 주지 않는다. 한글 조합은 키를 막아도 입력 칸에 들어갈 수 있다.
  // 들어올 때 한 번만 본다. 안내를 닫을 때는 closeTutorial이 포커스를 준다
  const tutorialAtStart = useRef(tutorialOpen);
  useEffect(() => {
    if (!tutorialAtStart.current) inputRef.current?.focus();
  }, []);

  // 처음 연 문장이 서버에 남은 위치와 다르면(쓴 문장을 건너뛰었거나 처음 들어옴) 한 번 남긴다
  const initialSeq = useRef(state.openedSeq);
  useEffect(() => {
    saveOpenedSeq(initialSeq.current);
  }, [saveOpenedSeq]);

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

  if (ended) {
    return (
      <TraceEnd
        sectionOrder={study.sectionOrder}
        sectionTitle={study.sectionTitle}
        // 받는 중이면 undefined, 실패하면 null로 넘겨 글자 수 칸을 숨긴다
        writtenCharCount={
          study.completed
            ? study.writtenCharCount
            : writtenCharCount.isError
              ? null
              : writtenCharCount.data
        }
        onGoToList={onGoToList}
        onStartNext={onStartNext}
      />
    );
  }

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
        onExit={() => {
          saveOpenedSeq(state.openedSeq);
          onExit(state.openedSeq);
        }}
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
