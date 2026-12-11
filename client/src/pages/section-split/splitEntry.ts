import type { SplitSource } from '@/features/section-split';

/**
 * 자료 넣기에서 회차 구분으로 넘길 때 history state에 싣는 값. 서버의 처리 상태 조회에는 파일 이름과
 * 글자 수가 없어서, 막 올린 경우에만 칩과 자리 카드 수에 쓴다. 내 자료에서 다시 들어오면 없다.
 */
export type SplitEntry = {
  source: SplitSource;
  /** 붙여넣은 글이면 글자 수를 안다. 파일은 글을 뽑기 전이라 모른다. */
  charCount?: number;
};

declare module '@tanstack/react-router' {
  interface HistoryState {
    splitEntry?: SplitEntry;
  }
}
