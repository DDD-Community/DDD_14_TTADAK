import { fireEvent, render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, describe, expect, it, vi } from 'vitest';

import { TutorialOverlay, type TutorialStep } from '@/shared/ui/TutorialOverlay';

const Screen = ({ open, onClose }: { open: boolean; onClose: () => void }) => {
  const steps: TutorialStep[] = [
    {
      target: () => document.getElementById('lines'),
      title: '회색 글자 위에 그대로 따라 쳐요',
      description: '맞게 친 글자는 진하게 바뀌어요.',
      placement: 'right',
    },
    {
      target: () => document.getElementById('progress'),
      title: '진행 상황을 알 수 있어요',
      description: '지금까지 얼마나 썼는지 볼 수 있어요.',
      placement: 'bottom',
      align: 'end',
    },
    {
      target: () => document.getElementById('missing'),
      title: '없는 요소',
      description: '그리지 않는다',
      placement: 'top',
    },
  ];
  return (
    <>
      <div id="progress" />
      <div id="lines" />
      <input aria-label="뒤 입력 칸" />
      <TutorialOverlay
        open={open}
        steps={steps}
        actionLabel="따라쓰기 시작하기"
        onClose={onClose}
        label="따라 쓰기 안내"
      />
    </>
  );
};

afterEach(() => {
  vi.restoreAllMocks();
  document.body.innerHTML = '';
});

describe('TutorialOverlay', () => {
  it('강조할 요소가 있는 단계만 번호를 붙여 보이고, 시작 버튼에 포커스를 준다', () => {
    render(<Screen open onClose={vi.fn()} />);

    const dialog = screen.getByRole('dialog', { name: '따라 쓰기 안내' });
    const items = within(dialog).getAllByRole('listitem');
    expect(items).toHaveLength(2);
    expect(items[0]).toHaveTextContent('1회색 글자 위에 그대로 따라 쳐요');
    expect(items[1]).toHaveTextContent('2진행 상황을 알 수 있어요');
    expect(screen.getByRole('button', { name: '따라쓰기 시작하기' })).toHaveFocus();
  });

  it('안내 카드는 번호 차례로 떠오르고, 시작 버튼은 모든 카드 다음에 떠오른다', () => {
    render(<Screen open onClose={vi.fn()} />);

    const items = within(screen.getByRole('dialog')).getAllByRole('listitem');
    // 셋째 단계는 강조할 요소가 없어 빠지지만, 남은 카드는 번호 차례를 그대로 쓴다
    expect(items.map((item) => item.style.animationDelay)).toEqual(['150ms', '300ms']);
    expect(screen.getByRole('button', { name: '따라쓰기 시작하기' }).style.animationDelay).toBe(
      '600ms',
    );
  });

  it('아무 키나 누르면 닫고, 그 키는 뒤 화면으로 넘기지 않는다', async () => {
    const user = userEvent.setup();
    const onClose = vi.fn();
    const onBehindKey = vi.fn();
    render(<Screen open onClose={onClose} />);
    screen.getByLabelText('뒤 입력 칸').addEventListener('keydown', onBehindKey);
    screen.getByLabelText('뒤 입력 칸').focus();

    await user.keyboard('가');

    expect(onClose).toHaveBeenCalledOnce();
    expect(onBehindKey).not.toHaveBeenCalled();
    expect(screen.getByLabelText('뒤 입력 칸')).toHaveValue('');
  });

  it('아무 곳이나 누르면 닫는다', () => {
    const onClose = vi.fn();
    render(<Screen open onClose={onClose} />);

    // 누르는 동안에는 닫지 않는다. 떼는 순간과 클릭이 뒤 화면으로 가지 않게 클릭이 끝나면 닫는다
    fireEvent.pointerDown(screen.getByRole('dialog'));
    expect(onClose).not.toHaveBeenCalled();
    fireEvent.click(screen.getByRole('dialog'));

    expect(onClose).toHaveBeenCalledOnce();
  });

  it('시작 버튼으로 닫는다', async () => {
    const user = userEvent.setup();
    const onClose = vi.fn();
    render(<Screen open onClose={onClose} />);

    await user.click(screen.getByRole('button', { name: '따라쓰기 시작하기' }));

    expect(onClose).toHaveBeenCalledOnce();
  });

  it('키를 누르는 동안에는 열어 두고, 뗄 때 닫는다', () => {
    const onClose = vi.fn();
    render(<Screen open onClose={onClose} />);

    fireEvent.keyDown(window, { key: 'a' });
    expect(onClose).not.toHaveBeenCalled();
    fireEvent.keyUp(window, { key: 'a' });

    expect(onClose).toHaveBeenCalledOnce();
  });

  it('수식 키만 누르면 닫지 않고, 단축키는 막지 않고 닫는다', () => {
    const onClose = vi.fn();
    render(<Screen open onClose={onClose} />);

    fireEvent.keyDown(window, { key: 'Shift' });
    fireEvent.keyUp(window, { key: 'Shift' });
    expect(onClose).not.toHaveBeenCalled();

    const notPrevented = fireEvent.keyDown(window, { key: 'r', metaKey: true });
    expect(notPrevented).toBe(true);
    expect(onClose).toHaveBeenCalledOnce();
  });

  // jsdom은 배치를 하지 않으니 강조할 요소 자리와 크기(카드 380×130, 시작 버튼 299×60)를 정해 준다.
  // 카드·버튼 자리는 인라인 style에서 읽는다(버튼은 기본 자리 `calc(100% - 90px)`·`50%`도 푼다)
  const stackedCards = (tops: [number, number][], actionRect?: DOMRect) => {
    const fixed = (id: string, rect: DOMRect) => {
      const element = document.createElement('div');
      element.id = id;
      element.getBoundingClientRect = () => rect;
      document.body.append(element);
    };
    tops.forEach(([top, height], index) => {
      fixed(`target-${index}`, new DOMRect(1000, top, 200, height));
    });
    if (actionRect) fixed('action', actionRect);
    const length = (value: string, whole: number) => {
      const calc = /^calc\(100% - (\d+)px\)$/.exec(value);
      if (calc) return whole - Number(calc[1]);
      return value.endsWith('%') ? (whole * parseFloat(value)) / 100 : parseFloat(value);
    };
    const isButton = (element: HTMLElement) => element.tagName === 'BUTTON';
    const size = (element: HTMLElement) =>
      isButton(element) ? { width: 299, height: 60 } : { width: 380, height: 130 };
    const box = (element: HTMLElement) => ({
      top: element.style.top
        ? length(element.style.top, window.innerHeight)
        : window.innerHeight - parseFloat(element.style.bottom) - size(element).height,
      left: length(element.style.left, window.innerWidth),
    });
    const prototype = HTMLElement.prototype;
    vi.spyOn(prototype, 'offsetTop', 'get').mockImplementation(function (this: HTMLElement) {
      return box(this).top;
    });
    vi.spyOn(prototype, 'offsetLeft', 'get').mockImplementation(function (this: HTMLElement) {
      return box(this).left;
    });
    vi.spyOn(prototype, 'offsetHeight', 'get').mockImplementation(function (this: HTMLElement) {
      return size(this).height;
    });
    vi.spyOn(prototype, 'offsetWidth', 'get').mockImplementation(function (this: HTMLElement) {
      return size(this).width;
    });

    render(
      <TutorialOverlay
        open
        steps={tops.map((_, index) => ({
          target: () => document.getElementById(`target-${index}`),
          title: `카드 ${index}`,
          description: '설명',
          placement: 'left',
          align: 'end',
        }))}
        actionLabel="시작"
        actionTarget={actionRect ? () => document.getElementById('action') : undefined}
        onClose={vi.fn()}
        label="안내"
      />,
    );
    const cards = within(screen.getByRole('dialog')).getAllByRole('listitem');
    // translate까지 더한 화면 위 자리
    return cards.map((card) => {
      const shift = card.style.translate ? parseFloat(card.style.translate.split(' ')[1]) : 0;
      return box(card).top + shift;
    });
  };

  it('강조 칸이 카드보다 낮게 붙어 있어 카드가 겹치면, 뒤 카드를 앞 카드 아래로 내린다', () => {
    const [first, second, third] = stackedCards([
      [200, 40],
      [260, 60],
      [500, 40],
    ]);

    // 둘째 카드는 첫 카드 아래 끝 + 20으로, 멀리 떨어진 셋째 카드는 제자리(강조 칸 아래 끝 + 12에 맞춤)
    expect(first).toBe(200 + 40 + 12 - 130);
    expect(second).toBe(first + 130 + 20);
    expect(third).toBe(500 + 40 + 12 - 130);
  });

  it('밀려 쌓인 묶음이 시작 버튼에 닿으면 버튼 위로 통째로 올린다', () => {
    // 버튼은 기본 자리(화면 아래 가운데, jsdom 1024×768에서 위 끝 648)이고 카드와 가로로 겹친다
    const tops = stackedCards([
      [400, 40],
      [440, 40],
      [480, 40],
    ]);

    expect(tops[1]).toBe(tops[0] + 150);
    expect(tops[2]).toBe(tops[1] + 150);
    expect(tops[2] + 130).toBe(768 - 90 - 30 - 20);
  });

  it('밀려 쌓인 묶음이 화면 아래에 닿으면 통째로 올린다', () => {
    // 시작 버튼은 카드와 가로로 겹치지 않는 왼쪽에 둔다
    const tops = stackedCards(
      [
        [500, 40],
        [560, 40],
        [620, 40],
      ],
      new DOMRect(0, 700, 100, 40),
    );

    expect(tops[1]).toBe(tops[0] + 150);
    expect(tops[2]).toBe(tops[1] + 150);
    expect(tops[2] + 130).toBe(window.innerHeight - 16);
  });

  it('누르고 있어 반복되는 키는 막기만 하고 닫지 않는다', () => {
    const onClose = vi.fn();
    render(<Screen open onClose={onClose} />);
    const button = screen.getByRole('button', { name: '따라쓰기 시작하기' });

    // 막지 않으면 포커스된 시작 버튼이 Enter 반복으로 눌린다
    expect(fireEvent.keyDown(button, { key: 'Enter', repeat: true })).toBe(false);
    expect(fireEvent.keyDown(window, { key: 'a', repeat: true })).toBe(false);
    fireEvent.keyUp(window, { key: 'a' });
    fireEvent.keyDown(window, { key: 'Tab', altKey: true, repeat: true });

    expect(onClose).not.toHaveBeenCalled();
  });

  it('안내 카드를 대화 상자의 설명으로 잇는다', () => {
    render(<Screen open onClose={vi.fn()} />);

    expect(screen.getByRole('dialog')).toHaveAccessibleDescription(
      /회색 글자 위에 그대로 따라 쳐요/,
    );
  });

  it('닫혀 있으면 아무것도 그리지 않고 키를 막지 않는다', async () => {
    const user = userEvent.setup();
    const onClose = vi.fn();
    render(<Screen open={false} onClose={onClose} />);

    await user.type(screen.getByLabelText('뒤 입력 칸'), '가');

    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    expect(screen.getByLabelText('뒤 입력 칸')).toHaveValue('가');
    expect(onClose).not.toHaveBeenCalled();
  });
});
