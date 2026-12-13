import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';

import { LoadingIndicator } from '@/shared/ui/LoadingIndicator';
import { ProgressBar } from '@/shared/ui/ProgressBar';

describe('ProgressBar', () => {
  it('진행 값을 progressbar로 알린다', () => {
    render(<ProgressBar label="파일 올리는 중" value={40} />);

    const bar = screen.getByRole('progressbar', { name: '파일 올리는 중' });
    expect(bar).toHaveAttribute('aria-valuenow', '40');
    expect(bar).toHaveAttribute('aria-valuemax', '100');
  });

  it('범위를 벗어난 값은 0과 max 사이로 맞춘다', () => {
    render(<ProgressBar label="진행" value={150} max={120} />);

    expect(screen.getByRole('progressbar')).toHaveAttribute('aria-valuenow', '120');
  });
});

describe('LoadingIndicator', () => {
  it('불러오는 중임을 status로 알린다', () => {
    render(<LoadingIndicator label="파일을 확인하는 중" />);

    // status는 내용으로 이름을 얻지 않는 역할이라, 스크린리더가 읽을 문구가 안에 있는지 본다.
    expect(screen.getByRole('status')).toHaveTextContent('파일을 확인하는 중');
  });
});
