import type { DraftSection } from '@/shared/api/generated/model';

const numberFormat = new Intl.NumberFormat('ko-KR');

/** 글자 수. 예: 5,582자 */
export const formatChars = (count: number) => `${numberFormat.format(count)}자`;

/** 예상 시간. 값은 서버가 글자 수 ÷ 100(분)으로 셈한다(SEC-13, LOG-1102). 예: 약 12분 */
export const formatMinutes = (minutes: number) => `약 ${numberFormat.format(minutes)}분`;

/** AI가 제목을 만들지 못하면 "n회차"로 보인다(에픽 #67 완료 조건). */
export const sectionTitle = ({
  sectionOrder,
  title,
}: Pick<DraftSection, 'sectionOrder' | 'title'>) => (title?.trim() ? title : `${sectionOrder}회차`);

/** 키워드는 회차마다 3개까지다(SEC-22). */
export const MAX_KEYWORDS = 3;

export const visibleKeywords = (keywords: string[] | undefined) =>
  (keywords ?? []).filter((keyword) => keyword.trim() !== '').slice(0, MAX_KEYWORDS);
