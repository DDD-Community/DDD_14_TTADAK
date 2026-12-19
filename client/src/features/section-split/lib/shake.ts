/**
 * 빈 제목으로 저장하려 할 때 칸을 좌우로 흔든다. Figma 3.2.5 "제목 입력"(1445:25472)의 움직임:
 * x 0 → -4 → 4 → -3 → 3 → -1.5 → 1 → 0px, 0.4초, ease-in-out. 프로토타입은 3초마다 반복하지만
 * 저장을 누를 때마다 한 번씩 흔든다. 움직임 줄이기 설정이면 흔들지 않는다.
 */
const SHAKE_X = [0, -4, 4, -3, 3, -1.5, 1, 0];

export const shake = (element: HTMLElement | null) => {
  if (!element || typeof element.animate !== 'function') return;
  if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;
  element.animate(
    SHAKE_X.map((x) => ({ transform: `translateX(${x}px)` })),
    { duration: 400, easing: 'ease-in-out' },
  );
};
