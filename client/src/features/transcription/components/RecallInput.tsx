import {
  type ClipboardEvent,
  type DragEvent,
  type KeyboardEvent,
  type Ref,
  useLayoutEffect,
  useRef,
} from 'react';

import { RECALL_MAX_LENGTH } from '@/features/transcription/model/recall/recall';
import { cn } from '@/shared/lib/cn';

// 글 길이에 맞춰 높이를 늘린다. 긴 문장은 줄을 넘겨 보인다
const fitHeight = (element: HTMLTextAreaElement) => {
  element.style.height = 'auto';
  element.style.height = `${element.scrollHeight}px`;
};

// 조합이 끝난 뒤 Enter keydown이 다시 오는지 기다리는 시간
const COMPOSED_ENTER_MS = 50;

type Props = {
  ref?: Ref<HTMLTextAreaElement>;
  value: string;
  onChange: (value: string) => void;
  /** Enter. 한글 조합 중에 눌렀으면 조합이 끝난 뒤 한 번 부른다 */
  onEnter: () => void;
  /** Shift 없는 Tab. 힌트 창을 열고 닫는다 */
  onToggleHint: () => void;
  onPasteBlocked: () => void;
  /** 원문 3초 보기 동안 입력을 막는다 */
  readOnly: boolean;
  className?: string;
};

/**
 * 백지 입력 칸(위키 LOG-1001). 따라 쓰기와 달리 보이는 칸이고 커서를 옮기거나 범위를 골라 고칠 수 있다.
 * 한 줄 칸처럼 쓰되 긴 문장은 줄을 넘겨 보이도록 높이를 글에 맞춘다(줄바꿈 글자는 받지 않는다).
 * 붙여넣기·끌어 놓기·자동 고침은 막는다.
 */
export const RecallInput = ({
  ref,
  value,
  onChange,
  onEnter,
  onToggleHint,
  onPasteBlocked,
  readOnly,
  className,
}: Props) => {
  const localRef = useRef<HTMLTextAreaElement | null>(null);
  // 조합 중에 눌린 Enter. 조합이 끝나면(compositionend) 넘긴다. 두 번 누르지 않아도 되게 한다
  const pendingEnter = useRef(false);
  const deferredEnter = useRef<ReturnType<typeof setTimeout>>(undefined);

  // 문장마다 새로 그린다(부모가 문장 seq를 key로 준다). 처음 그릴 때 커서를 글 끝에 둔다.
  // 포커스는 다른 곳에 없을 때만 준다(진행 막대를 키보드로 옮기는 중이면 빼앗지 않는다)
  useLayoutEffect(() => {
    const element = localRef.current;
    if (element) {
      fitHeight(element);
      const active = document.activeElement;
      if (!active || active === document.body) element.focus();
      element.setSelectionRange(element.value.length, element.value.length);
    }
    return () => clearTimeout(deferredEnter.current);
  }, []);

  const handleKeyDown = (event: KeyboardEvent<HTMLTextAreaElement>) => {
    if (event.key === 'Tab' && !event.shiftKey) {
      event.preventDefault();
      onToggleHint();
      return;
    }
    if (event.key !== 'Enter') return;
    event.preventDefault();
    // 누르고 있으면 문장이 연달아 넘어가 모두 "안 씀"이 되므로 반복은 받지 않는다
    if (event.shiftKey || readOnly || event.repeat) return;
    if (event.nativeEvent.isComposing) {
      pendingEnter.current = true;
      return;
    }
    // 조합을 끝낸 Enter가 한 번 더 오는 브라우저(맥 Chrome)는 미뤄 둔 넘김을 이 Enter가 대신한다
    clearTimeout(deferredEnter.current);
    deferredEnter.current = undefined;
    onEnter();
  };

  const block = (event: ClipboardEvent | DragEvent) => {
    event.preventDefault();
    onPasteBlocked();
  };

  return (
    <textarea
      ref={(element) => {
        localRef.current = element;
        if (typeof ref === 'function') return ref(element);
        if (ref) ref.current = element;
      }}
      rows={1}
      value={value}
      maxLength={RECALL_MAX_LENGTH}
      readOnly={readOnly}
      aria-label="백지에 쓸 글"
      autoComplete="off"
      autoCorrect="off"
      autoCapitalize="off"
      spellCheck={false}
      className={cn(
        'block w-full resize-none overflow-hidden bg-transparent p-0 text-body-24 font-bold break-keep text-primary caret-primary outline-none',
        className,
      )}
      onChange={(event) => {
        fitHeight(event.target);
        onChange(event.target.value.replace(/[\r\n]/g, ''));
      }}
      onKeyDown={handleKeyDown}
      onCompositionEnd={() => {
        if (!pendingEnter.current) return;
        pendingEnter.current = false;
        // 조합을 끝낸 Enter keydown이 곧 다시 오면 그쪽이 넘긴다. 오지 않는 브라우저를 위해 잠깐 뒤 넘긴다
        deferredEnter.current = setTimeout(onEnter, COMPOSED_ENTER_MS);
      }}
      onPaste={block}
      onDrop={block}
    />
  );
};
