import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import type { OpenedStudyRecord, StudySentence } from '@/features/transcription/api/studyRecord';
import {
  openStudyRecordHandler,
  recordCellCountsHandler,
  studyResult,
} from '@/features/transcription/api/studyRecord.msw';
import { useTraceStudyQuery } from '@/features/transcription/api/useTraceStudyQuery';
import { TraceBoard } from '@/features/transcription/components/TraceBoard';
import { markTutorialSeen } from '@/shared/lib/tutorialSeen';
import { Toaster } from '@/shared/ui';
import { useToastStore } from '@/shared/ui/toast-store';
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

type HarnessProps = { onExit: () => void; onGoToList: () => void; onStartNext?: () => void };

const Harness = ({ onExit, onGoToList, onStartNext }: HarnessProps) => {
  const { data } = useTraceStudyQuery(3);
  return data ? (
    <TraceBoard study={data} onExit={onExit} onGoToList={onGoToList} onStartNext={onStartNext} />
  ) : null;
};

const renderBoard = async (
  record: OpenedStudyRecord,
  accuracyPercent: number | null = null,
  completed = false,
  onStartNext?: () => void,
  writtenCharCount: number | null = null,
) => {
  const patches: unknown[] = [];
  server.use(
    openStudyRecordHandler(record),
    recordCellCountsHandler({ ...studyResult({ accuracyPercent }), completed, writtenCharCount }),
    http.patch('*/study-records/:studyRecordId', async ({ request }) => {
      patches.push(await request.json());
      return HttpResponse.json({ result: 'SUCCESS', data: null, error: null });
    }),
  );
  const onExit = vi.fn();
  const onGoToList = vi.fn();
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  render(
    <QueryClientProvider client={queryClient}>
      <Harness onExit={onExit} onGoToList={onGoToList} onStartNext={onStartNext} />
      <Toaster />
    </QueryClientProvider>,
  );
  await screen.findByRole('heading', { name: /1회차/ });
  return { onExit, onGoToList, patches };
};

const getInput = () => screen.getByLabelText<HTMLInputElement>('따라 쓸 글');
const stat = (label: string) => screen.getByText(label).previousElementSibling?.textContent;

describe('TraceBoard', () => {
  // 토스트 저장소는 전역이라 테스트끼리 섞이지 않게 비운다
  afterEach(() => {
    useToastStore.setState({ toasts: [] });
    window.localStorage.clear();
  });
  // 처음 안내는 아래 따로 확인한다. 나머지 테스트는 본 적이 있는 것으로 둔다
  beforeEach(() => markTutorialSeen('trace'));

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

    // 맞게 친 조각은 맞음으로 칠한다
    expect(screen.getByText('빛')).toHaveAttribute('data-status', 'ok');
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

  describe('단계 완료 화면', () => {
    // 완료 화면에 들어가면 칸 수 남기기를 다시 불러 서버의 쓴 글자 수를 받는다
    const answerWrittenCharCount = (writtenCharCount: number | null) => {
      const bodies: unknown[] = [];
      server.use(
        http.put('*/study-records/:studyRecordId/cell-counts', async ({ request }) => {
          bodies.push(await request.json());
          return HttpResponse.json({
            result: 'SUCCESS',
            data: { ...studyResult(), writtenCharCount },
            error: null,
          });
        }),
      );
      return bodies;
    };

    it('모든 문장을 쓰면 완료하기가 되고, 누르면 단계 완료와 서버의 쓴 글자 수를 보인다', async () => {
      const user = userEvent.setup();
      const { onGoToList } = await renderBoard(
        opened([sentence(1, '가나다'), sentence(2, '라마')]),
      );
      const bodies = answerWrittenCharCount(1234);

      await user.keyboard('가나다라마');
      await user.click(screen.getByRole('button', { name: '완료하기' }));

      expect(screen.getByRole('heading', { name: '따라 쓰기 단계를 마쳤어요' })).toHaveFocus();
      const count = screen.getByText('내가 쓴 글자 수').nextElementSibling;
      await waitFor(() => expect(count).toHaveTextContent('1,234자'));
      expect(bodies).toEqual([
        {
          cellCounts: [
            { sentenceId: 10, cellCount: 3 },
            { sentenceId: 20, cellCount: 2 },
          ],
        },
      ]);
      expect(screen.getByText('따라쓰기').closest('li')).toHaveTextContent('(마침)');
      // 빈칸 화면이 아직 없어 누를 수 없다
      expect(screen.getByRole('button', { name: '빈칸 필사 시작하기' })).toBeDisabled();
      await user.click(screen.getByRole('button', { name: '회차 목록으로' }));
      expect(onGoToList).toHaveBeenCalledOnce();
    });

    it('다음 단계로 갈 수 있으면 빈칸 필사 시작하기를 누를 수 있다', async () => {
      const user = userEvent.setup();
      const onStartNext = vi.fn();
      await renderBoard(opened([sentence(1, '가')]), null, false, onStartNext);

      await user.keyboard('가');
      await user.click(screen.getByRole('button', { name: '완료하기' }));
      await user.click(screen.getByRole('button', { name: '빈칸 필사 시작하기' }));

      expect(onStartNext).toHaveBeenCalledOnce();
    });

    it('마지막 문장을 맞혔는데 안 쓴 문장이 남아도 단계 완료 화면과 쓴 글자 수를 보인다', async () => {
      const user = userEvent.setup();
      await renderBoard(opened([sentence(1, '가'), sentence(2, '나')], { lastOpenedSeq: 2 }));
      answerWrittenCharCount(1);

      await user.keyboard('나');

      expect(
        await screen.findByRole('heading', { name: '따라 쓰기 단계를 마쳤어요' }),
      ).toHaveFocus();
      const count = screen.getByText('내가 쓴 글자 수').nextElementSibling;
      await waitFor(() => expect(count).toHaveTextContent('1자'));
      expect(screen.queryByText(/문장이 남았어요/)).not.toBeInTheDocument();
    });

    it('마지막 문장에서 다음 문장을 눌러도 단계 완료 화면으로 간다', async () => {
      const user = userEvent.setup();
      await renderBoard(opened([sentence(1, '가'), sentence(2, '나')], { lastOpenedSeq: 2 }));
      answerWrittenCharCount(0);

      await user.click(screen.getByRole('button', { name: '다음 문장' }));

      expect(screen.getByRole('heading', { name: '따라 쓰기 단계를 마쳤어요' })).toBeVisible();
      const count = screen.getByText('내가 쓴 글자 수').nextElementSibling;
      await waitFor(() => expect(count).toHaveTextContent('0자'));
    });

    it('열 때 이미 끝난 판은 다시 부르지 않고 열 때 받은 쓴 글자 수를 보인다', async () => {
      const user = userEvent.setup();
      const record = opened([sentence(1, '가', true)]);
      await renderBoard(record, null, true, undefined, 7);
      const bodies = answerWrittenCharCount(999);

      await user.click(screen.getByRole('button', { name: '완료하기' }));

      expect(screen.getByText('내가 쓴 글자 수').nextElementSibling).toHaveTextContent('7자');
      expect(bodies).toEqual([]);
    });

    it('쓴 글자 수를 받는 동안은 불러오는 중으로 읽히고, 받지 못하면 칸을 숨긴다', async () => {
      const user = userEvent.setup();
      await renderBoard(opened([sentence(1, '가')]));
      let fail = () => {};
      server.use(
        http.put(
          '*/study-records/:studyRecordId/cell-counts',
          () =>
            new Promise<Response>((resolve) => {
              fail = () => resolve(HttpResponse.json(null, { status: 500 }));
            }),
        ),
      );

      await user.keyboard('가');
      await user.click(screen.getByRole('button', { name: '완료하기' }));

      expect(screen.getByText('내가 쓴 글자 수').nextElementSibling).toHaveTextContent(
        '불러오는 중',
      );
      await waitFor(() => fail());
      await waitFor(() => expect(screen.queryByText('내가 쓴 글자 수')).not.toBeInTheDocument());
    });

    it('서버가 쓴 글자 수를 주지 않으면 글자 수 칸을 숨긴다', async () => {
      const user = userEvent.setup();
      await renderBoard(opened([sentence(1, '가')]));
      answerWrittenCharCount(null);

      await user.keyboard('가');
      await user.click(screen.getByRole('button', { name: '완료하기' }));

      await waitFor(() => expect(screen.queryByText('내가 쓴 글자 수')).not.toBeInTheDocument());
    });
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

  it('이전·다음 문장 버튼을 눌러도 입력 칸에 포커스가 남아 바로 칠 수 있다', async () => {
    const user = userEvent.setup();
    await renderBoard(opened([sentence(1, '가'), sentence(2, '나'), sentence(3, '다')]));

    await user.click(screen.getByRole('button', { name: '다음 문장' }));
    expect(getInput()).toHaveFocus();
    await user.click(screen.getByRole('button', { name: '이전 문장' }));
    expect(getInput()).toHaveFocus();

    await user.keyboard('가');
    expect(stat('남은 문장')).toBe('2개');
  });

  it('이미 다 쓴 판에 다시 들어오면 이어 하기를 알리지 않는다', async () => {
    await renderBoard(opened([sentence(1, '가', true)], { lastOpenedSeq: 1 }), 100, true);

    // 안내는 첫 렌더에 띄우므로, 보드가 그려진 뒤 없으면 뜨지 않은 것이다
    expect(screen.getByRole('button', { name: '완료하기' })).toBeVisible();
    expect(screen.queryByText(/이어서 할게요/)).not.toBeInTheDocument();
  });

  describe('처음 안내', () => {
    beforeEach(() => window.localStorage.clear());

    it('처음 들어오면 안내를 보이고, 입력 칸에는 포커스를 주지 않는다', async () => {
      await renderBoard(opened([sentence(1, '가나'), sentence(2, '다라')]));

      const dialog = screen.getByRole('dialog', { name: '따라 쓰기 안내' });
      // 강조할 자리는 다음 프레임에 재어 안내 카드가 그려진다
      expect(await within(dialog).findByText('회색 글자 위에 그대로 따라 쳐요')).toBeVisible();
      expect(within(dialog).getAllByRole('listitem')).toHaveLength(4);
      expect(screen.getByRole('button', { name: '따라쓰기 시작하기' })).toHaveFocus();
      expect(getInput()).not.toHaveFocus();
    });

    it('안내가 떠 있는 동안에는 실제 자료 대신 예시 판을 보이고, 닫으면 실제 판을 보인다', async () => {
      await renderBoard(
        opened([sentence(1, '가나'), sentence(2, '다라')], {
          sectionOrder: 4,
          sectionTitle: '실제 회차',
        }),
      );

      expect(
        screen.getByRole('heading', { name: '1회차 선사 시대부터 남북국 시대까지' }),
      ).toBeVisible();
      expect(
        screen.getByText('구석기 시대 사람들은 뗀석기를 쓰며 이동 생활을 하였다.'),
      ).toBeInTheDocument();
      expect(screen.getByText('청동기 시대에 단군왕검이 고조선을 건국하였다.')).toBeInTheDocument();
      expect(screen.queryByText('다라')).not.toBeInTheDocument();
      expect(stat('정확도')).toBe('100%');
      expect(stat('남은 문장')).toBe('2개');

      fireEvent.click(screen.getByRole('dialog'));

      expect(screen.getByRole('heading', { name: '4회차 실제 회차' })).toBeVisible();
      expect(screen.getByText('다라')).toBeInTheDocument();
      expect(
        screen.queryByText('구석기 시대 사람들은 뗀석기를 쓰며 이동 생활을 하였다.'),
      ).not.toBeInTheDocument();
      expect(stat('정확도')).toBe('–');
      expect(stat('남은 문장')).toBe('2개');
    });

    it('아무 키나 누르면 닫고, 그 키는 치지 않으며 바로 칠 수 있게 입력 칸에 포커스를 준다', async () => {
      const user = userEvent.setup();
      await renderBoard(opened([sentence(1, '가나'), sentence(2, '다라')]));

      await user.keyboard('가');

      expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
      expect(getInput()).toHaveFocus();
      expect(getInput()).toHaveValue('');
      await user.keyboard('가나');
      expect(stat('남은 문장')).toBe('1개');
    });

    it('아무 곳이나 누르면 닫고, 한 번 닫으면 다시 들어와도 보이지 않는다', async () => {
      await renderBoard(opened([sentence(1, '가나')]));

      fireEvent.click(screen.getByRole('dialog'));

      expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
      expect(window.localStorage.getItem('ttadak.tutorial-seen.trace')).toBe('1');
    });

    it('이어 하기 안내는 처음 안내를 닫은 뒤에 띄운다', async () => {
      await renderBoard(opened([sentence(1, '가', true), sentence(2, '나')], { lastOpenedSeq: 2 }));

      expect(screen.queryByText(/이어서 할게요/)).not.toBeInTheDocument();
      fireEvent.click(screen.getByRole('dialog'));

      expect(await screen.findByText('지난번 2번째 문장부터 이어서 할게요.')).toBeVisible();
    });
  });
});
