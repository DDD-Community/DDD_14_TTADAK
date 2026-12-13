import { fireEvent, render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';

import { TitleEditor } from '@/features/section-split/components/TitleEditor';

const renderEditor = () => {
  const onSubmit = vi.fn();
  const onCancel = vi.fn();
  render(
    <TitleEditor
      initialTitle="고려시대"
      onSubmit={onSubmit}
      onCancel={onCancel}
      errorId="title-error"
      onErrorChange={() => {}}
      label="1회차 제목"
    />,
  );
  return { input: screen.getByRole('textbox', { name: '1회차 제목' }), onSubmit, onCancel };
};

describe('TitleEditor', () => {
  it('ESC 뒤에 blur가 와도 고친 제목을 저장하지 않는다', () => {
    const { input, onSubmit, onCancel } = renderEditor();

    fireEvent.change(input, { target: { value: '고려 후기' } });
    fireEvent.keyDown(input, { key: 'Escape' });
    fireEvent.blur(input);

    expect(onCancel).toHaveBeenCalledOnce();
    expect(onSubmit).not.toHaveBeenCalled();
  });

  it('Enter로 저장한 뒤 blur가 와도 한 번만 저장한다', () => {
    const { input, onSubmit } = renderEditor();

    fireEvent.change(input, { target: { value: '고려 후기' } });
    fireEvent.keyDown(input, { key: 'Enter' });
    fireEvent.blur(input);

    expect(onSubmit).toHaveBeenCalledExactlyOnceWith('고려 후기');
  });
});
