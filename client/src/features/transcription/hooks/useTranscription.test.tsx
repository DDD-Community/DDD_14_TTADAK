import { act, fireEvent, render, renderHook, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';

import {
  type TranscriptionHandlers,
  useTranscription,
} from '@/features/transcription/hooks/useTranscription';
import type { TranscriptionSentence } from '@/features/transcription/model/trace/transcription';

function s(seq: number, text: string): TranscriptionSentence {
  return { sentenceId: seq * 10, seq, paragraphSeq: 1, text, written: false };
}

const now = () => 0;

function Harness({
  sentences,
  handlers = {},
}: {
  sentences: TranscriptionSentence[];
  handlers?: TranscriptionHandlers;
}) {
  const { current, dispatch, inputProps } = useTranscription(sentences, {
    lastOpenedSeq: 0,
    now,
    ...handlers,
  });
  return (
    <>
      <input aria-label="따라 쓰기 입력" {...inputProps} />
      <p>{current?.target}</p>
      <output aria-label="친 글">{current?.typed}</output>
      <button type="button" onClick={() => dispatch({ type: 'goTo', seq: 1 })}>
        1번 문장
      </button>
    </>
  );
}

const getInput = () => screen.getByLabelText<HTMLInputElement>('따라 쓰기 입력');

describe('useTranscription', () => {
  it('맞게 치면 결과를 알리고 다음 문장으로 넘어가 입력 칸을 비운다', async () => {
    const user = userEvent.setup();
    const onMatched = vi.fn();
    render(<Harness sentences={[s(1, '가'), s(2, '나')]} handlers={{ onMatched }} />);

    await user.type(getInput(), '가');

    expect(onMatched).toHaveBeenCalledWith(10, expect.objectContaining({ cellCount: 1 }), false);
    expect(screen.getByText('나')).toBeInTheDocument();
    expect(getInput()).toHaveValue('');
  });

  it('같은 문장을 다시 열어도 입력 칸을 비운다', async () => {
    const user = userEvent.setup();
    render(<Harness sentences={[s(1, '가나'), s(2, '다')]} />);

    await user.type(getInput(), '가');
    await user.click(screen.getByRole('button', { name: '1번 문장' }));

    expect(getInput()).toHaveValue('');
  });

  it('붙여넣기를 막고 안내한다', async () => {
    const user = userEvent.setup();
    const onPasteBlocked = vi.fn();
    render(<Harness sentences={[s(1, '가'), s(2, '나')]} handlers={{ onPasteBlocked }} />);

    await user.click(getInput());
    await user.paste('가');

    expect(getInput()).toHaveValue('');
    expect(onPasteBlocked).toHaveBeenCalledOnce();
  });

  it('Enter는 넘어가지 않고, 틀린 칸이 있으면 흔든다', async () => {
    const user = userEvent.setup();
    const onShake = vi.fn();
    render(<Harness sentences={[s(1, '가나'), s(2, '다')]} handlers={{ onShake }} />);

    await user.type(getInput(), '각{Enter}');

    expect(onShake).toHaveBeenLastCalledWith('enterWithError');
    expect(screen.getByText('가나')).toBeInTheDocument();
  });

  it('렌더 사이 없이 연달아 dispatch해도 앞 결과 위에서 계산한다', () => {
    const onMatched = vi.fn();
    const { result } = renderHook(() =>
      useTranscription([s(1, '가'), s(2, '나')], { lastOpenedSeq: 0, now, onMatched }),
    );

    act(() => {
      result.current.dispatch({
        type: 'input',
        raw: '가',
        composing: false,
        inserted: true,
        at: 0,
      });
      result.current.dispatch({
        type: 'input',
        raw: '나',
        composing: false,
        inserted: true,
        at: 0,
      });
    });

    expect(onMatched).toHaveBeenCalledTimes(2);
  });

  it('조합 중에 일치한 뒤 늦게 온 이전 조합 이벤트는 다음 문장에 넣지 않는다', () => {
    render(<Harness sentences={[s(1, '흡수'), s(2, '다음')]} />);
    const input = getInput();

    fireEvent.compositionStart(input);
    input.value = '흡수';
    fireEvent.input(input);
    expect(screen.getByText('다음')).toBeInTheDocument();

    input.value = '흡수';
    fireEvent.compositionEnd(input, { data: '흡수' });

    expect(screen.getByLabelText('친 글')).toHaveTextContent('');
    expect(input).toHaveValue('');
  });

  it('자동 완성·교정·대문자·맞춤법 검사를 끈다', () => {
    render(<Harness sentences={[s(1, '가')]} />);
    const input = getInput();
    expect(input).toHaveAttribute('autocomplete', 'off');
    expect(input).toHaveAttribute('autocorrect', 'off');
    expect(input).toHaveAttribute('autocapitalize', 'off');
    expect(input).toHaveAttribute('spellcheck', 'false');
  });
});
