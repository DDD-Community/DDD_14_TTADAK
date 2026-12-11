const isLineBreak = (char: string) => char === '\n' || char === '\r';

/**
 * 글자 수. 서버 `CharacterCount`와 같게 NFC로 합친 문자 하나를 한 글자로 세고,
 * 공백은 세고 줄바꿈은 세지 않는다. 화면이 보여 주는 글자 수와 서버의 검사가 어긋나지 않게 한다.
 */
export const countChars = (text: string) => {
  let count = 0;
  for (const char of text.normalize('NFC')) {
    if (!isLineBreak(char)) count += 1;
  }
  return count;
};

/** 글자 수 표시. "1,240자"처럼 세 자리마다 쉼표를 찍는다. */
export const formatCharCount = (count: number) => `${count.toLocaleString('ko-KR')}자`;
