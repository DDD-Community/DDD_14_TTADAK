import { afterEach, describe, expect, it } from 'vitest';

import { hasSeenTutorial, markTutorialSeen } from '@/shared/lib/tutorialSeen';

describe('tutorialSeen', () => {
  afterEach(() => window.localStorage.clear());

  it('닫았다고 남기기 전에는 보지 않은 것으로 본다', () => {
    expect(hasSeenTutorial('trace')).toBe(false);
    markTutorialSeen('trace');
    expect(hasSeenTutorial('trace')).toBe(true);
    expect(hasSeenTutorial('blanks')).toBe(false);
  });
});
