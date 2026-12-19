import { render, screen, within } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';

import { TraceEnd } from '@/features/transcription/components/TraceEnd';

describe('TraceEnd', () => {
  it('기본은 따라 쓰기 완료다', () => {
    render(<TraceEnd sectionOrder={1} sectionTitle="기억의 3단계" writtenCharCount={10} />);

    expect(screen.getByRole('heading', { name: '따라 쓰기 단계를 마쳤어요' })).toHaveFocus();
    expect(screen.getByRole('button', { name: '빈칸 필사 시작하기' })).toBeDisabled();
    const steps = screen.getByRole('list', { name: '학습 단계' });
    expect(within(steps).getByText('빈칸')).toHaveAttribute('aria-current', 'step');
  });

  it('빈칸 완료는 백지가 지금 단계이고, 다음은 백지 필사다(Figma 0.2.2.2.10)', () => {
    const onStartNext = vi.fn();
    render(
      <TraceEnd
        step="blank"
        sectionOrder={1}
        sectionTitle="기억의 3단계"
        writtenCharCount={63}
        onStartNext={onStartNext}
      />,
    );

    expect(screen.getByRole('heading', { name: '빈칸 필사 단계를 마쳤어요' })).toBeVisible();
    const steps = screen.getByRole('list', { name: '학습 단계' });
    expect(within(steps).getByText('백지')).toHaveAttribute('aria-current', 'step');
    screen.getByRole('button', { name: '백지 필사 시작하기' }).click();
    expect(onStartNext).toHaveBeenCalledOnce();
  });
});
