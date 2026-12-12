import {
  createMemoryHistory,
  createRootRoute,
  createRoute,
  createRouter,
  RouterProvider,
} from '@tanstack/react-router';
import { render, screen } from '@testing-library/react';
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
});
