const HANGUL_START = 0xac00;
const HANGUL_END = 0xd7a3;

/**
 * 목적격 조사(을/를). 마지막 글자가 받침 있는 한글이면 "을", 그 밖(받침 없음, 숫자·영문 등)이면 "를".
 * 예: "고려시대" → "를", "조선 후기" → "를", "근대사" → "를", "갑오개혁" → "을"
 */
export const objectParticle = (word: string) => {
  const last = word.trimEnd().at(-1);
  const code = last?.codePointAt(0);
  if (code === undefined || code < HANGUL_START || code > HANGUL_END) return '를';
  return (code - HANGUL_START) % 28 === 0 ? '를' : '을';
};
