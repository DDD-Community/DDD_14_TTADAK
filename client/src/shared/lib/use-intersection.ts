import { useEffect, useEffectEvent, useState } from 'react';

export type UseIntersectionOptions = {
  /** 화면 가장자리에서 이만큼 떨어져 있어도 보인 것으로 친다. CSS margin 문법 ('200px') */
  rootMargin?: string;
  /** false면 관찰하지 않는다. true로 돌아오면 새로 관찰해 그때 보이고 있는지도 알린다. */
  enabled?: boolean;
};

/**
 * 요소가 화면(viewport)에 들어오면 `onIntersect`를 부른다.
 * 돌려받은 ref 콜백을 관찰할 요소의 `ref`에 넣는다.
 */
export const useIntersection = <T extends Element>(
  onIntersect: () => void,
  { rootMargin = '0px', enabled = true }: UseIntersectionOptions = {},
) => {
  const [node, setNode] = useState<T | null>(null);
  const handleIntersect = useEffectEvent(onIntersect);

  useEffect(() => {
    if (!node || !enabled) return undefined;
    const observer = new IntersectionObserver(
      (entries) => {
        if (entries.some((entry) => entry.isIntersecting)) handleIntersect();
      },
      { rootMargin },
    );
    observer.observe(node);
    return () => observer.disconnect();
  }, [node, rootMargin, enabled]);

  return setNode;
};
