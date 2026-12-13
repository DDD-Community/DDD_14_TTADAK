import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';

import { MaterialSortMenu } from '@/pages/home/components/MaterialSortMenu';

describe('MaterialSortMenu', () => {
  it('지금 정렬을 보여 주고, 고른 정렬을 알린다', async () => {
    const user = userEvent.setup();
    const onChange = vi.fn();
    render(<MaterialSortMenu value="RECENTLY_STUDIED" onChange={onChange} />);

    await user.click(screen.getByRole('button', { name: '정렬: 최근 학습 순' }));
    expect(screen.getByRole('menuitemradio', { name: '최근 학습 순' })).toHaveAttribute(
      'aria-checked',
      'true',
    );
    await user.click(screen.getByRole('menuitemradio', { name: '이름 순' }));

    expect(onChange).toHaveBeenCalledWith('TITLE');
  });
});
