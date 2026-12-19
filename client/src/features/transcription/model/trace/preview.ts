import type { SourceBlank } from '@/features/transcription/model/blank/blankCells';
import { toTarget } from '@/features/transcription/model/trace/target';
import {
  initTranscription,
  transcriptionStep,
  type TranscriptionState,
} from '@/features/transcription/model/trace/transcription';

/** 처음 안내 뒤에 보일 고정 예시 판. 따라 쓰기·빈칸 화면이 쓴다 */
export type TranscriptionPreview = {
  sectionOrder: number;
  sectionTitle: string;
  /** 한 문단으로 보인다. `blanks`가 있으면 빈칸 필사처럼 그 자리를 가린다 */
  sentences: { text: string; blanks?: SourceBlank[] }[];
  /**
   * 커서 자리. sentence번째 문장(0부터)의 원문 앞 offset글자까지 친 상태다.
   * 칠 글이 있는 문장 안, 문장 끝 앞에 두고, 한자 괄호·` / ` 한가운데나 공백 바로 뒤에 두지 않는다
   * (칠 글로 바꾸면 괄호가 남아 틀린 칸이 되거나 끝 공백이 지워진다)
   */
  cursor: { sentence: number; offset: number };
};

const typed = (raw: string) =>
  ({ type: 'input', raw, composing: false, inserted: true, at: 0 }) as const;

/**
 * 예시 판 상태를 만든다. 실제 판정 로직으로 커서 앞 문장을 끝까지 치고 커서 문장은 앞부분만 친다.
 * 그래서 칸 모양·정확도·진행률이 실제 판과 같은 규칙으로 나온다
 */
export function previewTranscription(preview: TranscriptionPreview): TranscriptionState {
  let state = initTranscription(
    preview.sentences.map((sentence, index) => ({
      sentenceId: index + 1,
      seq: index + 1,
      paragraphSeq: 1,
      text: sentence.text,
      blanks: sentence.blanks,
      written: false,
    })),
    0,
  );
  const { sentence: cursorIndex, offset } = preview.cursor;
  for (const [index, sentence] of state.sentences.entries()) {
    if (index > cursorIndex || sentence.seq !== state.openedSeq) continue;
    // 원문 앞부분을 칠 글로 바꿔 넣어야 치지 않는 글자(한자 괄호, 둥근 따옴표 등)가 앞에 있어도 칸이 맞는다
    const raw =
      index < cursorIndex
        ? sentence.target
        : toTarget(preview.sentences[index].text.slice(0, offset));
    if (raw !== '') state = transcriptionStep(state, typed(raw)).state;
  }
  return state;
}
