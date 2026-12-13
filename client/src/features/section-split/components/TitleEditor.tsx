import { useEffect, useRef, useState } from 'react';

import {
  clampTitle,
  isTitleValid,
  TITLE_MAX_LENGTH,
} from '@/features/section-split/model/draftSections';
import { cn } from '@/shared/lib/cn';

/**
 * 빈 제목으로 저장하려 할 때 칸을 좌우로 흔든다. Figma 3.2.5 "제목 입력"(1445:25472)의 움직임:
 * x 0 → -4 → 4 → -3 → 3 → -1.5 → 1 → 0px, 0.4초, ease-in-out. 프로토타입은 3초마다 반복하지만
 * 저장을 누를 때마다 한 번씩 흔든다. 움직임 줄이기 설정이면 흔들지 않는다.
 */
const SHAKE_X = [0, -4, 4, -3, 3, -1.5, 1, 0];

const shake = (element: HTMLElement | null) => {
  if (!element || typeof element.animate !== 'function') return;
  if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;
  element.animate(
    SHAKE_X.map((x) => ({ transform: `translateX(${x}px)` })),
    { duration: 400, easing: 'ease-in-out' },
  );
};

export type TitleEditorProps = {
  /** 고치기 전 제목. AI 제목이 비었으면 빈 칸에서 시작한다. */
  initialTitle: string;
  onSubmit: (title: string) => void;
  onCancel: () => void;
  /** 오류 문구를 둘 자리의 id. 카드가 키워드 줄 자리에 그린다(Figma 3.2.5). */
  errorId: string;
  onErrorChange: (error: boolean) => void;
  label: string;
};

/**
 * 회차 제목 칸. Figma 3.2.4 "제목 입력"(1445:25257): 폭 440, 높이 40, 주황 2px 테두리와 4px 퍼짐, "n / 30".
 * Enter나 칸 밖을 누르면 저장하고, ESC는 고치기 전으로 돌린다. 비우면 저장하지 않고 오류를 보인다(3.2.5).
 */
export const TitleEditor = ({
  initialTitle,
  onSubmit,
  onCancel,
  errorId,
  onErrorChange,
  label,
}: TitleEditorProps) => {
  const [value, setValue] = useState(initialTitle);
  const [error, setError] = useState(false);
  const inputRef = useRef<HTMLInputElement>(null);
  const boxRef = useRef<HTMLDivElement>(null);
  // 저장이나 ESC로 끝나면 칸이 사라지며 blur가 한 번 더 올 수 있다. 끝난 뒤의 blur는 무시한다.
  const finished = useRef(false);

  // 메뉴나 제목을 눌러 열자마자 고칠 수 있게 칸에 포커스를 둔다.
  useEffect(() => {
    inputRef.current?.focus();
  }, []);

  const showError = (next: boolean) => {
    setError(next);
    onErrorChange(next);
  };

  const submit = () => {
    if (finished.current) return;
    if (!isTitleValid(value)) {
      showError(true);
      shake(boxRef.current);
      return;
    }
    finished.current = true;
    onSubmit(value);
  };

  const cancel = () => {
    if (finished.current) return;
    finished.current = true;
    onCancel();
  };

  return (
    <div
      ref={boxRef}
      className={cn(
        'flex h-10 w-110 max-w-full items-center gap-0.5 rounded-10 border-2 bg-default px-3 shadow-[0_0_0_4px_rgb(255_141_35_/_0.18)]',
        error ? 'border-error' : 'border-brand',
      )}
    >
      <input
        ref={inputRef}
        aria-label={label}
        aria-invalid={error || undefined}
        aria-describedby={error ? errorId : undefined}
        value={value}
        onChange={(event) => {
          setValue(clampTitle(event.target.value));
          if (error) showError(false);
        }}
        onKeyDown={(event) => {
          if (event.key === 'Enter' && !event.nativeEvent.isComposing) {
            event.preventDefault();
            submit();
          }
          if (event.key === 'Escape') {
            event.preventDefault();
            cancel();
          }
        }}
        onBlur={submit}
        className="min-w-0 flex-1 bg-transparent text-title-20 font-bold text-primary caret-brand outline-none"
      />
      <span className="shrink-0 text-caption-14 font-semibold text-tertiary" aria-hidden>
        {value.length} / {TITLE_MAX_LENGTH}
      </span>
    </div>
  );
};
