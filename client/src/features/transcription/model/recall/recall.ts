import { countChars } from '@/shared/lib/charCount';

/**
 * 백지 필사 판(위키 LOG-1001·1002·1004, A안: 문장 하나씩). 쓰는 동안 비교하지 않고 친 글만 문장마다 남긴다.
 * 비교는 다 쓴 뒤 `compare.ts`가 한다. 서버 저장(LOG-1012)은 아직 없어 화면이 상태를 든다.
 */

export type RecallSentence = {
  sentenceId: number;
  seq: number;
  paragraphSeq: number;
  text: string;
};

export type RecallState = {
  sentences: RecallSentence[];
  /** 지금 연 문장 seq */
  openedSeq: number;
  /** 문장 seq → 친 글. 열지 않은 문장은 없다 */
  texts: Record<number, string>;
  /** 남은 원문 3초 보기 횟수 */
  peeksLeft: number;
  /** 원문을 본 문장 seq(LOG-1004, 저장 형식의 "원문 본 문장") */
  peekedSeqs: number[];
};

export type RecallAction =
  | { type: 'input'; value: string }
  | { type: 'next' }
  | { type: 'goTo'; seq: number }
  | { type: 'peek' };

export const PEEK_LIMIT = 3;
/** 문장 하나에 받는 글자 수(LOG-1001 A안) */
export const RECALL_MAX_LENGTH = 300;

export const createRecallState = (sentences: RecallSentence[]): RecallState => ({
  sentences,
  openedSeq: sentences[0]?.seq ?? 0,
  texts: {},
  peeksLeft: PEEK_LIMIT,
  peekedSeqs: [],
});

export function recallReducer(state: RecallState, action: RecallAction): RecallState {
  switch (action.type) {
    case 'input':
      return { ...state, texts: { ...state.texts, [state.openedSeq]: action.value } };
    case 'next': {
      const index = state.sentences.findIndex((sentence) => sentence.seq === state.openedSeq);
      const next = state.sentences[index + 1];
      return next ? { ...state, openedSeq: next.seq } : state;
    }
    case 'goTo':
      if (action.seq === state.openedSeq) return state;
      return state.sentences.some((sentence) => sentence.seq === action.seq)
        ? { ...state, openedSeq: action.seq }
        : state;
    case 'peek':
      if (state.peeksLeft <= 0) return state;
      return {
        ...state,
        peeksLeft: state.peeksLeft - 1,
        peekedSeqs: state.peekedSeqs.includes(state.openedSeq)
          ? state.peekedSeqs
          : [...state.peekedSeqs, state.openedSeq],
      };
  }
  return state;
}

/** 한 글자라도 쓰면 "씀"(LOG-1002) */
export const isRecallWritten = (state: RecallState, seq: number) =>
  (state.texts[seq] ?? '').trim() !== '';

/** 진행률. 쓴 문장 수 / 전체 문장 수 */
export const recallPercent = (state: RecallState) => {
  if (state.sentences.length === 0) return 0;
  const written = state.sentences.filter((sentence) => isRecallWritten(state, sentence.seq)).length;
  return Math.round((written / state.sentences.length) * 100);
};

/** 쓴 글자 수. 문장마다 앞뒤 공백을 뺀 글을 센다. 완료 화면과 결과 화면이 함께 쓴다 */
export const countWrittenChars = (texts: string[]) =>
  texts.reduce((sum, text) => sum + countChars(text.trim()), 0);

export const recallCharCount = (state: RecallState) =>
  countWrittenChars(state.sentences.map((sentence) => state.texts[sentence.seq] ?? ''));
