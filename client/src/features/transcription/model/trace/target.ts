const KEYBOARD_EQUIVALENT: Record<string, string> = {
  '“': '"',
  '”': '"',
  '„': '"',
  '″': '"',
  '‘': "'",
  '’': "'",
  '‚': "'",
  '′': "'",
  '–': '-',
  '—': '-',
  '−': '-',
  '‐': '-',
  '…': '...',
  '～': '~',
  '〜': '~',
  '×': 'x',
  '÷': '/',
  '₩': '\\',
};

const SUPERSCRIPT_DIGITS = '¹²³';
const COMBINING_MARKS = /[̀-ͯ]/g;
// "(葉綠體)"처럼 한자만 든 괄호는 괄호까지 치지 않는다(LOG-703)
const HANJA_ONLY_PARENS = /\(\s*[㐀-䶿一-鿿]+\s*\)/g;
const CELL_BOUNDARY = / \/ /g;
const MULTIPLE_SPACES = / {2,}/g;

function isNfkcFoldable(codePoint: number, char: string): boolean {
  return (
    (codePoint >= 0x2070 && codePoint <= 0x209f) || // 위·아래 첨자 숫자
    SUPERSCRIPT_DIGITS.includes(char) ||
    (codePoint >= 0x2160 && codePoint <= 0x217f) || // 로마 숫자
    (codePoint >= 0x3380 && codePoint <= 0x33ff) // 단위 문자
  );
}

function toKeyboard(char: string): string {
  const mapped = KEYBOARD_EQUIVALENT[char];
  if (mapped !== undefined) return mapped;
  const codePoint = char.codePointAt(0) ?? 0;
  if (isNfkcFoldable(codePoint, char)) return char.normalize('NFKC');
  if (codePoint >= 0xc0 && codePoint <= 0x24f) {
    return char.normalize('NFD').replace(COMBINING_MARKS, '');
  }
  return char;
}

// 영문 자판 글자, 한글 음절, 한글 자모만 칠 수 있다. 옛 글자(ㆍ 등)는 범위 밖이다
function isTypable(char: string): boolean {
  return /^[\x20-\x7e가-힣ㄱ-ㅣ]$/.test(char);
}

function keepTypable(text: string): string {
  let out = '';
  for (const char of text) {
    for (const key of toKeyboard(char)) {
      if (isTypable(key)) out += key;
    }
  }
  return out;
}

/** 원문 문장에서 사용자가 실제로 쳐야 하는 글자열(칠 글)을 만든다. 칠 것이 없으면 빈 문자열이다. */
export function toTarget(text: string): string {
  const withoutSkipped = text.replace(HANJA_ONLY_PARENS, '').replace(CELL_BOUNDARY, ' ');
  return keepTypable(withoutSkipped).replace(MULTIPLE_SPACES, ' ').trim();
}

/** 원문 조각과 그 조각이 칠 글에서 차지하는 글자. 치지 않는 조각(한자·기호 등)은 `target`이 빈 문자열이다 */
export type TargetSegment = { text: string; target: string };

const SKIPPED_OR_BOUNDARY = new RegExp(`${HANJA_ONLY_PARENS.source}|${CELL_BOUNDARY.source}`, 'g');

/**
 * 원문을 조각으로 나눠 조각마다 칠 글의 어느 글자가 되는지 낸다. 화면이 원문을 그대로 보이면서
 * 칸 상태를 칠하는 데 쓴다(LOG-702). 조각의 `target`을 이으면 `toTarget(text)`와 같다.
 * 같지 않은 드문 원문이면 문장 전체를 한 조각으로 낸다.
 */
export function toTargetSegments(text: string): TargetSegment[] {
  const pieces: TargetSegment[] = [];
  let last = 0;
  for (const match of text.matchAll(SKIPPED_OR_BOUNDARY)) {
    for (const char of text.slice(last, match.index))
      pieces.push({ text: char, target: keepTypable(char) });
    // 칸 경계는 공백 하나, 한자만 든 괄호는 치지 않는다
    pieces.push({ text: match[0], target: match[0].includes('/') ? ' ' : '' });
    last = match.index + match[0].length;
  }
  for (const char of text.slice(last)) pieces.push({ text: char, target: keepTypable(char) });

  // 겹친 공백을 하나로, 맨 앞 공백을 지운다(toTarget과 같은 차례)
  let previous = '';
  for (const piece of pieces) {
    let kept = '';
    for (const key of piece.target) {
      if (key === ' ' && (previous === ' ' || previous === '')) continue;
      kept += key;
      previous = key;
    }
    piece.target = kept;
  }
  // 맨 끝 공백을 지운다
  for (let index = pieces.length - 1; index >= 0; index--) {
    const trimmed = pieces[index].target.replace(/ +$/, '');
    const hadText = pieces[index].target !== '';
    pieces[index].target = trimmed;
    if (hadText && trimmed !== '') break;
  }

  const joined = pieces.map((piece) => piece.target).join('');
  return joined === toTarget(text) ? pieces : [{ text, target: toTarget(text) }];
}

/** 친 글을 칠 글과 같은 방법으로 정리한다. 끝 공백은 아직 치는 중일 수 있어 남긴다. */
export function normalizeTyped(raw: string): string {
  return keepTypable(raw).replace(MULTIPLE_SPACES, ' ').replace(/^ /, '');
}
