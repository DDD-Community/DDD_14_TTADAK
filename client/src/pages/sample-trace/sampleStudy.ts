import type { TracePlayerStudy } from '@/features/transcription';

// TODO(#284): 샘플 세트 내용이 정해지면 바꾼다(위키 진입 화면 "정할 것"). 지금은 Figma 0.2.2.1.x의 문장을 mock으로 둔다.
const SENTENCES = [
  '기억은 부호화, 저장, 인출의 세 단계를 거친다.',
  '부호화는 정보를 기억에 넣을 수 있는 꼴로 바꾸는 일이다.',
  '되뇌지 않으면 단기 기억은 금방 사라진다.',
];

/**
 * 샘플 따라 쓰기 판(1회차). 프론트에 고정으로 두고 서버에 남기지 않는다.
 * 들어올 때마다 처음부터 시작한다(앞 방문 위치·정확도 없음).
 */
export const SAMPLE_TRACE_STUDY: TracePlayerStudy = {
  sectionOrder: 1,
  sectionTitle: '기억의 3단계',
  lastOpenedSeq: 0,
  completed: false,
  sentences: SENTENCES.map((text, index) => ({
    sentenceId: index + 1,
    seq: index + 1,
    paragraphSeq: 1,
    text,
    written: false,
  })),
};
