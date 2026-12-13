import { useCallback, useEffect, useRef, useState } from 'react';

import { useLastOpenedSeqSaver } from '@/features/transcription/api/useLastOpenedSeqSaver';
import type { TraceStudy } from '@/features/transcription/api/useTraceStudyQuery';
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
} from '@/features/transcription/model/trace/transcription';
import { toast } from '@/shared/ui';

export type TraceBoardProps = {
  study: TraceStudy;
  /** ✕를 눌렀다. 이어 하기 위치는 보드가 남긴다. 지금 연 문장 seq를 넘긴다 */
  onExit: (openedSeq: number) => void;
  /** 완료하기를 눌렀다 */
  onComplete: () => void;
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
 * 따라 쓰기 본문(Figma 4.1.2): 회차 · 나가기, 진행 막대, 따라 쓰기 카드.
 * 입력은 카드 안의 숨긴 입력 칸이 받는다. 들어오면 바로 칠 수 있게 포커스를 준다.
 */
export const TraceBoard = ({ study, onExit, onComplete, onMatched }: TraceBoardProps) => {
  const cardRef = useRef<HTMLDivElement>(null);
  const inputRef = useRef<HTMLInputElement | null>(null);
  const [glow, setGlow] = useState(false);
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
    // 남은 문장이 있는데 마지막 문장을 맞혔다(LOG-904). 다 쓰면 알리지 않고 완료하기 버튼만 바꾼다(Figma 4.1.10)
    onReachedEnd: (remaining) => toast({ message: `${remaining}문장이 남았어요` }),
    onPasteBlocked: () =>
      toast({ message: '붙여넣기를 사용할 수 없어요. 직접 필사해주세요.', warning: true }),
  });

  useEffect(() => () => clearTimeout(glowTimer.current), []);

  // 한/영 안내(TRN-08). 조건이 처음 맞을 때 한 번 띄운다
  const hint = current ? hanEngHint(current) : false;
  useEffect(() => {
    if (hint) toast({ message: '한/영키를 확인해주세요', warning: true });
  }, [hint]);

  // 이어 하기(Figma 4.1.5). 앞 방문에 연 문장이 있으면 들어올 때 한 번 알린다
  const typable = state.sentences.filter((sentence) => sentence.target !== '');
  // 이미 다 쓴 판은 이어 할 문장이 없어 알리지 않는다
  const resumedAt =
    study.lastOpenedSeq > 0 && !study.completed
      ? typable.findIndex((s) => s.seq === state.openedSeq)
      : -1;
  const announced = useRef(false);
  useEffect(() => {
    if (announced.current || resumedAt < 0) return;
    announced.current = true;
    toast({ message: `지난번 ${resumedAt + 1}번째 문장부터 이어서 할게요.` });
  }, [resumedAt]);

  useEffect(() => {
    inputRef.current?.focus();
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

  return (
    <div className="flex flex-col">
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
          onComplete={onComplete}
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
