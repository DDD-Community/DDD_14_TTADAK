import {
  type CSSProperties,
  type RefObject,
  useEffect,
  useId,
  useLayoutEffect,
  useRef,
  useState,
} from 'react';

import { cn } from '@/shared/lib/cn';

export type TutorialPlacement = 'top' | 'right' | 'bottom' | 'left';

export type TutorialStep = {
  /** 강조할 요소. 그릴 때마다 부르므로 ref나 querySelector를 감싸 넘긴다. 없으면 그 단계는 그리지 않는다 */
  target: () => Element | null;
  title: string;
  description: string;
  /** 안내 카드를 강조 칸의 어느 쪽에 둘지 */
  placement: TutorialPlacement;
  /** 안내 카드를 강조 칸의 시작(왼쪽·위)에 맞출지 끝(오른쪽·아래)에 맞출지. 기본은 start */
  align?: 'start' | 'end';
};

export type TutorialOverlayProps = {
  open: boolean;
  /** 화면에 보일 차례대로. 번호는 1부터 붙는다 */
  steps: TutorialStep[];
  /** 가운데 버튼 글자(예: "따라쓰기 시작하기") */
  actionLabel: string;
  /** 가운데 버튼을 놓을 요소. 버튼은 이 요소의 가로·세로 가운데에 놓인다. 없으면 화면 아래 가운데 */
  actionTarget?: () => Element | null;
  /** 아무 키, 아무 곳 누르기, 버튼으로 닫힐 때 부른다 */
  onClose: () => void;
  /** 스크린리더가 읽을 이름. 예: "따라 쓰기 안내" */
  label: string;
};

type Rect = { top: number; left: number; width: number; height: number };

// Figma 4.1.1: 강조 칸은 요소보다 좌우 20, 위아래 12 크다. 안내 카드는 강조 칸에서 18–24 떨어진다
const HOLE_PADDING_X = 20;
const HOLE_PADDING_Y = 12;
const CARD_GAP = 20;
const CARD_WIDTH = 380;
// 안내 카드가 화면 밖으로 나가지 않게 둘 여백
const VIEWPORT_MARGIN = 16;
const MODIFIER_KEYS = new Set(['Shift', 'Control', 'Alt', 'Meta', 'CapsLock', 'Fn']);
// 이보다 좁으면 카드를 강조 칸 옆에 둘 자리가 없어 화면 위에 차례로 쌓는다(Figma에 없는 크기)
const NARROW_WIDTH = 768;
// 안내 카드는 번호 차례로, 시작 버튼은 모든 카드 다음에 떠오른다(ms)
const RISE_BASE_DELAY = 150;
const RISE_GAP = 150;
const riseDelay = (order: number) => `${RISE_BASE_DELAY + order * RISE_GAP}ms`;
// 동작 줄이기를 켜면 떠오르지 않고 바로 보인다
const RISE_CLASS = 'animate-tutorial-rise motion-reduce:animate-none';

const toHole = (element: Element): Rect => {
  const rect = element.getBoundingClientRect();
  return {
    top: rect.top - HOLE_PADDING_Y,
    left: rect.left - HOLE_PADDING_X,
    width: rect.width + HOLE_PADDING_X * 2,
    height: rect.height + HOLE_PADDING_Y * 2,
  };
};

// 카드 높이는 그린 뒤에야 알 수 있어, 위쪽 배치는 bottom 기준으로 놓는다
const cardStyle = (hole: Rect, step: TutorialStep): CSSProperties => {
  const end = step.align === 'end';
  const viewportWidth = window.innerWidth;
  const clampLeft = (left: number) =>
    Math.min(Math.max(left, VIEWPORT_MARGIN), viewportWidth - CARD_WIDTH - VIEWPORT_MARGIN);
  const alignedLeft = clampLeft(end ? hole.left + hole.width - CARD_WIDTH : hole.left);
  const besideTop = end
    ? { bottom: window.innerHeight - hole.top - hole.height }
    : { top: hole.top };
  const styles: Record<TutorialPlacement, CSSProperties> = {
    top: { left: alignedLeft, bottom: window.innerHeight - hole.top + CARD_GAP },
    bottom: { left: alignedLeft, top: hole.top + hole.height + CARD_GAP },
    right: { left: clampLeft(hole.left + hole.width + CARD_GAP), ...besideTop },
    left: { left: clampLeft(hole.left - CARD_GAP - CARD_WIDTH), ...besideTop },
  };
  return styles[step.placement];
};

type Box = { top: number; bottom: number; left: number; right: number };

const overlapsX = (a: Box, b: Box) => a.left < b.right && a.right > b.left;

/**
 * 카드가 앞 카드와 겹치면 앞 카드 아래로 내린다(예: 백지 힌트 창처럼 강조 칸이 카드보다 낮게 붙어 있을 때).
 * 내린 카드 묶음이 시작 버튼이나 화면 아래에 닿으면 묶음을 통째로 올린다(낮은 화면).
 * 떠오르기 애니메이션의 transform에 흔들리지 않게 레이아웃 자리(offset)로 재고, translate로 옮긴다.
 * 잰 값으로 다시 그릴 일이 없어 상태 없이 요소에 바로 적는다
 */
function useCardStacking(
  holes: (Rect | null)[],
  narrow: boolean,
  actionRef: RefObject<HTMLButtonElement | null>,
) {
  const cardRefs = useRef<(HTMLLIElement | null)[]>([]);
  useLayoutEffect(() => {
    const cards = holes.map((_, index) => cardRefs.current[index] ?? null);
    if (narrow) {
      for (const card of cards) if (card) card.style.translate = '';
      return;
    }
    // 번호 차례로 한 번 훑는다. 앞 카드 아래로 밀린 카드는 그 카드의 묶음에 든다.
    // 세로 차례가 번호 차례와 다른 배치는 다시 겹칠 수 있다(지금 안내에는 없다)
    const placed: (Box & { card: HTMLLIElement; group: number })[] = [];
    for (const card of cards) {
      if (!card) continue;
      const left = card.offsetLeft;
      const right = left + card.offsetWidth;
      const height = card.offsetHeight;
      let top = card.offsetTop;
      let group = placed.length;
      for (const other of placed) {
        const overlaps =
          overlapsX({ top, bottom: top + height, left, right }, other) &&
          top < other.bottom + CARD_GAP &&
          top + height > other.top;
        if (overlaps) {
          top = other.bottom + CARD_GAP;
          group = other.group;
        }
      }
      placed.push({ card, top, bottom: top + height, left, right, group });
    }

    // 밀려 쌓인 묶음이 시작 버튼(가로로 겹칠 때)이나 화면 아래에 닿으면 묶음을 통째로 올린다
    const button = actionRef.current;
    // 시작 버튼은 top·left가 가운데이고 Tailwind translate로 반만큼 당긴다
    const buttonBox = button && {
      top: button.offsetTop - button.offsetHeight / 2,
      bottom: button.offsetTop + button.offsetHeight / 2,
      left: button.offsetLeft - button.offsetWidth / 2,
      right: button.offsetLeft + button.offsetWidth / 2,
    };
    for (const group of new Set(placed.map((box) => box.group))) {
      const stack = placed.filter((box) => box.group === group);
      if (stack.length < 2) continue;
      const stackTop = Math.min(...stack.map((box) => box.top));
      let limit = window.innerHeight - VIEWPORT_MARGIN;
      if (buttonBox && buttonBox.top > stackTop && stack.some((box) => overlapsX(box, buttonBox))) {
        limit = Math.min(limit, buttonBox.top - CARD_GAP);
      }
      const overflow = Math.max(...stack.map((box) => box.bottom)) - limit;
      // 화면 위로는 내보내지 않는다. 자리가 모자라면 버튼과 겹친 채 둔다
      const lift = Math.max(0, Math.min(overflow, stackTop - VIEWPORT_MARGIN));
      for (const box of stack) {
        box.top -= lift;
        box.bottom -= lift;
      }
    }

    for (const box of placed) {
      const shift = box.top - box.card.offsetTop;
      box.card.style.translate = shift ? `0 ${shift}px` : '';
    }
  }, [holes, narrow, actionRef]);
  return cardRefs;
}

/** 강조 칸 자리를 재고, 창 크기·스크롤·요소 크기가 바뀌면 다시 잰다 */
function useHoles(open: boolean, steps: TutorialStep[], actionTarget?: () => Element | null) {
  const [holes, setHoles] = useState<(Rect | null)[]>([]);
  const [narrow, setNarrow] = useState(false);
  const [action, setAction] = useState<Rect | null>(null);
  const latest = useRef({ steps, actionTarget });
  useEffect(() => {
    latest.current = { steps, actionTarget };
  });

  useLayoutEffect(() => {
    if (!open) return undefined;
    const measure = () => {
      const { steps: current, actionTarget: anchor } = latest.current;
      setNarrow(window.innerWidth < NARROW_WIDTH);
      setHoles(
        current.map((step) => {
          const element = step.target();
          return element ? toHole(element) : null;
        }),
      );
      const anchorElement = anchor?.();
      setAction(anchorElement ? toHole(anchorElement) : null);
    };
    measure();
    // 쓰는 쪽의 ref는 이 컴포넌트의 layout effect 뒤에 붙을 수 있어, 다음 프레임에 다시 재고 요소를 지켜본다
    const observer = typeof ResizeObserver === 'function' ? new ResizeObserver(measure) : null;
    const frame = requestAnimationFrame(() => {
      measure();
      // 크기가 그대로인 채 자리만 밀리는 경우도 잡도록 문서 전체도 지켜본다
      observer?.observe(document.body);
      const anchorElement = latest.current.actionTarget?.();
      if (anchorElement) observer?.observe(anchorElement);
      for (const step of latest.current.steps) {
        const element = step.target();
        if (element) observer?.observe(element);
      }
    });
    window.addEventListener('resize', measure);
    window.addEventListener('scroll', measure, true);
    return () => {
      cancelAnimationFrame(frame);
      observer?.disconnect();
      window.removeEventListener('resize', measure);
      window.removeEventListener('scroll', measure, true);
    };
  }, [open]);

  return { holes, action, narrow };
}

/**
 * 처음 안내(튜토리얼) 마스크. Figma 4.1.1 따라쓰기_튜토리얼(4.2.1 빈칸·0.2.2.1.1 체험 튜토리얼도 같은 구조):
 * 화면 전체를 검정 30%로 덮고, 강조할 요소 자리만 뚫어 주황 2px 테두리(Radius/16)를 두른다.
 * 강조 칸 옆에 번호 안내 카드(흰 바탕, Radius/16, Shadow/Medium, 폭 380)를 두고, 가운데에 시작 버튼을 둔다.
 * 카드는 번호 차례로 아래에서 떠오르고 시작 버튼이 마지막에 떠오른다. 빠진 단계가 있어도 번호 차례를 지킨다.
 *
 * 아무 키나 아무 곳을 누르면 닫는다. 닫는 키는 뒤 화면(입력 칸 등)으로 넘기지 않는다.
 * 닫은 뒤 포커스는 쓰는 쪽이 옮긴다(예: 입력 칸).
 */
export const TutorialOverlay = ({
  open,
  steps,
  actionLabel,
  actionTarget,
  onClose,
  label,
}: TutorialOverlayProps) => {
  const maskId = useId();
  const descriptionId = useId();
  const actionRef = useRef<HTMLButtonElement>(null);
  const { holes, action, narrow } = useHoles(open, steps, actionTarget);
  const cardRefs = useCardStacking(holes, narrow, actionRef);
  const closeRef = useRef(onClose);
  useEffect(() => {
    closeRef.current = onClose;
  });

  useEffect(() => {
    if (!open) return undefined;
    // 열면 시작 버튼에 포커스를 둔다. 포커스 링은 직전 입력이 키보드가 아니면 브라우저가 그리지 않는다
    // (Firefox는 focusVisible 옵션으로도 끈다)
    actionRef.current?.focus({ focusVisible: false });

    // 캡처 단계에서 먼저 받아 닫는 키가 뒤 화면(입력 칸)으로 가지 않게 막고, 키를 뗄 때 닫는다.
    // 누르는 중에 닫고 입력 칸에 포커스를 주면 한글 조합이 그 칸에서 시작될 수 있다
    let pressed = false;
    const onKeyDown = (event: KeyboardEvent) => {
      // 수식 키만 누른 것은 무시한다(창 바꾸기 등). 단축키·기능 키는 브라우저에 맡기고 바로 닫는다
      if (MODIFIER_KEYS.has(event.key)) return;
      // 누르고 있어 반복되는 키는 막기만 하고 닫지 않는다. 막지 않으면 Enter 반복이 시작 버튼을 눌러
      // 여러 쪽 안내를 보지 못하고 넘기거나, 글자가 뒤 화면으로 간다
      if (event.repeat) {
        event.preventDefault();
        event.stopPropagation();
        return;
      }
      if (event.metaKey || event.ctrlKey || event.altKey || /^F\d{1,2}$/.test(event.key)) {
        closeRef.current();
        return;
      }
      event.preventDefault();
      event.stopPropagation();
      pressed = true;
    };
    const onKeyUp = (event: KeyboardEvent) => {
      if (!pressed) return;
      event.preventDefault();
      event.stopPropagation();
      closeRef.current();
    };
    window.addEventListener('keydown', onKeyDown, true);
    window.addEventListener('keyup', onKeyUp, true);
    return () => {
      window.removeEventListener('keydown', onKeyDown, true);
      window.removeEventListener('keyup', onKeyUp, true);
    };
  }, [open]);

  if (!open) return null;

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-label={label}
      aria-describedby={descriptionId}
      className="fixed inset-0 z-40"
      // 누르는 동안 뒤 화면으로 포커스가 가지 않게 막고, 클릭이 끝나면 닫는다.
      // 누를 때 닫으면 떼는 순간과 클릭이 뒤 화면의 버튼으로 간다
      onPointerDown={(event) => event.preventDefault()}
      onClick={onClose}
    >
      <svg aria-hidden className="absolute inset-0 size-full">
        <defs>
          <mask id={maskId}>
            <rect width="100%" height="100%" fill="white" />
            {holes.map(
              (hole, index) =>
                hole && (
                  <rect
                    key={index}
                    x={hole.left}
                    y={hole.top}
                    width={hole.width}
                    height={hole.height}
                    rx={16}
                    fill="black"
                  />
                ),
            )}
          </mask>
        </defs>
        <rect width="100%" height="100%" className="fill-pure-black/30" mask={`url(#${maskId})`} />
      </svg>
      {holes.map(
        (hole, index) =>
          hole && (
            <div
              key={index}
              aria-hidden
              className="absolute rounded-16 border-2 border-brand"
              style={{ top: hole.top, left: hole.left, width: hole.width, height: hole.height }}
            />
          ),
      )}
      <ol
        id={descriptionId}
        aria-label="안내"
        className={narrow ? 'absolute inset-x-4 top-4 flex flex-col gap-2' : undefined}
      >
        {steps.map((step, index) => {
          const hole = holes[index];
          if (!hole) return null;
          return (
            <li
              key={step.title}
              ref={(element) => {
                cardRefs.current[index] = element;
              }}
              className={cn(
                'flex flex-col gap-2 rounded-16 bg-default px-6 py-5 shadow-drag',
                RISE_CLASS,
                !narrow && 'absolute w-[380px]',
              )}
              style={{
                ...(narrow ? undefined : cardStyle(hole, step)),
                animationDelay: riseDelay(index),
              }}
            >
              <p className="flex items-center gap-2">
                <span
                  aria-hidden
                  className="flex size-6 shrink-0 items-center justify-center rounded-full bg-brand text-caption-12 font-semibold text-white"
                >
                  {index + 1}
                </span>
                <span className="text-caption-18 font-bold text-primary">{step.title}</span>
              </p>
              <p className="text-caption-16 font-medium break-keep text-secondary">
                {step.description}
              </p>
            </li>
          );
        })}
      </ol>
      <button
        ref={actionRef}
        type="button"
        // 누르면 클릭이 바깥 틀로 올라가 닫는다. 키보드는 아무 키나 닫는다
        className={cn(
          'absolute flex h-15 w-[299px] -translate-x-1/2 -translate-y-1/2 cursor-pointer items-center justify-center rounded-20 bg-brand px-6 text-body-24 font-bold text-white outline-none hover:bg-orange-700 focus-visible:ring-3 focus-visible:ring-accent active:bg-brand-dark',
          RISE_CLASS,
        )}
        style={{
          ...(action
            ? { left: action.left + action.width / 2, top: action.top + action.height / 2 }
            : // 맞출 요소가 없으면 화면 아래 가운데(아래에서 60)
              { left: '50%', top: 'calc(100% - 90px)' }),
          animationDelay: riseDelay(steps.length),
        }}
      >
        {actionLabel}
      </button>
    </div>
  );
};
