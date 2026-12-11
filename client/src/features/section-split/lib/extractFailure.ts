import type { FailureReason } from '@/shared/api/generated/model';

type FailureMessage = { title: string; description: string };

// 위키 정책 "글 뽑기"(extract.md 2장)와 "파일"(files.md 4장)의 오류 문구.
const MESSAGES: Partial<Record<FailureReason, FailureMessage>> = {
  SCANNED_PDF: {
    title: '스캔한 PDF는 아직 올릴 수 없어요',
    description: '글자로 된 PDF를 올려 주세요.',
  },
  ENCRYPTED_PDF: { title: '암호가 걸린 PDF예요', description: '암호를 푼 뒤 다시 올려 주세요.' },
  ENCODING_FAILED: {
    title: '글자가 깨져서 읽지 못했어요',
    description: '다른 프로그램에서 PDF로 다시 저장해 올려 주세요.',
  },
  TOO_SHORT: { title: '글이 너무 짧아요', description: '30자 이상인 자료를 올려 주세요.' },
  TOO_LONG: {
    title: '글이 너무 길어요',
    description: '한 자료는 10만 자까지예요. 나눠서 올려 주세요.',
  },
};

const OTHER: FailureMessage = {
  title: '글자를 읽지 못했어요',
  description: '파일을 다시 올려 주세요.',
};

/** 글 뽑기에 실패한 자료의 안내 문구. 원문이 없어 다시 나누지 못하고 새로 올려야 한다. */
export const extractFailureMessage = (reason: FailureReason | null | undefined) =>
  (reason && MESSAGES[reason]) ?? OTHER;
