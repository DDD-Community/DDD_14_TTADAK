/** page(1부터)로 요청하고 hasNext로 답하는 목록 응답 */
export type PageResponse = {
  hasNext?: boolean;
};

/** 다음 페이지 번호. 마지막 페이지면 undefined라 useInfiniteQuery의 getNextPageParam에 그대로 쓴다. */
export const getNextPage = ({ hasNext }: PageResponse, _pages: unknown, pageParam: number) =>
  hasNext ? pageParam + 1 : undefined;
