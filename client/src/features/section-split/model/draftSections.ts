import { estimateMinutes } from '@/features/section-split/lib/estimate';
import type { GetDraft200 } from '@/shared/api/generated/model/getDraft200';
import { countChars } from '@/shared/lib/charCount';

/**
 * 회차 확인 화면에서 고치는 회차 하나. 초안의 회차에는 sectionId가 없어(API 계약)
 * 화면이 key를 붙여 구분한다. 확정할 때 이 목록 전체를 순서대로 보낸다.
 */
export type DraftItem = {
  key: string;
  /** AI 제목. 비었으면(AI 제목만 실패) 화면은 "n회차"로 보여 준다. */
  title: string;
  keywords: string[];
  content: string;
  charCount: number;
  estimatedMinutes: number;
};

let nextKey = 1;
const newKey = () => `section-${nextKey++}`;

/** 글로 회차를 만든다. 글자 수와 예상 시간은 서버와 같은 식으로 계산한다. */
export const makeItem = (fields: Pick<DraftItem, 'title' | 'keywords' | 'content'>): DraftItem => {
  const charCount = countChars(fields.content);
  return { key: newKey(), ...fields, charCount, estimatedMinutes: estimateMinutes(charCount) };
};

/** 초안 조회 응답을 화면 목록으로 바꾼다. 서버가 준 순서(sectionOrder)대로 둔다. */
export const fromDraft = (draft: NonNullable<GetDraft200>): DraftItem[] =>
  [...(draft.sections ?? [])]
    .sort((a, b) => (a.sectionOrder ?? 0) - (b.sectionOrder ?? 0))
    .map((section) => ({
      ...makeItem({
        title: section.title?.trim() ?? '',
        keywords: section.keywords ?? [],
        content: section.content ?? '',
      }),
      // 서버가 계산한 값이 있으면 그대로 쓴다. 고치기 전에는 서버와 화면의 숫자가 늘 같다.
      ...(section.charCount !== undefined && { charCount: section.charCount }),
      ...(section.estimatedMinutes !== undefined && {
        estimatedMinutes: section.estimatedMinutes,
      }),
    }));

/** 화면에 보일 회차 제목. AI 제목이 비면 "n회차"(이슈 #106 완료 조건). */
export const displayTitle = (item: Pick<DraftItem, 'title'>, index: number) =>
  item.title.trim() === '' ? `${index + 1}회차` : item.title;

/** 위쪽 요약의 합계. 예상 시간은 회차 글자 수의 합으로 같은 식을 쓴다(API 계약). */
export const summarize = (items: DraftItem[]) => {
  const charCount = items.reduce((sum, item) => sum + item.charCount, 0);
  return { sectionCount: items.length, charCount, estimatedMinutes: estimateMinutes(charCount) };
};

/** 확정 요청 본문. 화면 순서가 회차 순서이고, 빈 제목은 화면에 보인 "n회차"로 보낸다. */
export const toConfirmBody = (items: DraftItem[]) => ({
  sections: items.map((item, index) => ({
    title: displayTitle(item, index),
    keywords: item.keywords,
    content: item.content,
  })),
});

/** 회차 제목의 최대 글자 수(LOG-509, API 계약 1–30자). */
export const TITLE_MAX_LENGTH = 30;

/**
 * 제목 칸의 값. 줄바꿈을 빼고 30자에서 자른다. 글자는 서버 검사 방식과 상관없이 넘지 않도록
 * 더 엄격한 UTF-16 단위로 세고, 이모지 같은 두 단위 글자를 반으로 자르지 않는다.
 */
export const clampTitle = (value: string) => {
  const oneLine = value.replace(/[\r\n]/g, '');
  if (oneLine.length <= TITLE_MAX_LENGTH) return oneLine;
  const cut = oneLine.slice(0, TITLE_MAX_LENGTH);
  return /[\uD800-\uDBFF]$/.test(cut) ? cut.slice(0, -1) : cut;
};

/** 제목 검사. 앞뒤 빈칸을 빼고 비면 고칠 수 없다. */
export const isTitleValid = (value: string) => value.trim() !== '';

/** key인 회차의 제목을 바꾼다. 앞뒤 빈칸은 뺀다. */
export const renameItem = (items: DraftItem[], key: string, title: string) =>
  items.map((item) => (item.key === key ? { ...item, title: title.trim() } : item));

/** key인 회차를 뺀다. 뒤 회차 번호는 화면 순서라 하나씩 앞당겨진다. */
export const removeItem = (items: DraftItem[], key: string) =>
  items.filter((item) => item.key !== key);

/** 회차 한 개의 최대 글자 수(SEC-20). */
export const SECTION_MAX_CHARS = 1800;

/**
 * 1,800자를 넘는 회차가 있으면 직접 내용 수정하기의 [저장하기]를 막을지. Figma 12/17(1952:21604)은 막는다.
 * 서버는 확정 때 이 검사를 뺐고(PR #257) 위키 SEC-25는 결정 대기라, 팀 답이 "막지 않음"이면 false로만 바꾼다.
 */
export const BLOCK_SAVE_OVER_MAX = true;

/** 회차가 1,800자를 넘는지. */
export const isOverMax = (item: Pick<DraftItem, 'charCount'>) => item.charCount > SECTION_MAX_CHARS;

/** 원문의 문단 하나. start·end는 회차 글(content) 안의 위치다. */
export type Paragraph = { text: string; start: number; end: number };

/** 회차 글을 문단으로 나눈다. 줄바꿈으로 끊고, 빈 줄은 문단이 아니다. */
export const toParagraphs = (content: string): Paragraph[] =>
  [...content.matchAll(/[^\n]+/g)]
    .filter((match) => match[0].trim() !== '')
    .map((match) => ({ text: match[0], start: match.index, end: match.index + match[0].length }));

/**
 * key인 회차를 index번째 문단 앞에서 둘로 나눈다(SEC-11). 문단 사이에서만 나누므로 두 회차 모두
 * 문단이 하나 이상 남는다. 앞 회차는 제목·키워드를 그대로 두고, 새 회차는 제목을 비워 "n회차"로
 * 보이며 키워드는 앞 회차 것을 물려받는다(SEC-28 미정, 확정에 키워드가 1개 이상 필요하다).
 */
export const splitItem = (items: DraftItem[], key: string, index: number) =>
  items.flatMap((item) => {
    if (item.key !== key) return [item];
    const paragraphs = toParagraphs(item.content);
    const before = paragraphs[index - 1];
    const after = paragraphs[index];
    if (!before || !after) return [item];
    return [
      // 앞 회차는 같은 회차로 남아 key를 그대로 둔다.
      {
        ...makeItem({
          title: item.title,
          keywords: item.keywords,
          content: item.content.slice(0, before.end),
        }),
        key: item.key,
      },
      makeItem({ title: '', keywords: item.keywords, content: item.content.slice(after.start) }),
    ];
  });

/** from번째 회차를 to번째 자리로 옮긴다. 회차 번호는 화면 순서라 다시 매겨진다(LOG-509). */
export const moveItem = (items: DraftItem[], from: number, to: number) => {
  const moved = items[from];
  if (!moved || to < 0 || to >= items.length || from === to) return items;
  const rest = items.filter((_, index) => index !== from);
  return [...rest.slice(0, to), moved, ...rest.slice(to)];
};

/**
 * 나누기를 되돌린다. key인 회차 바로 뒤가 backKey인 회차면 둘을 separator로 이어 하나로 합친다.
 * 나눈 뒤 두 회차에서 고친 글자는 그대로 남는다. 그사이 둘이 붙어 있지 않게 되었으면 그대로 둔다.
 */
export const mergeWithNext = (
  items: DraftItem[],
  key: string,
  backKey: string,
  separator: string,
) => {
  const index = items.findIndex((item) => item.key === key);
  const front = items[index];
  const back = items[index + 1];
  if (!front || back?.key !== backKey) return items;
  const merged = {
    ...makeItem({
      title: front.title,
      keywords: front.keywords,
      content: front.content + separator + back.content,
    }),
    key: front.key,
  };
  return [...items.slice(0, index), merged, ...items.slice(index + 2)];
};

/**
 * key인 회차의 index번째 문단 글을 바꾼다(Figma 3.2.6 "문단을 누르면 글자를 고칠 수 있어요").
 * 줄바꿈은 문단을 나누는 표시라 빈칸으로 바꾸고, 앞뒤 빈칸은 뺀다. 비우면 고치지 않는다.
 * 글자 수와 예상 시간은 다시 센다.
 */
export const editParagraph = (items: DraftItem[], key: string, index: number, text: string) => {
  const next = text.replace(/[\r\n]+/g, ' ').trim();
  if (next === '') return items;
  return items.map((item) => {
    if (item.key !== key) return item;
    const paragraph = toParagraphs(item.content)[index];
    if (!paragraph || paragraph.text === next) return item;
    const content =
      item.content.slice(0, paragraph.start) + next + item.content.slice(paragraph.end);
    return { ...makeItem({ title: item.title, keywords: item.keywords, content }), key: item.key };
  });
};
