export type CellStatus = 'ok' | 'bad' | 'comp' | 'yet' | 'over';

/** 칸 하나. `char`는 친 칸이면 친 글자, 아직 치지 않은 칸이면 칠 글 글자다. */
export type Cell = { index: number; char: string; status: CellStatus };

/**
 * 칠 글과 친 글을 같은 자리끼리 비교해 칸 상태를 낸다(LOG-705·706).
 * 두 글은 `toTarget`·`normalizeTyped`를 거쳐 칠 수 있는 글자만 남아, 길이를 UTF-16 단위로 세도 된다.
 */
export function judge(target: string, typed: string, composing: boolean): Cell[] {
  const composingIndex = composing && typed.length > 0 ? typed.length - 1 : -1;
  const length = Math.max(target.length, typed.length);
  const cells: Cell[] = [];
  for (let index = 0; index < length; index++) {
    if (index >= typed.length) {
      cells.push({ index, char: target[index], status: 'yet' });
    } else if (index >= target.length) {
      cells.push({ index, char: typed[index], status: 'over' });
    } else if (index === composingIndex) {
      cells.push({ index, char: typed[index], status: 'comp' });
    } else {
      cells.push({
        index,
        char: typed[index],
        status: typed[index] === target[index] ? 'ok' : 'bad',
      });
    }
  }
  return cells;
}

/** 친 글이 칠 글과 똑같으면 일치다. 마지막 글자가 조합 중이어도 같다(LOG-707). */
export function isMatch(target: string, typed: string): boolean {
  return target !== '' && typed === target;
}
