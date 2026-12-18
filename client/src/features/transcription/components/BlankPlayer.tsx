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
import { shake } from '@/features/transcription/components/shake';
import { TraceCard, type TraceCardTone } from '@/features/transcription/components/TraceCard';
import type {
  TracePlayerHandle,
  TracePlayerStudy,
} from '@/features/transcription/components/TracePlayer';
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
  type TranscriptionState,
} from '@/features/transcription/model/trace/transcription';
import { toast } from '@/shared/ui';

export type BlankPlayerProps = {
  ref?: Ref<TracePlayerHandle>;
  /** 문장마다 `blanks`(가릴 원문 자리)가 있는 판. 서버 판이든 샘플이든 이 모양이면 된다 */
  study: TracePlayerStudy;
  /** ✕를 눌렀다. 지금 연 문장 seq를 넘긴다 */
  onExit: (openedSeq: number) => void;
  /** 문장을 열었다. 들어올 때 처음 연 문장도 한 번 부른다(이어 하기 위치 저장, LOG-906) */
  onOpened?: (seq: number) => void;
  /** 단계 완료 화면(Figma 0.2.2.2.10). 보드 자리에 그린다 */
  renderEnd: (state: TranscriptionState) => ReactNode;
} & Pick<TranscriptionHandlers, 'onMatched'>;

// 첫 칸 정답 일치 때 주황 빛을 잠깐 보인다(TRN-07)
const MATCH_GLOW_MS = 600;

/**
 * 빈칸 필사 본문(Figma 0.2.2.2.2, 위키 TRN-16 C안). 빈칸까지 문장 전체를 다시 친다.
 * 판정·진행·정확도·이동은 따라 쓰기와 같고(`useTranscription`), 빈칸 자리만 가려 그린다.
 * 틀린 채로 [다음 문장]을 눌러 넘어갈 수 있고, 정답은 어디에도 보이지 않는다. 서버를 부르지 않는다.
 * 처음 안내는 아직 없다(처음 안내 작업 뒤 붙인다).
 */
export const BlankPlayer = ({
  ref,
  study,
  onExit,
  onOpened,
  renderEnd,
  onMatched,
}: BlankPlayerProps) => {
  const cardRef = useRef<HTMLDivElement>(null);
  const inputRef = useRef<HTMLInputElement | null>(null);
  useImperativeHandle(ref, () => ({ focusInput: () => inputRef.current?.focus() }), []);
  const [glow, setGlow] = useState(false);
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
    // 건너뛴 문장이 남아도 단계 완료 화면으로 간다(Figma 0.2.2.2.11은 쓰지 않음)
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

  // 이어 하기(Figma 0.2.2.2.8). 앞 방문에 연 문장이 있으면 들어올 때 한 번 알린다
  const typable = state.sentences.filter((sentence) => sentence.target !== '');
  const [resumedAt] = useState(() =>
    study.lastOpenedSeq > 0 && !study.completed
      ? typable.findIndex((sentence) => sentence.seq === state.openedSeq)
      : -1,
  );
  useEffect(() => {
    inputRef.current?.focus();
    if (resumedAt >= 0) toast({ message: `지난번 ${resumedAt + 1}번째 문장부터 이어서 할게요.` });
  }, [resumedAt]);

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
      return attachInput(element);
    },
    [attachInput],
  );

  const percent = progressPercent(state);
  const completed = typable.length > 0 && typable.every((sentence) => sentence.written);
  const hasError =
    current?.cells.some((cell) => cell.status === 'bad' || cell.status === 'over') ?? false;
  const tone: TraceCardTone = hasError ? 'error' : glow || percent === 100 ? 'done' : 'default';

  if (ended) return renderEnd(state);

  return (
    <div className="flex flex-col">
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
          guide="빈칸을 포함해 전체 내용을 채워보세요."
          accuracy={transcriptionAccuracy(state)}
          remaining={remainingCount(state)}
          completed={completed}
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
              aria-label="빈칸 필사할 글"
              className="pointer-events-none absolute top-10 left-6 size-px opacity-0"
            />
          }
        />
      </div>
    </div>
  );
};
