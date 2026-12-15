import {
  type ComponentProps,
  type FormEvent,
  type KeyboardEvent,
  type RefCallback,
  useCallback,
  useEffect,
  useRef,
} from 'react';

import type { SentenceAction } from '@/features/transcription/model/trace/sentence';
import { normalizeTyped } from '@/features/transcription/model/trace/target';

export type TypingInputProps = Pick<
  ComponentProps<'input'>,
  | 'onInput'
  | 'onCompositionStart'
  | 'onCompositionEnd'
  | 'onKeyDown'
  | 'onPaste'
  | 'onDrop'
  | 'onSelect'
  | 'onClick'
  | 'autoComplete'
  | 'autoCorrect'
  | 'autoCapitalize'
  | 'spellCheck'
> & { ref: RefCallback<HTMLInputElement> };

/** 이벤트 처리 중에 읽는 최신 상태. 렌더를 기다리지 않도록 ref에서 읽는다 */
export type TypingSnapshot = { openedSeq: number; typed: string; canInsert: boolean };

type Params = {
  /** 문장을 열 때마다 바뀌는 값. 바뀌면 입력 칸을 비운다(같은 문장을 다시 열 때도) */
  openKey: number;
  read: () => TypingSnapshot;
  dispatch: (action: SentenceAction) => void;
  now: () => number;
  onPasteBlocked?: () => void;
};

const BLOCKED_KEYS = new Set(['ArrowLeft', 'ArrowRight', 'ArrowUp', 'ArrowDown', 'Home', 'End']);

function moveCaretToEnd(input: HTMLInputElement) {
  const end = input.value.length;
  if (input.selectionStart !== end || input.selectionEnd !== end) input.setSelectionRange(end, end);
}

// 조합을 끝내고 값을 비운다. 포커스가 있었다면 되돌려 다음 문장을 바로 칠 수 있게 한다
function resetInput(input: HTMLInputElement) {
  const focused = input.ownerDocument.activeElement === input;
  input.value = '';
  if (focused) {
    input.blur();
    input.focus();
  }
}

/** 숨긴 입력 칸을 따라 쓰기 액션으로 잇는 어댑터. 입력 칸은 비제어로 두고 값은 DOM에서 읽는다 */
export function useTypingInput({
  openKey,
  read,
  dispatch,
  now,
  onPasteBlocked,
}: Params): TypingInputProps {
  const inputRef = useRef<HTMLInputElement | null>(null);
  const composingRef = useRef(false);
  // 조합을 시작한 문장. 일치로 문장이 바뀐 뒤 온 이전 조합 이벤트를 가려낸다
  const compositionSeqRef = useRef(0);
  const latest = useRef({ read, dispatch, now, onPasteBlocked });
  useEffect(() => {
    latest.current = { read, dispatch, now, onPasteBlocked };
  });

  // 일치가 아닌 이동(goTo·prev·next)으로 문장이 바뀌어도 입력 칸을 비운다
  const shownKeyRef = useRef(openKey);
  useEffect(() => {
    if (shownKeyRef.current === openKey) return;
    shownKeyRef.current = openKey;
    composingRef.current = false;
    if (inputRef.current) resetInput(inputRef.current);
  }, [openKey]);

  const send = useCallback((input: HTMLInputElement, inserted: boolean) => {
    const { read: readLatest, dispatch: dispatchLatest, now: nowLatest } = latest.current;
    const seqBefore = readLatest().openedSeq;
    const composing = composingRef.current;
    dispatchLatest({ type: 'input', raw: input.value, composing, inserted, at: nowLatest() });
    const after = readLatest();
    if (after.openedSeq !== seqBefore) {
      // 일치해 다음 문장이 열렸다. 렌더를 기다리지 않고 바로 비워 늦은 조합 글자가 넘어가지 않게 한다
      composingRef.current = false;
      resetInput(input);
      return;
    }
    // 조합으로 넘침이 잘렸으면 입력 칸 값도 잘린 친 글에 맞춘다
    if (!composing && normalizeTyped(input.value).length > after.typed.length) {
      input.value = after.typed;
    }
  }, []);

  // React의 onBeforeInput은 네이티브 beforeinput이 아니라 inputType과 취소를 믿을 수 없어 직접 붙인다
  const ref = useCallback<RefCallback<HTMLInputElement>>((input) => {
    inputRef.current = input;
    if (!input) return undefined;
    const onBeforeInput = (event: InputEvent) => {
      if (!event.inputType.startsWith('insert') || event.isComposing) return;
      if (event.inputType === 'insertFromPaste' || event.inputType === 'insertFromDrop') {
        // paste·drop 이벤트 없이 들어오는 경로(자동 채우기 등)도 막는다
        event.preventDefault();
        latest.current.onPasteBlocked?.();
        return;
      }
      if (latest.current.read().canInsert) return;
      event.preventDefault();
      latest.current.dispatch({ type: 'insertRejected', at: latest.current.now() });
    };
    input.addEventListener('beforeinput', onBeforeInput);
    return () => input.removeEventListener('beforeinput', onBeforeInput);
  }, []);

  const blockPaste = useCallback((event: { preventDefault: () => void }) => {
    event.preventDefault();
    latest.current.onPasteBlocked?.();
  }, []);

  return {
    ref,
    onInput: (event: FormEvent<HTMLInputElement>) => {
      const native = event.nativeEvent as Partial<InputEvent>;
      const inserted = !(native.inputType ?? '').startsWith('delete');
      send(event.currentTarget, inserted);
    },
    onCompositionStart: () => {
      composingRef.current = true;
      compositionSeqRef.current = latest.current.read().openedSeq;
    },
    onCompositionEnd: (event) => {
      const input = event.currentTarget;
      composingRef.current = false;
      if (compositionSeqRef.current !== latest.current.read().openedSeq) {
        resetInput(input);
        return;
      }
      send(input, true);
    },
    onKeyDown: (event: KeyboardEvent<HTMLInputElement>) => {
      if (event.key === 'Enter') {
        event.preventDefault();
        if (!event.nativeEvent.isComposing) {
          latest.current.dispatch({ type: 'enter', at: latest.current.now() });
        }
        return;
      }
      const selectAll = (event.metaKey || event.ctrlKey) && event.key.toLowerCase() === 'a';
      if (BLOCKED_KEYS.has(event.key) || selectAll) event.preventDefault();
    },
    onPaste: blockPaste,
    onDrop: blockPaste,
    onSelect: (event) => moveCaretToEnd(event.currentTarget),
    onClick: (event) => moveCaretToEnd(event.currentTarget),
    autoComplete: 'off',
    autoCorrect: 'off',
    autoCapitalize: 'off',
    spellCheck: false,
  };
}
