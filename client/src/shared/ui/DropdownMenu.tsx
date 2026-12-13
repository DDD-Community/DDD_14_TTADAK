import {
  Fragment,
  useEffect,
  useId,
  useRef,
  useState,
  type KeyboardEvent,
  type ReactNode,
} from 'react';

import iconCheck from '@/shared/assets/icon-check.svg';
import { cn } from '@/shared/lib/cn';
import { Icon } from '@/shared/ui/Icon';
import { MoreButton } from '@/shared/ui/MoreButton';

export type DropdownMenuItem = {
  label: string;
  onSelect: () => void;
  /** 삭제처럼 되돌릴 수 없는 항목. 빨간 글자로 그린다. */
  destructive?: boolean;
  /** type="radio" 메뉴에서 지금 고른 항목. 주황 글자와 체크로 그린다. */
  selected?: boolean;
  /**
   * 글자 앞 18px 아이콘(shared/assets의 icon-*.svg). 하나라도 있으면 Figma "회차 카드 ⋯ 메뉴"(1464:17242)
   * 모양으로 그린다: 폭 220, 항목 높이 44, 16px 글자.
   */
  icon?: string;
  /** 이 항목 위에 구분선을 긋는다. 되돌릴 수 없는 항목을 떼어 놓을 때 쓴다. */
  dividerBefore?: boolean;
};

export type DropdownTriggerProps = {
  id: string;
  'aria-haspopup': 'menu';
  'aria-expanded': boolean;
  'aria-controls': string;
  onClick: () => void;
  onKeyDown: (event: KeyboardEvent<HTMLButtonElement>) => void;
};

export type DropdownMenuProps = {
  items: DropdownMenuItem[];
  /** action: 더보기처럼 동작을 고르는 메뉴(기본). radio: 정렬처럼 하나를 고르는 메뉴. */
  type?: 'action' | 'radio';
  /** 기본 ⋯ 버튼의 이름. renderTrigger를 쓰면 무시한다. */
  label?: string;
  /** 다른 모양의 열기 버튼 (예: "최근 학습 순 ▾"). 받은 props를 button에 그대로 넘긴다. */
  renderTrigger?: (props: DropdownTriggerProps) => ReactNode;
  /** 메뉴를 열기 버튼의 어느 쪽에 맞출지 */
  align?: 'start' | 'end';
  className?: string;
  /** 메뉴 상자에 더할 클래스 (예: 폭 바꾸기 `w-60`). 기본 폭은 Figma 182px. */
  menuClassName?: string;
};

/**
 * 더보기·정렬 메뉴. Figma 화면 페이지의 "더보기 메뉴"(1165:9918)·"정렬 메뉴"(1165:14968).
 * 키보드: Enter·Space·↓로 열기, ↑↓·Home·End로 이동, Enter로 고르기, ESC·Tab으로 닫기.
 * 알려진 한계: portal 없이 열기 버튼 아래에 absolute로 뜬다. overflow-hidden인 부모 안에서는 잘리니 그런 곳에서는 부모의 overflow를 풀어 둔다.
 */
export const DropdownMenu = ({
  items,
  type = 'action',
  label = '더보기',
  renderTrigger,
  align = 'end',
  className,
  menuClassName,
}: DropdownMenuProps) => {
  const [open, setOpen] = useState(false);
  const [activeIndex, setActiveIndex] = useState(0);
  const rootRef = useRef<HTMLDivElement>(null);
  const itemRefs = useRef<(HTMLButtonElement | null)[]>([]);
  const triggerId = useId();
  const menuId = useId();
  const radio = type === 'radio';
  const withIcons = items.some((item) => item.icon !== undefined);

  const openMenu = (index?: number) => {
    const selectedIndex = items.findIndex((item) => item.selected);
    setActiveIndex(index ?? Math.max(selectedIndex, 0));
    setOpen(true);
  };

  const close = (returnFocus = true) => {
    setOpen(false);
    if (returnFocus) document.getElementById(triggerId)?.focus();
  };

  // 열려 있는 동안 지금 항목에 포커스를 둔다.
  useEffect(() => {
    if (open) itemRefs.current[activeIndex]?.focus();
  }, [open, activeIndex]);

  // 메뉴 밖을 누르면 닫는다.
  useEffect(() => {
    if (!open) return undefined;
    const onPointerDown = (event: PointerEvent) => {
      const { target } = event;
      if (target instanceof Node && !rootRef.current?.contains(target)) setOpen(false);
    };
    document.addEventListener('pointerdown', onPointerDown);
    return () => document.removeEventListener('pointerdown', onPointerDown);
  }, [open]);

  const onTriggerKeyDown = (event: KeyboardEvent<HTMLButtonElement>) => {
    if (event.key === 'ArrowDown') {
      event.preventDefault();
      openMenu(0);
    } else if (event.key === 'ArrowUp') {
      event.preventDefault();
      openMenu(items.length - 1);
    }
  };

  const onMenuKeyDown = (event: KeyboardEvent<HTMLDivElement>) => {
    const last = items.length - 1;
    const moves: Record<string, number> = {
      ArrowDown: activeIndex === last ? 0 : activeIndex + 1,
      ArrowUp: activeIndex === 0 ? last : activeIndex - 1,
      Home: 0,
      End: last,
    };
    if (event.key in moves) {
      event.preventDefault();
      setActiveIndex(moves[event.key]);
    } else if (event.key === 'Escape') {
      event.preventDefault();
      close();
    } else if (event.key === 'Tab') {
      close(false);
    }
  };

  const triggerProps: DropdownTriggerProps = {
    id: triggerId,
    'aria-haspopup': 'menu',
    'aria-expanded': open,
    'aria-controls': menuId,
    onClick: () => (open ? close(false) : openMenu()),
    onKeyDown: onTriggerKeyDown,
  };

  return (
    <div ref={rootRef} className={cn('relative inline-block', className)}>
      {renderTrigger ? (
        renderTrigger(triggerProps)
      ) : (
        <MoreButton aria-label={label} {...triggerProps} />
      )}
      {open && (
        <div
          id={menuId}
          role="menu"
          aria-labelledby={triggerId}
          className={cn(
            'absolute top-full z-40 mt-2 flex flex-col border border-default bg-default p-2 shadow-menu',
            withIcons ? 'w-55 gap-0.5 rounded-16' : 'w-[182px] rounded-14',
            align === 'end' ? 'right-0' : 'left-0',
            menuClassName,
          )}
          onKeyDown={onMenuKeyDown}
        >
          {items.map((item, index) => (
            <Fragment key={`${index}-${item.label}`}>
              {item.dividerBefore && <hr aria-hidden className="border-default" />}
              <button
                ref={(node) => {
                  itemRefs.current[index] = node;
                }}
                type="button"
                role={radio ? 'menuitemradio' : 'menuitem'}
                aria-checked={radio ? Boolean(item.selected) : undefined}
                tabIndex={index === activeIndex ? 0 : -1}
                className={cn(
                  'flex w-full cursor-pointer items-center text-left font-semibold text-primary outline-none hover:bg-subtle focus-visible:bg-subtle',
                  withIcons
                    ? 'h-11 gap-2.5 rounded-10 px-3.5 text-caption-16'
                    : 'justify-between rounded-8 px-3 py-2.5 text-caption-14',
                  item.destructive && 'text-error',
                  radio && item.selected && 'bg-subtle text-brand',
                )}
                onClick={() => {
                  close();
                  item.onSelect();
                }}
              >
                {item.icon && <Icon src={item.icon} className="size-4.5" />}
                {item.label}
                {radio && item.selected && <Icon src={iconCheck} className="size-5" />}
              </button>
            </Fragment>
          ))}
        </div>
      )}
    </div>
  );
};
