import { createRecallState, type RecallState } from '@/features/transcription/model/recall/recall';

/** 백지 처음 안내 뒤에 보일 고정 예시 판 */
export type RecallPreview = {
  sectionOrder: number;
  sectionTitle: string;
  /** 힌트 창의 핵심 키워드 */
  keywords: string[];
  /** 한 문단으로 보인다 */
  sentences: { text: string }[];
  /** 문장마다 친 글(0부터). 없는 문장은 아직 열지 않았다 */
  written: string[];
  /** 지금 연 문장(0부터) */
  openedIndex: number;
};

/** 예시 판 상태를 만든다. 친 글을 그대로 넣고 지금 연 문장을 맞춘다. 원문 보기는 쓰지 않은 채다 */
export function previewRecall(preview: RecallPreview): RecallState {
  const state = createRecallState(
    preview.sentences.map((sentence, index) => ({
      sentenceId: index + 1,
      seq: index + 1,
      paragraphSeq: 1,
      text: sentence.text,
    })),
  );
  return {
    ...state,
    openedSeq: preview.openedIndex + 1,
    texts: Object.fromEntries(preview.written.map((text, index) => [index + 1, text])),
  };
}
