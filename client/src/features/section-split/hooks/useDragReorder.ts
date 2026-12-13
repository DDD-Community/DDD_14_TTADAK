import { type CSSProperties, type PointerEvent, useEffect, useRef, useState } from 'react';

/** 목록 한 칸의 위치. 끌기 시작할 때 한 번 잰다. 문서 기준(pageY)이라 끄는 중 스크롤해도 맞다. */
export type SlotRect = { top: number; height: number };

/** 끌어 놓을 자리. 끌고 있는 칸의 가운데가 지나간 다른 칸의 수다. */
export const dropIndex = (rects: SlotRect[], from: number, dy: number) => {
  const dragged = rects[from];
  if (!dragged) return from;
  const center = dragged.top + dragged.height / 2 + dy;
  return rects.filter((rect, index) => index !== from && rect.top + rect.height / 2 < center)
    .length;
};

/** 끄는 동안 다른 칸이 비켜 설 거리. 끄는 칸 자리만큼 위나 아래로 민다. */
export const shiftFor = (index: number, from: number, to: number, distance: number) => {
  if (from < to && index > from && index <= to) return -distance;
  if (to < from && index >= to && index < from) return distance;
  return 0;
};

/** 이만큼 움직여야 끌기로 본다. 그보다 작으면 누르기다. */
const DRAG_THRESHOLD = 5;

type Pending = { pointerId: number; index: number; startY: number; rects: SlotRect[] };
type Drag = { index: number; to: number; dy: number; distance: number };

/** 끌기를 시작하지 않는 곳. 카드 안의 버튼(제목·⋯)과 입력 칸은 원래 동작을 한다. */
const INTERACTIVE = 'button, a, input, textarea, select, [role="menuitem"]';

/**
 * 세로 목록을 마우스로 끌어 순서를 바꾼다(Figma 3.2.2). 라이브러리 없이 Pointer Events로 만든다.
 * 끄는 칸은 포인터를 따라가고 다른 칸은 비켜 서며, 놓으면 onMove(from, to)를 부른다. ESC는 취소다.
 * 터치는 스크롤과 겹쳐 끌기를 받지 않는다. 터치·키보드는 ⋯ 메뉴의 위로·아래로 옮기기를 쓴다.
 */
export const useDragReorder = ({
  onMove,
  disabled = false,
}: {
  onMove: (from: number, to: number) => void;
  disabled?: boolean;
}) => {
  const listRef = useRef<HTMLOListElement>(null);
  const pending = useRef<Pending>(undefined);
  const [drag, setDrag] = useState<Drag>();

  useEffect(() => {
    if (!drag) return undefined;
    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key !== 'Escape') return;
      pending.current = undefined;
      setDrag(undefined);
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [drag]);

  const measure = () =>
    [...(listRef.current?.children ?? [])].map((child) => {
      const rect = child.getBoundingClientRect();
      return { top: rect.top + window.scrollY, height: rect.height };
    });

  const itemProps = (index: number) => ({
    onPointerDown: (event: PointerEvent<HTMLElement>) => {
      if (disabled || event.pointerType === 'touch' || event.button !== 0) return;
      if (event.target instanceof Element && event.target.closest(INTERACTIVE)) return;
      event.preventDefault();
      event.currentTarget.setPointerCapture(event.pointerId);
      pending.current = {
        pointerId: event.pointerId,
        index,
        startY: event.pageY,
        rects: measure(),
      };
    },
    onPointerMove: (event: PointerEvent<HTMLElement>) => {
      const start = pending.current;
      if (start?.pointerId !== event.pointerId || start.index !== index) return;
      const dy = event.pageY - start.startY;
      if (!drag && Math.abs(dy) < DRAG_THRESHOLD) return;
      const [first, second] = start.rects;
      const gap = first && second ? second.top - (first.top + first.height) : 0;
      setDrag({
        index,
        dy,
        to: dropIndex(start.rects, index, dy),
        distance: (start.rects[index]?.height ?? 0) + gap,
      });
    },
    onPointerUp: (event: PointerEvent<HTMLElement>) => {
      if (pending.current?.pointerId !== event.pointerId) return;
      pending.current = undefined;
      if (drag && drag.index === index && drag.to !== index) onMove(index, drag.to);
      setDrag(undefined);
    },
    onPointerCancel: () => {
      pending.current = undefined;
      setDrag(undefined);
    },
    style: ((): CSSProperties | undefined => {
      if (!drag) return undefined;
      if (drag.index === index) return { transform: `translateY(${drag.dy}px)` };
      const shift = shiftFor(index, drag.index, drag.to, drag.distance);
      return shift === 0 ? undefined : { transform: `translateY(${shift}px)` };
    })(),
    'data-dragging': drag?.index === index ? true : undefined,
  });

  return { listRef, dragging: drag !== undefined, itemProps };
};
