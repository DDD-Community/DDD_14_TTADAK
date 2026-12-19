import type { FileCheckError } from '@/features/upload/lib/checkFiles';
import type { FailureReason } from '@/shared/api/generated/model/failureReason';

/**
 * 글 뽑기 실패를 자료 넣기 오류(2.2.2)로 바꾼다. 회차 나누기 실패(`SPLIT_FAILED`)나 이유가 없으면 undefined다.
 * 서버는 이 자료를 다시 나누지 않는다(409 MATERIAL_NOT_SPLITTABLE). 문구는 위키 policy/extract 2장·policy/files 4.1.
 * 실패한 파일 이름(`failedFileName`)은 UPL-21 결정 대기라 붙이지 않는다.
 */
export const extractFailureError = (
  reason: FailureReason | null | undefined,
): FileCheckError | undefined => {
  switch (reason) {
    case 'SCANNED_PDF':
      return { kind: 'scanned' };
    case 'ENCRYPTED_PDF':
      return { kind: 'encrypted' };
    case 'TOO_SHORT':
      return { kind: 'short' };
    // 2,000쪽을 넘거나 풀면 너무 큰 PDF·docx도 한 자료로 받을 수 없는 분량이다.
    case 'TOO_LONG':
    case 'CONTENT_TOO_LARGE':
      return { kind: 'long' };
    // 손상된 파일과 깨진 글자를 서버가 같은 이유로 주어 "그 밖의 실패" 문구를 쓴다.
    case 'ENCODING_FAILED':
    case 'EXTRACTION_FAILED':
      return { kind: 'unreadable' };
    default:
      return undefined;
  }
};
