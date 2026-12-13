/**
 * jsdom에는 IntersectionObserver가 없다. 테스트에서 화면에 보이는 것을 흉내 내는 mock.
 * `setup.ts`가 전역에 설치하고, 테스트는 `intersect()`로 관찰 중인 요소를 보이게 한다.
 */
export class MockIntersectionObserver implements IntersectionObserver {
  static readonly instances = new Set<MockIntersectionObserver>();

  readonly root = null;
  readonly rootMargin: string;
  readonly thresholds: readonly number[] = [0];
  readonly scrollMargin = '0px';
  readonly targets = new Set<Element>();
  private readonly callback: IntersectionObserverCallback;

  constructor(callback: IntersectionObserverCallback, options?: IntersectionObserverInit) {
    this.callback = callback;
    this.rootMargin = options?.rootMargin ?? '0px';
    MockIntersectionObserver.instances.add(this);
  }

  observe(target: Element) {
    this.targets.add(target);
  }

  unobserve(target: Element) {
    this.targets.delete(target);
  }

  disconnect() {
    this.targets.clear();
    MockIntersectionObserver.instances.delete(this);
  }

  takeRecords(): IntersectionObserverEntry[] {
    return [];
  }

  emit(isIntersecting: boolean) {
    const entries = [...this.targets].map((target): IntersectionObserverEntry => ({
      target,
      isIntersecting,
      intersectionRatio: isIntersecting ? 1 : 0,
      time: 0,
      boundingClientRect: target.getBoundingClientRect(),
      intersectionRect: target.getBoundingClientRect(),
      rootBounds: null,
    }));
    if (entries.length > 0) this.callback(entries, this);
  }
}

/** 지금 관찰 중인 모든 요소가 화면에 들어온(또는 나간) 것처럼 알린다. */
export const intersect = (isIntersecting = true) => {
  for (const observer of [...MockIntersectionObserver.instances]) observer.emit(isIntersecting);
};
