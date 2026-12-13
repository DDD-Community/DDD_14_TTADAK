import { describe, expect, it } from 'vitest';

import { checkFiles, MAX_BYTES, MAX_FILES } from '@/features/upload/lib/checkFiles';

const MB = 1024 * 1024;

// 내용을 채우지 않고 size만 원하는 값으로 둔다.
const file = (name: string, size = 1 * MB) => {
  const created = new File(['x'], name);
  Object.defineProperty(created, 'size', { value: size });
  return created;
};

const pdfs = (count: number) => Array.from({ length: count }, (_, i) => file(`${i + 1}주차.pdf`));

describe('checkFiles', () => {
  it('txt·md·markdown·docx·pdf는 대소문자와 상관없이 통과한다', () => {
    const files = ['a.txt', 'b.md', 'c.markdown', 'd.docx', 'e.PDF'].map((name) => file(name));

    expect(checkFiles(files)).toEqual({ accepted: files, errors: [] });
  });

  it.each([
    ['발표.pptx', 'ppt'],
    ['발표.ppt', 'ppt'],
    ['발표.key', 'ppt'],
    ['과제.hwp', 'hwp'],
    ['과제.hwpx', 'hwp'],
    ['예전.doc', 'doc'],
    ['사진.jpg', 'image'],
    ['사진.HEIC', 'image'],
    ['표.xlsx', 'format'],
    ['확장자없음', 'format'],
  ])('%s는 받지 않고 %s 오류를 낸다', (name, kind) => {
    expect(checkFiles([file(name)])).toEqual({ accepted: [], errors: [{ kind }] });
  });

  it('0바이트 파일은 빈 파일로 본다', () => {
    expect(checkFiles([file('빈.txt', 0)]).errors).toEqual([{ kind: 'empty' }]);
  });

  it('파일 하나가 딱 20MB면 통과하고 1바이트라도 넘으면 걸린다', () => {
    expect(checkFiles([file('딱.pdf', MAX_BYTES)]).errors).toEqual([]);
    expect(checkFiles([file('넘침.pdf', MAX_BYTES + 1)]).errors).toEqual([{ kind: 'size' }]);
  });

  it('합계가 20MB를 넘게 하는 파일만 빼고 나머지는 통과시킨다', () => {
    const a = file('a.pdf', 12 * MB);
    const b = file('b.pdf', 8 * MB);
    const c = file('c.pdf', 1);

    expect(checkFiles([a, b, c])).toEqual({
      accepted: [a, b],
      errors: [{ kind: 'size', fileName: 'c.pdf' }],
    });
  });

  it('이미 넣은 파일의 용량도 합쳐 센다', () => {
    const result = checkFiles([file('새.pdf', 2 * MB)], [file('전.pdf', 19 * MB)]);

    expect(result.errors).toEqual([{ kind: 'size', fileName: '새.pdf' }]);
  });

  it('10개는 통과하고 11번째부터는 넣지 않고 한 번만 알린다', () => {
    expect(checkFiles(pdfs(MAX_FILES)).errors).toEqual([]);

    const result = checkFiles(pdfs(13));
    expect(result.accepted).toHaveLength(MAX_FILES);
    expect(result.errors).toEqual([{ kind: 'count' }]);
  });

  it('이미 넣은 파일과 합쳐 10개를 넘으면 넘친 파일을 넣지 않는다', () => {
    const result = checkFiles(
      pdfs(3),
      pdfs(9).map((f) => file(`전-${f.name}`)),
    );

    expect(result.accepted).toHaveLength(1);
    expect(result.errors).toEqual([{ kind: 'count' }]);
  });

  it('형식에 걸린 파일은 개수에 세지 않는다', () => {
    const result = checkFiles([...pdfs(MAX_FILES), file('발표.pptx')]);

    expect(result.accepted).toHaveLength(MAX_FILES);
    expect(result.errors).toEqual([{ kind: 'ppt', fileName: '발표.pptx' }]);
  });

  it('여러 파일 중 걸린 파일마다 이름을 붙여 알린다', () => {
    const ok = file('한국사_1주차.pdf');

    expect(checkFiles([ok, file('발표자료.pptx'), file('사진.png')])).toEqual({
      accepted: [ok],
      errors: [
        { kind: 'ppt', fileName: '발표자료.pptx' },
        { kind: 'image', fileName: '사진.png' },
      ],
    });
  });

  it('이름과 크기가 같은 파일은 하나만 남기고 알리지 않는다', () => {
    const kept = file('같음.pdf');

    expect(checkFiles([kept, file('같음.pdf')])).toEqual({ accepted: [kept], errors: [] });
    expect(checkFiles([file('같음.pdf')], [kept])).toEqual({ accepted: [], errors: [] });
  });
});
