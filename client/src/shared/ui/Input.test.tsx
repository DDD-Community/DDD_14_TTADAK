import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { useState } from 'react';
import { describe, expect, it } from 'vitest';

import { Input } from '@/shared/ui/Input';

describe('Input', () => {
  it('label로 입력 칸을 찾을 수 있다', () => {
    render(<Input label="닉네임" />);

    expect(screen.getByLabelText('닉네임')).toBeInTheDocument();
  });

  it('오류 문구가 있으면 오류 상태로 알리고 문구를 입력 칸 설명으로 읽는다', () => {
    render(<Input label="닉네임" helperText="2~10자" error="이미 쓰는 닉네임이에요" />);
    const input = screen.getByLabelText('닉네임');

    expect(input).toHaveAttribute('aria-invalid', 'true');
    expect(input).toHaveAccessibleDescription('이미 쓰는 닉네임이에요');
    expect(screen.queryByText('2~10자')).not.toBeInTheDocument();
  });

  it('오류가 없으면 도움말을 설명으로 읽는다', () => {
    render(<Input label="닉네임" helperText="2~10자" />);
    const input = screen.getByLabelText('닉네임');

    expect(input).not.toHaveAttribute('aria-invalid');
    expect(input).toHaveAccessibleDescription('2~10자');
  });

  it('밖에서 넘긴 aria-describedby와 오류 문구를 함께 읽는다', () => {
    render(
      <>
        <p id="extra">닉네임 규칙</p>
        <Input label="닉네임" aria-describedby="extra" error="이미 쓰는 닉네임이에요" />
      </>,
    );

    expect(screen.getByLabelText('닉네임')).toHaveAccessibleDescription(
      '닉네임 규칙 이미 쓰는 닉네임이에요',
    );
  });

  it('비제어로 쓸 때 입력한 글자 수를 n/max로 보여 준다', async () => {
    render(<Input label="제목" maxLength={30} showCount defaultValue="선사" />);

    expect(screen.getByText('2/30')).toBeInTheDocument();
    await userEvent.type(screen.getByLabelText('제목'), ' 시대');

    expect(screen.getByText('5/30')).toBeInTheDocument();
  });

  it('제어로 쓸 때 value 길이를 n/max로 보여 준다', async () => {
    const Controlled = () => {
      const [value, setValue] = useState('');
      return (
        <Input
          label="닉네임"
          maxLength={10}
          showCount
          value={value}
          onChange={(e) => setValue(e.target.value)}
        />
      );
    };
    render(<Controlled />);

    await userEvent.type(screen.getByLabelText('닉네임'), '따닥이');

    expect(screen.getByText('3/10')).toBeInTheDocument();
  });

  it('maxLength보다 길게 입력할 수 없다', async () => {
    render(<Input label="닉네임" maxLength={3} showCount />);

    await userEvent.type(screen.getByLabelText('닉네임'), 'abcdef');

    expect(screen.getByLabelText('닉네임')).toHaveValue('abc');
    expect(screen.getByText('3/3')).toBeInTheDocument();
  });
});
