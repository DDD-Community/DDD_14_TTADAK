import { toTarget, toTargetSegments } from '@/features/transcription/model/trace/target';

/** 원문의 빈칸 자리. `text.slice(start, end)`가 정답이다 */
export type SourceBlank = { start: number; end: number };

/** 칠 글의 칸 자리. 칸 `start`부터 `end` 앞까지가 빈칸이다 */
export type CellRange = { start: number; end: number };

/**
 * 원문의 빈칸 자리를 칠 글의 칸 자리로 바꾼다. 원문 조각(`toTargetSegments`)을 따라가며
 * 빈칸 앞 조각들의 칸 수로 시작을, 빈칸 끝까지의 칸 수로 끝을 센다.
 * 조각이 문장 전체 하나로 오는 드문 원문은 위치로 구하고(같은 말이 두 번 나와도 맞는 자리),
 * 그래도 맞지 않으면 정답이 보이지 않도록 문장 전체를 가린다.
 */
export function blankCells(text: string, blanks: SourceBlank[]): CellRange[] {
  if (blanks.length === 0) return [];
  const segments = toTargetSegments(text);
  const target = toTarget(text);
  if (segments.length === 1 && text.length > 1) {
    return blanks.map((blank) => byPosition(text, target, blank));
  }

  // 조각마다 원문 시작 자리와 칠 글 시작 칸
  const starts: { source: number; cell: number }[] = [];
  let source = 0;
  let cell = 0;
  for (const segment of segments) {
    starts.push({ source, cell });
    source += segment.text.length;
    cell += segment.target.length;
  }
  const cellAt = (sourceIndex: number) => {
    // sourceIndex에서 시작하거나 그 뒤에 시작하는 첫 조각의 칸. 없으면 끝
    const found = starts.find((start) => start.source >= sourceIndex);
    return found ? found.cell : cell;
  };
  return blanks.map(({ start, end }) => ({ start: cellAt(start), end: cellAt(end) }));
}

function byPosition(text: string, target: string, { start, end }: SourceBlank): CellRange {
  const answer = toTarget(text.slice(start, end));
  const cellEnd = toTarget(text.slice(0, end)).length;
  const cellStart = cellEnd - answer.length;
  if (cellStart >= 0 && target.slice(cellStart, cellEnd) === answer) {
    return { start: cellStart, end: cellEnd };
  }
  return { start: 0, end: target.length };
}

/** 칸이 빈칸 안에 있는지 */
export function inBlank(ranges: CellRange[], index: number): boolean {
  return ranges.some((range) => index >= range.start && index < range.end);
}

/** 칸이 빈칸의 첫 칸인지. 낭독기에 "빈칸"을 한 번만 읽히는 데 쓴다 */
export function isBlankStart(ranges: CellRange[], index: number): boolean {
  return ranges.some((range) => range.start === index && range.end > range.start);
}
