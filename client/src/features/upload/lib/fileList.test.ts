import { describe, expect, it } from 'vitest';

import {
  MAX_NAME_LENGTH,
  defaultMaterialName,
  fileTypeLabel,
  formatFileSize,
  sortByName,
} from '@/features/upload/lib/fileList';

const file = (name: string, size = 1) => new File(['x'.repeat(size)], name);

describe('sortByName', () => {
  it('파일 이름의 자연 정렬 순서로 둔다(2주차가 10주차보다 앞)', () => {
    const files = [file('한국사_10주차.pdf'), file('한국사_2주차.pdf'), file('한국사_1주차.pdf')];

    expect(sortByName(files).map((f) => f.name)).toEqual([
      '한국사_1주차.pdf',
      '한국사_2주차.pdf',
      '한국사_10주차.pdf',
    ]);
  });

  it('받은 배열은 바꾸지 않는다', () => {
    const files = [file('b.pdf'), file('a.pdf')];

    sortByName(files);

    expect(files.map((f) => f.name)).toEqual(['b.pdf', 'a.pdf']);
  });
});

describe('defaultMaterialName', () => {
  it('파일이 없으면 빈 문자열이다', () => {
    expect(defaultMaterialName([])).toBe('');
  });

  it('파일 하나면 확장자를 뺀 파일 이름이다', () => {
    expect(defaultMaterialName([file('한국사_1주차.pdf')])).toBe('한국사_1주차');
  });

  it('여러 개면 "첫 파일 이름 외 n개"다', () => {
    const files = [file('한국사_1주차.pdf'), file('한국사_2주차.pdf'), file('한국사_3주차.pdf')];

    expect(defaultMaterialName(files)).toBe('한국사_1주차 외 2개');
  });

  it('확장자가 없는 이름은 그대로 쓴다', () => {
    expect(defaultMaterialName([file('메모')])).toBe('메모');
  });

  it(`기본 이름이 ${MAX_NAME_LENGTH}자를 넘으면 ${MAX_NAME_LENGTH}자에서 자른다`, () => {
    const long = 'a'.repeat(40);

    expect(defaultMaterialName([file(`${long}.pdf`)])).toBe('a'.repeat(30));
    expect(defaultMaterialName([file(`${'a'.repeat(30)}.pdf`)])).toBe('a'.repeat(30));
    expect(defaultMaterialName([file(`${long}.pdf`), file('b.pdf')])).toHaveLength(30);
  });
});

describe('formatFileSize', () => {
  it('MB로 소수 한 자리까지 쓴다', () => {
    expect(formatFileSize(1.7 * 1024 * 1024)).toBe('1.7MB');
    expect(formatFileSize(20 * 1024 * 1024)).toBe('20.0MB');
  });

  it('0.1MB보다 작아도 0.1MB로 쓴다', () => {
    expect(formatFileSize(1)).toBe('0.1MB');
  });
});

describe('fileTypeLabel', () => {
  it('확장자를 대문자로 쓴다', () => {
    expect(fileTypeLabel(file('a.pdf'))).toBe('PDF');
    expect(fileTypeLabel(file('a.Docx'))).toBe('DOCX');
    expect(fileTypeLabel(file('a.markdown'))).toBe('MD');
  });
});
