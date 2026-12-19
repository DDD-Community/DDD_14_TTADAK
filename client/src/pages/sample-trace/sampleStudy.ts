import type { RecallStudy, TracePlayerStudy } from '@/features/transcription';
import { SAMPLE_SECTION } from '@/pages/sample-trace/sampleSection';

/**
 * 샘플 따라 쓰기 판(1회차). 프론트에 고정으로 두고 서버에 남기지 않는다.
 * 들어올 때마다 처음부터 시작한다(앞 방문 위치·정확도 없음).
 */
export const SAMPLE_TRACE_STUDY: TracePlayerStudy = {
  sectionOrder: SAMPLE_SECTION.sectionOrder,
  sectionTitle: SAMPLE_SECTION.title,
  lastOpenedSeq: 0,
  completed: false,
  sentences: SAMPLE_SECTION.sentences.map(({ sentenceId, seq, paragraphSeq, text }) => ({
    sentenceId,
    seq,
    paragraphSeq,
    text,
    written: false,
  })),
};

/** 샘플 빈칸 필사 판(1회차). 따라 쓰기 판에 문장마다 가릴 빈칸 자리를 더한다 */
export const SAMPLE_BLANK_STUDY: TracePlayerStudy = {
  ...SAMPLE_TRACE_STUDY,
  sentences: SAMPLE_TRACE_STUDY.sentences.map((sentence, index) => ({
    ...sentence,
    blanks: SAMPLE_SECTION.sentences[index].blanks,
  })),
};

/** 샘플 백지 필사 판(1회차). 힌트 창의 핵심 키워드는 회차 키워드다 */
export const SAMPLE_RECALL_STUDY: RecallStudy = {
  sectionOrder: SAMPLE_SECTION.sectionOrder,
  sectionTitle: SAMPLE_SECTION.title,
  keywords: SAMPLE_SECTION.keywords,
  sentences: SAMPLE_SECTION.sentences.map(({ sentenceId, seq, paragraphSeq, text }) => ({
    sentenceId,
    seq,
    paragraphSeq,
    text,
  })),
};
