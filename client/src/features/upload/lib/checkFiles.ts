/** 한 자료에 넣을 수 있는 파일 수(LOG-103) */
export const MAX_FILES = 10;
/** 파일 하나와 자료 전체의 용량 한도, 20 × 1,024 × 1,024바이트(LOG-102) */
export const MAX_BYTES = 20 * 1024 * 1024;

/**
 * 검사에 걸린 까닭. 문구는 위키 "오류 문구"(policy/files#s4-1)를 따른다.
 * scanned부터는 올린 뒤 서버가 글을 뽑지 못한 까닭이다(extractFailureError).
 */
export type FileCheckErrorKind =
  | 'format'
  | 'ppt'
  | 'hwp'
  | 'doc'
  | 'image'
  | 'empty'
  | 'size'
  | 'count'
  | 'scanned'
  | 'encrypted'
  | 'short'
  | 'long'
  | 'unreadable';

export type FileCheckError = {
  kind: FileCheckErrorKind;
  /** 여러 파일 중 일부만 걸렸을 때 제목 앞에 붙일 파일 이름. 개수 초과는 파일마다 알리지 않아 비운다. */
  fileName?: string;
};

export type FileCheckResult = {
  accepted: File[];
  errors: FileCheckError[];
};

const ACCEPTED = new Set(['txt', 'md', 'markdown', 'docx', 'pdf']);
const REJECTED: Record<string, FileCheckErrorKind> = {
  ppt: 'ppt',
  pptx: 'ppt',
  key: 'ppt',
  hwp: 'hwp',
  hwpx: 'hwp',
  doc: 'doc',
  jpg: 'image',
  jpeg: 'image',
  png: 'image',
  gif: 'image',
  webp: 'image',
  bmp: 'image',
  heic: 'image',
  heif: 'image',
  tif: 'image',
  tiff: 'image',
};

const extensionOf = (name: string) => {
  const dot = name.lastIndexOf('.');
  return dot > 0 ? name.slice(dot + 1).toLowerCase() : '';
};

// 브라우저가 알려 주는 MIME은 운영체제마다 달라 확장자로만 고른다(LOG-101).
const formatError = (file: File): FileCheckErrorKind | undefined => {
  const extension = extensionOf(file.name);
  if (ACCEPTED.has(extension)) return undefined;
  return REJECTED[extension] ?? 'format';
};

const sameFile = (a: File, b: File) => a.name === b.name && a.size === b.size;

/**
 * 새로 고른 파일을 형식 → 빈 파일 → 용량 → 개수 순으로 검사한다(LOG-101–103).
 * 걸린 파일만 빼고 나머지는 통과시킨다(policy/files#s3-1). 이름과 크기가 같은 파일은 하나만 남긴다.
 * @param existing 이미 넣어 둔 파일. 개수와 용량을 합쳐 센다.
 */
export const checkFiles = (files: File[], existing: File[] = []): FileCheckResult => {
  const accepted: File[] = [];
  const errors: FileCheckError[] = [];
  // 한 파일만 골랐다면 어느 파일인지 말하지 않아도 안다(Figma 2.2.2 1234:21931).
  const named = existing.length + files.length > 1;
  const fail = (kind: FileCheckErrorKind, file: File) =>
    errors.push(named ? { kind, fileName: file.name } : { kind });

  let total = existing.reduce((sum, file) => sum + file.size, 0);
  let overCount = false;

  for (const file of files) {
    if ([...existing, ...accepted].some((kept) => sameFile(kept, file))) continue;

    const format = formatError(file);
    if (format) {
      fail(format, file);
      continue;
    }
    if (file.size === 0) {
      fail('empty', file);
      continue;
    }
    if (total + file.size > MAX_BYTES) {
      fail('size', file);
      continue;
    }
    // 11번째부터는 넣지 않고 한 번만 알린다(LOG-103, Figma 1234:22417).
    if (existing.length + accepted.length >= MAX_FILES) {
      overCount = true;
      continue;
    }
    total += file.size;
    accepted.push(file);
  }

  if (overCount) errors.push({ kind: 'count' });
  return { accepted, errors };
};
