/** 빈칸 하나. 원문 `text`에서 `[start, end)` 자리의 글자를 가린다. 정답은 `text.slice(start, end)`다 */
export type SampleBlank = { start: number; end: number };

/** 판 열기 응답의 문장(StudySentence) 모양에, API에 아직 없는 빈칸만 더했다 */
export type SampleSentence = {
  sentenceId: number;
  seq: number;
  paragraphSeq: number;
  text: string;
  blanks: SampleBlank[];
};

/** 회차 목록 응답의 회차(SectionSummary) 중 화면이 쓰는 값과 판 열기의 문장 */
export type SampleSection = {
  sectionId: number;
  sectionOrder: number;
  title: string;
  /** 회차 키워드(SEC-22). 백지 힌트 창의 핵심 키워드로 보인다 */
  keywords: string[];
  sentences: SampleSentence[];
};

// Figma 카드처럼 3문장씩 한 문단으로 묶는다. 카드는 지금 문장이 든 문단만 보인다
const SENTENCES_PER_PARAGRAPH = 3;

const sentence = (seq: number, text: string, answers: string[]): SampleSentence => {
  // 빈칸 자리는 정답을 앞에서부터 찾아 정한다. 같은 말이 두 번 나오면 앞의 빈칸 뒤에서 찾는다
  let from = 0;
  const blanks = answers.map((answer) => {
    const start = text.indexOf(answer, from);
    if (start < 0) throw new Error(`샘플 빈칸 "${answer}"이 문장에 없다: ${text}`);
    from = start + answer.length;
    return { start, end: from };
  });
  return {
    sentenceId: seq,
    seq,
    paragraphSeq: Math.ceil(seq / SENTENCES_PER_PARAGRAPH),
    text,
    blanks,
  };
};

/**
 * 샘플 체험 1회차(Figma 0.2.2.x). 프론트에 고정으로 두고 서버에 남기지 않는다.
 * 따라 쓰기·빈칸·백지 판을 모두 이 하나에서 만든다.
 */
export const SAMPLE_SECTION: SampleSection = {
  sectionId: 1,
  sectionOrder: 1,
  title: '기억의 3단계',
  keywords: ['부호화', '기억', '단기 기억'],
  sentences: [
    sentence(1, '기억은 부호화, 저장, 인출의 세 단계를 거친다.', ['부호화', '저장', '인출']),
    sentence(2, '부호화는 정보를 기억에 넣을 수 있는 꼴로 바꾸는 일이다.', ['기억']),
    sentence(3, '되뇌지 않으면 단기 기억은 금방 사라진다.', ['단기 기억']),
    sentence(4, '단기 기억은 적은 양의 정보를 잠깐만 붙잡아 둔다.', ['적은 양']),
    sentence(5, '뜻을 따져 가며 익힌 내용은 장기 기억으로 넘어가기 쉽다.', ['장기 기억']),
    sentence(6, '장기 기억에 저장된 정보는 오랫동안 남는다.', ['오랫동안']),
    sentence(7, '인출은 저장된 정보를 필요할 때 꺼내 쓰는 일이다.', ['꺼내']),
    sentence(8, '꺼낼 실마리가 없으면 알고 있는 것도 떠오르지 않는다.', ['실마리']),
  ],
};
