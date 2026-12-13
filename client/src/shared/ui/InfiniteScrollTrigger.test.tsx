import { act, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';

import { InfiniteScrollTrigger } from '@/shared/ui/InfiniteScrollTrigger';
import { intersect, MockIntersectionObserver } from '@/test/intersection-observer';

describe('InfiniteScrollTrigger', () => {
  it('보이면 다음 페이지를 한 번 부른다', () => {
    const fetchNextPage = vi.fn();
    render(
      <InfiniteScrollTrigger
        hasNextPage
        isFetchingNextPage={false}
        fetchNextPage={fetchNextPage}
      />,
    );

    act(() => intersect());

    expect(fetchNextPage).toHaveBeenCalledTimes(1);
  });

  it('화면 밖이면 부르지 않는다', () => {
    const fetchNextPage = vi.fn();
    render(
      <InfiniteScrollTrigger
        hasNextPage
        isFetchingNextPage={false}
        fetchNextPage={fetchNextPage}
      />,
    );

    act(() => intersect(false));

    expect(fetchNextPage).not.toHaveBeenCalled();
  });

  it('받는 중에는 부르지 않고 로딩을 보여 준다', () => {
    const fetchNextPage = vi.fn();
    render(<InfiniteScrollTrigger hasNextPage isFetchingNextPage fetchNextPage={fetchNextPage} />);

    act(() => intersect());

    expect(fetchNextPage).not.toHaveBeenCalled();
    expect(screen.getByRole('status')).toHaveTextContent('더 불러오는 중…');
  });

  it('다음 페이지가 없으면 아무것도 그리지 않고 관찰도 하지 않는다', () => {
    const fetchNextPage = vi.fn();
    const { container } = render(
      <InfiniteScrollTrigger
        hasNextPage={false}
        isFetchingNextPage={false}
        fetchNextPage={fetchNextPage}
      />,
    );

    act(() => intersect());

    expect(container).toBeEmptyDOMElement();
    expect(fetchNextPage).not.toHaveBeenCalled();
  });

  it('받기가 끝나고 아직 보이면 다시 관찰을 시작한다', () => {
    const fetchNextPage = vi.fn();
    const { rerender } = render(
      <InfiniteScrollTrigger hasNextPage isFetchingNextPage fetchNextPage={fetchNextPage} />,
    );
    expect(MockIntersectionObserver.instances.size).toBe(0);

    rerender(
      <InfiniteScrollTrigger
        hasNextPage
        isFetchingNextPage={false}
        fetchNextPage={fetchNextPage}
      />,
    );
    act(() => intersect());

    expect(fetchNextPage).toHaveBeenCalledTimes(1);
  });

  it('rootMargin을 IntersectionObserver에 넘긴다', () => {
    render(
      <InfiniteScrollTrigger
        hasNextPage
        isFetchingNextPage={false}
        fetchNextPage={() => {}}
        rootMargin="400px"
      />,
    );

    expect([...MockIntersectionObserver.instances].map((o) => o.rootMargin)).toEqual(['400px']);
  });

  it('다음 페이지 받기가 실패하면 관찰을 멈추고, 다시 시도로만 부른다', async () => {
    const user = userEvent.setup();
    const fetchNextPage = vi.fn();
    render(
      <InfiniteScrollTrigger
        hasNextPage
        isFetchingNextPage={false}
        isFetchNextPageError
        fetchNextPage={fetchNextPage}
      />,
    );

    act(() => intersect());
    expect(fetchNextPage).not.toHaveBeenCalled();

    await user.click(screen.getByRole('button', { name: '다시 시도' }));
    expect(fetchNextPage).toHaveBeenCalledTimes(1);
  });
});
