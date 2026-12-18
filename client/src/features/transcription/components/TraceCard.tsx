import type { ReactNode, Ref } from 'react';

import { BlankText } from '@/features/transcription/components/BlankText';
import { CurrentSentence } from '@/features/transcription/components/CurrentSentence';
import type { SentenceState } from '@/features/transcription/model/trace/sentence';
import type { TranscriptionState } from '@/features/transcription/model/trace/transcription';
import { cn } from '@/shared/lib/cn';
import { Button } from '@/shared/ui';

export type TraceCardTone = 'default' | 'error' | 'done';

// Figma 4.1.2(기본)·4.1.6(오류)·4.1.10(100% 완료)의 카드 테두리와 빛
const TONE_CLASS: Record<TraceCardTone, string> = {
  default: 'border-brand-soft',
  error: 'border-error shadow-glow-error',
  done: 'border-brand-soft shadow-glow-brand',
};

type Props = {
  ref?: Ref<HTMLDivElement>;
  state: TranscriptionState;
  current: SentenceState | null;
  tone: TraceCardTone;
  /** 카드 위 안내 문구. 단계마다 다르다(빈칸 Figma 0.2.2.2.2) */
  guide?: string;
  /** 정확도(LOG-710). 판정한 칸이 없으면 null이고 `–`로 보인다 */
  accuracy: number | null;
  remaining: number;
  /** 칠 문장이 모두 씀이다. 다음 문장 버튼이 완료하기가 된다(Figma 4.1.10) */
  completed: boolean;
  /** 숨긴 입력 칸. 카드 안에 둔다 */
  input: ReactNode;
  onPrev: () => void;
  onNext: () => void;
  onComplete: () => void;
  /** 카드를 누르면 입력 칸에 포커스를 준다 */
  onFocusRequest: () => void;
};

const Stat = ({ value, label }: { value: string; label: string }) => (
  <p className="flex items-baseline gap-2">
    <span className="text-body-24 font-bold text-primary tabular-nums">{value}</span>
    <span className="text-caption-16 font-semibold text-secondary">{label}</span>
  </p>
);

/**
 * 따라 쓰기 카드(Figma 4.1.2 "따라쓰기 카드"). 지금 문장이 든 문단을 한 줄에 한 문장씩 보이고(TRN-06),
 * 앞 문장은 진하게, 뒤 문장은 회색으로 둔다. 아래에 정확도·남은 문장과 이전·다음 버튼이 있다.
 */
export const TraceCard = ({
  ref,
  state,
  current,
  tone,
  guide = '원문을 보며 그대로 따라 쳐 보세요.',
  accuracy,
  remaining,
  completed,
  input,
  onPrev,
  onNext,
  onComplete,
  onFocusRequest,
}: Props) => {
  const opened = state.sentences.find((sentence) => sentence.seq === state.openedSeq);
  const paragraph = opened
    ? state.sentences.filter((sentence) => sentence.paragraphSeq === opened.paragraphSeq)
    : [];
  const typable = state.sentences.filter((sentence) => sentence.target !== '');
  const isFirst = typable[0]?.seq === state.openedSeq;

  return (
    <div
      ref={ref}
      className={cn(
        // Figma는 1920×1080에서 높이 741 고정이다. 낮은 화면에서도 아래 버튼이 보이도록 화면 높이에 맞춰 줄인다
        'relative flex h-[clamp(480px,calc(100dvh-291px),741px)] flex-col gap-7 rounded-40 border-2 bg-default px-6 pt-10 pb-10 transition-[border-color,box-shadow] duration-200 md:px-20 md:pt-16',
        TONE_CLASS[tone],
      )}
      onClick={(event) => {
        // 버튼이 아닌 곳을 누르면 입력 칸으로 돌아간다
        if (event.target instanceof Element && event.target.closest('button')) return;
        onFocusRequest();
      }}
    >
      <p className="text-caption-16 font-semibold text-tertiary">{guide}</p>
      {/* 문단이 길면 이 영역만 스크롤한다 */}
      <div className="min-h-0 flex-1 overflow-y-auto text-body-24 font-bold">
        {/* 처음 안내가 강조할 문단 자리. 가장 긴 줄 폭만큼만 차지한다 */}
        <div data-tutorial="lines" className="flex w-fit max-w-full flex-col gap-2.5">
          {paragraph.map((sentence) => {
            if (sentence.seq === state.openedSeq && current) {
              return (
                <CurrentSentence
                  key={sentence.seq}
                  text={sentence.text}
                  sentence={current}
                  blanks={sentence.blanks}
                />
              );
            }
            return (
              <p
                key={sentence.seq}
                className={cn(
                  'whitespace-pre-wrap break-keep',
                  sentence.seq < state.openedSeq ? 'text-primary' : 'text-tertiary',
                )}
              >
                {sentence.blanks ? (
                  <BlankText
                    text={sentence.text}
                    blanks={sentence.blanks}
                    revealed={sentence.written}
                  />
                ) : (
                  sentence.text
                )}
              </p>
            );
          })}
        </div>
      </div>
      {input}
      {/* Figma: 카드 옆에서 32, 아래에서 40. 카드 안쪽 여백(80)보다 바깥으로 나와 있다 */}
      <div
        data-tutorial="footer"
        className="flex flex-wrap items-center justify-between gap-3 md:-mx-12 md:pr-2.5 md:pl-5"
      >
        <div data-tutorial="stats" className="flex gap-10">
          <Stat value={accuracy === null ? '–' : `${accuracy}%`} label="정확도" />
          <Stat value={`${remaining}개`} label="남은 문장" />
        </div>
        <div data-tutorial="moves" className="flex gap-3">
          <Button variant="secondary" disabled={isFirst} onClick={onPrev}>
            이전 문장
          </Button>
          {completed ? (
            <Button onClick={onComplete}>완료하기</Button>
          ) : (
            <Button onClick={onNext}>다음 문장</Button>
          )}
        </div>
      </div>
    </div>
  );
};
