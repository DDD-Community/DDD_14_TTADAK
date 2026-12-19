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

const INITIALS = 'ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ';

/**
 * 첫 자음(초성) 힌트. 한글 음절은 초성으로 바꾸고, 공백·부호·한글이 아닌 글자는 그대로 둔다.
 * 예: "부호화는 정보를" → "ㅂㅎㅎㄴ ㅈㅂㄹ", "일이다." → "ㅇㅇㄷ."
 */
export const initialConsonants = (text: string) =>
  Array.from(text.normalize('NFC'))
    .map((char) => {
      const code = char.codePointAt(0) ?? 0;
      if (code < HANGUL_START || code > HANGUL_END) return char;
      return INITIALS[Math.floor((code - HANGUL_START) / 588)];
    })
    .join('');
