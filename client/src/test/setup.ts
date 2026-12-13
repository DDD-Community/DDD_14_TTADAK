import '@testing-library/jest-dom/vitest';
import { cleanup } from '@testing-library/react';
import { afterAll, afterEach, beforeAll } from 'vitest';

import { MockIntersectionObserver } from '@/test/intersection-observer';
import { server } from '@/test/server';

// jsdom에는 <dialog>의 showModal·close가 없다. 브라우저처럼 open 속성과 close 이벤트, ESC 닫기만 흉내 낸다.
if (typeof HTMLDialogElement.prototype.showModal !== 'function') {
  HTMLDialogElement.prototype.showModal = function showModal(this: HTMLDialogElement) {
    this.setAttribute('open', '');
    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key !== 'Escape') return;
      if (this.dispatchEvent(new Event('cancel', { cancelable: true }))) this.close();
    };
    this.addEventListener('keydown', onKeyDown);
    this.addEventListener('close', () => this.removeEventListener('keydown', onKeyDown), {
      once: true,
    });
    this.querySelector<HTMLElement>('button, input, [tabindex]')?.focus();
  };
  HTMLDialogElement.prototype.close = function close(this: HTMLDialogElement) {
    if (!this.hasAttribute('open')) return;
    this.removeAttribute('open');
    this.dispatchEvent(new Event('close'));
  };
}

// jsdom에는 IntersectionObserver가 없다. 무한 스크롤 감지를 테스트할 수 있게 mock을 둔다(`intersect()`로 보이게 한다).
window.IntersectionObserver = MockIntersectionObserver;

// jsdom은 scrollTo를 구현하지 않는다. TanStack Router의 scrollRestoration이 부르므로 빈 함수로 둔다.
window.scrollTo = () => {};

// jsdom은 scrollIntoView도 구현하지 않는다. 직접 내용 수정하기의 회차 목록이 부른다.
Element.prototype.scrollIntoView = () => {};

// 핸들러가 없는 요청은 실패시킨다. 실제 네트워크로 새는 테스트를 막는다.
beforeAll(() => server.listen({ onUnhandledFrame: 'error' }));
afterEach(() => {
  server.resetHandlers();
  cleanup();
});
afterAll(() => server.close());
