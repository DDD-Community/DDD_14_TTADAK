/** page(0부터)·totalPages로 답하는 목록 응답 */
export type PageResponse = {
  page?: number;
  totalPages?: number;
};

/** 다음 페이지 번호. 마지막 페이지면 undefined라 useInfiniteQuery의 getNextPageParam에 그대로 쓴다. */
export const getNextPage = ({ page, totalPages }: PageResponse) => {
  if (page === undefined || totalPages === undefined) return undefined;
  return page + 1 < totalPages ? page + 1 : undefined;
};
