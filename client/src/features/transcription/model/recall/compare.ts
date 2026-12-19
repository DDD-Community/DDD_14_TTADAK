/**
 * 백지 비교(위키 LOG-1006–1008). 문장마다 원문 어절과 쓴 어절을 묶음으로 나눠 비용 합이 가장 작은 나눔을 고른다.
 *
 * | 묶음          | 원문 : 쓴 글          | 비용                       |
 * | ------------- | --------------------- | -------------------------- |
 * | 같음          | 1 : 1                 | 0                          |
 * | 표기 다름     | 1 : 1                 | 0 (부호 빼고 소문자로 같음) |
 * | 띄어쓰기 다름 | 1 : 2–3, 2–3 : 1      | 0 (붙이면 같음)            |
 * | 다름          | 1 : 1                 | 0.5–1 (글자가 겹칠수록 작게) |
 * | 빠짐 / 더함   | 1 : 0 / 0 : 1         | 1                          |
 *
 * 다름·빠짐만 "다른 어절"로 센다(LOG-1007). 원문 어절이 모두 빠짐인 문장은 안 쓴 문장으로 따로 센다(LOG-1008).
 * 브라우저에서만 계산하고 저장하지 않는다. 같은 글이면 늘 같은 결과다(LOG-1005).
 */

export type OriginalKind = 'same' | 'form' | 'spacing' | 'diff' | 'missing';
export type WrittenKind = 'same' | 'form' | 'spacing' | 'diff' | 'extra';
export type RecallToken<K> = { text: string; kind: K };
/** 오답 노트 한 줄. 빠뜨린 어절은 `written`이 null이다 */
export type RecallNote = { written: string | null; original: string };

export type SentenceComparison = {
  original: RecallToken<OriginalKind>[];
  written: RecallToken<WrittenKind>[];
  notes: RecallNote[];
  /** 원문 어절이 모두 빠짐(안 쓴 문장) */
  skipped: boolean;
};

const words = (text: string) => text.normalize('NFC').trim().split(/\s+/u).filter(Boolean);

// 표기 다름: 부호·기호를 빼고 소문자로 맞춘다
const plain = (word: string) => word.replace(/[\p{P}\p{S}]/gu, '').toLowerCase();

// 다름 비용: 같은 글자가 많이 겹칠수록 0.5에 가깝다
const diffCost = (a: string, b: string) => {
  const left = Array.from(plain(a));
  const right = Array.from(plain(b));
  const pool = new Map<string, number>();
  for (const char of right) pool.set(char, (pool.get(char) ?? 0) + 1);
  let common = 0;
  for (const char of left) {
    const count = pool.get(char) ?? 0;
    if (count > 0) {
      common += 1;
      pool.set(char, count - 1);
    }
  }
  const longest = Math.max(left.length, right.length, 1);
  return 1 - 0.5 * (common / longest);
};

type Step =
  | { type: 'pair'; kind: 'same' | 'form' | 'diff' }
  | { type: 'split'; originals: number; writtens: number }
  | { type: 'missing' }
  | { type: 'extra' };

const MAX_SPLIT = 3;

export function compareSentence(text: string, written: string): SentenceComparison {
  const original = words(text);
  const typed = words(written);
  const rows = original.length;
  const cols = typed.length;
  // cost[i][j]: 원문 앞 i개와 쓴 글 앞 j개를 나눈 가장 작은 비용
  const cost = Array.from({ length: rows + 1 }, () => Array<number>(cols + 1).fill(Infinity));
  const step: (Step | null)[][] = Array.from({ length: rows + 1 }, () =>
    Array<Step | null>(cols + 1).fill(null),
  );
  cost[0][0] = 0;
  const relax = (i: number, j: number, value: number, move: Step) => {
    // 같은 비용이면 먼저 넣은 쪽(같음·표기·띄어쓰기 → 다름 → 빠짐·더함)을 둔다
    if (value < cost[i][j] - 1e-9) {
      cost[i][j] = value;
      step[i][j] = move;
    }
  };
  for (let i = 0; i <= rows; i++) {
    for (let j = 0; j <= cols; j++) {
      if (i > 0 && j > 0) {
        const a = original[i - 1];
        const b = typed[j - 1];
        if (a === b) relax(i, j, cost[i - 1][j - 1], { type: 'pair', kind: 'same' });
        else if (plain(a) === plain(b) && plain(a) !== '')
          relax(i, j, cost[i - 1][j - 1], { type: 'pair', kind: 'form' });
        for (let k = 2; k <= MAX_SPLIT; k++) {
          if (j >= k && plain(a) !== '' && plain(a) === plain(typed.slice(j - k, j).join('')))
            relax(i, j, cost[i - 1][j - k], { type: 'split', originals: 1, writtens: k });
          if (i >= k && plain(b) !== '' && plain(b) === plain(original.slice(i - k, i).join('')))
            relax(i, j, cost[i - k][j - 1], { type: 'split', originals: k, writtens: 1 });
        }
        relax(i, j, cost[i - 1][j - 1] + diffCost(a, b), { type: 'pair', kind: 'diff' });
      }
      if (i > 0) relax(i, j, cost[i - 1][j] + 1, { type: 'missing' });
      if (j > 0) relax(i, j, cost[i][j - 1] + 1, { type: 'extra' });
    }
  }

  const originalTokens: RecallToken<OriginalKind>[] = [];
  const writtenTokens: RecallToken<WrittenKind>[] = [];
  const notes: RecallNote[] = [];
  let i = rows;
  let j = cols;
  while (i > 0 || j > 0) {
    const move = step[i][j];
    if (!move) break;
    if (move.type === 'pair') {
      originalTokens.push({ text: original[i - 1], kind: move.kind });
      writtenTokens.push({ text: typed[j - 1], kind: move.kind });
      if (move.kind === 'diff') notes.push({ written: typed[j - 1], original: original[i - 1] });
      i -= 1;
      j -= 1;
    } else if (move.type === 'split') {
      for (let k = 0; k < move.originals; k++)
        originalTokens.push({ text: original[i - 1 - k], kind: 'spacing' });
      for (let k = 0; k < move.writtens; k++)
        writtenTokens.push({ text: typed[j - 1 - k], kind: 'spacing' });
      i -= move.originals;
      j -= move.writtens;
    } else if (move.type === 'missing') {
      originalTokens.push({ text: original[i - 1], kind: 'missing' });
      notes.push({ written: null, original: original[i - 1] });
      i -= 1;
    } else {
      writtenTokens.push({ text: typed[j - 1], kind: 'extra' });
      j -= 1;
    }
  }
  originalTokens.reverse();
  writtenTokens.reverse();
  notes.reverse();
  const skipped =
    originalTokens.length > 0 && originalTokens.every((token) => token.kind === 'missing');
  return { original: originalTokens, written: writtenTokens, notes: skipped ? [] : notes, skipped };
}

export type RecallComparison = {
  sentences: SentenceComparison[];
  /** 쓴 문장의 다름·빠짐 어절 수 */
  wrongCount: number;
  /** 안 쓴 문장 수 */
  skippedCount: number;
  notes: RecallNote[];
};

export function compareRecall(sentences: { text: string; written: string }[]): RecallComparison {
  const compared = sentences.map(({ text, written }) => compareSentence(text, written));
  const notes = compared.flatMap((sentence) => sentence.notes);
  return {
    sentences: compared,
    wrongCount: notes.length,
    skippedCount: compared.filter((sentence) => sentence.skipped).length,
    notes,
  };
}
