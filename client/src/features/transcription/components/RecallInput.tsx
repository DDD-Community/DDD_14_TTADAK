import {
  type ClipboardEvent,
  type DragEvent,
  type KeyboardEvent,
  type Ref,
  useLayoutEffect,
  useRef,
  useState,
} from 'react';

import { RECALL_MAX_LENGTH } from '@/features/transcription/model/recall/recall';
import { cn } from '@/shared/lib/cn';

// 글 길이에 맞춰 높이를 늘린다. 긴 문장은 줄을 넘겨 보인다
const fitHeight = (element: HTMLTextAreaElement) => {
  element.style.height = 'auto';
  element.style.height = `${element.scrollHeight}px`;
};

type Props = {
  ref?: Ref<HTMLTextAreaElement>;
  value: string;
  onChange: (value: string) => void;
  /**
   * Enter. 한글 조합 중에 눌렀으면 조합이 끝날 때 `composed: true`로 한 번 부른다.
   * 맥 Chrome은 그 뒤 조합 아닌 Enter를 한 번 더 보내는데, 입력 칸이 문장마다 새로 그려지므로 걸러 내기는 부모가 한다
   */
  onEnter: (composed: boolean) => void;
  /** Shift 없는 Tab. 힌트 창을 열고 닫는다 */
  onToggleHint: () => void;
  onPasteBlocked: () => void;
  /** 원문 3초 보기·처음 안내 동안 입력을 막는다 */
  readOnly: boolean;
  /** 처음 그릴 때 포커스를 줄지. 처음 안내가 떠 있으면 주지 않는다(한글 조합이 뒤 칸에 들어갈 수 있다). 기본 true */
  autoFocus?: boolean;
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
  autoFocus = true,
  className,
}: Props) => {
  const localRef = useRef<HTMLTextAreaElement | null>(null);
  // 조합 중에 눌린 Enter. 조합이 끝나면(compositionend) 넘긴다. 두 번 누르지 않아도 되게 한다
  const pendingEnter = useRef(false);
  // 처음 그릴 때의 값만 쓴다. 안내를 닫으면 부모가 포커스를 준다
  const [focusOnMount] = useState(autoFocus);

  // 문장마다 새로 그린다(부모가 문장 seq를 key로 준다). 처음 그릴 때 커서를 글 끝에 둔다.
  // 포커스는 다른 곳에 없을 때만 준다(진행 막대를 키보드로 옮기는 중이면 빼앗지 않는다)
  useLayoutEffect(() => {
    const element = localRef.current;
    if (element) {
      fitHeight(element);
      const active = document.activeElement;
      if (focusOnMount && (!active || active === document.body)) element.focus();
      element.setSelectionRange(element.value.length, element.value.length);
    }
  }, [focusOnMount]);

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
    pendingEnter.current = false;
    onEnter(false);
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
      onCompositionStart={() => {
        pendingEnter.current = false;
      }}
      onCompositionEnd={() => {
        if (!pendingEnter.current) return;
        pendingEnter.current = false;
        if (!readOnly) onEnter(true);
      }}
      onPaste={block}
      onDrop={block}
    />
  );
};
