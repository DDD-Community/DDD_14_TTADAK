import { act, renderHook } from '@testing-library/react';
import { afterEach, describe, expect, it, vi } from 'vitest';

import {
  type ScreenTutorial,
  useScreenTutorial,
} from '@/features/transcription/hooks/useScreenTutorial';
import { markTutorialSeen } from '@/shared/lib/tutorialSeen';

const TUTORIAL: ScreenTutorial<null> = {
  label: '안내',
  actionLabel: '시작하기',
  actionTarget: 'footer',
  steps: [{ target: 'lines', title: '제목', description: '설명', placement: 'right' }],
  preview: null,
};

const setup = (onClosed = vi.fn()) => {
  const root = document.createElement('div');
  root.innerHTML = '<p data-tutorial="lines"></p><div data-tutorial="footer"></div>';
  const rootRef = { current: root };
  const hook = renderHook(() =>
    useScreenTutorial({ tutorial: TUTORIAL, tutorialId: 'test', rootRef, onClosed }),
  );
  return { root, hook, onClosed };
};

describe('useScreenTutorial', () => {
  afterEach(() => window.localStorage.clear());

  it('data-tutorial 이름을 범위 안의 요소로 바꿔 안내에 넘긴다', () => {
    const { root, hook } = setup();
    const { overlayProps } = hook.result.current;

    expect(overlayProps.open).toBe(true);
    expect(overlayProps.label).toBe('안내');
    expect(overlayProps.actionLabel).toBe('시작하기');
    expect(overlayProps.steps[0].target()).toBe(root.querySelector('[data-tutorial="lines"]'));
    expect(overlayProps.actionTarget?.()).toBe(root.querySelector('[data-tutorial="footer"]'));
  });

  it('닫으면 본 것으로 남기고 onClosed를 부른다', () => {
    const { hook, onClosed } = setup();

    act(() => hook.result.current.overlayProps.onClose());

    expect(hook.result.current.open).toBe(false);
    expect(window.localStorage.getItem('ttadak.tutorial-seen.test')).toBe('1');
    expect(onClosed).toHaveBeenCalledOnce();
  });

  it('본 적이 있으면 처음부터 닫혀 있다', () => {
    markTutorialSeen('test');

    expect(setup().hook.result.current.open).toBe(false);
  });
});
