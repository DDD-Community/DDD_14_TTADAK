import { useCallback, useEffect, useRef, useState } from 'react';

import {
  type TypingInputProps,
  useTypingInput,
} from '@/features/transcription/hooks/useTypingInput';
import {
  canInsert,
  type SentenceRecordValues,
  type SentenceState,
  type ShakeReason,
} from '@/features/transcription/model/trace/sentence';
import {
  initTranscription,
  type TranscriptionAction,
  type TranscriptionSentence,
  type TranscriptionState,
  transcriptionStep,
} from '@/features/transcription/model/trace/transcription';

export type TranscriptionHandlers = {
  onShake?: (reason: ShakeReason) => void;
  onMatched?: (sentenceId: number, record: SentenceRecordValues, wasWritten: boolean) => void;
  onOpened?: (seq: number) => void;
  onCompleted?: () => void;
  onReachedEnd?: (remaining: number) => void;
  onPasteBlocked?: () => void;
};

type Options = { lastOpenedSeq: number; now?: () => number } & TranscriptionHandlers;

/**
 * 따라 쓰기 상태와 입력 칸 props. 이펙트는 렌더가 아닌 이벤트 처리 안에서 핸들러로 넘겨
 * StrictMode에서도 한 번만 실행된다. `sentences`·`lastOpenedSeq`는 처음 값만 쓴다(다른 판은 key로 바꾼다).
 */
export function useTranscription(
  sentences: TranscriptionSentence[],
  options: Options,
): {
  state: TranscriptionState;
  current: SentenceState | null;
  dispatch: (action: TranscriptionAction) => void;
  inputProps: TypingInputProps;
} {
  const [state, setState] = useState(() => initTranscription(sentences, options.lastOpenedSeq));
  // 렌더 사이 없이 연달아 들어온 액션도 앞 결과 위에서 계산하도록 최신 상태를 ref에 둔다
  const stateRef = useRef(state);
  // 같은 문장을 다시 열어도(goTo) 입력 칸을 비우도록 연 횟수를 센다
  const [openKey, setOpenKey] = useState(0);
  const handlersRef = useRef<TranscriptionHandlers>(options);
  useEffect(() => {
    handlersRef.current = options;
  });

  const dispatch = useCallback((action: TranscriptionAction) => {
    const result = transcriptionStep(stateRef.current, action);
    if (result.state !== stateRef.current) {
      stateRef.current = result.state;
      setState(result.state);
    }
    const handlers = handlersRef.current;
    for (const effect of result.effects) {
      if (effect.type === 'shake') handlers.onShake?.(effect.reason);
      else if (effect.type === 'matched') {
        handlers.onMatched?.(effect.sentenceId, effect.record, effect.wasWritten);
      } else if (effect.type === 'opened') {
        setOpenKey((key) => key + 1);
        handlers.onOpened?.(effect.seq);
      } else if (effect.type === 'completed') handlers.onCompleted?.();
      else handlers.onReachedEnd?.(effect.remaining);
    }
  }, []);

  const read = useCallback(() => {
    const { openedSeq, current } = stateRef.current;
    return {
      openedSeq,
      typed: current?.typed ?? '',
      canInsert: current ? canInsert(current) : false,
    };
  }, []);

  const inputProps = useTypingInput({
    openKey,
    read,
    dispatch,
    now: options.now ?? Date.now,
    onPasteBlocked: options.onPasteBlocked,
  });

  return { state, current: state.current, dispatch, inputProps };
}
