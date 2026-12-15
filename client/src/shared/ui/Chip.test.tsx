import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';

import { Chip } from '@/shared/ui/Chip';

describe('Chip', () => {
  it('상태 이름이 있으면 스크린리더에 글자와 함께 읽힌다', () => {
    render(
      <ul>
        <li>
          <Chip tone="done" statusLabel="완료">
            따라쓰기
          </Chip>
        </li>
      </ul>,
    );

    expect(screen.getByRole('listitem')).toHaveTextContent('따라쓰기 완료');
  });

  it('상태 이름이 없으면 글자만 보인다', () => {
    render(<Chip>빈칸</Chip>);

    expect(screen.getByText('빈칸')).toHaveTextContent(/^빈칸$/);
  });
});
