import { useEffect, useRef, useState } from 'react';
import { createPortal } from 'react-dom';

import iconCircleCheck from '@/shared/assets/icon-circle-check.svg';
import iconTriangleAlert from '@/shared/assets/icon-triangle-alert.svg';
import { cn } from '@/shared/lib/cn';
import { Icon } from '@/shared/ui/Icon';
import { useToastStore, type ToastItem } from '@/shared/ui/toast-store';

const ToastView = ({ item }: { item: ToastItem }) => {
  const dismiss = useToastStore((state) => state.dismiss);
  // 마우스가 올라가 있거나 포커스가 안에 있으면 멈춘다. 둘을 따로 두어야 한쪽이 끝나도 다른 쪽이 유지된다.
  const [hovered, setHovered] = useState(false);
  const [focused, setFocused] = useState(false);
  const paused = hovered || focused;
  const remaining = useRef(item.duration);

  useEffect(() => {
    if (paused) return undefined;
    const startedAt = Date.now();
    const timer = setTimeout(() => dismiss(item.id), remaining.current);
    return () => {
      clearTimeout(timer);
      remaining.current -= Date.now() - startedAt;
    };
  }, [paused, dismiss, item.id]);

  return (
    <li
      className={cn(
        'pointer-events-auto flex max-w-full items-center rounded-full py-3.5 text-caption-16 font-semibold text-white shadow-toast',
        item.warning ? 'bg-error' : 'bg-brand',
        item.action ? 'gap-3 pr-6 pl-5' : 'gap-2.5 px-6',
      )}
      // 터치에서는 탭이 mouseenter를 흉내 내고 leave가 오지 않아 닫히지 않을 수 있다. 실제 마우스만 본다.
      onPointerEnter={(event) => {
        if (event.pointerType === 'mouse') setHovered(true);
      }}
      onPointerLeave={(event) => {
        if (event.pointerType === 'mouse') setHovered(false);
      }}
      onFocus={() => setFocused(true)}
      onBlur={() => setFocused(false)}
    >
      {item.warning && <Icon src={iconTriangleAlert} className="size-5.5 text-brand" />}
      {!item.warning && item.action && (
        <Icon src={iconCircleCheck} className="size-5 text-gray-50" />
      )}
      <span className="min-w-0 break-keep">{item.message}</span>
      {item.action && (
        <>
          <span aria-hidden className="h-4 w-px shrink-0 bg-white" />
          <button
            type="button"
            className="-mx-1 -my-1 shrink-0 cursor-pointer rounded-8 px-1 py-1 font-bold outline-none focus-visible:ring-3 focus-visible:ring-accent"
            onClick={() => {
              item.action?.onClick();
              dismiss(item.id);
            }}
          >
            {item.action.label}
          </button>
        </>
      )}
    </li>
  );
};

// 열려 있는 모달 <dialog> 중 가장 나중 것. 없으면 null.
const findOpenDialog = () => {
  const dialogs = document.querySelectorAll<HTMLDialogElement>('dialog[open]');
  return dialogs.length > 0 ? dialogs[dialogs.length - 1] : null;
};

/**
 * 토스트를 그리는 자리. 앱 루트에 한 번 둔다. 띄울 때는 toast()를 부른다.
 * Figma 컴포넌트 "토스트"(1473:6768): 경고(빨강)·안내(주황)·안내 · 되돌리기. 화면 아래 가운데, 아래에서 60px(디자이너 답변 12/9).
 *
 * 모달 Dialog가 열려 있으면 그 밖의 화면은 inert가 되어 토스트를 누를 수도, 읽을 수도 없다.
 * 그래서 Dialog가 열려 있는 동안에는 그 안으로 옮겨 그린다.
 */
export const Toaster = () => {
  const toasts = useToastStore((state) => state.toasts);
  const [dialog, setDialog] = useState<HTMLDialogElement | null>(null);

  useEffect(() => {
    const update = () => setDialog(findOpenDialog());
    const observer = new MutationObserver(update);
    observer.observe(document.body, {
      subtree: true,
      childList: true,
      attributes: true,
      attributeFilter: ['open'],
    });
    update();
    return () => observer.disconnect();
  }, []);

  const region = (
    <div
      role="status"
      aria-live="polite"
      className="pointer-events-none fixed inset-x-0 bottom-[calc(60px+env(safe-area-inset-bottom))] z-50 flex justify-center px-5"
    >
      <ol className="flex flex-col items-center gap-2">
        {toasts.map((item) => (
          <ToastView key={item.id} item={item} />
        ))}
      </ol>
    </div>
  );

  return dialog ? createPortal(region, dialog) : region;
};
