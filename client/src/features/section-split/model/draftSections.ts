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
