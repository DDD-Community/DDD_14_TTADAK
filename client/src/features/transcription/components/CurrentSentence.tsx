import { type ReactNode, useMemo } from 'react';

import {
  BLANK_HIDDEN_CLASS,
  BLANK_LINE_CLASS,
} from '@/features/transcription/components/blankClass';
import { BlankLabel } from '@/features/transcription/components/BlankText';

import {
  blankCells,
  inBlank,
  isBlankStart,
  type SourceBlank,
} from '@/features/transcription/model/blank/blankCells';
import type { CellStatus } from '@/features/transcription/model/trace/judge';
import type { SentenceState } from '@/features/transcription/model/trace/sentence';
import { toTargetSegments } from '@/features/transcription/model/trace/target';
import { cn } from '@/shared/lib/cn';

/**
 * 칸 상태의 모양(LOG-713, Q20 결정 전 잠정). Figma 4.1.6: 친 글자는 진하게, 틀린 글자는 빨강 바탕,
 * 조합 중은 밑줄, 아직은 회색. 넘침은 Figma에 없어 틀림과 같게 둔다.
 */
const CELL_CLASS: Record<CellStatus, string> = {
  ok: 'text-primary',
  bad: 'bg-error-light text-error',
  comp: 'text-primary underline',
  yet: 'text-tertiary',
  over: 'bg-error-light text-error',
};

// 문장을 열면(문장마다 key가 달라 새로 붙는다) 그 줄이 카드 안에서 보이게 스크롤한다. 함수가 같아 렌더마다 다시 부르지 않는다
const scrollIntoViewOnMount = (element: HTMLParagraphElement | null) => {
  // scrollIntoView는 창까지 스크롤해 낮은 화면에서 페이지가 튄다. 문단 영역만 옮긴다
  const area = element?.parentElement;
  if (!element || !area) return;
  // offsetParent에 기대지 않도록 화면 좌표로 영역 안 위치를 구한다
  const top =
    element.getBoundingClientRect().top - area.getBoundingClientRect().top + area.scrollTop;
  const bottom = top + element.offsetHeight;
  if (top < area.scrollTop) area.scrollTop = top;
  else if (bottom > area.scrollTop + area.clientHeight) area.scrollTop = bottom - area.clientHeight;
};

// Figma "커서"(3×29, Text/Primary)
const Caret = () => (
  <span
    aria-hidden
    data-testid="caret"
    className="mx-px inline-block h-[29px] w-[3px] translate-y-1 bg-(--text-color-primary)"
  />
);

/**
 * 지금 문장. 원문을 그대로 보이면서(LOG-702) 칠 글 칸 자리에 칸 상태를 칠한다.
 * 친 칸은 친 글자, 아직 치지 않은 칸은 원문 글자를 보인다(Figma 4.1.6의 "토리"). 다 맞게 친 조각은 원문 글자로 돌아간다.
 * 치지 않는 글자(①·한자 등)는 커서가 지나가면 진하게 바뀐다.
 */
export const CurrentSentence = ({
  text,
  sentence,
  blanks,
}: {
  text: string;
  sentence: SentenceState;
  /** 빈칸 필사에서 가릴 원문 자리. 아직 치지 않은 빈칸 칸은 정답 대신 빈 밑줄을 보인다 */
  blanks?: SourceBlank[];
}) => {
  const segments = useMemo(() => toTargetSegments(text), [text]);
  const ranges = useMemo(() => (blanks ? blankCells(text, blanks) : []), [text, blanks]);
  const { cells } = sentence;
  const typedCount = cells.filter((cell) => cell.status !== 'yet').length;
  const parts: ReactNode[] = [];
  let offset = 0;

  const pushCell = (index: number) => {
    if (index === typedCount) parts.push(<Caret key="caret" />);
    const cell = cells[index];
    if (inBlank(ranges, index)) {
      // 아직 치지 않은 빈칸 칸의 char는 정답이라 보이지 않게 한다
      if (cell.status === 'yet') {
        if (isBlankStart(ranges, index)) parts.push(<BlankLabel key={`blank-${index}`} />);
        parts.push(
          <span
            key={`cell-${index}`}
            aria-hidden
            className={BLANK_HIDDEN_CLASS}
            data-status="blank"
          >
            {cell.char}
          </span>,
        );
        return;
      }
      parts.push(
        <span
          key={`cell-${index}`}
          className={cn(CELL_CLASS[cell.status], BLANK_LINE_CLASS)}
          data-status={cell.status}
        >
          {cell.char}
        </span>,
      );
      return;
    }
    parts.push(
      <span key={`cell-${index}`} className={CELL_CLASS[cell.status]} data-status={cell.status}>
        {cell.char}
      </span>,
    );
  };
  // 조각이 빈칸에 걸치면 칸마다 그린다(빈칸 칸만 가리거나 밑줄을 긋는다)
  const touchesBlank = (from: number, length: number) => {
    for (let index = from; index < from + length; index++) {
      if (inBlank(ranges, index)) return true;
    }
    return false;
  };

  segments.forEach((segment, segmentIndex) => {
    const length = segment.target.length;
    if (length === 0) {
      const passed = typedCount > 0 && typedCount >= offset;
      parts.push(
        <span key={`skip-${segmentIndex}`} className={passed ? 'text-primary' : 'text-tertiary'}>
          {segment.text}
        </span>,
      );
      return;
    }
    const segmentCells = cells.slice(offset, offset + length);
    const untouched = segmentCells.every((cell) => cell.status === 'yet');
    // 다 맞게 친 조각은 원문 글자로 보인다(" / "의 /, "…"처럼 칸과 모양이 다른 글자)
    const allOk = segmentCells.every((cell) => cell.status === 'ok');
    if (touchesBlank(offset, length) && !allOk) {
      for (let index = offset; index < offset + length; index++) pushCell(index);
    } else if (allOk) {
      parts.push(
        <span
          key={`text-${segmentIndex}`}
          className={cn(CELL_CLASS.ok, touchesBlank(offset, length) && BLANK_LINE_CLASS)}
          data-status="ok"
        >
          {segment.text}
        </span>,
      );
    } else if (untouched) {
      if (offset === typedCount) parts.push(<Caret key="caret" />);
      parts.push(
        <span key={`text-${segmentIndex}`} className="text-tertiary">
          {segment.text}
        </span>,
      );
    } else {
      for (let index = offset; index < offset + length; index++) pushCell(index);
    }
    offset += length;
  });
  for (let index = offset; index < cells.length; index++) pushCell(index);
  if (typedCount >= cells.length) parts.push(<Caret key="caret" />);

  return (
    <p ref={scrollIntoViewOnMount} className="whitespace-pre-wrap break-keep">
      {parts}
    </p>
  );
};
