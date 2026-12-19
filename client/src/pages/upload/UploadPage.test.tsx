import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import {
  createMemoryHistory,
  createRootRoute,
  createRoute,
  createRouter,
  RouterProvider,
} from '@tanstack/react-router';
import { act, fireEvent, render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, describe, expect, it } from 'vitest';

import { http, HttpResponse, delay } from 'msw';

import { UploadPage } from '@/pages/upload/UploadPage';
import type { UploadFailure } from '@/pages/upload/uploadFailure';
import { getUploadMaterialMockHandler } from '@/shared/api/generated/material/material.msw';
import { server } from '@/test/server';
import { Toaster } from '@/shared/ui';
import { useToastStore } from '@/shared/ui/toast-store';

// 헤더 링크가 라우터 Link라서 이 화면 하나만 든 라우터로 띄운다.
const renderUploadPage = async ({
  withToaster = false,
  failure,
}: { withToaster?: boolean; failure?: UploadFailure } = {}) => {
  const rootRoute = createRootRoute();
  // 글 뽑기 실패로 돌아오는 경우는 다른 화면에서 state를 실어 넘어온다.
  const startRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: '/start',
    component: () => null,
  });
  const uploadRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: '/upload',
    component: UploadPage,
  });
  // 업로드에 성공하면 넘어가는 회차 나누는 중 자리. 넘어간 경로만 확인한다.
  const splitRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: '/materials/$materialId/split',
    component: () => <h1>회차 나누는 중</h1>,
  });
  const router = createRouter({
    routeTree: rootRoute.addChildren([startRoute, uploadRoute, splitRoute]),
    history: createMemoryHistory({ initialEntries: [failure ? '/start' : '/upload'] }),
  });
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false }, mutations: { retry: false } },
  });
  // 되돌리기 토스트를 볼 때만 토스트 자리를 함께 둔다(토스트 자리도 status라 다른 확인과 겹친다).
  render(
    <QueryClientProvider client={queryClient}>
      <RouterProvider router={router} />
      {withToaster && <Toaster />}
    </QueryClientProvider>,
  );
  if (failure) {
    await act(() => router.navigate({ to: '/upload', state: { uploadFailure: failure } }));
  }
  await screen.findByRole('heading', { level: 1, name: '자료 넣기' });
  return { router };
};

describe('UploadPage', () => {
  it('처음 들어오면 파일 올리기 탭이 선택돼 있고 회차 나누기는 누를 수 없다', async () => {
    await renderUploadPage();

    expect(screen.getByRole('heading', { level: 1, name: '자료 넣기' })).toBeInTheDocument();
    expect(screen.getByRole('tab', { name: '파일 올리기' })).toHaveAttribute(
      'aria-selected',
      'true',
    );
    expect(screen.getByRole('tabpanel', { name: '파일 올리기' })).toBeVisible();
    expect(screen.getByText('PDF · DOCX · TXT · MD 파일, 20MB까지')).toBeVisible();
    expect(screen.getByRole('button', { name: '회차 나누기' })).toBeDisabled();
  });

  it('텍스트 붙여넣기 탭을 누르면 붙여넣기 입력 칸을 보여 준다', async () => {
    const user = userEvent.setup();
    await renderUploadPage();

    await user.click(screen.getByRole('tab', { name: '텍스트 붙여넣기' }));

    expect(screen.getByRole('tab', { name: '텍스트 붙여넣기' })).toHaveAttribute(
      'aria-selected',
      'true',
    );
    expect(screen.getByRole('tabpanel', { name: '텍스트 붙여넣기' })).toBeVisible();
    expect(screen.queryByRole('tabpanel', { name: '파일 올리기' })).not.toBeInTheDocument();
    expect(screen.getByRole('textbox', { name: '붙여넣을 내용' })).toBeVisible();
  });

  it('←→ 키로 탭을 옮기고, 선택한 탭에 포커스를 준다', async () => {
    const user = userEvent.setup();
    await renderUploadPage();

    await user.click(screen.getByRole('tab', { name: '파일 올리기' }));
    await user.keyboard('{ArrowRight}');

    const pasteTab = screen.getByRole('tab', { name: '텍스트 붙여넣기' });
    expect(pasteTab).toHaveFocus();
    expect(pasteTab).toHaveAttribute('aria-selected', 'true');

    await user.keyboard('{ArrowRight}');
    expect(screen.getByRole('tab', { name: '파일 올리기' })).toHaveFocus();

    await user.keyboard('{ArrowLeft}');
    expect(pasteTab).toHaveFocus();
    expect(pasteTab).toHaveAttribute('aria-selected', 'true');

    await user.keyboard('{Home}');
    const fileTab = screen.getByRole('tab', { name: '파일 올리기' });
    expect(fileTab).toHaveFocus();
    expect(fileTab).toHaveAttribute('aria-selected', 'true');

    await user.keyboard('{End}');
    expect(pasteTab).toHaveFocus();
  });

  it('선택되지 않은 탭은 Tab 키 순서에서 빠진다', async () => {
    await renderUploadPage();

    expect(screen.getByRole('tab', { name: '파일 올리기' })).toHaveAttribute('tabindex', '0');
    expect(screen.getByRole('tab', { name: '텍스트 붙여넣기' })).toHaveAttribute('tabindex', '-1');
  });

  it('탭을 바꿨다 돌아와도 붙여넣은 글이 남아 있다', async () => {
    const user = userEvent.setup();
    await renderUploadPage();

    await user.click(screen.getByRole('tab', { name: '텍스트 붙여넣기' }));
    await user.type(screen.getByRole('textbox', { name: '붙여넣을 내용' }), '선사 시대의 생활');
    await user.click(screen.getByRole('tab', { name: '파일 올리기' }));
    await user.click(screen.getByRole('tab', { name: '텍스트 붙여넣기' }));

    expect(screen.getByRole('textbox', { name: '붙여넣을 내용' })).toHaveValue('선사 시대의 생활');
  });

  describe('텍스트 붙여넣기', () => {
    const openPasteTab = async () => {
      const user = userEvent.setup();
      await renderUploadPage();
      await user.click(screen.getByRole('tab', { name: '텍스트 붙여넣기' }));
      return { user, textbox: screen.getByRole('textbox', { name: '붙여넣을 내용' }) };
    };
    // 긴 글은 type 대신 change 이벤트로 한 번에 넣는다(붙여넣기와 같다).
    const paste = (textbox: HTMLElement, text: string) =>
      fireEvent.change(textbox, { target: { value: text } });

    it('글을 넣으면 글자 수와 첫 줄로 채운 자료 이름을 보여 주고 회차 나누기를 켠다', async () => {
      const { textbox } = await openPasteTab();

      paste(textbox, `선사 시대의 생활\n${'구석기 시대 사람들은 뗀석기를 썼다.'.repeat(3)}`);

      expect(screen.getByText('69자')).toBeVisible();
      expect(screen.getByRole('textbox', { name: '자료 이름' })).toHaveValue('선사 시대의 생활');
      expect(screen.getByRole('button', { name: '회차 나누기' })).toBeEnabled();
    });

    it('29자면 30자 이상 넣으라고 안내하고 회차 나누기를 끈다', async () => {
      const { textbox } = await openPasteTab();

      paste(textbox, '가'.repeat(29));

      expect(screen.getByText('29자 · 30자 이상 넣어 주세요')).toBeVisible();
      expect(screen.getByRole('button', { name: '회차 나누기' })).toBeDisabled();

      paste(textbox, '가'.repeat(30));

      expect(screen.getByText('30자')).toBeVisible();
      expect(screen.getByRole('button', { name: '회차 나누기' })).toBeEnabled();
    });

    it('100,001자면 최대 글자 수를 알리고 회차 나누기를 끈다', async () => {
      const { textbox } = await openPasteTab();

      paste(textbox, '가'.repeat(100_000));
      expect(screen.getByText('100,000자')).toBeVisible();
      expect(screen.getByRole('button', { name: '회차 나누기' })).toBeEnabled();

      paste(textbox, '가'.repeat(100_001));
      expect(screen.getByText('최대 100,000자까지 넣을 수 있어요')).toBeVisible();
      expect(textbox).toHaveAttribute('aria-invalid', 'true');
      expect(screen.getByRole('button', { name: '회차 나누기' })).toBeDisabled();
    });

    it('고친 자료 이름은 글을 고쳐도 남고, 글을 모두 지우면 버린다', async () => {
      const { user, textbox } = await openPasteTab();
      paste(textbox, `고조선\n${'가'.repeat(40)}`);

      const name = screen.getByRole('textbox', { name: '자료 이름' });
      await user.clear(name);
      await user.type(name, '8조법');
      paste(textbox, `고조선과 철기\n${'가'.repeat(40)}`);
      expect(screen.getByRole('textbox', { name: '자료 이름' })).toHaveValue('8조법');

      paste(textbox, '');
      expect(screen.queryByRole('textbox', { name: '자료 이름' })).not.toBeInTheDocument();
      paste(textbox, `삼국 시대\n${'가'.repeat(40)}`);
      expect(screen.getByRole('textbox', { name: '자료 이름' })).toHaveValue('삼국 시대');
    });

    it('자료 이름을 비우면 회차 나누기를 끈다', async () => {
      const { user, textbox } = await openPasteTab();
      paste(textbox, `고조선\n${'가'.repeat(40)}`);

      await user.clear(screen.getByRole('textbox', { name: '자료 이름' }));

      expect(screen.getByRole('button', { name: '회차 나누기' })).toBeDisabled();
    });
  });

  describe('파일 올리기 영역', () => {
    const pdf = new File(['%PDF'], '한국사.pdf', { type: 'application/pdf' });
    // jsdom에는 DataTransfer가 없어 끌기 이벤트에 필요한 값만 흉내 낸다.
    const fileTransfer = (files: File[] = []) => ({ types: ['Files'], files });

    it('파일을 고르면 파일 확인 중을 보여 준다', async () => {
      const user = userEvent.setup();
      await renderUploadPage();

      await user.upload(screen.getByLabelText('올릴 파일'), pdf);

      expect(screen.getByRole('status')).toHaveTextContent('파일을 확인하는 중');
      expect(screen.getByText('형식과 용량을 확인하고 있어요')).toBeVisible();
      expect(screen.getByRole('progressbar', { name: '파일 확인 진행' })).toBeInTheDocument();
      expect(screen.queryByRole('button', { name: '파일 선택' })).not.toBeInTheDocument();
    });

    it('선택 창은 여러 파일을 받고 PDF·DOCX·TXT·MD만 보인다', async () => {
      await renderUploadPage();

      const input = screen.getByLabelText('올릴 파일');
      expect(input).toHaveAttribute('multiple');
      expect(input).toHaveAttribute('accept', '.pdf,.docx,.txt,.md');
    });

    it('파일 선택 버튼을 Enter로 누르면 선택 창을 연다', async () => {
      const user = userEvent.setup();
      await renderUploadPage();
      const input = screen.getByLabelText<HTMLInputElement>('올릴 파일');
      let opened = 0;
      input.addEventListener('click', () => {
        opened += 1;
      });

      screen.getByRole('button', { name: '파일 선택' }).focus();
      await user.keyboard('{Enter}');

      expect(opened).toBe(1);
    });

    it('파일을 창으로 끌고 오면 놓을 곳 안내를 띄우고, 놓으면 확인 중이 된다', async () => {
      await renderUploadPage();

      act(() => {
        fireEvent.dragEnter(window, { dataTransfer: fileTransfer() });
      });
      expect(screen.getByText('파일을 여기에 놓으세요')).toBeInTheDocument();

      act(() => {
        fireEvent.drop(window, { dataTransfer: fileTransfer([pdf]) });
      });
      expect(screen.queryByText('파일을 여기에 놓으세요')).not.toBeInTheDocument();
      expect(screen.getByRole('status')).toHaveTextContent('파일을 확인하는 중');
    });

    it('받지 않는 파일을 놓으면 확인이 끝난 뒤 오류 안내를 보여 주고, 새 파일을 놓으면 지운다', async () => {
      await renderUploadPage();
      const ppt = new File(['x'], '발표자료.pptx');

      act(() => {
        fireEvent.drop(window, { dataTransfer: fileTransfer([ppt]) });
      });
      const alert = await screen.findByRole('alert', {}, { timeout: 2000 });

      expect(alert).toHaveTextContent('PPT는 바로 올릴 수 없어요');
      expect(alert).toHaveTextContent('PDF로 저장한 뒤 올려 주세요.');
      expect(screen.queryByText('PDF · DOCX · TXT · MD 파일, 20MB까지')).not.toBeInTheDocument();
      expect(screen.getByRole('button', { name: '파일 선택' })).toBeVisible();
      expect(screen.getByRole('button', { name: '회차 나누기' })).toBeDisabled();

      act(() => {
        fireEvent.drop(window, { dataTransfer: fileTransfer([pdf]) });
      });
      expect(screen.queryByRole('alert')).not.toBeInTheDocument();
    });

    it('여러 파일 중 일부만 걸리면 걸린 파일 이름을 붙여 알린다', async () => {
      await renderUploadPage();
      const hwp = new File(['x'], '정리.hwp');

      act(() => {
        fireEvent.drop(window, { dataTransfer: fileTransfer([pdf, hwp]) });
      });

      expect(await screen.findByRole('alert', {}, { timeout: 2000 })).toHaveTextContent(
        '정리.hwp: 한글(hwp) 파일은 바로 올릴 수 없어요',
      );
    });

    it('텍스트 붙여넣기 탭에서는 파일 끌기를 받지 않는다', async () => {
      const user = userEvent.setup();
      await renderUploadPage();

      await user.click(screen.getByRole('tab', { name: '텍스트 붙여넣기' }));
      act(() => {
        fireEvent.dragEnter(window, { dataTransfer: fileTransfer() });
      });

      expect(screen.queryByText('파일을 여기에 놓으세요')).not.toBeInTheDocument();
    });
  });

  describe('자료 업로드', () => {
    afterEach(() => useToastStore.setState({ toasts: [] }));
    const pasted = `고조선\n${'고조선은 8조법을 만들어 사회 질서를 유지했다.'.repeat(2)}`;
    const errorBody = (code: string) => ({
      result: 'ERROR',
      data: null,
      error: { status: 400, code, message: '서버 문구', data: null },
    });

    const fillPaste = async () => {
      const user = userEvent.setup();
      const { router } = await renderUploadPage({ withToaster: true });
      await user.click(screen.getByRole('tab', { name: '텍스트 붙여넣기' }));
      fireEvent.change(screen.getByRole('textbox', { name: '붙여넣을 내용' }), {
        target: { value: pasted },
      });
      return { user, router };
    };

    it('붙여넣은 글을 자료 이름과 함께 올리고 회차 나누는 중으로 넘어간다', async () => {
      let sent: FormData | undefined;
      server.use(
        getUploadMaterialMockHandler(async ({ request }) => {
          sent = await request.formData();
          return { materialId: 12, status: 'EXTRACTING' };
        }),
      );
      const { user, router } = await fillPaste();

      await user.click(screen.getByRole('button', { name: '회차 나누기' }));

      expect(await screen.findByRole('heading', { name: '회차 나누는 중' })).toBeVisible();
      expect(router.state.location.pathname).toBe('/materials/12/split');
      expect(sent?.get('inputType')).toBe('TEXT');
      expect(sent?.get('title')).toBe('고조선');
      // multipart는 줄바꿈을 CRLF로 보낸다(서버는 줄바꿈을 글자 수에 넣지 않는다).
      const text = sent?.get('text');
      expect(typeof text === 'string' && text.replaceAll('\r\n', '\n')).toBe(pasted);
    });

    it('올리는 동안에는 버튼을 다시 눌러도 한 번만 보낸다', async () => {
      let calls = 0;
      server.use(
        http.post('*/materials', async () => {
          calls += 1;
          await delay(100);
          return HttpResponse.json(
            { result: 'SUCCESS', data: { materialId: 3, status: 'EXTRACTING' }, error: null },
            { status: 202 },
          );
        }),
      );
      const { user } = await fillPaste();
      const button = screen.getByRole('button', { name: '회차 나누기' });

      await user.click(button);
      expect(button).toHaveAttribute('aria-busy', 'true');
      fireEvent.click(button);
      fireEvent.click(button);

      await screen.findByRole('heading', { name: '회차 나누는 중' });
      expect(calls).toBe(1);
    });

    it('실패하면 이유를 알리고 입력을 남겨 다시 시도할 수 있다', async () => {
      server.use(
        http.post('*/materials', () =>
          HttpResponse.json(errorBody('MATERIAL_TEXT_TOO_SHORT'), { status: 400 }),
        ),
      );
      const { user } = await fillPaste();

      await user.click(screen.getByRole('button', { name: '회차 나누기' }));

      expect(
        await screen.findByText('글이 너무 짧아요. 30자 이상인 자료를 올려 주세요.'),
      ).toBeVisible();
      expect(screen.getByRole('textbox', { name: '붙여넣을 내용' })).toHaveValue(pasted);
      const button = screen.getByRole('button', { name: '회차 나누기' });
      expect(button).toBeEnabled();
      expect(button).not.toHaveAttribute('aria-busy');

      server.use(getUploadMaterialMockHandler({ materialId: 5, status: 'EXTRACTING' }));
      await user.click(button);
      expect(await screen.findByRole('heading', { name: '회차 나누는 중' })).toBeVisible();
    });

    it('넣은 파일을 FILE로 올린다', async () => {
      let sent: FormData | undefined;
      server.use(
        getUploadMaterialMockHandler(async ({ request }) => {
          sent = await request.formData();
          return { materialId: 7, status: 'EXTRACTING' };
        }),
      );
      const user = userEvent.setup();
      const { router } = await renderUploadPage();
      act(() => {
        fireEvent.drop(window, {
          dataTransfer: { types: ['Files'], files: [new File(['%PDF'], '한국사.pdf')] },
        });
      });
      await screen.findByRole('heading', { name: /넣은 파일/ }, { timeout: 2000 });

      await user.click(screen.getByRole('button', { name: '회차 나누기' }));

      await screen.findByRole('heading', { name: '회차 나누는 중' });
      expect(router.state.location.pathname).toBe('/materials/7/split');
      expect(sent?.get('inputType')).toBe('FILE');
      expect(sent?.get('title')).toBe('한국사');
      const [file] = sent?.getAll('files') ?? [];
      // MSW가 읽은 파일은 jsdom의 File과 다른 클래스라 이름만 본다.
      expect(file).toHaveProperty('name', '한국사.pdf');
    });
  });

  describe('파일 목록', () => {
    // 파일을 빼면 토스트가 전역 저장소에 쌓여 다음 테스트로 넘어가지 않게 비운다.
    afterEach(() => useToastStore.setState({ toasts: [] }));
    const fileTransfer = (files: File[]) => ({ types: ['Files'], files });
    const week = (n: number) => new File(['%PDF'], `한국사_${n}주차.pdf`);

    const dropAndWait = async (files: File[]) => {
      act(() => {
        fireEvent.drop(window, { dataTransfer: fileTransfer(files) });
      });
      await screen.findByRole('heading', { name: /넣은 파일/ }, { timeout: 2000 });
    };

    it('통과한 파일을 이름 순서로 보여 주고, 자료 이름을 "첫 파일 이름 외 n개"로 채운다', async () => {
      await renderUploadPage();

      await dropAndWait([week(10), week(2), week(1)]);

      expect(screen.getByRole('heading', { name: '넣은 파일 3개' })).toBeVisible();
      expect(screen.getByText('3 / 10')).toBeVisible();
      const names = within(
        within(screen.getByRole('region', { name: /넣은 파일/ })).getByRole('list'),
      ).getAllByRole('listitem');
      expect(names.map((item) => item.querySelector('p')?.textContent)).toEqual([
        '한국사_1주차.pdf',
        '한국사_2주차.pdf',
        '한국사_10주차.pdf',
      ]);
      expect(screen.getByRole('textbox', { name: '자료 이름' })).toHaveValue('한국사_1주차 외 2개');
      expect(screen.queryByRole('button', { name: '파일 선택' })).not.toBeInTheDocument();
      expect(screen.getByText('파일 3개를 넣었어요')).toBeInTheDocument();
      expect(screen.getByRole('button', { name: '회차 나누기' })).toBeEnabled();
    });

    it('파일을 빼면 목록과 이름 기본값이 바로 바뀌고, 되돌리기로 되살린다', async () => {
      const user = userEvent.setup();
      await renderUploadPage({ withToaster: true });
      await dropAndWait([week(1), week(2)]);

      await user.click(screen.getByRole('button', { name: '한국사_1주차.pdf 빼기' }));

      expect(screen.getByRole('heading', { name: '넣은 파일 1개' })).toBeVisible();
      expect(screen.getByRole('textbox', { name: '자료 이름' })).toHaveValue('한국사_2주차');
      expect(screen.getByText('한국사_1주차.pdf를 뺐어요')).toBeInTheDocument();

      await user.click(screen.getByRole('button', { name: '되돌리기' }));

      expect(screen.getByRole('heading', { name: '넣은 파일 2개' })).toBeVisible();
      expect(screen.getByRole('textbox', { name: '자료 이름' })).toHaveValue('한국사_1주차 외 1개');
    });

    it('마지막 파일을 빼면 파일 올리기 영역으로 돌아간다', async () => {
      const user = userEvent.setup();
      await renderUploadPage();
      await dropAndWait([week(1)]);

      await user.click(screen.getByRole('button', { name: '한국사_1주차.pdf 빼기' }));

      expect(screen.getByRole('button', { name: '파일 선택' })).toBeVisible();
      expect(screen.getByRole('button', { name: '회차 나누기' })).toBeDisabled();
    });

    it('자료 이름은 30자까지 고칠 수 있고, 고친 이름은 파일을 빼도 유지한다', async () => {
      const user = userEvent.setup();
      await renderUploadPage();
      await dropAndWait([week(1), week(2)]);
      const name = screen.getByRole('textbox', { name: '자료 이름' });

      await user.clear(name);
      await user.type(name, '가'.repeat(31));
      expect(name).toHaveValue('가'.repeat(30));
      expect(screen.getByText('30/30')).toBeVisible();

      await user.click(screen.getByRole('button', { name: '한국사_1주차.pdf 빼기' }));
      expect(name).toHaveValue('가'.repeat(30));
    });

    it('자료 이름을 비우면 회차 나누기를 누를 수 없다', async () => {
      const user = userEvent.setup();
      await renderUploadPage();
      await dropAndWait([week(1)]);

      await user.clear(screen.getByRole('textbox', { name: '자료 이름' }));

      expect(screen.getByRole('button', { name: '회차 나누기' })).toBeDisabled();
    });

    it('일부 파일이 걸리면 오류 안내를 목록 위에 두고 회차 나누기를 끈다', async () => {
      await renderUploadPage();

      await dropAndWait([week(1), new File(['x'], '발표자료.pptx')]);

      const alert = screen.getByRole('alert');
      const heading = screen.getByRole('heading', { name: '넣은 파일 1개' });
      expect(alert).toHaveTextContent('발표자료.pptx: PPT는 바로 올릴 수 없어요');
      expect(
        alert.compareDocumentPosition(heading) & Node.DOCUMENT_POSITION_FOLLOWING,
      ).toBeTruthy();
      expect(screen.getByRole('button', { name: '회차 나누기' })).toBeDisabled();
      expect(screen.queryByText('파일 1개를 넣었어요')).not.toBeInTheDocument();
    });

    it('10개가 차면 파일 더 넣기를 끄고 안내한다', async () => {
      await renderUploadPage();

      await dropAndWait(Array.from({ length: 10 }, (_, i) => week(i + 1)));

      expect(screen.getByRole('button', { name: '파일 더 넣기' })).toBeDisabled();
      expect(screen.getByText('파일은 최대 10개까지 넣을 수 있어요')).toBeVisible();
    });

    it('파일 더 넣기로 고른 파일을 목록에 더한다', async () => {
      const user = userEvent.setup();
      await renderUploadPage();
      await dropAndWait([week(1)]);

      await user.upload(screen.getByLabelText('더 넣을 파일'), week(2));

      expect(
        await screen.findByRole('heading', { name: '넣은 파일 2개' }, { timeout: 2000 }),
      ).toBeVisible();
    });
  });
  describe('글 뽑기에 실패해 돌아오면', () => {
    it('파일이면 파일 탭에 이유별 오류를 보이고 회차 나누기는 누를 수 없다', async () => {
      await renderUploadPage({ failure: { reason: 'SCANNED_PDF', pasted: false } });

      expect(screen.getByRole('tab', { name: '파일 올리기' })).toHaveAttribute(
        'aria-selected',
        'true',
      );
      const alert = screen.getByRole('alert');
      expect(within(alert).getByText('스캔한 PDF는 아직 올릴 수 없어요')).toBeVisible();
      expect(within(alert).getByText('글자로 된 PDF를 올려 주세요.')).toBeVisible();
      expect(screen.getByRole('button', { name: '회차 나누기' })).toBeDisabled();
    });

    it('붙여넣은 글이면 붙여넣기 탭에 보이고 새 글을 넣으면 사라진다', async () => {
      await renderUploadPage({ failure: { reason: 'TOO_SHORT', pasted: true } });
      const user = userEvent.setup();

      expect(screen.getByRole('tab', { name: '텍스트 붙여넣기' })).toHaveAttribute(
        'aria-selected',
        'true',
      );
      expect(within(screen.getByRole('alert')).getByText('글이 너무 짧아요')).toBeVisible();

      await user.type(screen.getByRole('textbox'), '새 글');

      expect(screen.queryByRole('alert')).not.toBeInTheDocument();
    });
  });
});
