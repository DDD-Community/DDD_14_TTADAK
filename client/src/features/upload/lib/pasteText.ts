import { MAX_NAME_LENGTH } from '@/features/upload/lib/fileList';
import { countChars } from '@/shared/lib/charCount';

/** 한 자료의 최소·최대 글자 수(UPL-15). 서버도 같은 값으로 검사한다. */
export const MIN_TEXT_LENGTH = 30;
export const MAX_TEXT_LENGTH = 100_000;

export type PasteTextCheck = 'empty' | 'short' | 'long' | 'ok';

/** 붙여넣은 글의 글자 수 검사. 공백만 있으면 아직 넣지 않은 것으로 본다. */
export const checkPasteText = (text: string): PasteTextCheck => {
  if (text.trim() === '') return 'empty';
  const count = countChars(text);
  if (count < MIN_TEXT_LENGTH) return 'short';
  if (count > MAX_TEXT_LENGTH) return 'long';
  return 'ok';
};

/**
 * 붙여넣기 자료 이름 기본값(UPL-11, LOG-107): 글의 첫 줄 앞 30자.
 * 앞쪽 빈 줄은 건너뛰고 줄 앞뒤 공백은 지운다. 30자는 글자 수와 같게 문자 단위로 자른다.
 */
export const defaultPasteName = (text: string) => {
  const firstLine = text.split(/\r?\n/).find((line) => line.trim() !== '') ?? '';
  return Array.from(firstLine.trim().normalize('NFC')).slice(0, MAX_NAME_LENGTH).join('');
};
