import { describe, expect, it } from 'vitest';

import { cn } from '@/shared/lib/cn';

describe('cn', () => {
  it('조건부 className을 합친다', () => {
    expect(cn('px-2', { hidden: false, 'py-1': true }, undefined)).toBe('px-2 py-1');
  });

  it('충돌하는 Tailwind 클래스는 뒤쪽 값을 남긴다', () => {
    expect(cn('px-2', 'px-4')).toBe('px-4');
  });

  it('글자 크기 토큰과 글자색 토큰은 함께 남긴다', () => {
    expect(cn('text-heading-48', 'text-primary')).toBe('text-heading-48 text-primary');
    expect(cn('text-brand', 'text-caption-16')).toBe('text-brand text-caption-16');
    expect(cn('text-caption-18', 'text-gray-600')).toBe('text-caption-18 text-gray-600');
  });

  it('같은 종류의 토큰끼리는 뒤쪽 값을 남긴다', () => {
    expect(cn('text-heading-48', 'text-body-24')).toBe('text-body-24');
    expect(cn('text-primary', 'text-secondary')).toBe('text-secondary');
    expect(cn('rounded-button', 'rounded-box')).toBe('rounded-box');
  });
});
