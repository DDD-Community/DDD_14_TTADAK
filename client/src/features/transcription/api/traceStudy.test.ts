import { describe, expect, it } from 'vitest';

import type { StudySentence } from '@/features/transcription/api/studyRecord';
import { cellCountsOf, toTranscriptionSentences } from '@/features/transcription/api/traceStudy';
import {
  initTranscription,
  transcriptionAccuracy,
} from '@/features/transcription/model/trace/transcription';

const sentence = (seq: number, text: string, written = false): StudySentence => ({
  sentenceId: 9000 + seq,
  seq,
  paragraphSeq: 1,
  text,
  written,
});

describe('cellCountsOf', () => {
  it('칠 글의 글자 수를 보내고 칠 글이 없는 문장은 0이다', () => {
    // 계약 초안 예시와 같은 문장
    expect(
      cellCountsOf([
        sentence(1, '光合成'),
        sentence(2, '① 엽록체(葉綠體)에서 CO₂와 H₂O로 포도당을 만든다.'),
        sentence(3, '명반응 → 암반응 순서로 일어난다.'),
      ]),
    ).toEqual([
      { sentenceId: 9001, cellCount: 0 },
      { sentenceId: 9002, cellCount: 25 },
      { sentenceId: 9003, cellCount: 17 },
    ]);
  });
});

describe('toTranscriptionSentences', () => {
  it('앞 방문에 쓴 문장의 칸 수 합과 accuracyPercent로 조각을 하나 채운다', () => {
    const sentences = toTranscriptionSentences(
      [
        sentence(1, '光合成', true),
        sentence(2, '가나다라마', true),
        sentence(3, '바사아자차', true),
        sentence(4, '카'),
      ],
      90,
    );
    expect(sentences.map((item) => item.accuracy)).toEqual([
      undefined,
      { judged: 10, firstCorrect: 9 },
      undefined,
      undefined,
    ]);
    expect(transcriptionAccuracy(initTranscription(sentences, 0))).toBe(90);
  });

  it('정확도가 없거나 쓴 문장이 없으면 채우지 않는다', () => {
    expect(
      toTranscriptionSentences([sentence(1, '가', true)], null).every((item) => !item.accuracy),
    ).toBe(true);
    expect(toTranscriptionSentences([sentence(1, '가')], 90).every((item) => !item.accuracy)).toBe(
      true,
    );
  });
});
