import type { GetDraft200 } from '@/shared/api/generated/model/getDraft200';

/** 문장들을 이어 한 문단을 만들고, 목표 글자 수에 닿을 때까지 문단을 되풀이한다. */
const paragraphs = (sentences: string[], targetChars: number) => {
  const paragraph = sentences.join(' ');
  const result: string[] = [];
  let length = 0;
  for (let index = 0; length < targetChars; index += 1) {
    const text = `${index + 1}. ${paragraph}`;
    result.push(text);
    length += text.length;
  }
  return result.join('\n\n');
};

const section = (sectionOrder: number, title: string, keywords: string[], content: string) => {
  const charCount = content.replace(/\n/g, '').length;
  return {
    sectionOrder,
    title,
    keywords,
    charCount,
    estimatedMinutes: Math.max(Math.round(charCount / 100), 1),
    content,
  };
};

const draftOf = (materialTitle: string, sections: ReturnType<typeof section>[]): GetDraft200 => {
  const charCount = sections.reduce((sum, item) => sum + item.charCount, 0);
  return {
    materialTitle,
    sectionCount: sections.length,
    charCount,
    estimatedMinutes: Math.max(Math.round(charCount / 100), 1),
    sections,
  };
};

const PREHISTORY = [
  '구석기 시대 사람들은 뗀석기를 쓰며 사냥과 채집으로 먹을거리를 얻었다.',
  '신석기 시대에는 간석기와 빗살무늬 토기를 만들고 농사를 짓기 시작했다.',
  '청동기 시대에는 고인돌이 세워지고 계급이 생겼다.',
];
const GOJOSEON = [
  '고조선은 단군왕검이 세운 우리 역사 최초의 국가로 알려져 있다.',
  '고조선은 8조법으로 사회 질서를 유지했고 철기 문화를 받아들여 발전했다.',
];
const THREE_KINGDOMS = [
  '고구려, 백제, 신라는 율령을 반포하고 불교를 받아들여 중앙 집권 국가로 성장했다.',
  '광개토 대왕과 장수왕 때 고구려는 영토를 크게 넓혔다.',
  '신라는 나당 연합으로 삼국을 통일했다.',
];
const GORYEO = [
  '왕건은 918년에 고려를 세우고 후삼국을 통일했다.',
  '광종은 노비안검법과 과거제를 실시해 왕권을 강화했다.',
  '고려는 거란과 여진, 몽골의 침입을 막아 내며 나라를 지켰다.',
  '팔만대장경과 금속 활자는 고려 문화의 자랑이다.',
];

/** 기본 초안. 3회차는 1,800자를 넘어 확정이 거절되고, 직접 내용 수정하기에서 빨갛게 보인다. */
export const defaultDraft = (title: string) =>
  draftOf(title, [
    section(
      1,
      '선사 시대부터 고조선까지',
      ['고인돌', '고조선'],
      paragraphs([...PREHISTORY, ...GOJOSEON], 1100),
    ),
    section(2, '삼국 시대의 발전', ['고구려', '신라'], paragraphs(THREE_KINGDOMS, 900)),
    section(3, '고려의 성립과 발전', ['왕건', '광종', '고려'], paragraphs(GORYEO, 1850)),
  ]);

/** 전체 다시 나누기 결과. 순서와 제목이 바뀐 다른 초안이다. */
export const regeneratedDraft = (title: string) =>
  draftOf(title, [
    section(
      1,
      '우리 역사의 시작',
      ['고인돌', '고조선'],
      paragraphs([...PREHISTORY, ...GOJOSEON], 1100),
    ),
    section(2, '삼국의 경쟁과 통일', ['고구려', '신라'], paragraphs(THREE_KINGDOMS, 900)),
    section(3, '고려 전기', ['왕건', '광종'], paragraphs(GORYEO.slice(0, 2), 900)),
    section(4, '고려 후기', ['고려'], paragraphs(GORYEO.slice(2), 900)),
  ]);

/** 나누지 않고 시작(NONE)한 결과. 회차 하나다. */
export const wholeDraft = (title: string) =>
  draftOf(title, [
    section(1, title, ['고려'], paragraphs([...PREHISTORY, ...THREE_KINGDOMS, ...GORYEO], 2400)),
  ]);
