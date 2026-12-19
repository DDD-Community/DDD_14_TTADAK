import type { FailureReason } from '@/shared/api/generated/model/failureReason';

/**
 * 회차 구분 화면이 글 뽑기 실패를 알리며 자료 넣기로 돌려보낼 때 history state에 싣는 값.
 * 자료 넣기 화면이 이유별 오류 안내(위키 2.2.2)를 처음부터 보인다.
 */
export type UploadFailure = {
  reason: FailureReason;
  /** 붙여넣은 글이었으면 붙여넣기 탭에 보인다. 모르면(내 자료에서 들어옴) 파일 탭이다. */
  pasted: boolean;
};

declare module '@tanstack/react-router' {
  interface HistoryState {
    uploadFailure?: UploadFailure;
  }
}
