import {
  createMemoryHistory,
  createRootRoute,
  createRoute,
  createRouter,
  RouterProvider,
} from '@tanstack/react-router';
import { act, fireEvent, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it } from 'vitest';

import { UploadPage } from '@/pages/upload/UploadPage';

// 헤더 링크가 라우터 Link라서 이 화면 하나만 든 라우터로 띄운다.
const renderUploadPage = async () => {
  const rootRoute = createRootRoute();
  const uploadRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: '/upload',
    component: UploadPage,
  });
  const router = createRouter({
    routeTree: rootRoute.addChildren([uploadRoute]),
    history: createMemoryHistory({ initialEntries: ['/upload'] }),
  });
  render(<RouterProvider router={router} />);
  await screen.findByRole('heading', { level: 1, name: '자료 넣기' });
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
});
