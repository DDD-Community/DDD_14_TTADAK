/**
 * 빈칸 모양(Figma 0.2.2.2.2). 밑줄은 늘 긋고, 아직 치지 않은 칸은 글자를 투명하게 둬 원문 폭만 남긴다(LOG-808).
 * 투명 글자는 화면에 보이지 않고 낭독기에서 빠진다(aria-hidden). 폭을 맞추느라 DOM에는 남는다
 */
export const BLANK_LINE_CLASS = 'underline decoration-2 underline-offset-6';
export const BLANK_HIDDEN_CLASS = `${BLANK_LINE_CLASS} select-none text-transparent decoration-(--text-color-tertiary)`;
