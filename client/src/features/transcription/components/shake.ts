const prefersReducedMotion = () =>
  typeof window.matchMedia === 'function' &&
  window.matchMedia('(prefers-reduced-motion: reduce)').matches;

/**
 * 흔들림(TRN-07). 좌우로 짧게 세 번. 동작 줄이기를 켜면 흔들지 않는다.
 * TODO: 처음 안내 작업(tutorial-preview plan)이 끝나면 `TracePlayer`의 같은 함수를 이것으로 바꾼다.
 */
export function shake(element: HTMLElement | null) {
  if (!element || prefersReducedMotion() || typeof element.animate !== 'function') return;
  element.animate(
    [
      { transform: 'translateX(0)' },
      { transform: 'translateX(-8px)' },
      { transform: 'translateX(8px)' },
      { transform: 'translateX(-4px)' },
      { transform: 'translateX(0)' },
    ],
    { duration: 300, easing: 'ease-out' },
  );
}
