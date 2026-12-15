import type { KeyboardEvent, PointerEvent } from 'react';

import type { TranscriptionState } from '@/features/transcription/model/trace/transcription';

type Props = {
  sentences: TranscriptionState['sentences'];
  openedSeq: number;
  /** 단계 진행률(LOG-902). 막대 채움과 오른쪽 숫자 */
  percent: number;
  onSeek: (seq: number) => void;
};

/**
 * 진행 막대(Figma 4.1.2 "진행": 막대 높이 10, Gray/150 바탕, Brand 채움, 오른쪽 숫자 Caption/16 SemiBold).
 * 영상 재생바처럼 눌러 그 자리의 문장으로 간다(TRN-22). 자리는 칠 글 글자 수로 나눠, 채움과 같은 눈금이다.
 * 키보드로는 좌우 화살표로 앞뒤 문장, Home·End로 첫·마지막 문장에 간다.
 * shared/ui의 ProgressBar는 누를 수 없는 progressbar(높이 6)라, 누르고 옮기는 slider로 따로 둔다.
 */
export const TraceProgressBar = ({ sentences, openedSeq, percent, onSeek }: Props) => {
  const typable = sentences.filter((sentence) => sentence.target !== '');
  const index = typable.findIndex((sentence) => sentence.seq === openedSeq);
  // 칠 문장이 없는 판은 연 문장이 없어 index가 -1이다. 읽는 값은 1로 둔다
  const sliderValue = Math.max(index + 1, 1);
  const total = typable.reduce((sum, sentence) => sum + sentence.target.length, 0);

  const seekTo = (target: number) => {
    const sentence = typable[Math.min(Math.max(target, 0), typable.length - 1)];
    if (sentence && sentence.seq !== openedSeq) onSeek(sentence.seq);
  };

  const handlePointerDown = (event: PointerEvent<HTMLDivElement>) => {
    // 입력 칸의 포커스를 뺏지 않는다. 막대를 눌러도 바로 이어서 칠 수 있다
    event.preventDefault();
    const rect = event.currentTarget.getBoundingClientRect();
    const position = ((event.clientX - rect.left) / rect.width) * total;
    let start = 0;
    const found = typable.findIndex((sentence) => {
      start += sentence.target.length;
      return position < start;
    });
    seekTo(found === -1 ? typable.length - 1 : found);
  };

  const handleKeyDown = (event: KeyboardEvent<HTMLDivElement>) => {
    const next = {
      ArrowLeft: index - 1,
      ArrowDown: index - 1,
      ArrowRight: index + 1,
      ArrowUp: index + 1,
      Home: 0,
      End: typable.length - 1,
    }[event.key];
    if (next === undefined) return;
    event.preventDefault();
    seekTo(next);
  };

  return (
    <div data-tutorial="progress" className="flex items-center gap-4">
      <div
        role="slider"
        tabIndex={0}
        aria-label="문장 위치"
        aria-valuemin={1}
        aria-valuemax={Math.max(typable.length, 1)}
        aria-valuenow={sliderValue}
        aria-valuetext={`${typable.length}문장 중 ${sliderValue}번째, 진행률 ${percent}%`}
        onPointerDown={handlePointerDown}
        onKeyDown={handleKeyDown}
        className="h-2.5 flex-1 cursor-pointer touch-manipulation overflow-hidden rounded-full bg-gray-150 outline-none focus-visible:ring-3 focus-visible:ring-accent"
      >
        <div
          className="h-full rounded-full bg-brand transition-[width] duration-300 motion-reduce:transition-none"
          style={{ width: `${percent}%` }}
        />
      </div>
      <span className="w-[43px] text-right text-caption-16 font-semibold text-brand tabular-nums">
        {percent}%
      </span>
    </div>
  );
};
