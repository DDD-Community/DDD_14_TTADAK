import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { describe, expect, it, vi } from 'vitest';

import type { OpenedStudyRecord, StudySentence } from '@/features/transcription/api/studyRecord';
import {
  openStudyRecordHandler,
  recordCellCountsHandler,
  studyResult,
} from '@/features/transcription/api/studyRecord.msw';
import { useTraceStudyQuery } from '@/features/transcription/api/useTraceStudyQuery';
import { TraceBoard } from '@/features/transcription/components/TraceBoard';
import { Toaster } from '@/shared/ui';
import { server } from '@/test/server';

const sentence = (seq: number, text: string, written = false, paragraphSeq = 1): StudySentence => ({
  sentenceId: seq * 10,
  seq,
  paragraphSeq,
  text,
  written,
});

const opened = (
  sentences: StudySentence[],
  overrides: Partial<OpenedStudyRecord> = {},
): OpenedStudyRecord => ({
  studyRecordId: 7,
  activity: 'TYPING',
  sectionOrder: 1,
  sectionTitle: '선사 시대부터 남북국 시대까지',
  lastOpenedSeq: 0,
  sentences,
  ...overrides,
});

const Harness = ({ onExit, onComplete }: { onExit: () => void; onComplete: () => void }) => {
  const { data } = useTraceStudyQuery(3);
  return data ? <TraceBoard study={data} onExit={onExit} onComplete={onComplete} /> : null;
};

const renderBoard = async (record: OpenedStudyRecord, accuracyPercent: number | null = null) => {
  const patches: unknown[] = [];
  server.use(
    openStudyRecordHandler(record),
    recordCellCountsHandler(studyResult({ accuracyPercent })),
    http.patch('*/study-records/:studyRecordId', async ({ request }) => {
      patches.push(await request.json());
      return HttpResponse.json({ result: 'SUCCESS', data: null, error: null });
    }),
  );
  const onExit = vi.fn();
  const onComplete = vi.fn();
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  render(
    <QueryClientProvider client={queryClient}>
      <Harness onExit={onExit} onComplete={onComplete} />
      <Toaster />
    </QueryClientProvider>,
  );
  await screen.findByRole('heading', { name: /1회차/ });
  return { onExit, onComplete, patches };
};

const getInput = () => screen.getByLabelText<HTMLInputElement>('따라 쓸 글');
const stat = (label: string) => screen.getByText(label).previousElementSibling?.textContent;

describe('TraceBoard', () => {
  it('회차와 문단을 보이고, 들어오면 바로 칠 수 있게 입력 칸에 포커스를 준다', async () => {
    await renderBoard(
      opened([
        sentence(1, '빛을 받는다.'),
        sentence(2, '물이 쓰인다.'),
        sentence(3, '다른 문단', false, 2),
      ]),
    );

    expect(
      screen.getByRole('heading', { name: '1회차 선사 시대부터 남북국 시대까지' }),
    ).toBeVisible();
    expect(screen.getByText('물이 쓰인다.')).toBeVisible();
    // 한 문단씩 보인다(TRN-06)
    expect(screen.queryByText('다른 문단')).not.toBeInTheDocument();
    expect(getInput()).toHaveFocus();
    expect(stat('정확도')).toBe('–');
    expect(stat('남은 문장')).toBe('3개');
    expect(screen.getByRole('button', { name: '이전 문장' })).toBeDisabled();
  });

  it('맞게 치면 다음 문장으로 넘어가고 정확도·남은 문장·진행률이 바뀐다', async () => {
    const user = userEvent.setup();
    await renderBoard(opened([sentence(1, '가나'), sentence(2, '다라')]));

    await user.keyboard('가나');

    expect(stat('정확도')).toBe('100%');
    expect(stat('남은 문장')).toBe('1개');
    expect(screen.getByRole('slider', { name: '문장 위치' })).toHaveAttribute('aria-valuenow', '2');
    expect(screen.getByText('50%')).toBeVisible();
  });

  it('틀리게 치면 틀린 칸을 표시하고 정확도에 넣는다', async () => {
    const user = userEvent.setup();
    await renderBoard(opened([sentence(1, '가나'), sentence(2, '다라')]));

    await user.keyboard('가다');

    expect(screen.getByText('다')).toHaveAttribute('data-status', 'bad');
    expect(stat('정확도')).toBe('50%');
  });

  it('치지 않는 글자는 원문대로 두고, 맞게 친 조각은 원문 글자로 보인다', async () => {
    const user = userEvent.setup();
    await renderBoard(opened([sentence(1, '① 빛(光) / 물…')]));

    await user.keyboard('빛 물');

    const line = screen.getByText('①').parentElement;
    expect(line).toHaveTextContent('① 빛(光) / 물…');
  });

  it('붙여넣기를 막고 경고 토스트를 띄운다', async () => {
    const user = userEvent.setup();
    await renderBoard(opened([sentence(1, '가나')]));

    await user.paste('가나');

    expect(getInput()).toHaveValue('');
    expect(
      await screen.findByText('붙여넣기를 사용할 수 없어요. 직접 필사해주세요.'),
    ).toBeVisible();
  });

  it('앞 방문 정확도로 시작하고, 이어 하는 문장을 알린다', async () => {
    await renderBoard(
      opened([sentence(1, '가나', true), sentence(2, '다라'), sentence(3, '마바')], {
        lastOpenedSeq: 2,
      }),
      50,
    );

    expect(stat('정확도')).toBe('50%');
    expect(stat('남은 문장')).toBe('2개');
    expect(await screen.findByText('지난번 2번째 문장부터 이어서 할게요.')).toBeVisible();
  });

  it('진행 막대를 키보드로 옮기면 그 문장을 연다', async () => {
    await renderBoard(opened([sentence(1, '가나'), sentence(2, '다라'), sentence(3, '마바')]));
    const slider = screen.getByRole('slider', { name: '문장 위치' });

    fireEvent.keyDown(slider, { key: 'End' });

    expect(slider).toHaveAttribute('aria-valuenow', '3');
    expect(screen.getByRole('button', { name: '다음 문장' })).toBeEnabled();
  });

  it('모든 문장을 쓰면 다음 문장 대신 완료하기를 보인다', async () => {
    const user = userEvent.setup();
    const { onComplete } = await renderBoard(opened([sentence(1, '가')]));

    await user.keyboard('가');
    await user.click(screen.getByRole('button', { name: '완료하기' }));

    expect(onComplete).toHaveBeenCalledOnce();
  });

  it('✕를 누르면 지금 연 문장을 넘긴다', async () => {
    const user = userEvent.setup();
    const { onExit } = await renderBoard(
      opened([sentence(1, '가'), sentence(2, '나')], { lastOpenedSeq: 2 }),
    );

    await user.click(screen.getByRole('button', { name: '나가기' }));

    expect(onExit).toHaveBeenCalledWith(2);
  });

  it('처음 들어오면 연 문장을 이어 하기 위치로 남기고, 문장을 열 때마다 남긴다', async () => {
    const user = userEvent.setup();
    const { patches } = await renderBoard(
      opened([sentence(1, '가'), sentence(2, '나'), sentence(3, '다')]),
    );

    await waitFor(() => expect(patches).toEqual([{ lastOpenedSeq: 1 }]));
    await user.keyboard('가');

    await waitFor(() => expect(patches).toEqual([{ lastOpenedSeq: 1 }, { lastOpenedSeq: 2 }]));
  });

  it('서버에 남은 위치를 그대로 열면 다시 남기지 않는다', async () => {
    const { patches } = await renderBoard(
      opened([sentence(1, '가', true), sentence(2, '나')], { lastOpenedSeq: 2 }),
    );

    await new Promise((resolve) => setTimeout(resolve, 20));
    expect(patches).toEqual([]);
  });

  it('남은 문장이 있는데 마지막 문장을 맞히면 남은 문장 수를 알린다', async () => {
    const user = userEvent.setup();
    await renderBoard(opened([sentence(1, '가'), sentence(2, '나')], { lastOpenedSeq: 2 }));

    await user.keyboard('나');

    expect(await screen.findByText('1문장이 남았어요')).toBeVisible();
  });
});
