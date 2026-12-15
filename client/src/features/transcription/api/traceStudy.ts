import type { StudySentence } from '@/features/transcription/api/studyRecord';
import { toTarget } from '@/features/transcription/model/trace/target';
import type { TranscriptionSentence } from '@/features/transcription/model/trace/transcription';

/** 칸 수 남기기에 보낼 문장별 칸 수. 칠 글의 글자 수이고, 칠 글이 없는 문장은 0이다(LOG-703) */
export function cellCountsOf(sentences: StudySentence[]) {
  return sentences.map((sentence) => ({
    sentenceId: sentence.sentenceId,
    cellCount: toTarget(sentence.text).length,
  }));
}

/**
 * 서버 문장을 로직 입력으로 바꾸고, 앞 방문에 쓴 문장의 정확도를 미리 채운다(LOG-710).
 *
 * 서버는 문장별 기록 대신 판 정확도(`accuracyPercent`, 내림한 %)만 준다. 앞 방문에 쓴 문장의 칸 수 합(D)으로
 * 조각 `{ judged: D, firstCorrect: round(D × p / 100) }`을 만들어 쓴 문장 하나에 몰아 둔다. 내림 때문에 1% 미만
 * 오차가 생길 수 있다. BE가 칸 수 합계나 문장별 기록을 주면 이 함수만 바꾼다.
 */
export function toTranscriptionSentences(
  sentences: StudySentence[],
  accuracyPercent: number | null,
): TranscriptionSentence[] {
  const written = sentences.filter((sentence) => sentence.written);
  const judged = written.reduce((sum, sentence) => sum + toTarget(sentence.text).length, 0);
  const holder =
    accuracyPercent === null || judged === 0
      ? undefined
      : written.find((sentence) => toTarget(sentence.text) !== '');
  return sentences.map((sentence) => ({
    ...sentence,
    accuracy:
      sentence === holder && accuracyPercent !== null
        ? { judged, firstCorrect: Math.round((judged * accuracyPercent) / 100) }
        : undefined,
  }));
}
